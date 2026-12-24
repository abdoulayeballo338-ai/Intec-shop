<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Produit extends Model
{
    protected $fillable = [
        'categorie_id', 'reference', 'nom', 'marque',
        'description', 'caracteristiques_techniques',
        'prix', 'stock', 'images',
    ];

    protected $casts = [
        'images' => 'array',
        'prix' => 'integer',
        'stock' => 'integer',
    ];

    public function categorie()
    {
        return $this->belongsTo(Categorie::class);
    }

    public function lignesPanier()
    {
        return $this->hasMany(LignePanier::class);
    }

    public function lignesCommande()
    {
        return $this->hasMany(LigneCommande::class);
    }
}