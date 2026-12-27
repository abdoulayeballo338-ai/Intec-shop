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
}