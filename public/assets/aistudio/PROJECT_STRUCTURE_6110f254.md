# PROJECT_STRUCTURE.md — Structure du Projet

---

## 1. Vue d'ensemble

Le projet est monorepo ou multi-repo selon les choix d'équipe.  
Structure recommandée (mobile + backend) :

```
/
├── apps/
│   ├── mobile/          # Application Android / Flutter / React Native
│   └── backend/         # API + Orchestrateur IA
├── packages/
│   ├── design-system/
│   ├── ui-components/
│   └── shared-types/
├── content/             # Contenus pédagogiques versionnés
├── docs/                # Cette documentation
├── prompts/             # Prompts versionnés
└── tools/               # Scripts utilitaires
```

---

## 2. Application Mobile

Organisation par features + core :

```
mobile/
├── core/
│   ├── network/
│   ├── database/
│   ├── auth/
│   └── theme/
├── features/
│   ├── onboarding/
│   ├── home/
│   ├── course/
│   ├── chat/
│   ├── editor/
│   ├── projects/
│   └── profile/
└── shared/
```

---

## 3. Backend

```
backend/
├── api/
├── agent/
│   ├── orchestrator/
│   ├── tools/
│   └── prompts/
├── learning/
├── progression/
├── memory/
└── content/
```
