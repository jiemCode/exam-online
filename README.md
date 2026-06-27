# Exam Online - Plateforme d'évaluation

Application JHipster microservices : gateway + service examens + service IA.

## Pré-requis

- Java 17+
- Node 20+
- Docker + Docker Compose v2

## Installation

```bash
npm install -g generator-jhipster@latest
```

## Génération du projet JDL

```bash
cd exam-online-app
jhipster jdl app.jdl
```

Cette commande génère :

- `gateway/` - Spring Cloud Gateway + Spring Security JWT + gestion utilisateurs
- `examservice/` - microservice Tests/Questions/Submissions
- `aiservice/` - microservice de génération IA
- `docker-compose/` - orchestration Docker

## Lancement

### 1. Démarrage de l'infrastructure (registry + bases)

```bash
cd exam-online-app/docker-compose
docker compose up -d jhipster-registry gateway-postgresql examservice-postgresql aiservice-postgresql
```

L'Eureka dashboard est dispo sur http://localhost:8761.

### 2. Démarrage des 3 applications

```bash
# gateway
cd exam-online-app/gateway && ./mvnw
```

```bash
# examservice
cd exam-online-app/examservice && ./mvnw
```

```bash
# aiservice
cd exam-online-app/aiservice
export OPENAI_API_KEY=""
export LLM_BASE_URL="https://aiapiv2.pekpik.com/v1"
export LLM_MODEL="gpt-5.5"
./mvnw
```

> Voir [https://github.com/alistaitsacle/free-llm-api-keys](https://github.com/alistaitsacle/free-llm-api-keys) pour les clé API LLM

### 3. Vérifier l'enregistrement Eureka

```bash
curl -u admin:admin http://localhost:8761/eureka/apps | grep -E "<name>"
```

La sortie doit montrer `GATEWAY`, `EXAMSERVICE` et `AISERVICE`.

## Utilisation (cURL)

### Authentification

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/authenticate \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin","rememberMe":false}' \
  | jq -r '.id_token')
echo "$TOKEN"
```

### Créer un test

```bash
curl -X POST http://localhost:8080/services/examservice/api/tests \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{
        "title": "Évaluation réseaux - chapitre 1",
        "description": "Modèle OSI et TCP/IP",
        "durationMinutes": 45,
        "published": false
      }'
```

### Générer des questions par IA

```bash
curl -X POST "http://localhost:8080/services/aiservice/api/ai/generate?topic=bases%20de%20donn%C3%A9es&count=3" \
  -H "Authorization: Bearer $TOKEN"
```

Réponse (extrait) :

```json
{
  "topic": "bases de données",
  "source": "gpt-5.5",
  "questions": [
    {
      "statement": "Quelle propriété ACID garantit qu'une transaction est tout-ou-rien ?",
      "choices": ["Atomicité", "Cohérence", "Isolation", "Durabilité"],
      "correctIndex": 0
    }
  ]
}
```

## Architecture

```
Client -> :8080 gateway (JWT)
            ├─-> :8081 examservice -> postgres-exam
            └─-> :8082 aiservice  -> postgres-ai -> LLM API (OpenAI-compatible)
        ↓ découverte
    :8761 jhipster-registry (Eureka)
```
