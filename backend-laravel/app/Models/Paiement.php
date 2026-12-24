<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Paiement extends Model
{
    protected $fillable = [
        'commande_id', 'montant', 'methode', 'statut',
        'reference_transaction', 'date_paiement',
    ];

    protected $casts = [
        'montant' => 'integer',
        'date_paiement' => 'datetime',
    ];

    public function commande()
    {
        return $this->belongsTo(Commande::class);
    }
}