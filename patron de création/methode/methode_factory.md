# Méthode Factory Method — les étapes à suivre à l'examen

Phrase à retenir : **« Le parent utilise, l'enfant fabrique. »**
Le créateur abstrait contient la logique métier et appelle une méthode de fabrication abstraite ; chaque sous-classe décide quel produit concret renvoyer.

---

## PARTIE A — Lire l'énoncé

**Étape A1.** Repérer **le Produit** : l'interface des objets créés (souvent « Une interface X avec une opération … »).

**Étape A2.** Repérer **les Produits concrets** : la liste des variantes (e-mail, SMS, push…).

**Étape A3.** Repérer **le Créateur** : la classe qui « déclare la méthode de fabrication `creerX()` » **et** qui a une opération métier qui utilise le produit.

**Étape A4.** Les **Créateurs concrets** : en général **un par produit concret** (même nombre, mêmes noms).

**Étape A5.** Contraintes : « aucune référence à une classe concrète » dans l'opération métier → elle ne parle qu'à l'interface Produit et appelle `creerX()`.

---

## PARTIE B — Diagramme de classe

**Étape B1.** À gauche : l'interface **Produit** `<<interface>>` avec ses opérations.

**Étape B2.** Sous elle : les **Produits concrets**, reliés par une **réalisation** (flèche pointillée à triangle vide).

**Étape B3.** À droite : le **Créateur abstrait** `{abstract}` avec :
- `+ {abstract} creerX() : Produit` (la méthode de fabrication, en italique) ;
- `+ operationMetier(...)` (concrète, elle appelle `creerX()`).

**Étape B4.** Sous lui : les **Créateurs concrets**, reliés par **héritage** (trait plein, triangle vide), chacun redéfinit `creerX()`.

**Étape B5.** Relations :
- `Créateur ..> Produit` (dépendance : il utilise le produit) ;
- chaque `CréateurConcret ..> ProduitConcret : <<create>>`.

**Étape B6.** Une **note** sur `operationMetier` : « val p = creerX() ; p.operation() ».

Astuce visuelle : les deux hiérarchies sont **parallèles** (Produit à gauche, Créateur à droite, même nombre de classes en dessous).

---

## PARTIE C — Diagramme de séquence

**Étape C1.** Lignes de vie : **Client**, **un créateur concret** (ex. `service : ServiceEmail`), le **produit concret** (créé en cours de route).

**Étape C2.** Client → créateur : `operationMetier(...)`.

**Étape C3.** Créateur → lui-même : `creerX()` (flèche réflexive).

**Étape C4.** Création du produit concret (`<<create>>`), retour au créateur.

**Étape C5.** Créateur → produit : `operation(...)` (ex. envoyer).

**Étape C6.** Retour au client. Note : « le client ne connaît que ServiceNotification et Notification ».

---

## PARTIE D — Développement

**Étape D1.** L'**interface Produit**.

**Étape D2.** Les **Produits concrets** : chacun implémente l'interface. Pour pouvoir tester, l'opération **renvoie** une chaîne (ou garde une trace) au lieu de seulement afficher.

**Étape D3.** Le **Créateur** : `abstract class` avec :
- `abstract fun creerX(): Produit` ;
- l'opération métier **concrète** qui appelle `creerX()` puis utilise le produit. **Aucun nom de classe concrète ici.**

**Étape D4.** Les **Créateurs concrets** : chacun hérite du créateur et redéfinit `creerX()` en renvoyant **son** produit concret. Une ligne chacun.

**Étape D5.** Un `main` : une liste de créateurs différents, une boucle qui appelle `operationMetier` sur chacun.

---

## PARTIE E — Tests unitaires

**Étape E1.** Recopier chaque ligne « Tests : » de l'énoncé en nom de test.

**Étape E2.** Remplir dans cet ordre :
1. **Bon type créé** : pour chaque créateur concret, `assertIs<ProduitConcret>(createur.creerX())`.
2. **Bon résultat** : le texte renvoyé contient le destinataire et le message (`assertTrue(... .contains(...))` ou `assertEquals`).
3. **Polymorphisme** : une liste de créateurs (type déclaré = le créateur abstrait), une boucle `forEach` sans aucun `is` / `when`, vérifier les résultats.
4. **Cas limites** si l'énoncé en donne (paramètre vide → exception).

---

## EXEMPLE : exercice 1 (Notifications)

**A1.** Produit → **Notification** avec `envoyer(destinataire, message)`.
**A2.** Produits concrets → NotificationEmail, NotificationSms, NotificationPush.
**A3.** Créateur → **ServiceNotification** : `creerNotification()` (abstraite) + `notifier(destinataire, message)` (concrète).
**A4.** Créateurs concrets → ServiceEmail, ServiceSms, ServicePush.
**A5.** `notifier` ne nomme aucune classe concrète.

**B.** Interface Notification ◁┈ 3 notifications ; ServiceNotification `{abstract}` ◁— 3 services ; ServiceNotification ┈> Notification ; ServiceEmail ┈> NotificationEmail `<<create>>` (idem pour les 2 autres).

**C.** Client → serviceEmail : notifier("alice", "Commande livrée") → serviceEmail → serviceEmail : creerNotification() → create NotificationEmail → envoyer("alice", "Commande livrée") → retour « [EMAIL] alice : Commande livrée ».

**D.** Notification → 3 notifications (envoyer renvoie un texte avec un préfixe EMAIL/SMS/PUSH) → ServiceNotification abstrait → 3 services d'une ligne.

**E.**
1. ServiceEmail crée une NotificationEmail (idem SMS, Push) ;
2. le texte renvoyé contient « alice » et « Commande livrée » ;
3. liste des 3 services parcourue avec le même code → 3 préfixes différents.

---

## Pièges à éviter
- Mettre un `when(type)` dans le créateur : ça, c'est une « simple factory », **pas** le Factory Method.
- Oublier que le créateur a **aussi** une opération métier (sinon il ne sert qu'à créer).
- Produits qui font seulement `println` → impossible à tester : renvoyer une chaîne.
- Inverser héritage (créateurs, trait plein) et réalisation (produits, pointillé) sur le diagramme.
