<?php

namespace Tests\Feature;

use App\Models\Categorie;
use App\Models\Produit;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Storage;
use Tests\TestCase;

class FonctionnalitesManquantesTest extends TestCase
{
    use RefreshDatabase;

    public function test_admin_peut_consulter_les_clients_et_les_produits_en_rupture(): void
    {
        $admin = $this->creerUtilisateur('admin', 'admin@example.test');
        $client = $this->creerUtilisateur('client', 'client@example.test');
        $categorie = Categorie::create(['nom' => 'Téléphones']);
        $rupture = $this->creerProduit($categorie, 'TEL-001', 'En rupture', 0);
        $this->creerProduit($categorie, 'TEL-002', 'Disponible', 5);

        $this->actingAs($client)
            ->getJson('/api/admin/clients')
            ->assertForbidden();

        $this->actingAs($admin)
            ->getJson('/api/admin/clients')
            ->assertOk()
            ->assertJsonCount(1)
            ->assertJsonPath('0.id', $client->id);

        $this->getJson('/api/admin/produits/rupture-stock')
            ->assertOk()
            ->assertJsonCount(1)
            ->assertJsonPath('0.id', $rupture->id);
    }

    public function test_le_panier_accepte_les_produits_actifs_et_refuse_les_produits_inactifs(): void
    {
        $client = $this->creerUtilisateur('client', 'panier@example.test');
        $categorie = Categorie::create(['nom' => 'Téléphones']);
        $actif = $this->creerProduit($categorie, 'TEL-001', 'Disponible', 5);
        $inactif = $this->creerProduit($categorie, 'TEL-002', 'Indisponible', 5);
        $inactif->update(['actif' => false]);

        $this->assertTrue($actif->fresh()->actif);
        $this->assertFalse($inactif->fresh()->actif);

        $this->actingAs($client)
            ->postJson('/api/panier/ajouter', ['produit_id' => $actif->id])
            ->assertOk();

        $this->postJson('/api/panier/ajouter', ['produit_id' => $inactif->id])
            ->assertUnprocessable()
            ->assertJsonPath('message', 'Produit indisponible');
    }

    public function test_un_client_peut_modifier_son_profil_et_changer_son_mot_de_passe(): void
    {
        $client = $this->creerUtilisateur('client', 'profil@example.test');

        $this->actingAs($client)
            ->putJson('/api/profil', [
                'nom' => 'Nouveau nom',
                'telephone' => '0600000000',
                'adresse' => 'Nouvelle adresse',
            ])
            ->assertOk()
            ->assertJsonPath('nom', 'Nouveau nom')
            ->assertJsonPath('telephone', '0600000000')
            ->assertJsonPath('adresse', 'Nouvelle adresse');

        $this->putJson('/api/profil/mot-de-passe', [
            'ancien_mot_de_passe' => 'incorrect',
            'nouveau_mot_de_passe' => 'nouveau-mot-de-passe',
        ])->assertUnprocessable();

        $this->putJson('/api/profil/mot-de-passe', [
            'ancien_mot_de_passe' => 'ancien-mot-de-passe',
            'nouveau_mot_de_passe' => 'nouveau-mot-de-passe',
        ])->assertOk();

        $this->assertTrue(Hash::check('nouveau-mot-de-passe', $client->fresh()->password));
    }

    public function test_filtres_produits_et_upload_image_admin(): void
    {
        Storage::fake('public');
        $admin = $this->creerUtilisateur('admin', 'produits@example.test');
        $categorie = Categorie::create(['nom' => 'Téléphones']);
        $produit = $this->creerProduit($categorie, 'TEL-001', 'Téléphone recherché', 4, 150);
        $this->creerProduit($categorie, 'TEL-002', 'Téléphone en rupture', 0, 175);

        $this->getJson('/api/produits?recherche=TEL-001&prix_min=100&prix_max=200&disponible=1')
            ->assertOk()
            ->assertJsonCount(1)
            ->assertJsonPath('0.id', $produit->id);

        $this->getJson('/api/produits?disponible=0')
            ->assertOk()
            ->assertJsonCount(1)
            ->assertJsonPath('0.reference', 'TEL-002');

        $response = $this->actingAs($admin)
            ->postJson('/api/produits', [
                'categorie_id' => $categorie->id,
                'reference' => 'TEL-003',
                'nom' => 'Nouveau téléphone',
                'prix' => 200,
                'caracteristiques' => 'Écran tactile',
                'image' => UploadedFile::fake()->create('telephone.jpg', 100, 'image/jpeg'),
            ]);

        $response->assertCreated()
            ->assertJsonPath('caracteristiques', 'Écran tactile');
        $this->assertStringContainsString('/storage/produits/', $response->json('image_url'));
        Storage::disk('public')->assertExists($response->json('image'));

        $this->postJson('/api/produits', [
            'categorie_id' => $categorie->id,
            'reference' => 'TEL-004',
            'nom' => 'Image trop grande',
            'prix' => 200,
            'image' => UploadedFile::fake()->create('trop-grande.jpg', 2049, 'image/jpeg'),
        ])->assertUnprocessable();
    }

    private function creerUtilisateur(string $role, string $email): User
    {
        return User::create([
            'nom' => 'Utilisateur',
            'prenom' => 'Test',
            'email' => $email,
            'password' => Hash::make('ancien-mot-de-passe'),
            'role' => $role,
        ]);
    }

    private function creerProduit(
        Categorie $categorie,
        string $reference,
        string $nom,
        int $stock,
        int $prix = 100
    ): Produit {
        return Produit::create([
            'categorie_id' => $categorie->id,
            'reference' => $reference,
            'nom' => $nom,
            'prix' => $prix,
            'stock' => $stock,
        ]);
    }
}
