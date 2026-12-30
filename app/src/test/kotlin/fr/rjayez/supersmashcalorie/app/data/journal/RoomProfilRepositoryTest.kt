package fr.rjayez.supersmashcalorie.app.data.journal

import fr.rjayez.supersmashcalorie.domain.NiveauActivite
import fr.rjayez.supersmashcalorie.domain.Profil
import fr.rjayez.supersmashcalorie.domain.Sexe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class RoomProfilRepositoryTest {
    private val profil = Profil(
        sexe = Sexe.FEMME,
        age = 30,
        tailleCm = 165.5,
        poidsKg = 60.5,
        activite = NiveauActivite.MODEREE,
        ecart = 250.0,
    )

    @Test
    fun `sans profil enregistré le dépôt retourne null`() {
        val repository = RoomProfilRepository(FakeProfilDao())

        assertNull(repository.profil())
    }

    @Test
    fun `le dépôt enregistre puis relit le profil`() {
        val repository = RoomProfilRepository(FakeProfilDao())

        repository.enregistrerProfil(profil)

        assertEquals(profil, repository.profil())
    }

    @Test
    fun `enregistrer un profil remplace le précédent`() {
        val dao = FakeProfilDao()
        val repository = RoomProfilRepository(dao)
        repository.enregistrerProfil(profil)
        val modifie = profil.copy(poidsKg = 58.0)

        repository.enregistrerProfil(modifie)

        assertEquals(modifie, repository.profil())
        assertEquals(2, dao.enregistrements)
    }

    @Test
    fun `la conversion préserve tous les champs du profil`() {
        val entite = profil.toEntity()
        val relu = entite.toProfil()

        assertEquals(1, entite.id)
        assertEquals("FEMME", entite.sexe)
        assertEquals("MODEREE", entite.activite)
        assertEquals(profil, relu)
    }

    @Test
    fun `un sexe inconnu dans la base est refusé`() {
        assertThrows(IllegalArgumentException::class.java) {
            profil.toEntity().copy(sexe = "AUTRE").toProfil()
        }
    }

    @Test
    fun `un niveau d'activité inconnu dans la base est refusé`() {
        assertThrows(IllegalArgumentException::class.java) {
            profil.toEntity().copy(activite = "INTENSE").toProfil()
        }
    }

    private class FakeProfilDao : ProfilDao {
        private var entite: ProfilEntity? = null
        var enregistrements = 0

        override fun profil(): ProfilEntity? = entite

        override fun enregistrer(profil: ProfilEntity) {
            entite = profil
            enregistrements++
        }
    }
}
