<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Support\Facades\Storage;

class Produit extends Model
{
    protected $fillable = [
        'categorie_id', 'reference', 'nom', 'marque',
        'description', 'caracteristiques_techniques', 'caracteristiques',
        'prix', 'stock', 'images', 'image', 'actif',
    ];

    protected $appends = ['image_url'];

    protected $casts = [
        'images' => 'array',
        'prix' => 'integer',
        'stock' => 'integer',
        'actif' => 'boolean',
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

    public function getImageUrlAttribute(): ?string
    {
        return $this->image ? Storage::disk('public')->url($this->image) : null;
    }
}
