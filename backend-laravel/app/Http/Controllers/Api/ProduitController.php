<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Produit;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;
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

        if ($request->filled('prix_min')) {
            $query->where('prix', '>=', $request->prix_min);
        }

        if (in_array($request->input('disponible'), ['0', '1'], true)) {
            $query->where('stock', $request->input('disponible') === '1' ? '>' : '=', 0);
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
            'image' => 'sometimes|image|max:2048',
        ]);

        if ($request->hasFile('image')) {
            $data['image'] = $request->file('image')->store('produits', 'public');
            if (! is_string($data['image'])) {
                return response()->json(['message' => 'Impossible de stocker l’image du produit'], 500);
            }
        }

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
            'image' => 'sometimes|image|max:2048',
        ]);

        $ancienneImage = $produit->image;
        if ($request->hasFile('image')) {
            $data['image'] = $request->file('image')->store('produits', 'public');
            if (! is_string($data['image'])) {
                return response()->json(['message' => 'Impossible de stocker l’image du produit'], 500);
            }
        }

        $produit->update($data);

        if ($request->hasFile('image') && $ancienneImage) {
            Storage::disk('public')->delete($ancienneImage);
        }

        return response()->json($produit->load('categorie'));
    }

    public function destroy(Produit $produit)
    {
        $produit->delete();

        return response()->json(['message' => 'Produit supprimé']);
    }

    public function ruptureStock()
    {
        return response()->json(Produit::with('categorie')->where('stock', 0)->get());
    }
}