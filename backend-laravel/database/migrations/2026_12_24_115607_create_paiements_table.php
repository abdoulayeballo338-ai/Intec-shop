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
        Schema::create('paiements', function (Blueprint $table) {
           $table->id();
$table->foreignId('commande_id')->unique()->constrained('commandes')->cascadeOnDelete();
$table->enum('mode', ['a_la_livraison', 'mobile_money']);
$table->enum('statut', ['en_attente', 'reussi', 'echoue'])->default('en_attente');
$table->unsignedInteger('montant');
$table->string('reference_transaction')->nullable()->unique();
$table->timestamp('date_paiement')->nullable();
$table->timestamps();
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('paiements');
    }
};
