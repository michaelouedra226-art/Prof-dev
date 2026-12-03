# COURSE_STRUCTURE.md — Structure des Cours

---

## 1. Hiérarchie

```
Parcours (Course)
 └── Module
      └── Notion (unité atomique)
           └── Sections (Introduction, Théorie, etc.)
                └── Activités (Exemples, Exercices, Quiz...)
```

---

## 2. Définition d'une Notion

Une **Notion** est l'unité minimale de connaissance qui peut être maîtrisée indépendamment.

Exemples :
- `python.variables`
- `python.lists.basics`
- `javascript.closures`
- `sql.joins.inner`
- `git.branching`

### Métadonnées d'une Notion
- Identifiant unique
- Titre
- Description courte
- Prérequis (liste de notion_id)
- Difficulté estimée
- Temps estimé
- Tags
- Version du contenu

---

## 3. Structure interne obligatoire d'une Notion

| Section | Obligatoire | Description |
|---------|-------------|-------------|
| Introduction | Oui | Contexte et motivation |
| Théorie | Oui | Explication progressive |
| Exemples | Oui | Au moins 2-3 exemples variés |
| Démonstration | Recommandé | Code live ou animation |
| Exercices | Oui | Au moins 1 guidé + 1 autonome |
| Quiz | Oui | Vérification de compréhension |
| Erreurs fréquentes | Oui | Liste commentée |
| Bonnes pratiques | Oui | Recommandations |
| Résumé | Oui | Points clés |
| Révision | Optionnel | Activités de renforcement |

---

## 4. Parcours prévus (Phase 1 → 3)

### Phase 1 (MVP)
- Python (Fondamentaux → Structures de données de base)
- HTML
- CSS
- JavaScript (Fondamentaux)

### Phase 2
- Java (bases)
- Kotlin (bases)
- SQL
- Git & GitHub
- Android (bases)

### Phase 3+
- Flutter
- JavaScript avancé / TypeScript
- Python avancé
- Architecture & bonnes pratiques
- Introduction à l'IA / Prompt Engineering
- Préparation aux entretiens techniques

---

## 5. Règles de conception de contenu

1. **Une notion = un objectif d'apprentissage clair**
2. **Prérequis explicites et respectés**
3. **Progression du simple au complexe**
4. **Exemples ancrés dans la réalité**
5. **Exercices qui testent la compréhension, pas la mémoire**
6. **Toujours inclure les erreurs fréquentes**

---

## 6. Variantes de contenu

L'IA peut générer des **variantes** d'exemples et d'exercices à la volée, tout en restant fidèle aux objectifs de la notion.

Les contenus de base (théorie validée) restent stables et versionnés.

---

## 7. Exemple de Notion (Python - Variables)

```markdown
# python.variables

## Introduction
Pourquoi on a besoin de stocker des informations...

## Théorie
- Qu'est-ce qu'une variable
- Nommage
- Types de base
- Assignation

## Exemples
...

## Exercices
1. Créer et afficher des variables
2. Calculs simples avec variables
...

## Erreurs fréquentes
- Utiliser un nom réservé
- Oublier d'assigner avant d'utiliser
...
```
