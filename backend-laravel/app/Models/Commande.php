<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Commande extends Model
{
    protected $fillable = [
        'user_id', 'reference', 'total', 'statut',
        'nom_client', 'telephone', 'adresse_livraison',
    ];

    protected $casts = [
        'total' => 'integer',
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
            ->withPivot('quantite', 'prix_unitaire')
            ->withTimestamps();
    }
        public function paiements()
    {
        return $this->hasMany(Paiement::class);
    }
}