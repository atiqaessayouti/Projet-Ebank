# Architecture — E-Bank (travail initial et complémentaire)

```mermaid
flowchart TD
    A[Angular : client et conseiller] -->|OIDC / PKCE| K[Keycloak]
    A -->|JWT REST| G[Gateway :9999]
    T[Telegram privé] --> B[EBank Bot :8058]
    D[Discord / REST] --> B
    B -->|Client credentials| K
    B -->|MCP : liaison / dépôt confirmé / suivi| C[Credit Service :8059]
    G -->|REST JWT| C
    G -->|REST JWT| N[Notification Service :8060]
    G --> U[Customer Service :8056]
    G --> E[EBank Service :8057]
    G --> B
    B -->|MCP| U
    B -->|MCP| E
    B -->|Spring AI| L[OpenAI]
    E -->|OpenFeign / Resilience4J| U
    C --> H[(H2 crédits / liaison / outbox)]
    C -->|credit.created / credit.decided : clé référence| F[Kafka :9092]
    F -->|credit.decided| N
    N --> J[(H2 notifications : clé eventId)]
    G -.-> R[Eureka :8761]
    B -.-> R
    U -.-> R
    E -.-> R
    C -.-> R
    N -.-> R
```

- Angular : identité issue du JWT, jamais d'identifiant client fourni dans la requête de dépôt.
- Telegram : liaison par code à usage unique créé dans Angular, conversation privée, confirmation déterministe; MCP protégé par le rôle de service BOT. Les outils crédit ne sont pas donnés au LLM général.
- Kafka : outbox transactionnelle, publication après commit, reprise après échec; déduplication en base côté consommateur.
- Les endpoints historiques de l'exercice 1 restent des endpoints de TP locaux, avec données fictives. Les nouvelles API crédit, notifications et MCP crédit imposent OAuth2 et les rôles. Ne pas exposer ce projet de démonstration à Internet.
