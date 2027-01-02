# Réservation de matériel · Code 212

Service Java 17 pour un catalogue de matériel et la réservation de créneaux. Le domaine gère les réservations, les conflits horaires et les annulations en mémoire. Le serveur HTTP de démonstration expose trois routes GET et écoute uniquement sur la machine locale. Les opérations métier de création et d’annulation sont couvertes par les tests et restent dans le service Java.

## Démarrage local

Avec un JDK 17+, Maven 3.9+ et accès à Maven Central ou au miroir de l’établissement pour le premier build :

```sh
mvn -B clean verify
java -jar target/reservations-1.0.0.jar 8080
```

Depuis un second terminal :

```sh
curl -fsS http://127.0.0.1:8080/health
curl -fsS http://127.0.0.1:8080/materiels
curl -fsS http://127.0.0.1:8080/reservations
```

La première commande renvoie `ok`. Le catalogue contient trois matériels et une réservation de démonstration apparaît dans la liste. Arrêtez le serveur avec Ctrl+C.

## Jenkins

Créez un job **Multibranch Pipeline** pointant vers ce dépôt, avec `Jenkinsfile` comme chemin du script. Les étapes d’approbation et de livraison utilisent la condition `branch 'main'` : dans un job Pipeline simple, elles sont toujours ignorées.

Prérequis :

- un agent Linux avec Git, un JDK 17+, Maven et curl dans le PATH, et Docker pour les tests multi-JDK ;
- les plugins JUnit, Coverage, Docker Pipeline, Pipeline: Input Step et GitHub Branch Source, ainsi que SonarQube Scanner si l’analyse est activée.

### Étapes du pipeline

| Étape | Rôle | Condition |
| --- | --- | --- |
| Tests multi-JDK | Construit et teste la même révision avec les JDK 17 et 21 | `MODE_JDK` différent de `desactive` |
| Vérification Maven | Lance `mvn clean verify` et publie les rapports JUnit, même en cas d’échec | toujours |
| Couverture | Publie le rapport JaCoCo ; sans SonarQube, échoue sous 40 % de lignes couvertes | toujours |
| Analyse SonarQube, Quality Gate | Analyse le code et bloque la suite si le verdict est négatif | `SONAR_ACTIF` |
| Archivage du JAR | Archive le JAR avec son empreinte et son SHA-256 | toujours |
| Approbation | Demande une validation humaine, pendant 15 minutes au plus | branche `main` |
| Livraison locale | Exécute `scripts/livraison.sh` sur le JAR validé | branche `main` |

### Paramètres

| Paramètre | Défaut | Rôle |
| --- | --- | --- |
| `MODE_JDK` | `parallele` | `parallele`, `sequentiel` ou `desactive` ; choisir `desactive` sans Docker |
| `SONAR_ACTIF` | `false` | À cocher quand le serveur nommé `SonarQube` et son webhook `/sonarqube-webhook/` sont configurés |
| `PORT_LIVRAISON` | `18080` | Port local utilisé pour la livraison |

### Tester la livraison sans Jenkins

Le script contrôle le SHA-256 du JAR, le démarre, vérifie que `/health` renvoie `ok`, puis arrête le processus. Après `mvn -B clean verify` :

```sh
(cd target && sha256sum reservations-1.0.0.jar > reservations-1.0.0.jar.sha256)
bash scripts/livraison.sh 18080
```
