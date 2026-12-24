<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::create('produits', function (Blueprint $table) {
            $table->id();
$table->foreignId('categorie_id')->constrained('categories')->cascadeOnDelete();
$table->string('reference')->unique();
$table->string('nom');
$table->string('marque')->nullable();
$table->text('description')->nullable();
$table->text('caracteristiques_techniques')->nullable();
$table->unsignedInteger('prix');
$table->unsignedInteger('stock')->default(0);
$table->json('images')->nullable();
$table->timestamps();
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('produits');
    }
};
