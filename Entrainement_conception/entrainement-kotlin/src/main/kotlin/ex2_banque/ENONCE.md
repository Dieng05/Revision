# Exercice 2 – Comptes bancaires

**Niveau** : facile/moyen – **Durée** : 2 h
**Notions** : classe abstraite, héritage, `override`, encapsulation (`private set`), exceptions personnalisées, `enum class`.

## Contexte

Une banque gère deux types de comptes :
- **Compte courant** : découvert autorisé jusqu'à −500 € (valeur paramétrable).
- **Compte épargne** : pas de découvert, rapporte des intérêts.

Chaque opération est enregistrée dans un historique.

---

## 1. Conception

Livrables : un **diagramme de classes** et un **diagramme de séquence** (PlantUML, outil UML ou papier).

### Diagramme de classes à produire

Diagramme de classes avec au minimum :

- `abstract class Compte` : numero, titulaire, solde (lecture seule depuis l'extérieur), historique
- `CompteCourant` et `CompteEpargne` qui héritent de `Compte`
- `Operation` (data class) : type, montant, date
- `enum class TypeOperation` : DEPOT, RETRAIT, VIREMENT_EMIS, VIREMENT_RECU, INTERETS
- `SoldeInsuffisantException`, `MontantInvalideException`

Questions :
1. Quelle méthode doit être `abstract` (ou `open`) pour que chaque type de compte décide s'il peut retirer ?
2. Où placer la vérification « montant > 0 » pour ne l'écrire qu'une fois ?
3. Comment empêcher `compte.solde = 1_000_000` depuis le `main` ?

### Diagramme de séquence à produire
Scénario : **`Main` appelle `compteA.virer(compteB, 100.0)`**.
- Participants : `Main`, `compteA : CompteCourant`, `compteB : CompteEpargne`, `Operation`
- Montrer la vérification du montant, le retrait, le dépôt et la création des deux opérations dans l'historique.
- Fragment **`alt`** : retrait refusé (`SoldeInsuffisantException`, aucun solde modifié) / virement réussi.

---

## 2. Implémentation (`src/main/kotlin/ex2_banque/`)

Fichiers attendus : `Compte.kt`, `CompteCourant.kt`, `CompteEpargne.kt`, `Operation.kt`, `Exceptions.kt`.

| Méthode | Comportement |
|---|---|
| `deposer(montant: Double)` | montant ≤ 0 → `MontantInvalideException` |
| `retirer(montant: Double)` | montant ≤ 0 → `MontantInvalideException` ; dépasse ce qui est autorisé → `SoldeInsuffisantException` |
| `virer(vers: Compte, montant: Double)` | retrait ici + dépôt là-bas ; si le retrait échoue, **aucun** des deux comptes ne change |
| `historique(): List<Operation>` | liste en lecture seule |
| `CompteEpargne.appliquerInterets(taux: Double)` | ajoute `solde * taux / 100`, enregistre une opération INTERETS |

**Contraintes** : `var solde: Double` avec `private set` (ou `protected set`), virer vers soi-même interdit (`IllegalArgumentException`).

---

## 3. Main (`src/main/kotlin/ex2_banque/Main.kt`, à créer)

1. Créer un compte courant (Alice) et un compte épargne (Bob).
2. Alice dépose 1000 €, retire 1200 € (découvert OK) → afficher le solde (−200).
3. Alice tente de retirer 400 € → exception attrapée et affichée (on dépasserait −500).
4. Bob dépose 500 €, applique 3 % d'intérêts → afficher le solde (515).
5. Bob tente de retirer 600 € → exception affichée.
6. Bob vire 100 € à Alice → afficher les deux soldes.
7. Afficher l'historique d'Alice, une opération par ligne.

---

## 4. Tests unitaires (`src/test/kotlin/ex2_banque/`)

Fichiers : `CompteCourantTest.kt`, `CompteEpargneTest.kt`, `VirementTest.kt`. Au moins **12 tests** :

**CompteCourant**
1. dépôt augmente le solde
2. dépôt négatif ou nul → `MontantInvalideException`
3. retrait jusqu'à −500 accepté
4. retrait qui passe sous −500 → `SoldeInsuffisantException` et le solde ne change pas
5. découvert personnalisé (ex. −1000) respecté

**CompteEpargne**
6. retrait supérieur au solde → `SoldeInsuffisantException`
7. intérêts de 2 % sur 1000 → solde 1020
8. intérêts ajoutent une opération INTERETS dans l'historique

**Virement**
9. virement valide : débit d'un côté, crédit de l'autre
10. virement refusé : **aucun** solde ne change
11. virement vers soi-même → `IllegalArgumentException`
12. l'historique contient VIREMENT_EMIS chez l'émetteur et VIREMENT_RECU chez le receveur

**Astuce doubles** : `assertEquals(1020.0, compte.solde, 0.001)`.

---

## Auto-évaluation

- [ ] Mes diagrammes de classes et de séquence correspondent à mon code

- [ ] La règle « peut-on retirer ? » est dans les sous-classes, pas dans un `if (this is CompteCourant)`
- [ ] Impossible de modifier le solde sans passer par une opération
- [ ] Le virement est « tout ou rien »
- [ ] Ajouter un 3ᵉ type de compte (ex. `CompteJeune` plafonné à 50 € de retrait) ne nécessite **aucune** modification de `Compte`
