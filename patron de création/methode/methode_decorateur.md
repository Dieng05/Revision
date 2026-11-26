# Méthode Decorator — les étapes à suivre à l'examen

Phrase à retenir : **« Le décorateur EST une boisson et A une boisson : il délègue, puis il ajoute. »**

---

## PARTIE A — Lire l'énoncé

**Étape A1.** Repérer **le Composant** : l'interface commune (Boisson) et ses opérations (description, prix).

**Étape A2.** Repérer **les composants concrets** = les objets de base (Expresso, Thé…) avec leurs valeurs.

**Étape A3.** Repérer **les décorateurs concrets** = les « suppléments / options » combinables, avec ce que chacun **ajoute** (+0,30 €, « , Lait »).

**Étape A4.** Pour chaque opération, écrire la règle : décorateur → **résultat de l'enveloppé + son ajout**.

**Étape A5.** Contraintes : « plusieurs fois » → rien à faire, ça marche tout seul en enveloppant deux fois ; « dans l'ordre d'ajout » → le décorateur ajoute **après** la description de l'enveloppé.

---

## PARTIE B — Diagramme de classe

**Étape B1.** L'interface **Composant** `<<interface>>`.

**Étape B2.** Les **composants concrets** (réalisation).

**Étape B3.** Le **Décorateur abstrait** `{abstract}` :
- réalisation vers le Composant (il **est** une boisson) ;
- `# enveloppe : Composant` (il **a** une boisson) → **association** vers l'interface ;
- constructeur qui reçoit un Composant.

**Étape B4.** Les **décorateurs concrets** (héritage du décorateur abstrait), chacun redéfinit les opérations.

**Étape B5.** **Les deux flèches clés** entre Décorateur et Composant : la réalisation (triangle) **et** l'association `--> "1" Composant`. Les deux doivent apparaître.

**Étape B6.** Note : « prix() = enveloppe.prix() + 0,30 ».

---

## PARTIE C — Diagramme de séquence

**Étape C1.** Lignes de vie dans l'ordre d'emballage, de l'extérieur vers l'intérieur : **Client**, **Sucre**, **Lait**, **Expresso**.

**Étape C2.** Client → Sucre : `prix()`.

**Étape C3.** Sucre → Lait : `prix()` → Lait → Expresso : `prix()` → 2,00.

**Étape C4.** Lait renvoie 2,00 + 0,30 = 2,30 → Sucre renvoie 2,30 + 0,10 = 2,40 → Client.

**Étape C5.** Note : « chaque couche délègue puis ajoute » (montrer la construction avant : `Sucre(Lait(Expresso()))`).

---

## PARTIE D — Développement

**Étape D1.** L'**interface Composant**.

**Étape D2.** Les **composants concrets** : valeurs de base.

**Étape D3.** Le **Décorateur abstrait** : `abstract class` qui implémente l'interface et reçoit le composant enveloppé dans son constructeur (`protected val`). Par défaut il peut déléguer simplement.

**Étape D4.** Les **décorateurs concrets** : chacun reçoit un composant, le passe au parent, et redéfinit :
- `prix()` = prix de l'enveloppé + son supplément ;
- `description()` = description de l'enveloppé + « , Nom ».

**Étape D5.** Un `main` : `Sucre(Lait(Expresso()))` → afficher description et prix.

---

## PARTIE E — Tests unitaires

**Étape E1.** Recopier chaque ligne « Tests : » en nom de test. **Calculer chaque prix au brouillon** avant d'écrire le test.

**Étape E2.** Remplir dans cet ordre :
1. **Objet de base seul** : description et prix.
2. **Une ou deux décorations** : description dans l'ordre + prix (tolérance `0.001` sur les `Double`).
3. **Trois décorations ou plus**.
4. **Même décorateur deux fois** : compté deux fois.
5. **Ordre** : deux ordres différents → descriptions différentes, **prix égal**.

---

## EXEMPLE : exercice 1 (Café)

**A1.** Composant → **Boisson** (`description()`, `prix()`).
**A2.** Concrets → Expresso 2,00 ; The 1,80 ; ChocolatChaud 2,50.
**A3.** Décorateurs → Lait +0,30 ; Sucre +0,10 ; Chantilly +0,50 ; Caramel +0,60.
**A4.** prix = enveloppé + supplément ; description = enveloppé + « , Nom ».
**A5.** Double sucre = `Sucre(Sucre(The()))`.

**B.** Boisson ◁┈ Expresso, The, ChocolatChaud, SupplementDecorateur ; SupplementDecorateur → 1 Boisson ; SupplementDecorateur ◁— Lait, Sucre, Chantilly, Caramel.

**C.** Client → Sucre : prix() → Lait : prix() → Expresso : prix() = 2,00 → 2,30 → 2,40.

**D.** Boisson → 3 boissons → SupplementDecorateur abstrait → 4 suppléments.

**E.**
1. Expresso : « Expresso », 2,00 ;
2. Expresso + Lait + Sucre : « Expresso, Lait, Sucre », 2,40 ;
3. Chocolat + Chantilly + Caramel + Lait : 3,90 ;
4. Thé + double sucre : 2,00 ;
5. Lait puis Sucre / Sucre puis Lait → descriptions différentes, même prix.

---

## Pièges à éviter
- Décorateur qui hérite d'une boisson concrète (ex. de Expresso) : il doit implémenter l'**interface** et **contenir** une boisson.
- Oublier d'appeler l'enveloppé (`prix()` qui renvoie seulement 0,30).
- Description qui met le supplément **avant** → ordre inversé.
- Créer des classes `ExpressoLait`, `ExpressoLaitSucre` : c'est exactement ce que le patron évite.
