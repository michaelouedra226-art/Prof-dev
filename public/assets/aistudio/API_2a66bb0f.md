# API.md — Spécification des APIs

---

## 1. Vue d'ensemble

L'application mobile communique avec un backend qui :
- Gère l'authentification
- Orchestre les appels à l'Agent
- Persiste la mémoire et la progression
- Sert les contenus pédagogiques
- Gère les abonnements

---

## 2. Endpoints principaux (exemples)

### Authentification
- `POST /auth/login`
- `POST /auth/refresh`
- `POST /auth/logout`

### Utilisateur & Profil
- `GET /me`
- `GET /me/learning-profile`
- `PATCH /me/learning-profile`

### Progression
- `GET /progress`
- `GET /progress/notions/{notion_id}`
- `POST /progress/mastery`

### Session d'apprentissage
- `POST /sessions`
- `POST /sessions/{id}/messages` (streaming)
- `GET /sessions/{id}`

### Contenus
- `GET /courses`
- `GET /courses/{id}/notions`
- `GET /notions/{id}`

### Projets
- `GET /projects`
- `POST /projects`
- `GET /projects/{id}`

---

## 3. Streaming

Les réponses de l'Agent sont streamées (SSE ou WebSocket) pour une expérience fluide.

---

## 4. Versioning

API versionnée (`/v1/...`).
