package com.revision.identification.exercice05

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 * Génération de rapports financiers à partir d'un entrepôt de données distant (très lent, facturé à la requête).
 */

data class Utilisateur(val login: String, val roles: Set<String>)

data class Rapport(val annee: Int, val region: String, val chiffreAffaires: Long, val nbVentes: Int)

/** Simule l'entrepôt distant. Chaque requête coûte cher : on compte les appels. */
class ConnexionEntrepot {
    companion object { var connexionsOuvertes = 0 }
    var requetes = 0
        private set

    init { connexionsOuvertes++ } // ouverture d'une connexion = plusieurs secondes en vrai

    fun executer(annee: Int, region: String): Rapport {
        requetes++
        val base = (annee - 2000) * 1_000L + region.length * 137L
        return Rapport(annee, region, base * 1000, (base / 10).toInt())
    }
}

class ServiceRapports(private val utilisateurCourant: Utilisateur) {

    // La connexion est ouverte dès la création du service, même si on ne génère jamais de rapport.
    private val connexion = ConnexionEntrepot()
    private val cache = mutableMapOf<String, Rapport>()
    val journalAcces = mutableListOf<String>()

    val nbRequetesEntrepot: Int get() = connexion.requetes

    fun genererRapport(annee: Int, region: String): Rapport {
        // 1. Sécurité
        if ("FINANCE" !in utilisateurCourant.roles && "DIRECTION" !in utilisateurCourant.roles) {
            journalAcces.add("REFUS;${utilisateurCourant.login};$annee;$region")
            throw SecurityException("Accès refusé")
        }
        if (region == "SIEGE" && "DIRECTION" !in utilisateurCourant.roles) {
            journalAcces.add("REFUS;${utilisateurCourant.login};$annee;$region")
            throw SecurityException("Rapport du siège réservé à la direction")
        }
        // 2. Cache
        val cle = "$annee-$region"
        cache[cle]?.let {
            journalAcces.add("CACHE;${utilisateurCourant.login};$annee;$region")
            return it
        }
        // 3. Vrai travail métier (perdu au milieu du reste)
        val rapport = connexion.executer(annee, region)
        cache[cle] = rapport
        journalAcces.add("OK;${utilisateurCourant.login};$annee;$region")
        return rapport
    }

    /** L'année en cours change chaque jour : elle ne devrait jamais être mise en cache... ce n'est pas géré. */
    fun viderCache() = cache.clear()
}

/** Code client : un contrôleur web. */
class ControleurRapports(private val service: ServiceRapports) {
    fun afficher(annee: Int, region: String): String {
        val r = service.genererRapport(annee, region)
        return "${r.region} ${r.annee} : ${r.chiffreAffaires} € (${r.nbVentes} ventes)"
    }
}
