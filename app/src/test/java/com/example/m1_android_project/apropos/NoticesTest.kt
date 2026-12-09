package com.example.m1_android_project.apropos

import org.junit.Assert.*
import org.junit.Test

class NoticesTest {
    @Test fun lesLicencesRestentLieesAuxBibliotheques() {
        val contenu = """{"libraries":[{"uniqueId":"coil","name":"Coil","artifactVersion":"3.6.3","licenses":["apache"]}],"licenses":{"apache":{"name":"Apache 2.0","content":"Texte intégral","url":"https://www.apache.org/licenses/LICENSE-2.0"}}}"""
        val notices = lireNotices(contenu)
        assertEquals("Coil", notices.single().nom)
        assertEquals("3.6.3", notices.single().version)
        assertEquals("Texte intégral", notices.single().licences.single().texte)
    }

    @Test fun uneLicenceAbsenteEstSignaleeSansInventerDeNotice() {
        val notices = lireNotices("""{"libraries":[{"uniqueId":"inconnu","licenses":["absente"]}],"licenses":{}}""")
        assertTrue(notices.single().licences.isEmpty())
        assertEquals("inconnu", notices.single().nom)
    }
}
