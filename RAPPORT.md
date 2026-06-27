# TP Architecture Logicielle et Microservices

**Application d'évaluation en ligne avec génération IA de questions**

- Maguette DIOP ([jiemCode](https://jiemcode.github.io/))
- Stack - JHipster 8 · Spring Boot 3 · Spring Cloud Gateway · Eureka · PostgreSQL · Docker Compose · LLM via API

---

1. [Contexte](#1-contexte)
2. [Exercice 1 - Architecture 4+1](#2-exercice-1--architecture-41)
   - 2.1 [Vue logique](#21-vue-logique)
   - 2.2 [Vue des processus](#22-vue-des-processus)
   - 2.3 [Vue de développement](#23-vue-de-développement)
   - 2.4 [Vue physique](#24-vue-physique)
   - 2.5 [Vue des scénarios (+1)](#25-vue-des-scénarios-1)
3. [Exercice 2 - Justifications](#3-exercice-2--justifications)
4. [Exercice 3 - Implémentation JHipster](#4-exercice-3--implémentation-jhipster)

---

## 1. Contexte

La plateforme permettra à trois catégories d'utilisateurs d'interagir pour les évaluations :

- Admin: Gère les comptes, les rôles, supervise le système |
- Enseignant: Crée des tests, ajoute des questions (manuellement ou via IA), corrige
- Étudiant: Consulte les examens publiés, compose, reçoit son score |

La particularité du système est la **génération automatique de questions par IA** : à partir d'une thématique (ex. intégration continue), un LLM accédé via une API HTTP propose un lot de questions structurées (énoncé, choix, bonne réponse). L'enseignant valide ou édite avant publication.

---

## 2. Exercice 1 - Architecture 4+1

### 2.1 Vue logique

Décompose le système en composants fonctionnels.

```mermaid
graph TB
    subgraph Frontend["Clients (Web)"]
        U[Utilisateur]
    end

    subgraph Plateforme["Exam Oneline"]
        GU[Gestion des Utilisateurs<br/>auth, rôles, comptes]
        GE[Gestion des Examens<br/>tests, questions, soumissions]
        IA[Module IA<br/>génération de questions]
        NOT[Notation & Statistiques]
    end

    LLM[(LLM externe<br/>API)]

    U --> GU
    U --> GE
    GE -->|sollicite| IA
    IA -->|prompt| LLM
    LLM -->|questions JSON| IA
    GE --> NOT
    GU -.authentifie.-> GE
    GU -.authentifie.-> IA
```

La _Gestion des examens_ est client du _Module IA_; le module IA délègue à un LLM externe via une API. La _Gestion des utilisateurs_ est transversale : elle authentifie toutes les autres éléments par JWT.

### 2.2 Vue des processus

Représente les flux dynamiques.
-> **génération IA + persistance d'une question**.

```mermaid
sequenceDiagram
    autonumber
    actor Prof as Enseignant
    participant GW as API Gateway<br/>(JWT)
    participant AI as ai-service
    participant LLM as LLM API<br/>(OpenAI-compatible)
    participant EX as exam-service
    participant DB as PostgreSQL

    Prof->>GW: POST /api/authenticate
    GW-->>Prof: JWT
    Prof->>GW: POST /services/aiservice/api/ai/generate?topic=réseaux
    GW->>AI: forward (Eureka discovery)
    AI->>LLM: POST /v1/chat/completions (prompt + response_format JSON)
    LLM-->>AI: questions générées
    AI-->>GW: 200 OK + JSON
    GW-->>Prof: questions
    Prof->>GW: POST /services/examservice/api/questions (valide)
    GW->>EX: forward
    EX->>DB: INSERT question
    EX-->>Prof: 201 Created
```

**Points clés** :

- La **gateway** ne stocke pas d'état de session : le JWT passe à chaque requête. Cela permet la scalabilité horizontale.
- L'appel vers le LLM est synchrone.

### 2.3 Vue de développement

Organisation du code en microservices et modules Maven.

```mermaid
graph LR
    subgraph Monorepo["exam-online-app/"]
        direction TB
        JDL[app.jdl<br/>]

        subgraph GW_app["gateway/"]
            GW_pkg[sn.uam.exam.gateway<br/>web.rest · security · config]
        end
        subgraph EX_app["examservice/"]
            EX_pkg[sn.uam.exam.examservice<br/>domain · repository · service · web.rest]
        end
        subgraph AI_app["aiservice/"]
            AI_pkg[sn.uam.exam.aiservice<br/>domain · service · web.rest<br/>+ AiQuestionGeneratorService]
        end
        subgraph Deploy["docker-compose/"]
            DC[docker-compose.yml<br/>app.yml]
        end
    end

    JDL --génère--> GW_app
    JDL --génère--> EX_app
    JDL --génère--> AI_app
    JDL --génère--> Deploy
```

Chaque service suit le découpage standard Spring : `domain` (entités JPA), `repository` (Spring Data), `service` (logique métier + DTOs MapStruct), `web.rest` (controllers REST).

### 2.4 Vue physique

Déploiement sur l'infrastructure (Docker Compose).

```mermaid
graph TB
    subgraph Host["Host / VM"]
        subgraph Net["Réseau Docker : exam-net"]
            REG[jhipster-registry<br/>:8761<br/>Eureka + Spring Cloud Config]

            GW_C[gateway<br/>container :8080]
            EX_C[examservice<br/>container :8081]
            AI_C[aiservice<br/>container :8082]

            DB1[(postgres-gateway<br/>:5432)]
            DB2[(postgres-exam<br/>:5432)]
            DB3[(postgres-ai<br/>:5432)]
        end
    end

    Client[Client externe<br/>HTTPS] -->|:8080| GW_C

    GW_C -.s'enregistre.-> REG
    EX_C -.s'enregistre.-> REG
    AI_C -.s'enregistre.-> REG

    GW_C --> DB1
    EX_C --> DB2
    AI_C --> DB3

    AI_C -->|HTTPS| EXT[LLM API<br/>]
```

Schéma **_Database per Service_** : chaque microservice possède sa propre base de données. Conséquence : couplage faible, mais transactions distribuées impossibles.

### 2.5 Vue des scénarios (+1)

Exemple avec 3 use case.

#### UC1 - Création d'un test

```mermaid
graph LR
    A([Enseignant]) -->|login| B[Gateway]
    B -->|crée Test| C[examservice]
    A -->|ajoute Questions manuelles ou IA| C
    A -->|publie| C
    C -->|test publié| D([Étudiants])
```

#### UC2 - Passage d'un test

```mermaid
graph LR
    A([Étudiant]) -->|login| B[Gateway]
    B -->|liste Tests publiés| C[examservice]
    A -->|démarre Submission| C
    A -->|envoie Answers| C
    C -->|calcule score| A
```

#### UC3 - Génération IA de questions

```mermaid
graph LR
    A([Enseignant]) -->|POST /ai/generate?topic=BD| B[Gateway]
    B --> C[ai-service]
    C -->|prompt| D[LLM API]
    D -->|JSON questions| C
    C -->|retourne| A
    A -->|sélectionne et persiste| E[examservice]
```

---

## 3. Exercice 2 - Justifications

### 3.1 Choix technologiques

| Choix                       | Pourquoi                                                                                                                                          |
| --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| **JHipster 8**              | Génère 80 % du code microservices (sécurité, registry, monitoring, Docker) en une commande. Ecosystème/communauté.                                |
| **Spring Boot 3 / Java 17** | JVM, performances natives possibles.                                                                                                              |
| **Spring Cloud Gateway**    | Reactive -> mieux qu'un gateway servlet.                                                                                                          |
| **Eureka**                  | Service registry mature, intégration native Spring Cloud, dashboard inclus.                                                                       |
| **JWT (HS512)**             | Stateless -> pas de sticky sessions -> scalabilité horizontale triviale. Signé côté gateway, vérifié par chaque microservice avec le même secret. |
| **PostgreSQL**              | SQL ACID, JSONB pour les champs semi-structurés, open-source, populaire.                                                                          |
| **MapStruct + Liquibase**   | DTOs sans code répétitif, migrations DB versionnées.                                                                                              |
| **Docker Compose (dev)**    | Reproductible localement. Transposable à K8s via `jhipster k8s`.                                                                                  |

### 3.2 Contraintes non fonctionnelles

| Contrainte         | Comment elle est adressée                                                                                                                                                                               |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Scalabilité**    | Microservices indépendants. Stateless par JWT.                                                                                                                                                          |
| **Sécurité**       | JWT signé, HTTPS en prod, rôles `ROLE_ADMIN` / `ROLE_TEACHER` / `ROLE_STUDENT` (à ajouter aux 2 rôles JHipster par défaut), validation Bean Validation côté entité. Clé API jamais exposée côté client. |
| **Performance**    | Pagination obligatoire, cache L2, appel IA mis en cache.                                                                                                                                                |
| **Disponibilité**  | Registry et gateway peuvent être déployés en réplicas (HA). Healthchecks Spring Actuator. Retry et circuit-breaker.                                                                                     |
| **Observabilité**  | Spring Boot Actuator (`/management/health`, `/management/prometheus`), logs JSON, traces distribuées.                                                                                                   |
| **Maintenabilité** | JDL = source de vérité de l'infra.                                                                                                                                                                      |
| **Portabilité**    | Containers Docker, config externalisée via Spring Cloud Config (servi par le registry).                                                                                                                 |

### 3.3 Justification du modèle 4+1

Le 4+1 reste pertinent parce qu'il sépare les préoccupations :

- Sans la vue **logique**, un nouveau dévelopeur ne comprend pas ce que fait le système.
- Sans la vue **processus**, un Ops ne sait pas comment les services communiques entre-eux.
- Sans la vue **développement**, un développeur ne sait pas où ajouter une fonctionnalité.
- Sans la vue **physique**, le DevOps ne sait ni comment déployer ni où regarder en cas de bug.
- Les **scénarios** (+1) permettent de vérifier la cohérence des 4 autres vues .

Dans le contexte des microservices, la séparation processus/physique est particulièrement utile car la complexité ne réside plus dans une seule app mais dans les interactions aussi et dans le déploiement.

### 3.4 Interactions entre microservices

```mermaid
graph LR
    GW[gateway] -->|routes /services/examservice/**| EX[examservice]
    GW -->|routes /services/aiservice/**| AI[aiservice]
    EX -.optionnel: Feign.-> AI
    GW -.discovery.-> REG[(Eureka)]
    EX -.discovery.-> REG
    AI -.discovery.-> REG
    AI -->|REST HTTPS| LLM[LLM API]
```

| Type d'interaction                     | Mécanisme                                                                                                                       |
| -------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| Client externe -> microservice         | **Spring Cloud Gateway** route `/services/{name}/**` ; le JWT est validé et propagé.                                            |
| Microservice -> microservice (interne) | **OpenFeign** (déclaratif) sur le nom logique enregistré dans Eureka (ex. `http://aiservice/api/ai/generate`). Pas d'IP en dur. |
| Service -> Registry                    | Heartbeat Eureka toutes les 30 s.                                                                                               |
| Service -> Config Server               | Pull de `application.yml` depuis le registry (Spring Cloud Config).                                                             |
| ai-service -> LLM                      | API REST synchrone sur `${llm.base-url}/chat/completions` (format OpenAI), configurable via `${llm.model}`.                     |

### 3.5 Stratégie d'intégration du module IA

**Deux options évaluées :**

| Option                            | Avantages                                       | Inconvénients                                                    | Verdict    |
| --------------------------------- | ----------------------------------------------- | ---------------------------------------------------------------- | ---------- |
| (A) API externe OpenAI-compatible | qualité, zéro infra, TTM rapide.                | coût à l'usage, dépendance réseau, données envoyées à des tiers. | **Retenu** |
| (B) Modèle local (Ollama)         | données locales, réduits (hardware uniquement). | qualité inférieure, GPUs, MLOps à gérer.                         | non        |

**Implémentation retenue** dans `ai-service` :

1. `AiQuestionGeneratorService` lit `OPENAI_API_KEY`, `LLM_BASE_URL` (défaut `https://aiapiv2.pekpik.com/v1`) et `LLM_MODEL` (défaut `gpt-5.5`) depuis la config Spring.
2. POST `${LLM_BASE_URL}/chat/completions` avec un prompt système qui force un formattage JSON :
   ```
   Tu es un générateur de QCM pédagogiques. Réponds STRICTEMENT en JSON :
   { "questions": [ { "statement": "...", "choices": [...], "correctIndex": 0 } ] }
   ```
3. Parsing du JSON -> mapping vers `GeneratedQuestion` -> persistance dans `aiservice` pour audit/historique.
4. Le résultat est renvoyé au gateway puis au client ; le prof choisit lesquelles persister dans `examservice`.

**Évolutions possibles** :

- Messages Queues (RabbitMQ) pour rendre l'appel asynchrone.
- Circuit-breaker (Resilience4j) si l'API LLM est indisponible -> basculer en local.
- Cache Redis : `topic -> questions générées` (TTL 24 h) pour réduire les coûts de l'API.

---

## 4. Exercice 3 - Implémentation JHipster

### 4.1 Arborescence générée

```
exam-online-app/
├── app.jdl                       <- source de vérité
├── gateway/                      <- Spring Cloud Gateway + Spring Security + JWT + gestion des users
│   ├── src/main/java/sn/uam/exam/gateway/
│   ├── src/main/resources/config/application.yml
│   └── pom.xml
├── examservice/                  <- Microservice métier (Test, Question, Submission…)
│   ├── src/main/java/sn/uam/exam/examservice/
│   │   ├── domain/               <- entités JPA générées depuis le JDL
│   │   ├── repository/
│   │   ├── service/
│   │   └── web/rest/
│   └── pom.xml
├── aiservice/                    <- Microservice IA (génération de questions)
│   ├── src/main/java/sn/uam/exam/aiservice/
│   │   ├── service/AiQuestionGeneratorService.java   <- logique personnalié
│   │   └── web/rest/AiResource.java
│   └── pom.xml
└── docker-compose/
    ├── docker-compose.yml        <- orchestration (registry + 3 DBs + 3 apps)
    └── jhipster-registry.yml
```

### 4.2 Sécurité - flux JWT

1. Client -> `POST /api/authenticate {login, password}` au gateway.
2. Gateway valide via Spring Security, signe un JWT.
3. Client injecte `Authorization: Bearer TOKEN` à chaque requête.
4. Gateway le valide puis le propage au microservice cible.
5. Microservice revalide la signature avec le même secret.

### 4.3 Service discovery

- Chaque application déclare `eureka.client.service-url.defaultZone=http://admin:admin@jhipster-registry:8761/eureka`
- Au démarrage : enregistrement automatique sous son `spring.application.name`.
- La gateway construit dynamiquement ses routes : `/services/{name}/**` -> lookup Eureka -> load-balance entre instances (Spring Cloud LoadBalancer).

---

## Annexes

### A. Variables d'environnement à définir

| Variable                                             | Description                 | Défaut                          |
| ---------------------------------------------------- | --------------------------- | ------------------------------- |
| `OPENAI_API_KEY`                                     | Clé d'API LLM (type OpenAI) |
| `LLM_BASE_URL`                                       | Base URL de l'API LLM       | `https://aiapiv2.pekpik.com/v1` |
| `LLM_MODEL`                                          | Nom du modèle               | `gpt-5.5`                       |
| `SPRING_PROFILES_ACTIVE`                             | `dev` ou `prod`             | `dev`                           |
| `JHIPSTER_SECURITY_AUTHENTICATION_JWT_BASE64_SECRET` | Secret JWT partagé          | généré par JHipster             |

### B. Endpoints clés

| Méthode | URL                                                   | Description                    |
| ------- | ----------------------------------------------------- | ------------------------------ |
| `POST`  | `/api/authenticate`                                   | Auth (gateway) -> retourne JWT |
| `GET`   | `/api/account`                                        | Profil courant                 |
| `POST`  | `/services/examservice/api/tests`                     | Créer un test                  |
| `GET`   | `/services/examservice/api/tests`                     | Lister les tests               |
| `POST`  | `/services/aiservice/api/ai/generate?topic=X&count=3` | Générer des questions par IA   |
| `GET`   | `http://localhost:8761`                               | Eureka dashboard               |

![Instance UP](img_instance_up.png)

![Instance Logs](img_instance_log.png)
