<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Commande extends Model
{
    protected $fillable = [
        'user_id',
        'numero',
        'date_commande',
        'montant_total',
        'adresse_livraison',
        'statut',
    ];

    protected $casts = [
        'montant_total' => 'integer',
        'date_commande' => 'datetime',
    ];

    public function user()
    {
        return $this->belongsTo(User::class);
    }

    public function lignes()
    {
        return $this->hasMany(LigneCommande::class);
    }

    public function produits()
    {
        return $this->belongsToMany(Produit::class, 'ligne_commandes')
            ->withPivot('quantite', 'prix_unitaire');
    }

    public function paiements()
    {
        return $this->hasMany(Paiement::class);
    }
}