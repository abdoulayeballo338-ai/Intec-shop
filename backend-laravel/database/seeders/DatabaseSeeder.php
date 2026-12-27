<?php

namespace Database\Seeders;

use App\Models\Categorie;
use App\Models\Produit;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $ordinateurs = Categorie::firstOrCreate(['nom' => 'Ordinateurs']);
        $telephones = Categorie::firstOrCreate(['nom' => 'Téléphones']);
        $accessoires = Categorie::firstOrCreate(['nom' => 'Accessoires']);
        $reseau = Categorie::firstOrCreate(['nom' => 'Réseau']);

        $produits = [
            [$ordinateurs->id, 'PC-001', 'HP Pavilion 15', 'HP', 450000, 10],
            [$ordinateurs->id, 'PC-002', 'Lenovo IdeaPad 3', 'Lenovo', 320000, 8],
            [$telephones->id, 'TEL-001', 'Samsung Galaxy A15', 'Samsung', 95000, 25],
            [$telephones->id, 'TEL-002', 'Xiaomi Redmi 13C', 'Xiaomi', 75000, 30],
            [$accessoires->id, 'ACC-001', 'Souris sans fil', 'Logitech', 12000, 50],
            [$reseau->id, 'RES-001', 'Routeur Wi-Fi TP-Link', 'TP-Link', 28000, 15],
        ];

        foreach ($produits as [$categorieId, $reference, $nom, $marque, $prix, $stock]) {
            Produit::updateOrCreate(
                ['reference' => $reference],
                [
                    'categorie_id' => $categorieId,
                    'nom' => $nom,
                    'marque' => $marque,
                    'prix' => $prix,
                    'stock' => $stock,
                ]
            );
        }
    }
}