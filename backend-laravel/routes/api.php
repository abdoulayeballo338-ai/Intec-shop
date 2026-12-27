<?php

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\CategorieController;
use App\Http\Controllers\Api\ProduitController;
use App\Http\Controllers\Api\CommandeController;
use App\Http\Controllers\Api\PanierController;
use App\Http\Controllers\Api\PaiementController;

Route::get('/user', function (Request $request) {
    return $request->user();
})->middleware('auth:sanctum');

Route::get('/ping', function () {
    return response()->json(['message' => 'API OK']);
});
Route::post('/register', [AuthController::class, 'register']);
Route::post('/login', [AuthController::class, 'login']);

// Catalogue public : le client peut consulter sans compte
Route::apiResource('categories', CategorieController::class)->only(['index', 'show'])->parameters(['categories' => 'categorie']);
Route::apiResource('produits', ProduitController::class)->only(['index', 'show']);
Route::middleware('auth:sanctum')->post('/logout', [AuthController::class, 'logout']);
// Écriture protégée : il faut être connecté

Route::middleware(['auth:sanctum', 'admin'])->group(function () {
    Route::apiResource('categories', CategorieController::class)->except(['index', 'show'])->parameters(['categories' => 'categorie']);
    Route::apiResource('produits', ProduitController::class)->except(['index', 'show']);
    Route::get('/admin/clients', [AuthController::class, 'clients']);
    Route::get('/admin/produits/rupture-stock', [ProduitController::class, 'ruptureStock']);
    Route::patch('/admin/commandes/{id}/statut', [CommandeController::class, 'updateStatut']);
    Route::get('/admin/commandes', [CommandeController::class, 'indexAdmin']);
    Route::get('/admin/statistiques', [CommandeController::class, 'statistiques']);
    Route::patch('/admin/paiements/{id}/valider', [PaiementController::class, 'valider']);
    Route::get('/admin/paiements', [PaiementController::class, 'indexAdmin']);
});
Route::middleware('auth:sanctum')->group(function () {
    Route::put('/profil', [AuthController::class, 'modifierProfil']);
    Route::put('/profil/mot-de-passe', [AuthController::class, 'modifierMotDePasse']);
    Route::get('/panier', [PanierController::class, 'index']);
    Route::post('/panier/ajouter', [PanierController::class, 'ajouter']);
    Route::put('/panier/lignes/{ligne}', [PanierController::class, 'modifier']);
    Route::delete('/panier/lignes/{ligne}', [PanierController::class, 'retirer']);
    Route::delete('/panier', [PanierController::class, 'vider']);

    Route::get('/commandes', [CommandeController::class, 'index']);
    Route::post('/commandes', [CommandeController::class, 'store']);
    Route::get('/commandes/{id}', [CommandeController::class, 'show']);
    Route::post('/commandes/{id}/annuler', [CommandeController::class, 'annuler']);
    Route::post('/commandes/{id}/paiement', [PaiementController::class, 'store']);
        Route::get('/commandes/{id}/paiement', [PaiementController::class, 'show']);
        
        });