# DATABASE.md — Modèle de Données

---

## 1. Vue d'ensemble

La base de données stocke :
- Les utilisateurs et leur profil d'apprentissage
- La progression et la maîtrise
- L'historique des interactions importantes
- Les contenus pédagogiques structurés
- Les projets utilisateurs

---

## 2. Entités principales

### User
```sql
User {
  id: UUID
  email: String
  display_name: String
  created_at: DateTime
  last_active_at: DateTime
  subscription_status: Enum (free, trial, premium)
  preferred_language: String
  timezone: String
}
```

### UserLearningProfile
```sql
UserLearningProfile {
  user_id: UUID (PK)
  current_level_global: Enum
  learning_style: Enum (visual, practical, theoretical, mixed)
  preferred_pace: Enum (slow, medium, fast)
  daily_goal_minutes: Int
  goals: JSON
  strengths: JSON
  weaknesses: JSON
  emotional_notes: JSON
  onboarding_completed: Boolean
  last_assessment_at: DateTime
}
```

### Course / Path
```sql
Course {
  id: String (ex: "python", "javascript")
  title: String
  description: String
  language: String
  difficulty_range: String
  order_index: Int
  is_active: Boolean
}
```

### Notion
```sql
Notion {
  id: String (ex: "python.variables")
  course_id: String
  title: String
  description: String
  prerequisites: String[]
  estimated_minutes: Int
  order_index: Int
  content_version: Int
  difficulty: Enum
}
```

### UserNotionMastery
```sql
UserNotionMastery {
  user_id: UUID
  notion_id: String
  mastery_level: Enum (seen, familiar, competent, mastered, expert)
  last_practiced_at: DateTime
  success_count: Int
  error_count: Int
  evidence: JSON
  unlocked: Boolean
}
```

### ErrorPattern
```sql
ErrorPattern {
  id: UUID
  user_id: UUID
  notion_id: String
  error_type: String
  description: String
  frequency: Int
  last_occurred_at: DateTime
  resolved: Boolean
}
```

### InteractionLog (échantillonné)
```sql
InteractionLog {
  id: UUID
  user_id: UUID
  session_id: UUID
  type: Enum
  content_summary: String
  tools_used: String[]
  created_at: DateTime
}
```

### UserProject
```sql
UserProject {
  id: UUID
  user_id: UUID
  template_id: String?
  title: String
  description: String
  status: Enum (not_started, in_progress, completed, abandoned)
  code_snapshots: JSON
  ai_reviews: JSON
  created_at: DateTime
  updated_at: DateTime
}
```

### ContentResource
```sql
ContentResource {
  id: String
  notion_id: String
  type: Enum (theory, example, exercise, quiz, diagram...)
  content: JSON
  version: Int
  validated: Boolean
}
```

---

## 3. Relations clés

```mermaid
erDiagram
    User ||--|| UserLearningProfile : has
    User ||--o{ UserNotionMastery : progresses
    User ||--o{ ErrorPattern : has
    User ||--o{ UserProject : creates
    Course ||--o{ Notion : contains
    Notion ||--o{ UserNotionMastery : tracked_by
    Notion ||--o{ ContentResource : has
```

---

## 4. Index recommandés

- `UserNotionMastery (user_id, notion_id)` unique
- `UserNotionMastery (user_id, mastery_level)`
- `ErrorPattern (user_id, notion_id)`
- `InteractionLog (user_id, created_at)`
- `Notion (course_id, order_index)`

---

## 5. Considérations

- Les contenus pédagogiques peuvent être versionnés
- La maîtrise est le cœur du système de progression
- Les logs d'interaction sont échantillonnés pour des raisons de coût et de vie privée
- Les embeddings (si utilisés pour la mémoire sémantique) sont stockés séparément
