# Java Spring Parent

POM parent générique Maven 3, Java 25 et Spring Boot 4.2.0, version `1.0.0`.
Ce dépôt publie un POM parent réutilisable et fournit deux applications de démonstration autonomes.
Les coordonnées `io.github.example:java-spring-parent` sont fictives : remplace le groupId
par un espace de noms que tu contrôles avant de publier, dans le parent et les deux exemples.

## Principes

- Héritage de `spring-boot-starter-parent` : gestion cohérente de Spring Framework, Spring Security,
  Spring Data (JPA, Redis...), Batch, Kafka, Jackson, Tomcat, Netty, PostgreSQL, JUnit, Mockito,
  Testcontainers et autres bibliothèques prévues par Spring Boot. Vérifier le POM effectif.
- BOM Spring Cloud (2026.0.0) et Springdoc ; les versions complémentaires restent dans `properties`.
- Les entrées `dependencyManagement` gèrent les versions/scopes ; elles n'ajoutent pas de JAR.
- Les plugins dans `pluginManagement` sont configurés mais ne sont pas tous actifs.
- Seul Enforcer est explicitement ajouté à tous les builds ; Compiler et Surefire sont liés
  au cycle de vie normal d'un JAR. Les processeurs Lombok/MapStruct sont chargés à la compilation,
  même si le module ne déclare pas les bibliothèques correspondantes. Ils ne sont pas embarqués
  automatiquement dans le JAR.
- Le parent ne crée pas de modules, n'impose pas de Clean Architecture et ne configure ni sécurité,
  ni cache, ni brokers, ni base de données. Les projets définissent leur architecture et leur configuration.

## Prérequis et installation locale

JDK 25 ou supérieur compatible avec les plugins (cible bytecode 25), Maven 3.9.9 ou supérieur dans
la branche 3.x, accès à Maven Central. Maven 4 n'est pas activé dans cette version.

```bash
java -version
mvn -version
mvn clean install
```

La racine publie uniquement le parent. Les deux exemples sont des projets autonomes,
qui héritent du parent via `../pom.xml` ; ils peuvent ensuite être déplacés dans d'autres dépôts.

```text
java-spring-parent/
├── pom.xml
├── README.md
├── .github/
│   ├── dependabot.yml
│   └── workflows/ci.yml
├── example-api/
│   ├── pom.xml
│   └── src/
└── example-batch/
    ├── pom.xml
    └── src/
```

### Exemple 1 — API REST

Une API Spring MVC avec un contrôleur, un DTO record et un mapper MapStruct/Lombok.
Aucun serveur de base de données n'est nécessaire. Depuis la racine :

```bash
mvn -f example-api/pom.xml spring-boot:run
```

Ouvrir http://localhost:8080/api/hello?name=Alice dans le navigateur ou exécuter :

```bash
curl "http://localhost:8080/api/hello?name=Alice"
```

Réponse attendue :

```json
{"message":"Bonjour Alice !"}
```

L'API écoute uniquement sur l'interface locale. Arrêt : Ctrl+C.

### Exemple 2 — Spring Batch

Un job `normalizeNamesJob`, un step et trois composants : reader (liste de trois noms),
processor (normalisation en majuscules) et writer (insertion JDBC dans H2 et journalisation).
Le traitement s'effectue par chunks de deux éléments. Spring Boot initialise les tables Batch
et la table métier `processed_names`. Aucun service externe n'est nécessaire.

```bash
mvn -f example-batch/pom.xml clean package
java -jar example-batch/target/example-batch-0.1.0-SNAPSHOT.jar
```

Le job démarre automatiquement, affiche les noms ALICE, BOB et CHARLIE, puis l'application
se termine. H2 est en mémoire : les données et métadonnées ne persistent pas après l'arrêt.
Ce reader en mémoire est pédagogique et n'est pas conçu pour la reprise durable d'un job.

### Tester les deux applications

```bash
mvn -f example-api/pom.xml clean verify -Pintegration-tests,coverage,mockito-agent
mvn -f example-batch/pom.xml clean verify -Pintegration-tests,coverage,mockito-agent
```

Les tests de l'API couvrent le mapping, Mockito et un véritable appel HTTP local. Ceux du batch
vérifient la transformation et l'exécution du job avec H2, y compris le statut COMPLETED.
Chaque projet génère son propre rapport dans `target/site/jacoco/jacoco.xml`.
La CI GitHub Actions exécute ces deux commandes après l'installation du parent.

## Utilisation dans un autre dépôt

Une fois le parent installé localement ou publié sur un dépôt Maven accessible :

```xml
<parent>
    <groupId>io.github.example</groupId>
    <artifactId>java-spring-parent</artifactId>
    <version>1.0.0</version>
    <relativePath/>
</parent>
```

`relativePath` vide demande à Maven de chercher le parent dans les dépôts, plutôt que dans le
répertoire supérieur. Ne pas ajouter le parent dans `dependencies`. Ne pas recopier les versions
ni les configurations déjà gérées, sauf exception justifiée.

Exemple de dépendances pour un backend REST :

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.mapstruct</groupId>
        <artifactId>mapstruct</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <scope>provided</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

Dans le module exécutable uniquement :

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

Ne pas activer ce plugin dans un module métier `domain` ou une bibliothèque réutilisable.
Dans un projet multi-module, le parent du projet hérite de ce socle, puis les modules héritent du
parent du projet. Les modules choisissent leurs dépendances. Les règles ArchUnit sont à écrire.

## Catalogue complémentaire

| Domaine | Composants gérés | Utilisation |
|---|---|---|
| Microservices | Spring Cloud, dont Circuit Breaker | Selon le besoin ; respecter le train Spring Boot/Cloud |
| Sécurité | JJWT API, impl et Jackson | JWT bas niveau ; préférer Spring Security OAuth2 Resource Server pour la validation standard |
| HTTP | Logbook | Journalisation des requêtes/réponses, à configurer avec masquage des secrets et données personnelles |
| Logging | Logstash Logback Encoder | Logs JSON structurés, configuration Logback à écrire |
| Contrats API | Springdoc, Jackson Databind Nullable | OpenAPI/Swagger, types nullable ; vérifier l'intégration Jackson 2/3 |
| Mapping | MapStruct, Lombok (version Boot) | Mapping à la compilation |
| Événements | Avro, Avro Compiler | Contrats de messages ; Kafka est géré par Spring Boot |
| Tests | ArchUnit, WireMock Spring Boot (normal ou standalone) | Règles d'architecture et simulation de services HTTP ; ne pas prendre les deux variantes WireMock |
| Tests REST | REST Assured, JSON Schema Validator | Versions héritées de Spring Boot, vérifier via effective-pom |

Le modèle MapStruct par défaut est `spring`. Les propriétés cibles non mappées donnent un warning ;
les propriétés sources non mappées sont ignorées. Pour durcir :

```xml
<properties>
    <mapstruct.unmappedTargetPolicy>ERROR</mapstruct.unmappedTargetPolicy>
</properties>
```

Pour un module Java sans Spring, surcharger le modèle via `@Mapper(componentModel = "default")`.
Pour ajouter un processeur (par exemple Spring Boot configuration processor), compléter ou remplacer
explicitement `annotationProcessorPaths` en conservant ceux dont le module a besoin.

## Plugins et commandes

| Commande dans un projet consommateur | Effet |
|---|---|
| `mvn clean verify` | Compilation, tests unitaires, package, validations standard |
| `mvn clean verify -Pintegration-tests` | Active Failsafe : `IT*.java`, `*IT.java`, `*ITCase.java` par défaut |
| `mvn clean verify -Pcoverage` | Rapport JaCoCo sur les tests exécutés |
| `mvn clean verify -Pintegration-tests,coverage,mockito-agent` | UT + IT + couverture fusionnée + agent Mockito explicite |
| `mvn clean verify -Psecurity` | Analyse OWASP Dependency-Check, échec au seuil CVSS configuré (7 par défaut) |
| `mvn test-compile org.pitest:pitest-maven:mutationCoverage` | Tests de mutation PIT, à valider avec le moteur JUnit du projet |
| `mvn help:effective-pom -Doutput=effective-pom.xml` | POM après héritage et résolution des profils |
| `mvn dependency:tree` | Graphe de dépendances réellement résolu |

Ne pas activer `mockito-agent` dans un module exécutant des tests sans `mockito-core`.
Sur un agrégateur multi-module, activer ce profil seulement pour les modules appropriés ou
adapter la configuration. Les tests avec instrumentation Mockito doivent être validés aussi pour PIT,
qui lance sa propre JVM. Les rapports JaCoCo sont par module ; une agrégation multi-module nécessite
un module de rapport dédié et le goal `report-aggregate`. Sonar peut consommer le XML, mais le
parent ne lance aucune analyse Sonar automatiquement et ne fixe pas de serveur ni de token.

Pour OWASP, utiliser une variable d'environnement `NVD_API_KEY` dans le terminal ou les secrets CI.
Les données de vulnérabilité doivent être actualisées ; ce contrôle n'est ni exhaustif ni une garantie.
Un seuil CVSS ne remplace pas l'évaluation de l'exploitabilité ou des faux positifs.

### Génération OpenAPI

Le module déclare son contrat et ses options, par exemple pour générer des interfaces Spring :

```xml
<plugin>
    <groupId>org.openapitools</groupId>
    <artifactId>openapi-generator-maven-plugin</artifactId>
    <executions>
        <execution>
            <id>generate-api</id>
            <phase>generate-sources</phase>
            <goals><goal>generate</goal></goals>
            <configuration>
                <inputSpec>${project.basedir}/src/main/resources/openapi.yaml</inputSpec>
                <generatorName>spring</generatorName>
                <configOptions>
                    <interfaceOnly>true</interfaceOnly>
                    <useSpringBoot4>true</useSpringBoot4>
                </configOptions>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Exemple indicatif : vérifier les options du générateur choisi et déclarer les dépendances requises
par le code généré (validation Jakarta, annotations Swagger, types nullable, etc.).

### Génération Avro et métadonnées Git

Déclarer `org.apache.avro:avro-maven-plugin` dans `build/plugins` pour générer les classes depuis
`src/main/resources/schemas/avro` vers `target/generated-sources/avro`. Ajouter `org.apache.avro:avro`
dans les dépendances du module. Aucun registre de schémas n'est imposé.

Déclarer `io.github.git-commit-id:git-commit-id-maven-plugin` pour produire les métadonnées Git.
Les champs conservés sont limités au hash abrégé et à la date du commit ; vérifier le fichier avant
exposition via Actuator. Aucun endpoint Actuator n'est activé par le parent.

## Mises à jour et publication

Le fichier `.github/dependabot.yml` configure les mises à jour hebdomadaires des POM Maven
et des actions GitHub. Dependabot ouvre des pull requests ; aucune fusion automatique n'est
configurée. Les mises à jour Spring Boot et Spring Cloud sont regroupées lorsque possible,
mais leur compatibilité doit toujours être vérifiée.

Sur GitHub, vérifier dans Settings > Security > Advanced Security (ou Code security selon le dépôt)
que les alertes et mises à jour de sécurité Dependabot sont activées. Le workflow `Maven CI`
s'exécute sur les push et pull requests, y compris celles de Dependabot.

1. Vérifier la compatibilité Spring Boot/Spring Cloud et Java, puis modifier les versions du parent.
2. Examiner `help:effective-pom` et `dependency:tree` (surcharges, BOM et conflits).
3. Lancer les tests du consommateur avec UT, IT, JaCoCo et, selon les besoins, PIT et OWASP.
4. Tester les applications réelles qui utilisent les bibliothèques modifiées.
5. Incrémenter la version du parent et la publier par la CI ; mettre à jour les projets consommateurs.

Pour partager le parent, configurer `distributionManagement` vers un dépôt d'artefacts Maven
(par ex. GitHub Packages ou Nexus) et les identifiants côté `settings.xml` ou secrets CI. `mvn deploy`
exécute les phases précédentes, contrairement à un appel direct au goal `deploy:deploy`. La validation
des deux projets exemples doit réussir avant la publication ; elle ne fait pas partie du
cycle du POM racine. GitHub Pages n'est pas requis. Éviter les versions SNAPSHOT en production.

Les versions gérées par Spring Boot et Spring Cloud sont à privilégier. Si une correction exige
une surcharge, vérifier sa compatibilité, documenter sa justification et la retirer lorsque le BOM
intègre le correctif. Aucune version n'est garantie exempte de vulnérabilités.

## Démarrage rapide sous Windows (PowerShell)

1. Installer un JDK 25 (par exemple Eclipse Temurin) et Maven 3.9.9 ou supérieur dans la branche 3.x.
   Configurer `JAVA_HOME` vers le JDK et ajouter les dossiers `bin` du JDK et de Maven au `PATH`.
   Ouvrir un nouveau terminal et vérifier `java -version` et `mvn -version` : Maven doit utiliser le bon JDK.
2. Extraire l’archive et ouvrir le dossier `java-spring-parent` dans IntelliJ IDEA ou VS Code.
   Dans IntelliJ, sélectionner le JDK 25 pour le projet et le runner Maven, puis ouvrir/importer les POM des exemples.
3. Depuis ce dossier, exécuter les commandes suivantes. Docker n’est pas requis pour les deux exemples.

```powershell
mvn clean install
mvn -f example-api/pom.xml clean verify -Pintegration-tests,coverage,mockito-agent
mvn -f example-batch/pom.xml clean verify -Pintegration-tests,coverage,mockito-agent
```

Les deux exemples ne sont pas déclarés comme modules de la racine : `mvn clean install` seul ne les teste pas.
Pour lancer l’API, utiliser `mvn -f example-api/pom.xml spring-boot:run` ; dans un second terminal :

```powershell
Invoke-RestMethod 'http://localhost:8080/api/hello?name=Alice'
```

Pour lancer le batch, utiliser `mvn -f example-batch/pom.xml clean package`, puis
`java -jar example-batch/target/example-batch-0.1.0-SNAPSHOT.jar`.

## Mettre le dépôt sur GitHub

Créer un dépôt vide nommé `java-spring-parent` (privé ou public selon le besoin), sans README initial.
Avant le premier push, remplacer `io.github.example` dans les trois POM par ton espace de noms
et adapter les exemples de coordonnées de cette documentation. Ne jamais committer de token,
de mot de passe, de configuration Maven contenant des secrets ni de fichier `.env` sensible.

```bash
git init
git add .
git commit -m "Initial Java Spring parent and examples"
git branch -M main
git remote add origin https://github.com/TON-COMPTE/java-spring-parent.git
git push -u origin main
```

Remplacer `TON-COMPTE` par le propriétaire du dépôt. Utiliser Git Credential Manager, GitHub CLI
ou SSH pour l’authentification Git. Dans l’onglet Actions, vérifier que le workflow Maven CI réussit.
Dependabot utilisera le fichier `.github/dependabot.yml` ; dans les paramètres de sécurité du dépôt,
activer les alertes et les mises à jour de sécurité disponibles. Protéger la branche principale
avec une pull request et un contrôle CI réussi si cette fonctionnalité est disponible.

### Partager le parent entre plusieurs machines

Le dépôt Git ne rend pas à lui seul un artefact Maven résolvable. En local, `mvn clean install`
suffit. Pour partager une version, une option est GitHub Packages : ajouter au POM du parent
un `distributionManagement` (ou utiliser `altDeploymentRepository` lors du déploiement).
Exemple à adapter au propriétaire et au dépôt :

```xml
<distributionManagement>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/TON-COMPTE/java-spring-parent</url>
    </repository>
</distributionManagement>
```

Dans `~/.m2/settings.xml` (sous Windows : `%USERPROFILE%\.m2\settings.xml`), ajouter le serveur
suivant à la section `servers` de la configuration existante, sans écraser ses autres entrées :

```xml
<server>
    <id>github</id>
    <username>${env.GITHUB_USERNAME}</username>
    <password>${env.GITHUB_TOKEN}</password>
</server>
```

Définir les variables dans l’environnement de façon sécurisée ; pour une publication locale GitHub
Packages, utiliser un token personnel classique avec les droits de publication nécessaires et les
permissions du dépôt. Pour une lecture, utiliser les droits de lecture nécessaires. Un workflow
GitHub Actions peut utiliser son `GITHUB_TOKEN` si les permissions et l’accès au package le permettent.
Ne jamais partager ces valeurs. La CI fournie valide le code mais ne publie pas d’artefact.

Après réussite des tests des deux exemples, lancer `mvn clean deploy` à la racine. Dans les projets
consommateurs distants, déclarer le dépôt Maven correspondant (identifiant `github`, même URL)
dans leurs `repositories` ou dans un profil Maven actif de `settings.xml`, et configurer leurs
identifiants de lecture. Le parent doit pouvoir être résolu avant que ses propres configurations
soient héritées. Publier chaque version stable une seule fois ; pour une évolution, incrémenter
la version du parent et actualiser la référence dans les exemples et les consommateurs.

## Dépannage

| Symptôme | Vérification |
|---|---|
| `mvn` introuvable | Vérifier le `PATH` et rouvrir le terminal. |
| `invalid target release: 25` | `mvn -version` doit indiquer un JDK capable de compiler en Java 25. |
| Parent non résolu | Installer le parent avec `mvn clean install` ou vérifier coordonnées, dépôt, accès et `relativePath`. |
| Dépendance ou plugin introuvable | Vérifier Maven Central, la version publiée, le réseau et les éventuels miroirs Maven. |
| Mapper non généré | Vérifier la compilation Maven, les processeurs d’annotations et les erreurs dans `target/generated-sources/annotations`. |
| Aucun test d’intégration | Utiliser la phase `verify`, le profil `integration-tests` et les conventions de noms Failsafe. |
| Erreur agent Mockito | Activer le profil uniquement si `mockito-core` est présent dans le module. |
| Rapport de couverture absent | Activer `coverage`, lancer `verify`, vérifier que des tests ont réellement tourné et ne pas écraser `argLine`. |
| Port 8080 déjà occupé | Arrêter l’autre service ou lancer l’API avec `-Dspring-boot.run.arguments=--server.port=8081`. |
| Données H2 absentes après arrêt | Normal : la base de l’exemple est en mémoire. |
| Échec de publication GitHub Packages | Vérifier les permissions, le token, les coordonnées du dépôt et l’identifiant du serveur Maven. |

Rapports : `target/surefire-reports/`, `target/failsafe-reports/`, `target/site/jacoco/`
(dans chaque exemple), et `target/dependency-check-report.html` par défaut avec le profil de sécurité.
Pour diagnostiquer une version ou un plugin hérité, utiliser `mvn help:effective-pom` et
`mvn dependency:tree` depuis le module concerné.

## Validation

Les fichiers sont contrôlés statiquement. La compilation Maven et les tests doivent être exécutés
avec Java 25 et Maven 3.9.9 ou supérieur (branche 3.x). Les profils PIT, OpenAPI, Avro et OWASP
nécessitent également une validation selon les dépendances réellement utilisées.

## Documentation de référence

- https://docs.spring.io/spring-boot/maven-plugin/using.html
- https://spring.io/projects/spring-cloud/
- https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html
- https://www.jacoco.org/jacoco/trunk/doc/maven.html
- https://pitest.org/quickstart/maven/
- https://jeremylong.github.io/DependencyCheck/dependency-check-maven/
- https://docs.github.com/en/code-security/how-tos/secure-your-supply-chain/secure-your-dependencies/configure-version-updates
- https://docs.spring.io/spring-boot/reference/io/spring-batch.html
- https://spring.io/guides/gs/batch-processing/
