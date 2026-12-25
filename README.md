# TP — Découverte de microservices avec Consul

Un service Client et une Gateway enregistrés auprès de Consul.

## Architecture

- **SERVICE-CLIENT** : API REST sur le port 8088, avec persistance MySQL.
- **SERVICE-GATEWAY** : point d'entrée sur le port 8888, routage vers le service Client par son nom Consul.
- **Consul** : registre de services et contrôles de santé sur le port 8500.

Le client possède les champs `nom`, `prenom`, `email`, `telephone`, `ville` et `categorie`. Les trois premiers sont obligatoires ; l'adresse e-mail doit être valide. Les dépendances Eureka ne sont pas utilisées. Les contrôles de santé Consul utilisent `/actuator/health`.

## Prérequis

Installer Java 17, Maven, MySQL et [Consul](https://www.consul.io/downloads). Importer le `pom.xml` racine comme projet Maven dans l'IDE. Les commandes ci-dessous sont prévues pour PowerShell et sont à lancer depuis la racine du projet, sauf indication contraire.

MySQL doit être démarré. Par défaut, l'application utilise `localhost:3309`, l'utilisateur `root` sans mot de passe et la base `Micro_ClientDB`. L'utilisateur doit avoir les droits de créer la base et les tables. Adapter les variables suivantes dans le terminal du service Client à votre installation :

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/Micro_ClientDB?createDatabaseIfNotExist=true'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = 'votre_mot_de_passe'
```

Ces variables restent dans le terminal courant. Ne pas enregistrer le mot de passe dans le dépôt.

## Lancement

1. Compiler les deux modules depuis la racine :

   ```powershell
   mvn clean package
   ```

2. Dans un premier terminal, lancer Consul et le laisser ouvert :

   ```powershell
   consul agent -dev
   ```

   Ouvrir `http://localhost:8500/`. Le mode développement est destiné au TP.

3. Dans un deuxième terminal, définir les variables MySQL si nécessaire, puis lancer le service Client :

   ```powershell
   cd client
   mvn spring-boot:run
   ```

4. Dans un troisième terminal, lancer la Gateway :

   ```powershell
   cd gateway
   mvn spring-boot:run
   ```

5. Dans l'interface Consul, vérifier que `SERVICE-CLIENT` et `SERVICE-GATEWAY` apparaissent et que leurs contrôles sont **passing**. Vérifier également `http://localhost:8088/actuator/health` et `http://localhost:8888/actuator/health`.

6. Dans un quatrième terminal PowerShell, créer un client à travers la Gateway, puis vérifier qu'il apparaît aussi en accès direct :

   ```powershell
   $client = @{ nom='Alaoui'; prenom='Sara'; email='sara@example.com'; telephone='0612345678'; ville='Rabat'; categorie='Premium' } | ConvertTo-Json
   Invoke-RestMethod -Method Post -Uri 'http://localhost:8888/clients' -ContentType 'application/json' -Body $client
   Invoke-RestMethod -Uri 'http://localhost:8888/clients'
   Invoke-RestMethod -Uri 'http://localhost:8088/clients'
   ```

   La création doit renvoyer le client avec un `id` ; les deux listes doivent contenir les mêmes données. Pour vérifier la validation, refaire le POST avec un e-mail invalide : la réponse attendue est HTTP 400. Les opérations `GET /clients/{id}`, `PUT /clients/{id}` et `DELETE /clients/{id}` sont également disponibles ; remplacer `{id}` par l'identifiant reçu.

7. Si un service ne démarre pas, vérifier les logs, la disponibilité des ports 8500, 8088 et 8888, les identifiants et le port MySQL, ainsi que les droits de l'utilisateur. Arrêter les processus avec `Ctrl+C` dans chaque terminal après les vérifications.

## Captures d'écran

![Compilation Maven](docs/screenshots/compilation.png)
