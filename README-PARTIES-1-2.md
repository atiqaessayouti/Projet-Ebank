# E-Bank – Architecture microservices agentique (Spring Cloud / Spring AI MCP)

Instructions historiques du premier travail (parties 1 et 2). Toutes les données sont fictives; ne pas utiliser pour des données bancaires réelles ni exposer les services sur Internet. Aucune clé réelle n'est incluse. La version complémentaire ajoute Angular, Keycloak et Kafka : consulter README.md.

## 1. Architecture

```mermaid
flowchart TD
 REST[Postman / REST] --> G[Gateway :9999]
 TG[Telegram] --> B[Ebank Bot :8058]
 DC[Discord] --> B
 G --> C[Customer Service :8056]
 G --> E[Ebank Service :8057]
 G --> B
 E -->|OpenFeign / Resilience4J| C
 B -->|MCP / HTTP| C
 B -->|MCP / HTTP| E
 B -->|Spring AI| L[OpenAI]
 C --- H1[(H2 customers)]
 E --- H2[(H2 accounts)]
 G -.-> D[Eureka :8761]
 C -.-> D
 E -.-> D
 B -.-> D
```

| Module | Port | Fonction |
|---|---:|---|
| discovery-service | 8761 | Registre Eureka |
| customer-service | 8056 | Clients, REST, JPA, H2, MCP |
| ebank-service | 8057 | Comptes, REST, JPA, H2, Feign, Circuit Breaker, MCP |
| gateway-service | 9999 | Routage dynamique via Eureka |
| ebank-bot | 8058 | Spring AI/OpenAI, client MCP, REST, Telegram, Discord |

## 2. Prérequis

Java 21, Maven 3.9+ (commande `mvn` accessible), Internet pour télécharger les dépendances, Postman, une clé OpenAI personnelle valide avec crédits API. Les tokens Telegram et Discord sont nécessaires seulement pour leurs tests respectifs. Versions choisies : Spring Boot 3.5.15, Spring Cloud 2025.0.3, Spring AI 1.1.8. Les bases H2 sont en mémoire : les données ajoutées disparaissent après redémarrage.

Décompresser le ZIP et ouvrir le dossier contenant le pom.xml racine dans IntelliJ IDEA ou VS Code. Depuis PowerShell :

```powershell
java -version
mvn -version
mvn clean package
```

Le build compile les cinq modules et exécute les tests unitaires présents. Le code a été généré pour l'énoncé, mais le build Maven et les tests d'intégration n'ont pas été exécutés dans l'environnement de génération (Maven et accès Maven Central indisponibles).

## 3. Partie 1 – Démarrer les microservices

Ouvrir quatre terminaux PowerShell **dans le dossier racine**. Exécuter dans l'ordre (laisser chaque terminal ouvert, attendre le démarrage) :

```powershell
mvn -pl discovery-service spring-boot:run
```
```powershell
mvn -pl customer-service spring-boot:run
```
```powershell
mvn -pl ebank-service spring-boot:run
```
```powershell
mvn -pl gateway-service spring-boot:run
```

Eureka : http://localhost:8761. Attendre que les trois services clients apparaissent dans le registre (cela peut prendre quelques dizaines de secondes).

### Postman et Swagger

Importer `postman/Ebank.postman_collection.json` dans Postman. Les requêtes de la partie 1 ne nécessitent pas OpenAI. Les comptes initiaux ont les IDs ACC-001 à ACC-006 et les clients les IDs 1 à 3.

| Méthode | URL | Résultat attendu |
|---|---|---|
| GET | http://localhost:8056/customers | 3 clients initiaux |
| GET | http://localhost:8056/customers/1 | Client Demo A |
| POST | http://localhost:8056/customers | Nouveau client, 201 |
| GET | http://localhost:8057/accounts | 6 comptes initiaux |
| GET | http://localhost:8057/accounts/ACC-001 | Compte et client obtenu via Feign |
| POST | http://localhost:8057/accounts | Nouveau compte, 201 |
| GET | http://localhost:9999/customer-service/customers | Routage gateway |
| GET | http://localhost:9999/ebank-service/accounts | Routage gateway |

Exemple JSON création client :
```json
{"name":"Client Demo D","email":"d@example.test"}
```
Exemple JSON création compte :
```json
{"balance":4500.00,"type":"CURRENT_ACCOUNT","customerId":1}
```
Swagger UI : http://localhost:8056/swagger-ui/index.html et http://localhost:8057/swagger-ui/index.html.

### OpenFeign et tolérance aux pannes

1. Appeler GET http://localhost:8057/accounts/ACC-001 : le champ customer provient de Customer Service via OpenFeign et Eureka.
2. Arrêter uniquement Customer Service (Ctrl+C dans son terminal).
3. Répéter la même requête plusieurs fois : après une erreur de communication, le fallback doit renvoyer le compte et `customer.name = SERVICE_CLIENT_INDISPONIBLE`.
4. Le Circuit Breaker est configuré avec une fenêtre de 4 appels, un seuil de 50 % d'échecs et une durée d'ouverture de 10 secondes. Ne pas confondre fallback et preuve de l'état OPEN; l'observation du passage exact nécessite les métriques ou logs de Resilience4j.
5. Redémarrer Customer Service, attendre la propagation Eureka et la reprise du circuit, puis refaire le GET. Les données initiales sont recréées. Le chatbot doit être redémarré si le serveur MCP a été redémarré.

## 4. Partie 2 – MCP puis Spring AI

Les deux microservices exposent leurs outils MCP via Streamable HTTP.

| Serveur | URL MCP | Outils (noms déclarés) |
|---|---|---|
| Customer | http://localhost:8056/mcp | getAllCustomers, findCustomerById, saveCustomer |
| Ebank | http://localhost:8057/mcp | getAllBankAccounts, getBankAccountById, saveBankAccount |

### Tester avec un client MCP (avant OpenAI)

Dans Postman, créer une nouvelle requête de type MCP si disponible, sélectionner Streamable HTTP, saisir l'URL du serveur puis Connect. Lister les outils et exécuter `getAllCustomers` avec `{}`, `findCustomerById` avec `{"id":1}`, `getAllBankAccounts` avec `{}` et `getBankAccountById` avec `{"id":"ACC-001"}`. Les noms affichés par le client peuvent être préfixés par le serveur. Répéter pour les deux URLs. Alternative : MCP Inspector, Node.js requis, `npx @modelcontextprotocol/inspector`, choisir Streamable HTTP, puis Tools / List Tools / Run Tool. Un GET HTTP classique sur `/mcp` ne constitue pas un test MCP complet.

### Démarrer l'agent

Dans un cinquième terminal PowerShell, toujours à la racine. Définir une **nouvelle** clé valide, sans la copier dans Git. Cette saisie ne l'affiche pas à l'écran :

```powershell
$secret = Read-Host "Nouvelle cle OpenAI" -AsSecureString
$env:OPENAI_API_KEY = [System.Net.NetworkCredential]::new('', $secret).Password
mvn -pl ebank-bot spring-boot:run
```

Le modèle par défaut est `gpt-4o-mini`; on peut régler `$env:OPENAI_MODEL` si le compte API utilise un autre modèle compatible tool calling. L'agent initialise ses connexions MCP au démarrage : Customer et Ebank doivent déjà être démarrés.

### Tester le chatbot REST

GET http://localhost:8058/chat?query=Liste%20les%20clients

GET http://localhost:9999/ebank-bot/chat?query=Donne%20le%20compte%20ACC-001

Swagger du bot : http://localhost:8058/swagger-ui/index.html. Dans Postman utiliser le paramètre `query`. Exemples de questions : « Liste les clients », « Donne les comptes du client 1 », « Quel est le solde du compte ACC-001 ? ». Les réponses doivent provenir des outils MCP et non de données codées dans le prompt.

### Telegram

1. Dans Telegram, contacter le vrai BotFather (@BotFather), lancer `/newbot` et créer un bot de test.
2. Arrêter le bot Spring s'il tourne. Dans son terminal (où OPENAI_API_KEY est déjà défini) :
```powershell
$secret = Read-Host "Token Telegram" -AsSecureString
$env:TELEGRAM_BOT_TOKEN = [System.Net.NetworkCredential]::new('', $secret).Password
$env:TELEGRAM_ENABLED = "true"
mvn -pl ebank-bot spring-boot:run
```
3. Ouvrir la conversation privée avec le bot, envoyer `/start` puis « Liste les clients ». Le client Telegram interroge l'API officielle en long polling. N'exécuter qu'une seule instance du bot avec ce token. Si un webhook a été configuré auparavant, le retirer pour permettre le long polling.

### Discord

1. Aller sur https://discord.com/developers/applications et créer une application de test. Dans Bot, générer un token et activer Message Content Intent.
2. Dans Installation / OAuth2 URL Generator, sélectionner le scope bot et autoriser View Channels et Send Messages dans un serveur de test. Inviter le bot. Utiliser un canal de test non public.
3. Arrêter puis relancer Ebank Bot dans son terminal :
```powershell
$secret = Read-Host "Token Discord" -AsSecureString
$env:DISCORD_BOT_TOKEN = [System.Net.NetworkCredential]::new('', $secret).Password
$env:DISCORD_ENABLED = "true"
mvn -pl ebank-bot spring-boot:run
```
4. Dans le canal, envoyer `!chat Liste les comptes bancaires`. En message privé, poser directement la question. Les deux connecteurs peuvent fonctionner ensemble si leurs variables sont définies dans le même terminal. Pour les désactiver, définir leur variable ENABLED à `false` puis redémarrer.

## 5. Références et périmètre

- Partie 1 : https://www.youtube.com/watch?v=cdFz3VemT1Q
- Partie 2 : https://www.youtube.com/watch?v=JHvxSZTWSsY
- Partie 3 (lien fourni, pas de consignes écrites supplémentaires) : https://youtu.be/wDheR7_2jkQ
- Spring AI MCP : https://docs.spring.io/spring-ai/reference/1.1/api/mcp/mcp-server-boot-starter-docs.html
- Spring Cloud : https://spring.io/projects/spring-cloud/

Le contenu des vidéos n'a pas pu être visionné; l'implémentation suit les exigences écrites. Les ports, données H2 et versions sont des choix techniques de réalisation. Tests externes à réaliser avec vos propres comptes; aucun résultat de test externe ni capture n'est simulé.
