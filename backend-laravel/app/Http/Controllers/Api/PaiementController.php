<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Commande;
use App\Models\Paiement;
use Illuminate\Http\Request;


class PaiementController extends Controller
{
    public function store(Request $request, $commandeId)
    {
        $data = $request->validate([
            'mode' => 'required|in:a_la_livraison,mobile_money',
            'reference_transaction' => 'nullable|string|max:255|unique:paiements,reference_transaction',
        ]);

        $commande = Commande::where('user_id', $request->user()->id)
            ->findOrFail($commandeId);

        if ($commande->statut === 'annulee') {
            return response()->json([
                'message' => 'Impossible de payer une commande annulee',
            ], 422);
        }

        if ($commande->paiements()->exists()) {
            return response()->json([
                'message' => 'Cette commande a deja un paiement',
            ], 422);
        }

        $paiement = Paiement::create([
            'commande_id' => $commande->id,
            'mode' => $data['mode'],
            'statut' => 'en_attente',
            'montant' => $commande->montant_total,
            'reference_transaction' => $data['reference_transaction'] ?? null,
            'date_paiement' => null,
        ]);

        if ($data['mode'] === 'a_la_livraison') {
            $commande->update(['statut' => 'confirmee']);
        }

        return response()->json($paiement, 201);
    }

    public function show(Request $request, $commandeId)
    {
        $commande = Commande::where('user_id', $request->user()->id)
            ->findOrFail($commandeId);

        return response()->json($commande->paiements()->first());
    }
        public function valider($id)
    {
        $paiement = Paiement::with('commande')->findOrFail($id);

        if ($paiement->statut !== 'en_attente') {
            return response()->json(['message' => 'Ce paiement a déjà été traité.'], 422);
        }

        $paiement->update([
            'statut' => 'paye',
            'date_paiement' => now(),
        ]);

        if ($paiement->commande->statut === 'en_attente') {
            $paiement->commande->update(['statut' => 'confirmee']);
        }

        return response()->json($paiement->fresh('commande'));
    }
        public function indexAdmin(Request $request)
    {
        $query = Paiement::with('commande')->latest();

        if ($request->filled('statut')) {
            $query->where('statut', $request->statut);
        }

        return response()->json($query->get());
    }
}