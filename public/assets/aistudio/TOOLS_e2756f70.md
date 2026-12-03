# TOOLS.md — Outils Disponibles pour l'IA

---

## 1. Philosophie des outils

Les outils permettent à l'IA d'**agir** sur l'application et de créer du contenu, tout en restant invisible pour l'utilisateur.

L'utilisateur voit le résultat, jamais l'appel d'outil.

---

## 2. Catalogue des outils

### 2.1 Navigation & Interface

| Outil | Description | Paramètres principaux |
|-------|-------------|-----------------------|
| `open_notion` | Ouvre une notion / leçon | `notion_id`, `section?` |
| `open_course` | Ouvre un parcours | `course_id` |
| `open_project` | Ouvre un projet guidé | `project_id` |
| `open_code_editor` | Ouvre l'éditeur de code | `language`, `initial_code?`, `instructions?` |
| `open_preview` | Affiche une prévisualisation HTML/CSS/JS | `html`, `css?`, `js?` |
| `show_quiz` | Affiche un quiz | `questions[]` |
| `show_exercise` | Affiche un exercice | `statement`, `starter_code?`, `language` |
| `navigate_to` | Navigue vers un écran | `screen`, `params?` |
| `show_bottom_sheet` | Affiche une bottom sheet | `title`, `content` |
| `update_ui_state` | Modifie l'état d'un composant visible | `component_id`, `state` |

### 2.2 Génération de contenu pédagogique

| Outil | Description |
|-------|-------------|
| `generate_explanation` | Génère une explication adaptée |
| `generate_example` | Génère un exemple de code commenté |
| `generate_exercise` | Crée un exercice complet |
| `generate_quiz` | Crée un quiz de vérification |
| `generate_summary` | Crée un résumé de notion |
| `generate_common_mistakes` | Liste les erreurs fréquentes |
| `generate_best_practices` | Liste les bonnes pratiques |

### 2.3 Génération visuelle

| Outil | Description |
|-------|-------------|
| `generate_image` | Génère une illustration |
| `generate_diagram` | Génère un diagramme (flowchart, sequence, etc.) |
| `generate_animation_description` | Décrit une animation à jouer |
| `generate_html_visualization` | Crée une visualisation HTML interactive |

Voir `VISUAL_GENERATION.md` pour les détails.

### 2.4 Code & Analyse

| Outil | Description |
|-------|-------------|
| `analyze_code` | Analyse un code soumis |
| `correct_code` | Propose une version corrigée + explications |
| `execute_code` | Exécute du code dans un sandbox |
| `explain_code` | Explique un extrait de code ligne par ligne |
| `compare_codes` | Compare deux versions de code |

### 2.5 Progression & Mémoire

| Outil | Description |
|-------|-------------|
| `get_user_profile` | Récupère le profil complet |
| `update_mastery` | Met à jour le niveau de maîtrise d'une notion |
| `add_error_pattern` | Enregistre un pattern d'erreur |
| `set_current_objective` | Définit l'objectif en cours |
| `unlock_notion` | Débloque une notion |
| `recommend_next` | Demande la prochaine activité recommandée |
| `save_note` | Sauvegarde une note sur l'utilisateur |

### 2.6 Utilitaires

| Outil | Description |
|-------|-------------|
| `search_official_docs` | Recherche dans la documentation officielle |
| `get_notion_content` | Récupère le contenu structuré d'une notion |
| `log_interaction` | Log une interaction importante (analytics interne) |

---

## 3. Règles d'utilisation des outils

1. **Utiliser un outil seulement si nécessaire**
2. **Préférer les outils de vérification avant d'avancer**
3. **Toujours fournir un feedback utilisateur après un outil visible**
4. **Ne jamais exposer le nom de l'outil à l'utilisateur**
5. **Gérer les erreurs d'outils gracieusement**

---

## 4. Exemple de flux avec outils

**Utilisateur :** "Je n'ai pas compris les listes en Python"

1. L'IA appelle `get_user_profile` + historique des erreurs sur les listes
2. L'IA décide de générer un nouveau schéma → `generate_diagram`
3. L'IA ouvre un mini-exercice ciblé → `show_exercise`
4. Après réussite → `update_mastery`

L'utilisateur voit uniquement :
- Un nouveau schéma clair
- Un exercice
- Un message d'encouragement et d'explication
