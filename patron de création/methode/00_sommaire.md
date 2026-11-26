# Sommaire — Méthode commune à tous les patrons

## Le squelette identique pour chaque exercice
1. **A — Lire** : repérer les participants du patron dans l'énoncé, lister attributs / opérations / contraintes. Chaque contrainte = un test.
2. **B — Diagramme de classe** : d'abord l'interface / classe centrale du patron, puis les classes concrètes, puis **les relations qui font le patron**, puis une note.
3. **C — Diagramme de séquence** : un seul scénario typique, toujours le même pour un patron donné.
4. **D — Code** : interfaces et enums d'abord, classes concrètes ensuite, client/main à la fin. Les opérations **renvoient** des valeurs (testables) au lieu de seulement afficher.
5. **E — Tests** : recopier les lignes « Tests : » de l'énoncé en noms de tests, puis remplir dans l'ordre : cas normal → polymorphisme → cas limites.

## Reconnaître le patron (mots-clés de l'énoncé)
| Mots-clés | Patron | Phrase à retenir | Relation qui le signe |
|---|---|---|---|
| unique, un seul, partagé | Singleton | Un constructeur fermé, une instance cachée, une porte d'entrée | Classe → elle-même (instance) |
| les sous-classes décident quoi créer | Factory Method | Le parent utilise, l'enfant fabrique | Deux hiérarchies parallèles |
| familles, thèmes, ne pas mélanger | Abstract Factory | Une fabrique = une famille complète | Fabrique avec une méthode par produit |
| beaucoup d'attributs, optionnels, étapes | Builder | On remplit étape par étape, on vérifie au construire() | Étapes qui retournent le builder |
| copier, dupliquer, cloner | Prototype | Chaque objet sait se copier lui-même | cloner() abstrait dans le parent |
| bibliothèque externe, interface incompatible | Adapter | La forme de ce qu'on attend, l'intérieur de ce qu'on a | Implémente la cible + contient l'adapté |
| arbre, contient des éléments ou des groupes | Composite | La feuille répond, le composite demande à ses enfants | Composite o-- 0..* Composant |
| suppléments, options combinables | Decorator | Est un X et a un X : délègue puis ajoute | Implémente X + contient un X |
| différé, droits, cache, contrôle d'accès | Proxy | Même interface, il décide quand appeler le vrai | Proxy --> 0..1 Réel |

## Fichiers
- [Singleton](methode_singleton.md)
- [Factory Method](methode_factory.md)
- [Abstract Factory](methode_factory_abstract.md)
- [Builder](methode_builder.md)
- [Prototype](methode_prototype.md)
- [Adapter](methode_adapter.md)
- [Composite](methode_composite.md)
- [Decorator](methode_decorateur.md)
- [Proxy](methode_proxy.md)
