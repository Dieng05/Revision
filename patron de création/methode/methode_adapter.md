# Méthode Adapter — les étapes à suivre à l'examen

Phrase à retenir : **« L'adaptateur a la forme de ce qu'on attend, et l'intérieur de ce qu'on a. »**
Il **implémente** la Cible et **contient** l'Adapté.

---

## PARTIE A — Lire l'énoncé

**Étape A1.** Repérer **la Cible** : l'interface que le client connaît déjà (LecteurAudio…).

**Étape A2.** Repérer **l'Adapté** : la classe existante / externe « que vous ne devez pas modifier », avec des méthodes aux noms différents.

**Étape A3.** Faire un **tableau de correspondance** au brouillon : méthode de la Cible → méthode(s) de l'Adapté.

| Cible | Adapté |
|---|---|
| `lire(nom)` | `ouvrirFichier(nom)` puis `demarrerDecodage()` |
| `arreter()` | `fermerFlux()` |

**Étape A4.** Repérer la classe qui implémente **déjà** la Cible directement (LecteurMp3) : elle sert à montrer que le client traite les deux pareil.

**Étape A5.** Contraintes : « dans l'ordre » → l'adaptateur respecte l'ordre du tableau ; il faudra **le prouver en test** → l'adapté doit garder une trace des appels.

---

## PARTIE B — Diagramme de classe

**Étape B1.** L'interface **Cible** `<<interface>>` avec ses opérations.

**Étape B2.** La classe qui l'implémente déjà (réalisation, pointillé).

**Étape B3.** L'**Adapté** à l'écart, avec ses méthodes à lui (stéréotype `<<externe>>` si tu veux).

**Étape B4.** L'**Adaptateur** : réalisation vers la Cible + **association / composition vers l'Adapté** (`- decodeur : DecodeurFlac`).

**Étape B5.** `Client --> Cible` (uniquement).

**Étape B6.** Notes sur les méthodes de l'adaptateur = le tableau de correspondance (« lire(n) : decodeur.ouvrirFichier(n) ; decodeur.demarrerDecodage() »).

---

## PARTIE C — Diagramme de séquence

**Étape C1.** Lignes de vie : **Client**, **adaptateur**, **adapté**.

**Étape C2.** Client → adaptateur : `lire("chanson.flac")` (le client croit parler à un LecteurAudio).

**Étape C3.** Adaptateur → adapté : `ouvrirFichier("chanson.flac")`.

**Étape C4.** Adaptateur → adapté : `demarrerDecodage()`.

**Étape C5.** Client → adaptateur : `arreter()` → adaptateur → adapté : `fermerFlux()`.

**Étape C6.** Note : « le client ne connaît pas DecodeurFlac ».

---

## PARTIE D — Développement

**Étape D1.** L'**interface Cible**.

**Étape D2.** La classe qui l'implémente déjà.

**Étape D3.** L'**Adapté** : ses méthodes, et une **liste d'appels** (`appels`) où chaque méthode ajoute son nom → c'est ce qui permet de tester l'ordre. (C'est une simulation de bibliothèque, l'énoncé interdit de la modifier **depuis l'adaptateur**.)

**Étape D4.** L'**Adaptateur** : reçoit l'adapté dans son **constructeur** (pour pouvoir passer un adapté espion en test), implémente la Cible, chaque méthode traduit selon le tableau.

**Étape D5.** Un `main` : une liste de LecteurAudio (Mp3 + adaptateur), une boucle `lire`.

---

## PARTIE E — Tests unitaires

**Étape E1.** Recopier chaque ligne « Tests : » en nom de test.

**Étape E2.** Remplir dans cet ordre :
1. **Même interface** : variables déclarées de type Cible, appel de `lire` sur les deux → résultats attendus.
2. **Ordre des appels** : `assertEquals(listOf("ouvrirFichier", "demarrerDecodage"), decodeur.appels)`.
3. **Autre méthode traduite** : `arreter()` → `"fermerFlux"` est dans les appels.
4. **Polymorphisme** : liste mixte, boucle sans `is`.
5. **Cas limites** si l'énoncé en donne (mauvaise extension, conversion d'unités…).

---

## EXEMPLE : exercice 1 (Audio)

**A1.** Cible → **LecteurAudio** (`lire(nomFichier)`, `arreter()`).
**A2.** Adapté → **DecodeurFlac** (`ouvrirFichier`, `demarrerDecodage`, `fermerFlux`).
**A3.** lire → ouvrirFichier + demarrerDecodage ; arreter → fermerFlux.
**A4.** LecteurMp3 implémente LecteurAudio directement.
**A5.** Ordre ouvrir → décoder.

**B.** LecteurAudio ◁┈ LecteurMp3, AdaptateurFlac ; AdaptateurFlac → DecodeurFlac ; Client → LecteurAudio.

**C.** Client → adaptateur : lire("a.flac") → decodeur : ouvrirFichier("a.flac") → decodeur : demarrerDecodage() ; arreter() → fermerFlux().

**D.** LecteurAudio → LecteurMp3 → DecodeurFlac (avec `appels`) → AdaptateurFlac(decodeur).

**E.**
1. mp3 et flac lus via LecteurAudio ;
2. appels = [ouvrirFichier, demarrerDecodage] ;
3. arreter → fermerFlux ;
4. liste [Mp3, AdaptateurFlac] parcourue sans test de type.

---

## Pièges à éviter
- Faire hériter l'adaptateur de l'adapté au lieu de le **contenir** (composition attendue en Kotlin).
- Créer l'adapté **dans** l'adaptateur → impossible de vérifier ses appels en test : le passer au constructeur.
- Modifier la Cible ou le client pour s'adapter : c'est justement ce que le patron évite.
- Oublier de prouver l'ordre (une simple trace suffit).
