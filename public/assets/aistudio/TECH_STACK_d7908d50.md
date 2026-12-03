# TECH_STACK.md — Stack Technique

---

## 1. Mobile

**Option recommandée :** Flutter ou Kotlin Multiplatform / Jetpack Compose (Android first).

Alternatives acceptables :
- React Native + Expo
- Native Android (Kotlin) + Native iOS plus tard

### Critères de choix
- Performance de l'éditeur de code
- Facilité d'animations fluides
- Écosystème de composants
- Temps de développement

---

## 2. Backend

- **Runtime :** Node.js (NestJS / Fastify) ou Python (FastAPI)
- **Base de données :** PostgreSQL
- **Cache :** Redis
- **Vector store (optionnel) :** pgvector ou service dédié
- **Queue :** Pour les tâches longues (génération, etc.)

---

## 3. IA

- **Modèle principal :** Gemini (Google)
- **Function Calling :** Natif Gemini
- **Génération d'images :** Imagen ou équivalent
- **Orchestration :** Backend custom

---

## 4. Infrastructure

- Cloud : Google Cloud / AWS / Railway / Fly.io
- CI/CD : GitHub Actions
- Monitoring : Sentry + logs structurés
- Analytics : PostHog / Mixpanel (privacy-friendly)

---

## 5. Autres

- Authentification : Firebase Auth / Supabase / custom
- Abonnements : RevenueCat
- Feature flags : LaunchDarkly ou équivalent open-source
