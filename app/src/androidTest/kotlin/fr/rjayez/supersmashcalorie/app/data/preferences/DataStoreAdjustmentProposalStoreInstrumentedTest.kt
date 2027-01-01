package fr.rjayez.supersmashcalorie.app.data.preferences

import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataStoreAdjustmentProposalStoreInstrumentedTest {
    @Test
    fun la_decision_est_conservee_entre_deux_instances() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val premier = DataStoreAdjustmentProposalStore(context)
        premier.clearDecision()
        assertFalse(premier.isDecided())

        premier.markDecided()

        val second = DataStoreAdjustmentProposalStore(context)
        assertTrue(second.isDecided())
        second.clearDecision()
        assertFalse(premier.isDecided())
    }
}
