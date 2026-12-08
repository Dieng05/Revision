# Exercice 6 – Livraison de repas (style examen)

**Niveau** : difficile – **Durée** : 3 h (conception 30 min, code 1 h 45, tests 45 min)
**Notions** : tout combiner + patterns **Strategy**, **Observer**, machine à états avec `enum`, statistiques avec les collections.

## Contexte

Une plateforme met en relation des clients, des restaurants et des livreurs.
Un client passe une commande de plats d'un restaurant ; la commande suit un cycle de vie ;
les frais de livraison dépendent d'une politique tarifaire interchangeable ;
les clients et restaurants sont notifiés à chaque changement de statut.

---

## 1. Conception

Livrables : un **diagramme de classes** et un **diagramme de séquence** (+ un **diagramme d'états**) (PlantUML, outil UML ou papier).

### Diagramme de classes à produire

Livrables :
- **Diagramme de classes** complet (avec interfaces, relations et multiplicités)
- **Diagramme d'états** de la commande

Éléments minimum :

- `Client` : id, nom, adresse
- `Restaurant` : id, nom, carte (`List<Plat>`)
- `Plat` (data class) : nom, prix
- `Livreur` : id, nom, disponible
- `LigneCommande` (data class) : plat, quantite
- `Commande` : id, client, restaurant, lignes, statut, livreur?, distanceKm
- `enum class StatutCommande` : CREEE, PREPAREE, EN_LIVRAISON, LIVREE, ANNULEE
- `interface FraisLivraisonStrategy { fun calculer(commande: Commande): Double }`
  - `FraisFixes(montant)`
  - `FraisParDistance(prixParKm, minimum)`
  - `GratuitAuDessusDe(seuil, strategieSinon: FraisLivraisonStrategy)`
- `interface CommandeObserver { fun onStatutChange(commande: Commande, ancien: StatutCommande, nouveau: StatutCommande) }`
- `PlateformeLivraison` : point d'entrée (commandes, livreurs, stratégie, observateurs)

**Transitions autorisées :**
```
CREEE ──► PREPAREE ──► EN_LIVRAISON ──► LIVREE
  │           │
  └──► ANNULEE ◄┘
```
Toute autre transition → `TransitionInvalideException`.

Questions :
1. Où coder les transitions autorisées pour ne les écrire qu'une fois ? (indice : une méthode dans l'`enum`)
2. Pourquoi `GratuitAuDessusDe` contient-elle une autre stratégie ? Comment s'appelle ce principe ?
3. Comment ajouter une notification SMS sans modifier `Commande` ni `PlateformeLivraison` ?

### Diagramme de séquence à produire (2 diagrammes)
**Séquence 1** : **`Main` appelle `plateforme.expedier(idCommande)`**.
- Participants : `Main`, `PlateformeLivraison`, `Commande`, `StatutCommande`, `Livreur`, `CommandeObserver`
- Montrer la vérification de la transition, la recherche d'un livreur disponible, l'affectation, puis un **`loop`** de notification des observateurs.
- Fragment **`alt`** : transition invalide / aucun livreur / expédition OK.

**Séquence 2** : **`Main` appelle `plateforme.totalCommande(id)`**.
- Participants : `Main`, `PlateformeLivraison`, `Commande`, `FraisLivraisonStrategy`
- Montrer la délégation du calcul des frais à la stratégie courante (sans savoir laquelle c'est).

---

## 2. Implémentation (`src/main/kotlin/ex6_livraison/`)

Organisation suggérée :
```
ex6_livraison/
├── modele/      Client.kt, Restaurant.kt, Plat.kt, Livreur.kt, Commande.kt, StatutCommande.kt
├── frais/       FraisLivraisonStrategy.kt, FraisFixes.kt, FraisParDistance.kt, GratuitAuDessusDe.kt
├── notif/       CommandeObserver.kt, NotificationClient.kt, NotificationRestaurant.kt
├── PlateformeLivraison.kt
├── Exceptions.kt
└── Main.kt
```

**PlateformeLivraison**

| Méthode | Comportement |
|---|---|
| `passerCommande(client, restaurant, lignes, distanceKm): Commande` | plats absents de la carte → `IllegalArgumentException` ; commande vide interdite |
| `preparer(idCommande)` | CREEE → PREPAREE |
| `expedier(idCommande)` | PREPAREE → EN_LIVRAISON ; affecte le 1ᵉʳ livreur disponible (le rend indisponible) ; aucun livreur → `AucunLivreurDisponibleException` |
| `livrer(idCommande)` | EN_LIVRAISON → LIVREE ; libère le livreur |
| `annuler(idCommande)` | depuis CREEE ou PREPAREE uniquement |
| `changerStrategie(strategie)` | change la politique de frais pour les **prochains** calculs |
| `ajouterObservateur(obs)` / `retirerObservateur(obs)` | |
| `totalCommande(id): Double` | sous-total plats + frais de livraison |

**Statistiques** (sur les commandes LIVREE uniquement) :
- `chiffreAffairesParRestaurant(): Map<Restaurant, Double>`
- `platLePlusCommande(): Plat?` (en quantité)
- `livreurLePlusActif(): Livreur?`

---

## 3. Main (`src/main/kotlin/ex6_livraison/Main.kt`, à créer)

1. Créer 2 restaurants (3 plats chacun), 2 clients, 2 livreurs.
2. Créer la plateforme avec `FraisParDistance(1.5, 3.0)` et brancher `NotificationClient` + `NotificationRestaurant`.
3. Passer 4 commandes et en faire passer 3 jusqu'à LIVREE (on voit les notifications).
4. Tenter `livrer` une commande CREEE → exception affichée.
5. Annuler la 4ᵉ commande.
6. Passer à `GratuitAuDessusDe(30.0, FraisFixes(4.0))` et afficher le total d'une nouvelle commande à 35 € puis à 20 €.
7. Occuper les 2 livreurs puis tenter d'expédier → `AucunLivreurDisponibleException`.
8. Afficher les statistiques.

Exemple de notifications :
```
[Client Alice] Votre commande #1 est passée de CREEE à PREPAREE
[Restaurant Chez Fatou] Commande #1 : PREPAREE → EN_LIVRAISON (livreur : Moussa)
```

---

## 4. Tests unitaires (`src/test/kotlin/ex6_livraison/`)

Fichiers : `StatutCommandeTest.kt`, `FraisLivraisonTest.kt`, `PlateformeLivraisonTest.kt`, `StatistiquesTest.kt`. Au moins **18 tests** :

**Statuts**
1. CREEE → PREPAREE autorisée
2. CREEE → LIVREE interdite
3. LIVREE → ANNULEE interdite
4. EN_LIVRAISON → ANNULEE interdite

**Frais (Strategy)**
5. `FraisFixes(4)` → 4
6. `FraisParDistance(1.5, 3)` sur 10 km → 15
7. `FraisParDistance(1.5, 3)` sur 1 km → 3 (minimum)
8. `GratuitAuDessusDe(30, ...)` avec commande à 35 € → 0
9. `GratuitAuDessusDe(30, FraisFixes(4))` avec commande à 20 € → 4
10. changer de stratégie modifie le total des commandes suivantes

**Plateforme**
11. passer une commande avec un plat hors carte → exception
12. cycle complet CREEE → LIVREE
13. `livrer` une commande CREEE → `TransitionInvalideException`
14. `expedier` affecte un livreur et le rend indisponible
15. `livrer` libère le livreur
16. aucun livreur disponible → `AucunLivreurDisponibleException`
17. l'observateur est appelé à chaque changement (faux observateur qui enregistre les appels)
18. un observateur retiré n'est plus appelé

**Statistiques**
19. le CA n'inclut que les commandes LIVREE
20. `platLePlusCommande` compte les quantités, pas le nombre de commandes
21. plateforme vide → `platLePlusCommande()` renvoie `null`

---

## Auto-évaluation (barème indicatif sur 20)

| Critère | Points |
|---|---|
| Diagrammes de classes, de séquence et d'états cohérents avec le code | 4 |
| Strategy correctement appliqué (aucun `if` sur le type de frais) | 3 |
| Observer correctement appliqué | 3 |
| Transitions centralisées, exceptions pertinentes | 3 |
| Statistiques avec les fonctions de collection | 2 |
| Main qui déroule tout le scénario | 2 |
| Tests (nombre, pertinence, cas limites) | 3 |
