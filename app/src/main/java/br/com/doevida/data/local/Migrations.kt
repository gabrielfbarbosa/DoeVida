package br.com.doevida.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Migração manual (sem auto-migration porque exportSchema segue desligado).
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Linhas antigas recebem FEMALE: 90 dias é o intervalo mais conservador,
        // então o app nunca declara "apto" antes da hora por causa do default.
        db.execSQL("ALTER TABLE donations ADD COLUMN sex TEXT NOT NULL DEFAULT 'FEMALE'")
    }
}
