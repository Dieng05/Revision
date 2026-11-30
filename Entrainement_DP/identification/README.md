# Entraînement — Identification de patrons GoF

Douze exercices **difficiles**. Dans chacun, **c'est à vous de trouver le patron** : son nom n'apparaît nulle part, ni dans les énoncés, ni dans les noms de dossiers ou de packages.

| Exercice | Sujet |
|---|---|
| [exercice_01](exercice_01/README.md) | Moteur d'export de données sécurisé |
| [exercice_02](exercice_02/README.md) | Circuit d'approbation des notes de frais |
| [exercice_03](exercice_03/README.md) | Supervision de la chaîne du froid |
| [exercice_04](exercice_04/README.md) | Plateforme de paiement multi-prestataires |
| [exercice_05](exercice_05/README.md) | Rapports financiers sur un entrepôt distant |
| [exercice_06](exercice_06/README.md) | Import de relevés bancaires multi-formats |
| [exercice_07](exercice_07/README.md) | Bornes de recharge pour véhicules électriques |
| [exercice_08](exercice_08/README.md) | Tarification d'une application de VTC |
| [exercice_09](exercice_09/README.md) | Devis de rénovation par lots |
| [exercice_10](exercice_10/README.md) | Éditeur de texte avec annulation |
| [exercice_11](exercice_11/README.md) | Souscription de contrats d'assurance auto |
| [exercice_12](exercice_12/README.md) | Documents commerciaux multi-pays |

## Méthode conseillée pour chaque exercice

1. Lisez le `README.md`, puis le code de départ dans `src/main/kotlin`. Il **n'utilise aucun patron**.
2. Lancez `mvn test` : les tests de **caractérisation** passent. Ils figent le comportement actuel, défauts compris.
3. **Avant de coder** : faites l'identification du patron, le diagramme de classes et le diagramme de séquence.
4. Refactorisez, puis adaptez les tests. Les tests marqués `BUG ACTUEL` ou `DEFAUT ACTUEL` doivent être corrigés ou inversés.
5. Faites l'extension demandée **sans modifier** les classes existantes.

Chaque dossier est un projet Maven autonome (Kotlin 2.2, JDK 21, JUnit 5). Ouvrez le `pom.xml` du dossier dans IntelliJ, ou lancez `mvn test` dans le dossier.
