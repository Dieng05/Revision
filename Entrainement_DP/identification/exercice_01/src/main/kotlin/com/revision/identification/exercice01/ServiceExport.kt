package com.revision.identification.exercice01

import java.util.Base64

/**
 * Code de départ — NE CONTIENT AUCUN PATRON.
 *
 * Exporte (et ré-importe) des données en leur appliquant des transformations.
 * Chaque nouveau besoin client a été ajouté "à la va-vite" sous forme de booléen.
 */
object Outils {

    /** Compression RLE : "aaabcc" -> "3a1b2c" (les chiffres ne sont pas supportés dans le texte). */
    fun compresser(texte: String): String {
        if (texte.isEmpty()) return ""
        val sb = StringBuilder()
        var courant = texte[0]
        var compte = 1
        for (i in 1 until texte.length) {
            if (texte[i] == courant) compte++
            else {
                sb.append(compte).append(courant)
                courant = texte[i]
                compte = 1
            }
        }
        sb.append(compte).append(courant)
        return sb.toString()
    }

    fun decompresser(texte: String): String {
        val sb = StringBuilder()
        var nombre = StringBuilder()
        for (c in texte) {
            if (c.isDigit()) nombre.append(c)
            else {
                repeat(nombre.toString().toInt()) { sb.append(c) }
                nombre = StringBuilder()
            }
        }
        return sb.toString()
    }

    /** Chiffrement de César sur les lettres minuscules uniquement. */
    fun chiffrer(texte: String, decalage: Int): String = texte.map { c ->
        if (c in 'a'..'z') 'a' + ((c - 'a' + decalage).mod(26)) else c
    }.joinToString("")

    fun dechiffrer(texte: String, decalage: Int): String = chiffrer(texte, -decalage)

    fun versBase64(texte: String): String = Base64.getEncoder().encodeToString(texte.toByteArray())

    fun depuisBase64(texte: String): String = String(Base64.getDecoder().decode(texte))
}

class ServiceExport {

    /**
     * Applique les transformations demandées.
     * Ordre "normal" : compression -> chiffrement -> base64.
     * Le client "BanqueAtlantique" exige : compression -> base64 -> chiffrement. D'où ordreInverse.
     */
    fun exporter(
        contenu: String,
        compresser: Boolean,
        chiffrer: Boolean,
        base64: Boolean,
        ordreInverse: Boolean = false,
        decalage: Int = 3
    ): String {
        var r = contenu
        if (compresser) r = Outils.compresser(r)
        if (!ordreInverse) {
            if (chiffrer) r = Outils.chiffrer(r, decalage)
            if (base64) r = Outils.versBase64(r)
        } else {
            if (base64) r = Outils.versBase64(r)
            if (chiffrer) r = Outils.chiffrer(r, decalage)
        }
        return r
    }

    /** Doit défaire EXACTEMENT ce qu'a fait exporter(), dans l'ordre inverse. */
    fun importer(
        contenu: String,
        compresser: Boolean,
        chiffrer: Boolean,
        base64: Boolean,
        ordreInverse: Boolean = false,
        decalage: Int = 3
    ): String {
        var r = contenu
        if (!ordreInverse) {
            if (base64) r = Outils.depuisBase64(r)
            if (chiffrer) r = Outils.dechiffrer(r, decalage)
        } else {
            if (chiffrer) r = Outils.dechiffrer(r, decalage)
            if (base64) r = Outils.depuisBase64(r)
        }
        if (compresser) r = Outils.decompresser(r)
        return r
    }
}

/* Avant le ServiceExport, une autre équipe avait commencé par héritage... (toujours utilisé par l'appli mobile) */

open class ExportSimple {
    open fun exporter(contenu: String): String = contenu
}

class ExportCompresse : ExportSimple() {
    override fun exporter(contenu: String) = Outils.compresser(contenu)
}

class ExportChiffre : ExportSimple() {
    override fun exporter(contenu: String) = Outils.chiffrer(contenu, 3)
}

class ExportCompresseChiffre : ExportSimple() {
    override fun exporter(contenu: String) = Outils.chiffrer(Outils.compresser(contenu), 3)
}

class ExportCompresseBase64Chiffre : ExportSimple() {
    override fun exporter(contenu: String) =
        Outils.chiffrer(Outils.versBase64(Outils.compresser(contenu)), 3)
}

class ExportCompresseChiffreBase64 : ExportSimple() {
    override fun exporter(contenu: String) =
        Outils.versBase64(Outils.chiffrer(Outils.compresser(contenu), 3))
}
