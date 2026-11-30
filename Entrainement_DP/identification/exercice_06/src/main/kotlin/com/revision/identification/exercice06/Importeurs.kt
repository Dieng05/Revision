package com.revision.identification.exercice06

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 * Import de relevés bancaires dans l'application de comptabilité.
 */

data class Operation(val date: LocalDate, val libelle: String, val montantEur: Double)

data class RapportImport(val importees: Int, val rejetees: Int, val doublons: Int)

/** "Base de données" partagée par tous les importeurs. */
class Registre {
    val operations = mutableListOf<Operation>()
}

/* ---------- Format 1 : CSV (banque française) ---------- */
// date;libelle;montant   ex : 05/01/2026;Loyer;-850,00
class ImporteurCsv(private val registre: Registre) {
    fun importer(contenu: String): RapportImport {
        val lignes = contenu.lines().filter { it.isNotBlank() }.drop(1) // en-tête
        var ok = 0; var ko = 0; var doublons = 0
        for (l in lignes) {
            val p = l.split(";")
            if (p.size != 3) { ko++; continue }
            val op = try {
                Operation(
                    LocalDate.parse(p[0], DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    p[1].trim(),
                    p[2].replace(",", ".").toDouble()
                )
            } catch (e: Exception) { ko++; continue }
            if (op.montantEur == 0.0 || op.date.isAfter(LocalDate.now())) { ko++; continue }
            if (registre.operations.contains(op)) { doublons++; continue }
            registre.operations.add(op)
            ok++
        }
        return RapportImport(ok, ko, doublons)
    }
}

/* ---------- Format 2 : JSON lignes (néobanque) ---------- */
// {"date":"2026-01-05","libelle":"Loyer","montant":-850.0}
class ImporteurJson(private val registre: Registre) {
    private val regex = Regex("""\{"date":"(.*?)","libelle":"(.*?)","montant":(-?[\d.]+)}""")

    fun importer(contenu: String): RapportImport {
        val lignes = contenu.lines().filter { it.isNotBlank() } // pas d'en-tête
        var ok = 0; var ko = 0
        for (l in lignes) {
            val m = regex.matchEntire(l.trim())
            if (m == null) { ko++; continue }
            val (d, lib, mt) = m.destructured
            val op = Operation(LocalDate.parse(d), lib.trim(), mt.toDouble())
            if (op.montantEur == 0.0) { ko++; continue }       // oubli : date future non vérifiée
            registre.operations.add(op)                        // oubli : pas de détection des doublons !
            ok++
        }
        return RapportImport(ok, ko, 0)
    }
}

/* ---------- Format 3 : largeur fixe (banque de l'UEMOA, montants en FCFA) ---------- */
// colonnes : date AAAAMMJJ (8) | libelle (20) | montant en FCFA signé (12)
class ImporteurLargeurFixe(private val registre: Registre) {
    fun importer(contenu: String): RapportImport {
        val lignes = contenu.lines().filter { it.isNotBlank() }.drop(1).dropLast(1) // en-tête + pied de page
        var ok = 0; var ko = 0; var doublons = 0
        for (l in lignes) {
            if (l.length < 40) { ko++; continue }
            val op = try {
                Operation(
                    LocalDate.parse(l.substring(0, 8), DateTimeFormatter.BASIC_ISO_DATE),
                    l.substring(8, 28).trim(),
                    l.substring(28, 40).trim().toLong() / 655.957      // conversion FCFA -> EUR
                )
            } catch (e: Exception) { ko++; continue }
            if (op.montantEur == 0.0 || op.date.isAfter(LocalDate.now())) { ko++; continue }
            if (registre.operations.contains(op)) { doublons++; continue }
            registre.operations.add(op)
            ok++
        }
        return RapportImport(ok, ko, doublons)
    }
}
