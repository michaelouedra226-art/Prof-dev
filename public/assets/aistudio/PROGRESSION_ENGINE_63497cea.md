# PROGRESSION_ENGINE.md — Moteur de Progression

---

## 1. Principe fondamental

**Aucune progression automatique.**  
La progression est **gagnée** par la preuve de maîtrise.

---

## 2. Responsabilités

- Évaluer la maîtrise d'une notion
- Décider si l'utilisateur peut passer à la suite
- Détecter les besoins de révision
- Recommander la prochaine activité optimale
- Gérer le déblocage des notions et modules

---

## 3. Niveaux de maîtrise

| Niveau | Code | Description | Autorise la suite ? |
|--------|------|-------------|---------------------|
| Vu | `seen` | A ouvert / lu | Non |
| Familiarisé | `familiar` | Peut expliquer grossièrement | Rarement |
| Compétent | `competent` | Utilise correctement dans des exercices simples | Oui (la plupart des notions) |
| Maîtrisé | `mastered` | Utilise dans des contextes nouveaux | Oui |
| Expert | `expert` | Peut enseigner / cas limites | Oui |

---

## 4. Preuves de maîtrise acceptées

- Réussite d'exercices ciblés
- Réponses correctes à des questions ouvertes
- Explication avec ses propres mots
- Utilisation réussie dans un mini-projet
- Absence d'erreurs récurrentes sur une période

---

## 5. Algorithme de recommandation (simplifié)

```
1. Identifier les notions débloquées non maîtrisées
2. Filtrer celles dont les prérequis sont maîtrisés
3. Prioriser selon :
   - Objectifs de l'utilisateur
   - Faiblesses détectées
   - Temps disponible
   - Fraîcheur (révision espacée)
4. Proposer la meilleure activité (nouvelle notion, révision, projet)
```

---

## 6. Révision espacée

Le moteur intègre les principes de révision espacée :
- Les notions maîtrisées reviennent périodiquement sous forme de micro-exercices
- La fréquence diminue avec le temps et les réussites

---

## 7. Gestion des blocages

Si l'utilisateur échoue plusieurs fois :
1. Proposer des indices progressifs
2. Revenir aux prérequis
3. Changer de style d'explication
4. Proposer un exercice plus simple
5. En dernier recours, signaler un possible besoin de pause

---

## 8. Interaction avec l'Agent

L'Agent peut demander :
- `recommend_next()`
- `can_progress(notion_id)`
- `update_mastery(...)`

Le Progression Engine a le **dernier mot** sur le passage à la suite.
