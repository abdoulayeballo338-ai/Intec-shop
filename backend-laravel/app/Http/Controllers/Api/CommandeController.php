<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Commande;
use App\Models\LigneCommande;
use App\Models\Panier;
use App\Models\Paiement;
use App\Models\Produit;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;

class CommandeController extends Controller
{
    public function index(Request $request)
    {
        $commandes = Commande::where('user_id', $request->user()->id)
            ->with('lignes.produit')
            ->latest()
            ->get();

        return response()->json($commandes);
    }

    public function store(Request $request)
    {
        $data = $request->validate([
            'adresse_livraison' => 'required|string|max:255',
        ]);

        $panier = Panier::where('user_id', $request->user()->id)
            ->with('lignes.produit')
            ->first();

        if (! $panier || $panier->lignes->isEmpty()) {
            return response()->json(['message' => 'Panier vide'], 422);
        }

        foreach ($panier->lignes as $ligne) {
            if ($ligne->quantite > $ligne->produit->stock) {
                return response()->json([
                    'message' => 'Stock insuffisant pour '.$ligne->produit->nom,
                ], 422);
            }
        }

        $commande = DB::transaction(function () use ($request, $panier, $data) {
            $total = $panier->lignes->sum(
                fn ($ligne) => $ligne->quantite * $ligne->produit->prix
            );

            $commande = Commande::create([
                'user_id' => $request->user()->id,
                'numero' => 'CMD-'.now()->format('Ymd').'-'.Str::upper(Str::random(6)),
                'date_commande' => now(),
                'montant_total' => $total,
                'adresse_livraison' => $data['adresse_livraison'],
                'statut' => 'en_attente',
            ]);

            foreach ($panier->lignes as $ligne) {
                $commande->lignes()->create([
                    'produit_id' => $ligne->produit_id,
                    'quantite' => $ligne->quantite,
                    'prix_unitaire' => $ligne->produit->prix,
                ]);

                $ligne->produit->decrement('stock', $ligne->quantite);
            }

            $panier->lignes()->delete();

            return $commande;
        });

        return response()->json($commande->load('lignes.produit'), 201);
    }

    public function show(Request $request, $id)
    {
        $commande = Commande::where('user_id', $request->user()->id)
            ->with('lignes.produit')
            ->findOrFail($id);

        return response()->json($commande);
    }

    public function annuler(Request $request, $id)
    {
        $commande = Commande::where('user_id', $request->user()->id)
            ->with('lignes.produit')
            ->findOrFail($id);

        if ($commande->statut !== 'en_attente') {
            return response()->json([
                'message' => 'Cette commande ne peut plus etre annulee',
            ], 422);
        }

        DB::transaction(function () use ($commande) {
            foreach ($commande->lignes as $ligne) {
                $ligne->produit?->increment('stock', $ligne->quantite);
            }

            $commande->update(['statut' => 'annulee']);
            
        });

        return response()->json($commande->fresh('lignes.produit'));
    }
        public function updateStatut(Request $request, $id)
    {
        $data = $request->validate([
            'statut' => 'required|in:confirmee,en_preparation,expediee,livree,annulee',
        ]);

        $commande = Commande::findOrFail($id);

        $transitions = [
            'en_attente' => ['confirmee', 'annulee'],
            'confirmee' => ['en_preparation', 'annulee'],
            'en_preparation' => ['expediee', 'annulee'],
            'expediee' => ['livree'],
            'livree' => [],
            'annulee' => [],
        ];

        if (!in_array($data['statut'], $transitions[$commande->statut])) {
            return response()->json([
                'message' => "Impossible de passer de {$commande->statut} a {$data['statut']}",
            ], 422);
        }

        $commande->update(['statut' => $data['statut']]);
        
        if ($data['statut'] === 'annulee') {
            foreach ($commande->lignes as $ligne) {
                $ligne->produit->increment('stock', $ligne->quantite);
            }
        }

        if ($data['statut'] === 'livree') {
            $commande->paiements()
                ->where('statut', 'en_attente')
                ->update([
                    'statut' => 'reussi',
                    'date_paiement' => now(),
                ]);
        }

        return response()->json($commande);
    }
        public function indexAdmin(Request $request)
    {
        $query = Commande::with(['user:id,name,email', 'lignes.produit', 'paiements'])
            ->latest();

        if ($request->filled('statut')) {
            $query->where('statut', $request->statut);
        }

        return response()->json($query->get());
    }

    public function statistiques()
    {
        $commandesParStatut = Commande::query()
            ->select('statut', DB::raw('COUNT(*) as nombre'))
            ->groupBy('statut')
            ->get()
            ->mapWithKeys(fn ($ligne) => [$ligne->statut => (int) $ligne->nombre]);

        $produitsPlusVendus = LigneCommande::query()
            ->join('produits', 'produits.id', '=', 'ligne_commandes.produit_id')
            ->select(
                'produits.id',
                'produits.nom',
                DB::raw('SUM(ligne_commandes.quantite) as quantite_vendue')
            )
            ->groupBy('produits.id', 'produits.nom')
            ->orderByDesc('quantite_vendue')
            ->limit(5)
            ->get()
            ->map(fn ($ligne) => [
                'id' => (int) $ligne->id,
                'nom' => $ligne->nom,
                'quantite_vendue' => (int) $ligne->quantite_vendue,
            ]);

        return response()->json([
            'total_commandes' => Commande::count(),
            'commandes_par_statut' => $commandesParStatut,
            'chiffre_affaires' => (int) Paiement::where('statut', 'paye')->sum('montant'),
            'produits_en_rupture' => Produit::where('stock', 0)->count(),
            'produits_plus_vendus' => $produitsPlusVendus,
        ]);
    }
}