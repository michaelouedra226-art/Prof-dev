# LEARNING_ENGINE.md — Moteur d'Apprentissage

---

## 1. Rôle

Le Learning Engine est responsable de la **délivrance intelligente** du contenu pédagogique et de l'orchestration des activités d'apprentissage au sein d'une notion.

Il travaille en étroite collaboration avec l'Agent et le Progression Engine.

---

## 2. Responsabilités

- Charger et structurer le contenu d'une notion
- Adapter la profondeur et le style selon le profil utilisateur
- Décider quand injecter un exercice, un quiz ou un schéma
- Gérer les boucles de pratique
- Fournir le contexte pédagogique à l'Agent

---

## 3. Cycle de vie d'une Notion

```mermaid
stateDiagram-v2
    [*] --> Introduction
    Introduction --> Theory
    Theory --> Examples
    Examples --> Practice
    Practice --> Verification
    Verification --> MasteryCheck
    MasteryCheck --> Completed: Maîtrisé
    MasteryCheck --> Practice: Pas encore
    Completed --> [*]
```

---

## 4. Adaptation dynamique

Le moteur peut :
- Raccourcir la théorie si l'utilisateur est à l'aise
- Ajouter des exemples supplémentaires en cas de difficulté
- Changer de style d'explication (analogie, visuel, pratique)
- Insérer des micro-révisions de prérequis

---

## 5. Intégration avec l'IA

L'Agent utilise le Learning Engine via des outils pour :
- Récupérer le contenu structuré
- Demander une variante d'exercice
- Savoir où en est l'utilisateur dans la notion
- Décider de la prochaine micro-activité

---

## 6. Gestion des interruptions

L'utilisateur peut quitter une notion à tout moment.  
Le moteur sauvegarde l'état précis (section + activités complétées) pour reprendre exactement au bon endroit.
