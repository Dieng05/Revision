# Rédiger les tests unitaires — tous les patrons

> Phrase à retenir : « Un test = un comportement : préparer, agir, vérifier. »

## 1 — Squelette d'une classe de test (JUnit 5 + kotlin.test)

- Fichier dans **src/test/kotlin**, même package que la classe testée, nom **ClasseTesteeTest**.
- Imports : `org.junit.jupiter.api.Test`, `org.junit.jupiter.api.BeforeEach`, `org.junit.jupiter.api.assertThrows`, puis `kotlin.test.*` (assertEquals, assertSame…). Jamais `org.junit.Test` (JUnit 4).
- **@BeforeEach** : recréer les objets (ou remettre un Singleton à zéro) avant chaque test.
- Nom du test entre backticks = la phrase de l'énoncé ; corps en 3 temps : **préparer** → **agir** (un appel) → **vérifier** (assertions).
- Ordre des arguments : **assertEquals(attendu, obtenu)**. Réels : `assertEquals(a, b, 0.001)`.
- Pour vérifier qu'un objet a été **appelé** : écrire une petite classe « fausse » dans le test qui implémente l'interface et **compte ses appels**.

## 2 — Boîte à outils des assertions

| Instruction | Sert à vérifier |
|---|---|
| **assertEquals(a, b)** / assertNotEquals | même **valeur** (equals) : résultat, attribut, taille de liste |
| **assertSame(a, b)** / **assertNotSame** | même **référence** (===) : Singleton, chaînage Builder / objets distincts : clone, fabrique |
| **assertTrue(cond)** / **assertFalse(cond)** | une condition booléenne : isEmpty(), contains(), droit d'accès |
| **assertNull(x)** / **assertNotNull(x)** | absence / présence : objet pas encore créé (proxy virtuel) |
| **assertIs\<Type\>(x)** | le **type réel** de l'objet : produit d'une fabrique, clone, adaptateur |
| **assertContentEquals(l1, l2)** | même contenu, même ordre (listes, tableaux) |
| **assertThrows\<Exception\> { … }** | une erreur attendue ; puis vérifier que l'**ancien état est conservé** |
| **assertDoesNotThrow { … }** | un cas valide limite qui ne doit pas échouer |

## 3 — Ce qu'il faut tester, patron par patron

### Singleton
- Unicité : **assertSame**(getInstance(), getInstance()) ; état partagé : modifier via la référence 1, **assertEquals** via la référence 2.
- Valeurs par défaut, opérations métier, cas invalide (**assertThrows** + ancienne valeur), constructeur privé (réflexion + **assertTrue**).
- Thread-safe : N threads, instances dans un ensemble → **assertEquals**(1, ensemble.size).

### Factory Method
- Chaque créateur concret renvoie le bon produit : **assertIs**\<ProduitConcret\>(createur.creer()).
- Deux appels → deux objets : **assertNotSame** ; l'opération métier du créateur utilise bien le produit : **assertEquals**.
- Paramètre inconnu (fabrique paramétrée) → **assertThrows**.

### Abstract Factory
- Une fabrique ne produit que **sa famille** : **assertIs**\<ProduitA1\> et **assertIs**\<ProduitB1\> ; l'autre fabrique → famille 2.
- Les produits d'une même famille fonctionnent ensemble : **assertEquals** sur le résultat de leur interaction.
- Le client donne le bon résultat avec chaque fabrique (un test par fabrique).

### Builder
- Construction complète : **assertEquals** sur chaque attribut ; optionnels non fournis → valeurs par défaut.
- Chaque étape renvoie le builder : **assertSame**(builder, builder.etape(…)).
- Obligatoire manquant ou valeur invalide → **assertThrows** au moment de construire().
- Deux construire() → **assertNotSame** ; le Directeur produit la configuration prévue.

### Prototype
- Copie distincte mais égale : **assertNotSame**(original, copie) + **assertEquals** sur les attributs.
- Type conservé : **assertIs**\<SousPrototype\>(copie) ou **assertEquals**(original::class, copie::class).
- Copie profonde : modifier la copie → l'original est **inchangé** ; listes internes : **assertNotSame**.
- Registre : deux clones du même modèle sont distincts.

### Adaptateur
- L'adaptateur est une Cible : **assertIs**\<Cible\>(adaptateur).
- L'appel de la Cible renvoie la valeur **convertie** de l'Adapté : **assertEquals**(attendu, adaptateur.operation()).
- Conversions limites (zéro, négatif, valeur vide) et délégation à l'Adapté (faux Adapté qui compte les appels).

### Composite
- Feuille seule : sa propre valeur ; composite vide : valeur neutre (**assertEquals**(0, …), **assertTrue**(isEmpty())).
- Composite = combinaison des enfants, sur **plusieurs niveaux** d'imbrication.
- Ajouter / retirer un enfant met à jour le résultat et le nombre d'enfants ; le client traite feuille et composite de la même façon.

### Décorateur
- Composant de base seul ; un décorateur ajoute **son effet** au résultat de l'objet enveloppé : **assertEquals**.
- Empilement de plusieurs décorateurs (et l'ordre si le résultat en dépend) ; même décorateur deux fois.
- Un décorateur est un Composant : **assertIs**\<Composant\> ; l'objet de base n'est pas modifié.

### Proxy
- Même interface : **assertIs**\<Service\>(proxy) ; accès autorisé → même résultat que le service réel.
- Accès refusé → **assertThrows** (ou **assertFalse**) et le service réel n'est **pas appelé** (compteur = 0).
- Virtuel : service réel créé seulement au 1er appel (**assertNull** avant, compteur = 1 après plusieurs appels).
- Cache : 2e appel identique sans rappeler le service ; journalisation : **assertEquals**(n, journal.size).

## 4 — Cas limites à toujours prévoir

- Valeur invalide (vide, zéro, négative, non numérique) → exception + **état précédent conservé**.
- État vide (liste vide, composite sans enfant, objet tout juste créé) ; valeur exactement à la limite.
- Liste renvoyée = **copie** : la modifier ne change pas l'objet ; objets indépendants entre deux tests (@BeforeEach).
