package com.revision.singleton.exercice2_configuration.diagramme

class GestionnaireConfiguration private constructor() {


    private var nom : String = "SportConfig"
    private var langue : String = "fr"
    private var nombresChargements : Int? = null
    private var maxReservations : Int? = null
    private var maintenance : Boolean? = false

    companion object{
        private var instance : GestionnaireConfiguration? = null

        fun getInstance() : GestionnaireConfiguration{
            if(instance == null){
                instance = GestionnaireConfiguration()
            }
            return instance!!
        }

    }

    fun getNom() : String{
        return nom
    }
    fun modifier(param: Parametre, valeur : String){
        when (param) {
            Parametre.NOM -> nom = valeur
            Parametre.LANGUE -> langue = valeur
            Parametre.MAX_RESERVATIONS -> maxReservations = valeur.toIntOrNull()
            Parametre.MAINTENANCE -> maintenance = valeur.toBoolean()
        }
    }
    fun lire(param: Parametre) : String{
        return when (param) {
            Parametre.NOM -> nom
            Parametre.LANGUE -> langue
            Parametre.MAX_RESERVATIONS -> maxReservations.toString()
            Parametre.MAINTENANCE -> maintenance.toString()
        }
    }

    fun reinitialiser(){
        nom = "SportConfig"
        langue = "fr"
        maxReservations = null
        maintenance = false
    }


}