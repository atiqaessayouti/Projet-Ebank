# Projet E-Bank — Version complète (travail initial + suite)

Master SDIA — Pr. Mohamed Youssfi. Implémentation de l'énoncé écrit initial et du PDF « Projet E-Bank — Travail complémentaire en groupe ». Extension retenue : **suivi des demandes via Telegram**, et aucune autre extension optionnelle.

Le premier projet est conservé. Voir [README-PARTIES-1-2.md](README-PARTIES-1-2.md) pour les tests REST, Swagger, Feign, Resilience4J, MCP, Spring AI, Discord. Voir [ARCHITECTURE.md](ARCHITECTURE.md) pour le diagramme Mermaid.

## 1. Prérequis

Java 21, Maven 3.9+, Node.js 20.19+ ou 22 compatible Angular 19, npm, Docker Desktop (uniquement pour Kafka et Keycloak), une nouvelle clé OpenAI valide, un bot Telegram et un bot Discord de test. Toutes les données sont fictives. Ne pas publier les tokens ni les fichiers de données. Les anciens endpoints sont des endpoints de TP locaux; les nouvelles API crédit/notification et MCP crédit sont protégées. Les ports sont des choix techniques.

## 2. Démarrage sous Windows PowerShell

Fermer les services de l'ancienne version dans leurs terminaux (Ctrl+C). Vérifier les ports 8761, 9999, 8056–8060, 8080, 9092 et 4200 si conflit. Ne pas supprimer les processus inconnus. Tous les terminaux Java doivent partir de la racine du projet V2.

### Compiler

```powershell
mvn clean package
```

### Infrastructure

Démarrer Docker Desktop. À la racine, dans PowerShell :

```powershell
$env:KEYCLOAK_ADMIN_PASSWORD = [guid]::NewGuid().ToString('N')
$env:EBANK_BOT_SECRET = [guid]::NewGuid().ToString('N')
# Conserver ces valeurs pour les prochains démarrages et pour le terminal du bot.
docker compose up -d
docker compose ps
```

Attendre que http://localhost:8080/realms/ebank/.well-known/openid-configuration renvoie du JSON et que Kafka soit démarré. Keycloak importe le realm à la première création uniquement. Pour les prochains démarrages réutiliser la même valeur EBANK_BOT_SECRET; sinon le secret importé ne correspondra pas. Pour un environnement neuf uniquement, `docker compose down -v` efface les volumes Kafka et Keycloak (destructif); ne pas le faire lors d'un test de reprise. Le mot de passe administrateur est celui configuré dans le terminal. Aucun secret réel n'est dans le dépôt.

### Services Java

Dans des terminaux séparés à la racine, dans l'ordre, attendre chaque démarrage :

```powershell
java -jar discovery-service/target/discovery-service-1.0.0.jar
```
```powershell
java -jar customer-service/target/customer-service-1.0.0.jar
```
```powershell
java -jar ebank-service/target/ebank-service-1.0.0.jar
```
```powershell
java -jar gateway-service/target/gateway-service-1.0.0.jar
```
```powershell
java -jar credit-service/target/credit-service-1.0.0.jar
```
```powershell
java -jar notification-service/target/notification-service-1.0.0.jar
```

Bot : ouvrir un nouveau terminal depuis celui ayant lancé Docker pour hériter du secret, par exemple `Start-Process powershell -ArgumentList '-NoExit'` depuis la racine, ou ressaisir le secret importé via `Read-Host`. Ne pas utiliser l'ancienne clé OpenAI exposée dans le chat.

```powershell
$secret = Read-Host 'Nouvelle clé OpenAI' -AsSecureString
$env:OPENAI_API_KEY = [System.Net.NetworkCredential]::new('', $secret).Password
$secret = Read-Host 'Token Telegram' -AsSecureString
$env:TELEGRAM_BOT_TOKEN = [System.Net.NetworkCredential]::new('', $secret).Password
$env:TELEGRAM_ENABLED = 'true'
# EBANK_BOT_SECRET doit être la même valeur que celle importée dans Keycloak.
java -jar ebank-bot/target/ebank-bot-1.0.0.jar
```

Pour Discord, définir `DISCORD_BOT_TOKEN` et `DISCORD_ENABLED=true` avant le démarrage du bot. Voir README-PARTIES-1-2.md pour BotFather, Discord et les tests historiques. Pour tester seulement Angular, le bot n'est pas nécessaire.

### Angular

Dans un autre terminal à la racine :

```powershell
cd angular-front
npm install
npm run build
npm start
```

Ouvrir http://localhost:4200 (et non 127.0.0.1, afin de respecter les URL OIDC). Angular passe par la gateway via le proxy de développement. Keycloak utilise le flux Authorization Code + PKCE.

| Composant | Port |
|---|---:|
| Eureka | 8761 |
| Gateway | 9999 |
| Customer | 8056 |
| EBank | 8057 |
| Bot | 8058 |
| Credit | 8059 |
| Notification | 8060 |
| Keycloak | 8080 |
| Kafka | 9092 |
| Angular | 4200 |

### Comptes fictifs Keycloak

| Utilisateur | Mot de passe démo | Rôle |
|---|---|---|
| client1 | Demo2027! | CLIENT |
| client2 | Demo2027! | CLIENT |
| conseiller | Demo2027! | CONSEILLER |

Le compte de service `ebank-bot` reçoit uniquement le rôle BOT et le secret configuré. Les comptes démo sont uniquement pour ce TP local.

## 3. Scénario de démonstration demandé

1. Se connecter dans Angular comme client1. Déposer 5000 MAD / 12 mois, vérifier le récapitulatif, cliquer Confirmer et relever la référence A.
2. Générer un code Telegram dans Angular. En conversation privée avec son bot, envoyer `/lier CODE` dans les cinq minutes. Envoyer `/credit`, puis `9000`, puis `24`, puis `CONFIRMER`. Relever la référence B. Actualiser Angular : A et B apparaissent pour le même client.
3. Lancer `/credit`, saisir 1000 et 6, puis `/annuler` (ou interrompre avant CONFIRMER). Actualiser Angular : aucune nouvelle demande. Le brouillon expire après 10 minutes et n'est pas enregistré; il disparaît aussi au redémarrage du bot.
4. Déconnecter client1; connecter conseiller. Vérifier les deux demandes dans la liste et les statistiques. Tester le filtre de période de dépôt.
5. Arrêter uniquement Notification Service avec Ctrl+C. Dans Angular conseiller, accepter B avec un motif. Vérifier le statut, le compteur et le délai moyen. Une demande traitée ne peut pas être traitée une deuxième fois.
6. Reconnecter client1 : le statut B est à jour, mais la nouvelle notification est absente tant que le consommateur est arrêté. Redémarrer Notification Service, attendre la consommation, actualiser Angular : notification reçue.
7. Tester les droits dans Postman comme décrit ci-dessous : client2 ne peut pas lire B; client1 ne peut pas consulter le dashboard ni décider. Un JWT absent donne 401. Les contrôles sont côté serveur.
8. Rejouer le même événement Kafka avec le même eventId et la même clé; vérifier qu'une seule notification apparaît (voir section Kafka).
9. Extension : envoyer `/suivi` dans Telegram; seules les demandes de client1 associé apparaissent, avec leurs statuts.

## 4. API et Postman

Importer `postman/Ebank-Credit.postman_collection.json`. Les variables client1Token, client2Token et advisorToken doivent recevoir les access tokens des trois comptes de démonstration. Dans une session Angular du compte correspondant, ouvrir DevTools > Network, cliquer Actualiser, sélectionner une requête API du projet et copier uniquement la valeur de son en-tête Authorization sans le préfixe Bearer. Ne jamais publier les tokens. Refaire si expirés. Pour le test d'accès à B, définir la variable `reference` à B. La première requête de dépôt Postman enregistre sa propre référence; ne pas l'exécuter si vous voulez garder seulement les deux dépôts du scénario Angular/Telegram.

Base : `http://localhost:9999`.

| Méthode | Route | Rôle |
|---|---|---|
| POST | /credit-service/api/client/credits | CLIENT |
| GET | /credit-service/api/client/credits | CLIENT |
| GET | /credit-service/api/client/credits/{reference} | CLIENT propriétaire |
| POST | /credit-service/api/client/telegram/code | CLIENT |
| GET | /credit-service/api/client/telegram | CLIENT |
| GET | /credit-service/api/advisor/credits | CONSEILLER |
| GET | /credit-service/api/advisor/dashboard | CONSEILLER |
| POST | /credit-service/api/advisor/credits/{reference}/decision | CONSEILLER |
| GET | /notification-service/api/client/notifications | CLIENT propriétaire |

Dépôt : `{"amount":5000,"duration":12}`. Décision : `{"status":"ACCEPTEE","reason":"Dossier conforme"}` ou `REFUSEE`. Le filtre utilise `from` et `to` (ISO-8601, borne supérieure exclusive). Le client ne peut jamais choisir son identifiant dans le corps du dépôt. Un autre client reçoit 404 pour éviter de révéler l'existence de la demande; un rôle non autorisé reçoit 403.

MCP crédit : `http://localhost:8059/mcp`, Streamable HTTP stateless, token du service BOT requis. Outils `linkTelegram`, `submitCredit`, `myCredits`. Le bot utilise un client MCP séparé du LLM; aucune instruction en langage naturel ne peut déclencher l'outil de dépôt sans confirmation du parcours Telegram. Les anciens outils Spring AI restent accessibles dans le chatbot pédagogique initial. Le secret BOT ne doit jamais être placé dans Angular.

## 5. Kafka : publication, reprise et rejeu

Topics `credit.created` et `credit.decided`, une partition, réplication 1 pour le TP local. La clé est la référence. L'événement est stocké dans l'outbox dans la même transaction que le crédit, envoyé après commit, puis supprimé après acquittement Kafka. En cas de panne, il reste en base. Le consommateur utilise un groupe durable et la clé primaire eventId pour dédupliquer. Les deux bases H2 sont persistantes dans `data/` à la racine si les JAR sont lancés comme indiqué.

Afficher les événements de décision (Ctrl+C après avoir vu l'événement recherché) :

```powershell
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic credit.decided --from-beginning --property print.key=true --property 'key.separator=|'
```

Copier une ligne entière correspondant à B, sous la forme `CR-...|{...}` (la vraie référence et le JSON exact, pas les points de suspension), puis la rejouer à l'identique depuis PowerShell :

```powershell
$line = Read-Host 'Ligne Kafka exacte reference|JSON'
$line | docker compose exec -T kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic credit.decided --property parse.key=true --property 'key.separator=|'
```

Actualiser Angular client1, vérifier qu'aucun doublon n'apparaît. Ne pas modifier l'eventId, le payload ni la clé. L'outbox est conçue pour une seule instance du service crédit dans ce TP.

## 6. Captures à réaliser (réelles)

- 01 compilation Maven et Eureka, 02 Swagger et REST, 03 Feign/fallback, 04 MCP client, 05 chatbot REST, Telegram et Discord initiaux.
- 06 écran Keycloak, 07 dépôt Angular avec référence A, 08 association Telegram (masquer le code), 09 confirmation et référence B, 10 espace client avec A et B.
- 11 tableau conseiller avant décision, 12 après décision et filtre, 13 statut B dans espace client, 14 refus d'accès client2 et rôles (masquer JWT).
- 15 annulation Telegram sans nouveau dépôt, 16 consommateur arrêté/redémarré, 17 notification reçue, 18 rejeu Kafka sans doublon, 19 suivi Telegram.

Les captures ne sont pas fournies ni simulées : les produire lors du lancement réel. Les tests Java sont ajoutés, mais le build V2, le build Angular et les tests d'intégration n'ont pas été exécutés ici faute de Maven, Docker et accès aux dépôts de dépendances. Le build de la V1 avait réussi sur le PC de l'étudiant. Vérifier la V2 avant remise.

## Références

- Énoncés écrits du professeur et PDF Projet E-Bank — Suite.
- Spring AI 1.1 : https://docs.spring.io/spring-ai/reference/1.1/api/mcp/mcp-stateless-server-boot-starter-docs.html
- Keycloak : https://www.keycloak.org/server/importExport ; https://www.keycloak.org/securing-apps/javascript-adapter
- Kafka : https://kafka.apache.org/39/getting-started/docker/

## Captures de demonstration

Captures reelles des tests effectues sur le projet EBank.

### 01 eureka

![01 eureka](docs/screenshots/01-eureka.png)

---

### 02 swagger customers

![02 swagger customers](docs/screenshots/02-swagger-customers.png)

---

### 03 swagger accounts

![03 swagger accounts](docs/screenshots/03-swagger-accounts.png)

---

### 04 openfeign

![04 openfeign](docs/screenshots/04-openfeign.png)

---

### 05 keycloak

![05 keycloak](docs/screenshots/05-keycloak.png)

---

### 06 angular depot

![06 angular depot](docs/screenshots/06-angular-depot.png)

---

### 07 telegram recap

![07 telegram recap](docs/screenshots/07-telegram-recap.png)

---

### 08 angular deux canaux

![08 angular deux canaux](docs/screenshots/08-angular-deux-canaux.png)

---

### 09 dashboard avant

![09 dashboard avant](docs/screenshots/09-dashboard-avant.png)

---

### 10 dashboard apres

![10 dashboard apres](docs/screenshots/10-dashboard-apres.png)

---

### 11 notification

![11 notification](docs/screenshots/11-notification.png)

---

### 12 telegram annulation

![12 telegram annulation](docs/screenshots/12-telegram-annulation.png)

---

### 13 notification rejeu

![13 notification rejeu](docs/screenshots/13-notification-rejeu.png)

---

### 14 chatbot clients

![14 chatbot clients](docs/screenshots/14-chatbot-clients.png)

---

### 15 chatbot comptes

![15 chatbot comptes](docs/screenshots/15-chatbot-comptes.png)

---

### 16 discord autorisation

![16 discord autorisation](docs/screenshots/16-discord-autorisation.png)

---

### 17 discord bonjour

![17 discord bonjour](docs/screenshots/17-discord-bonjour.png)

---

### 18 discord clients

![18 discord clients](docs/screenshots/18-discord-clients.png)

---

### 19 dashboard filtre

![19 dashboard filtre](docs/screenshots/19-dashboard-filtre.png)

---

### 20 telegram suivi

![20 telegram suivi](docs/screenshots/20-telegram-suivi.png)

---

### 21 espace client vide

![21 espace client vide](docs/screenshots/21-espace-client-vide.png)

---

