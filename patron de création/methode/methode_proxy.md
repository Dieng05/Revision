# Méthode Proxy — les étapes à suivre à l'examen

Phrase à retenir : **« Même interface que le vrai, mais il décide quand et si on l'appelle. »**

---

## PARTIE A — Lire l'énoncé

**Étape A1.** Repérer **le Sujet** : l'interface commune (Image…).

**Étape A2.** Repérer **le Sujet réel** : la classe qui fait le vrai travail, souvent **coûteuse** (chargement, accès réseau…).

**Étape A3.** Identifier **le type de proxy** grâce aux mots-clés :
- « seulement au premier appel », « coûteux », « différé » → **proxy virtuel** (création paresseuse) ;
- « droits », « autorisé », « rôle » → **proxy de protection** (refus par exception) ;
- « déjà demandé », « éviter les appels répétés » → **proxy de cache** (map) ;
- « journaliser », « tracer » → **proxy de journalisation**.

**Étape A4.** Pour chaque méthode du Sujet, décider : le proxy **répond seul** (ex. `nomFichier()`) ou **délègue** au réel.

**Étape A5.** Contraintes : « une seule fois » → il faut **compter** les créations / appels du réel pour le prouver en test.

---

## PARTIE B — Diagramme de classe

**Étape B1.** L'interface **Sujet** `<<interface>>`.

**Étape B2.** Le **Sujet réel** (réalisation).

**Étape B3.** Le **Proxy** (réalisation) avec :
- les données dont il a besoin pour répondre seul / créer le réel (ex. `- nom : String`) ;
- `- reel : SujetReel?` (nullable si virtuel) ;
- les mêmes opérations.

**Étape B4.** Relation : `Proxy --> "0..1" SujetReel` (0..1 pour le virtuel : il n'existe pas encore au début).

**Étape B5.** `Client --> Sujet` (le client ne sait pas s'il a un proxy ou le réel).

**Étape B6.** Note sur la méthode qui délègue : « si reel == null alors reel = SujetReel(nom) ; reel.afficher() ».

---

## PARTIE C — Diagramme de séquence

**Étape C1.** Lignes de vie : **Client**, **proxy**, **réel** (créé plus tard).

**Étape C2.** Client → proxy : `nomFichier()` → le proxy répond **seul** (note : « pas de chargement »).

**Étape C3.** Client → proxy : `afficher()` → `alt reel == null` → `<<create>>` réel (« Chargement de … ») → proxy → réel : `afficher()`.

**Étape C4.** Client → proxy : `afficher()` une 2ᵉ fois → note « déjà chargé » → proxy → réel : `afficher()` directement.

**Étape C5 (protection).** `alt` utilisateur non autorisé → retour exception, le réel n'est **jamais** appelé.

---

## PARTIE D — Développement

**Étape D1.** L'**interface Sujet**.

**Étape D2.** Le **Sujet réel** : le travail « coûteux » dans le constructeur ou la méthode, et un **compteur** pour les tests (dans un `companion object` : `nombreChargements`, avec une fonction de remise à zéro).

**Étape D3.** Le **Proxy** :
- garde ce qu'il faut pour créer le réel (ex. le nom) ;
- `private var reel: SujetReel? = null` ;
- méthode qui peut répondre seule → **ne touche pas** au réel ;
- méthode qui délègue → `if (reel == null) reel = SujetReel(...)` puis délégation.

**Étape D4.** (Protection / cache) vérifier le droit **avant** de déléguer / chercher dans la map **avant** d'appeler le réel.

**Étape D5.** Un `main` : une galerie de proxys, on n'en affiche qu'un.

---

## PARTIE E — Tests unitaires

**Étape E1.** `@BeforeEach` : remettre le compteur du sujet réel à **0** (il est statique, il survit entre les tests).

**Étape E2.** Recopier chaque ligne « Tests : » en nom de test.

**Étape E3.** Remplir dans cet ordre :
1. **Rien au départ** : créer N proxys → compteur = 0.
2. **Méthode qui répond seule** : appelée sur tous → compteur toujours 0, bonnes valeurs.
3. **Premier appel délégué** → compteur = 1.
4. **Appels répétés** → compteur reste 1.
5. (Protection) non autorisé → `assertThrows` et compteur / appels du réel = 0.

---

## EXEMPLE : exercice 1 (Galerie d'images)

**A1.** Sujet → **Image** (`afficher()`, `nomFichier()`).
**A2.** Réel → **ImageHauteDefinition** (constructeur = « Chargement de … »).
**A3.** « Premier appel, une seule fois » → **proxy virtuel**.
**A4.** `nomFichier()` → proxy seul ; `afficher()` → délègue.
**A5.** Compteur de chargements dans ImageHauteDefinition.

**B.** Image ◁┈ ImageHauteDefinition, ProxyImage ; ProxyImage (nom, reel?) → 0..1 ImageHauteDefinition ; Client → Image.

**C.** Client → proxy : nomFichier() (seul) → afficher() → alt reel == null → create ImageHauteDefinition → afficher() ; 2ᵉ afficher() → directement le réel.

**D.** Image → ImageHauteDefinition (compteur statique) → ProxyImage (nom, reel nullable, création au premier afficher).

**E.**
1. 5 proxys → 0 chargement ;
2. nomFichier() ×5 → 0 chargement ;
3. afficher() → 1 chargement ;
4. afficher() ×3 sur la même → toujours 1.

---

## Pièges à éviter
- Créer le réel dans le constructeur du proxy → le chargement n'est plus différé.
- `nomFichier()` qui délègue au réel → charge l'image pour rien.
- Compteur statique non remis à 0 dans `@BeforeEach`.
- Confondre avec Decorator : le proxy **contrôle l'accès** (souvent il crée le réel lui-même), le décorateur **ajoute un comportement** à un objet qu'on lui donne.

## Les 6 types de proxy
| Type | Mots-clés de l'énoncé | operation() du proxy | Test clé |
|---|---|---|---|
| Virtuel | coûteux, premier appel | si reel == null → le créer, puis déléguer | créations : 0 → 1, reste 1 |
| Protection | droits, rôle, autorisé | droit refusé → exception, réel non appelé | assertThrows, réel inchangé |
| Cache | appels répétés, quota | en map → renvoyer ; sinon appeler, mémoriser | 2 demandes → 1 appel réel |
| Distant | autre machine, réseau | encoder → envoyer (Reseau) → décoder | panne → nouvel essai |
| Journalisation | tracer, audit, historique | déléguer, puis noter l'appel | 1 entrée par appel |
| Référence intelligente | partagé, libérer, compteur | compter les réf. ; à 0 → libérer | 2 réf. = 1 réel ; 0 → fermé |
