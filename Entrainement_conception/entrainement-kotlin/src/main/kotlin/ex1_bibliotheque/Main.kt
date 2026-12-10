package ex1_bibliotheque

fun main() {

    // 1. Créer une bibliothèque et ajouter 5 livres (au moins 2 du même auteur)
    val livre1 = Livre("NBIS444", "Cesard", 1889, true)
    val livre2 = Livre("FYHS444", "Cesard", 1888, true)
    val livre3 = Livre("BGGS444", "martin", 1818, false)
    val livre4 = Livre("BHUS444", "martin", 1825, false)
    val livre5 = Livre("NiiS444", "nicolas", 2000, true)

    val bibliotheque = Bibliotheque()

    bibliotheque.ajouter(livre1)
    bibliotheque.ajouter(livre2)
    bibliotheque.ajouter(livre3)
    bibliotheque.ajouter(livre4)
    bibliotheque.ajouter(livre5)

    // 2. Afficher les livres disponibles
    println("Disponibles : ${bibliotheque.disponible()}")

    // 3. Emprunter 2 livres, afficher le nombre de livres empruntés
    bibliotheque.emprunter("NBIS444")
    bibliotheque.emprunter("FYHS444")
    println("Empruntés : ${bibliotheque.nombresEmprunts()}")

    // 4. Tenter d'emprunter un livre déjà emprunté
    try {
        bibliotheque.emprunter("FYHS444")
    } catch (e: LivreDejaEmpruntException) {
        println("Erreur : ${e.message}")
    }

    // 5. Tenter d'emprunter un ISBN inexistant
    try {
        bibliotheque.emprunter("NiiS4447777")
    } catch (e: LivreIntrouvableException) {
        println("Erreur : ${e.message}")
    }

    // 6. Rendre un livre, réafficher les disponibles
    bibliotheque.rendre("FYHS444")
    println("Disponibles : ${bibliotheque.disponible()}")

    // 7. Afficher les livres d'un auteur en écrivant son nom en minuscules
    println("Livres de Cesard : ${bibliotheque.livresDe("cesard")}")
}
