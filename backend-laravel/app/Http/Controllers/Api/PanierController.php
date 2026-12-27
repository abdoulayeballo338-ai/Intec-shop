<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Panier;
use App\Models\Produit;
use Illuminate\Http\Request;

class PanierController extends Controller
{
    private function panierDe(Request $request): Panier
    {
        return Panier::firstOrCreate(['user_id' => $request->user()->id]);
    }

    private function reponse(Panier $panier)
    {
        $panier->load('lignes.produit');

        $total = $panier->lignes->sum(
            fn ($ligne) => $ligne->quantite * $ligne->produit->prix
        );

        return response()->json([
            'panier' => $panier,
            'total' => $total,
        ]);
    }

    public function index(Request $request)
    {
        return $this->reponse($this->panierDe($request));
    }

    public function ajouter(Request $request)
    {
        $data = $request->validate([
            'produit_id' => 'required|exists:produits,id',
            'quantite' => 'nullable|integer|min:1',
        ]);

        $produit = Produit::findOrFail($data['produit_id']);
        $quantite = $data['quantite'] ?? 1;

        if (! $produit->actif) {
            return response()->json(['message' => 'Produit indisponible'], 422);
        }

        $panier = $this->panierDe($request);
        $ligne = $panier->lignes()->where('produit_id', $produit->id)->first();

        $nouvelleQuantite = ($ligne?->quantite ?? 0) + $quantite;

        if ($nouvelleQuantite > $produit->stock) {
            return response()->json(['message' => 'Stock insuffisant'], 422);
        }

        if ($ligne) {
            $ligne->update(['quantite' => $nouvelleQuantite]);
        } else {
            $panier->lignes()->create([
                'produit_id' => $produit->id,
                'quantite' => $quantite,
            ]);
        }

        return $this->reponse($panier);
    }

    public function modifier(Request $request, $ligneId)
    {
        $data = $request->validate([
            'quantite' => 'required|integer|min:1',
        ]);

        $ligne = $this->panierDe($request)->lignes()->findOrFail($ligneId);

        if ($data['quantite'] > $ligne->produit->stock) {
            return response()->json(['message' => 'Stock insuffisant'], 422);
        }

        $ligne->update(['quantite' => $data['quantite']]);

        return $this->reponse($this->panierDe($request));
    }

    public function retirer(Request $request, $ligneId)
    {
        $this->panierDe($request)->lignes()->findOrFail($ligneId)->delete();

        return $this->reponse($this->panierDe($request));
    }

    public function vider(Request $request)
    {
        $this->panierDe($request)->lignes()->delete();

        return $this->reponse($this->panierDe($request));
    }
}