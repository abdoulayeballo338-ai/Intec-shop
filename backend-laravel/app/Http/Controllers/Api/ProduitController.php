<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Produit;
use Illuminate\Http\Request;
use Illuminate\Validation\Rule;


class ProduitController extends Controller
{
    public function index(Request $request)
    {
        $query = Produit::with('categorie');

        if ($request->filled('recherche')) {
            $query->where(function ($q) use ($request) {
                $q->where('nom', 'like', '%' . $request->recherche . '%')
                  ->orWhere('reference', 'like', '%' . $request->recherche . '%');
            });
        }

        if ($request->filled('categorie_id')) {
            $query->where('categorie_id', $request->categorie_id);
        }

        if ($request->filled('prix_max')) {
            $query->where('prix', '<=', $request->prix_max);
        }

        if ($request->boolean('en_stock')) {
            $query->where('stock', '>', 0);
        }

        return response()->json($query->latest()->get());
    }

    public function store(Request $request)
    {
        $data = $request->validate([
            'categorie_id' => 'required|exists:categories,id',
            'reference' => 'required|string|unique:produits,reference',
            'nom' => 'required|string|max:255',
            'marque' => 'nullable|string|max:255',
            'description' => 'nullable|string',
            'caracteristiques' => 'nullable|string',
            'prix' => 'required|integer|min:0',
            'stock' => 'nullable|integer|min:0',
            'images' => 'nullable|array',
        ]);

        return response()->json(Produit::create($data)->load('categorie'), 201);
    }

    public function show(Produit $produit)
    {
        return response()->json($produit->load('categorie'));
    }

    public function update(Request $request, Produit $produit)
    {
        $data = $request->validate([
            'categorie_id' => 'sometimes|exists:categories,id',
            'reference' => ['sometimes', 'string', Rule::unique('produits', 'reference')->ignore($produit->id)],
            'nom' => 'sometimes|string|max:255',
            'marque' => 'nullable|string|max:255',
            'description' => 'nullable|string',
            'caracteristiques' => 'nullable|string',
            'prix' => 'sometimes|integer|min:0',
            'stock' => 'nullable|integer|min:0',
            'images' => 'nullable|array',
        ]);

        $produit->update($data);

        return response()->json($produit->load('categorie'));
    }

    public function destroy(Produit $produit)
    {
        $produit->delete();

        return response()->json(['message' => 'Produit supprimé']);
    }
}