package fr.rjayez.supersmashcalorie.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.adjustmentPreferences by preferencesDataStore(name = "adjustment_proposal")

/** Mémorise qu'une proposition d'ajustement a reçu une réponse jusqu'à la prochaine Pesée. */
interface AdjustmentProposalStore {
    suspend fun isDecided(): Boolean
    suspend fun markDecided()
    suspend fun clearDecision()
}

/** Stockage DataStore du refus ou de l'acceptation de la proposition d'ajustement. */
class DataStoreAdjustmentProposalStore(private val context: Context) : AdjustmentProposalStore {
    override suspend fun isDecided(): Boolean =
        context.adjustmentPreferences.data.first()[DECIDED] ?: false

    override suspend fun markDecided() {
        context.adjustmentPreferences.edit { it[DECIDED] = true }
    }

    override suspend fun clearDecision() {
        context.adjustmentPreferences.edit { it[DECIDED] = false }
    }

    private companion object {
        val DECIDED = booleanPreferencesKey("decided")
    }
}

/** Version en mémoire pour les tests et les ViewModels sans stockage. */
class InMemoryAdjustmentProposalStore : AdjustmentProposalStore {
    private var decided = false

    override suspend fun isDecided(): Boolean = decided

    override suspend fun markDecided() {
        decided = true
    }

    override suspend fun clearDecision() {
        decided = false
    }
}
