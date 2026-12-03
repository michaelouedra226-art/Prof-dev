# AI_SYSTEM.md — Architecture Agentique

---

## 1. Vue d'ensemble

L'application est pilotée par une **architecture agentique**.

L'IA n'est pas un simple chatbot collé à des cours.  
C'est un **agent** qui possède :

- Une mémoire riche de l'utilisateur
- Un ensemble d'outils (tools)
- Une capacité de raisonnement et de planification
- Le pouvoir de modifier l'état de l'application
- Une constitution pédagogique stricte

```mermaid
graph TB
    User[Utilisateur] --> UI[Interface Mobile]
    UI --> Orchestrator[Orchestrateur]
    Orchestrator --> Agent[Agent Principal - Gemini]
    Agent --> Memory[Système de Mémoire]
    Agent --> Tools[Outils]
    Agent --> Pedagogy[Constitution Pédagogique]
    Tools --> UI
    Tools --> CodeExec[Exécution de code]
    Tools --> VisualGen[Génération visuelle]
    Tools --> ContentGen[Génération de contenu]
    Tools --> Progress[Moteur de progression]
    Memory --> Database[(Base de données)]
```

---

## 2. Composants principaux

### 2.1 Orchestrateur
- Point d'entrée de toutes les interactions
- Gère le contexte de la session
- Route vers le bon mode (cours, chat libre, exercice, projet...)
- Gère le streaming des réponses
- Applique les garde-fous

### 2.2 Agent Principal
- Modèle : Gemini (versions adaptées selon la tâche)
- Rôle : Raisonnement, décision, génération de contenu pédagogique
- Possède le system prompt complet (voir PROMPTS.md)
- Peut appeler des outils via function calling

### 2.3 Système de Mémoire
Voir `MEMORY_SYSTEM.md` et `USER_MODEL.md`.

Types de mémoire :
- Mémoire de session (court terme)
- Mémoire utilisateur (long terme)
- Mémoire de parcours (progression)
- Mémoire d'erreurs (patterns)

### 2.4 Outils (Tools)
Voir `TOOLS.md` et `FUNCTION_CALLING.md`.

Catégories principales :
- Navigation & UI
- Génération de contenu pédagogique
- Génération visuelle
- Exécution et analyse de code
- Gestion de la progression
- Mémoire

### 2.5 Moteurs spécialisés
- **Learning Engine** : structure et délivrance des notions
- **Progression Engine** : décision de passage / révision
- **Visual Generation Engine** : images, diagrammes, animations

---

## 3. Flux principal d'une interaction

```mermaid
sequenceDiagram
    participant U as Utilisateur
    participant UI as Interface
    participant O as Orchestrateur
    participant A as Agent
    participant M as Mémoire
    participant T as Outils

    U->>UI: Action / Message
    UI->>O: Événement + Contexte
    O->>M: Récupération contexte utilisateur
    M-->>O: Mémoire + État
    O->>A: Prompt enrichi + outils disponibles
    A->>A: Raisonnement
    alt Besoin d'outil
        A->>T: Appel d'outil
        T-->>A: Résultat
        A->>A: Intégration du résultat
    end
    A-->>O: Réponse + Actions éventuelles
    O->>UI: Mise à jour UI + Message
    UI->>U: Affichage
```

---

## 4. Modes de l'Agent

| Mode | Description | Outils prioritaires |
|------|-------------|---------------------|
| **Onboarding** | Entretien + test de niveau | Évaluation, création parcours |
| **Cours** | Délivrance d'une notion | Contenu, quiz, schémas, éditeur |
| **Exercice** | Pratique guidée | Correction, indices, validation |
| **Projet** | Projet guidé | Scaffolding, review, aide |
| **Chat libre** | Conversation ouverte | Tous |
| **Révision** | Retour sur notions faibles | Diagnostic, exercices ciblés |
| **Évaluation** | Test de maîtrise | Génération d'exercices, scoring |

---

## 5. Garde-fous (Safety & Quality)

L'Orchestrateur et le System Prompt imposent :

1. **Pas d'hallucination technique**  
   Si l'IA n'est pas certaine → elle le dit et s'appuie sur les ressources validées.

2. **Respect de la constitution pédagogique**  
   Voir `PEDAGOGY.md`.

3. **Pas de progression non maîtrisée**  
   Le Progression Engine a le dernier mot.

4. **Confidentialité**  
   Les données utilisateur ne sortent pas du périmètre autorisé.

5. **Contrôle des coûts**  
   Routing intelligent des modèles selon la complexité de la tâche.

---

## 6. Gestion du contexte

Le contexte envoyé à l'Agent contient toujours :

- Identité et niveau de l'utilisateur
- Objectifs actuels
- Notion / activité en cours
- Historique récent de la session
- Erreurs récentes pertinentes
- Préférences de style
- État émotionnel estimé (si disponible)

Le contexte est **compressé intelligemment** pour rester dans les limites de tokens tout en gardant l'essentiel.

---

## 7. Streaming & Expérience temps réel

- Les réponses textuelles sont streamées
- Les appels d'outils peuvent interrompre ou enrichir le stream
- L'UI affiche des états intermédiaires ("Je génère un schéma...", "Je vérifie ton code...")

---

## 8. Évolution de l'architecture

L'architecture est conçue pour évoluer vers :
- Multi-agents (ex: Agent Pédagogue + Agent Code Reviewer)
- Mémoire vectorielle plus sophistiquée
- Fine-tuning éventuel sur les interactions pédagogiques réussies
- Mode local / on-device pour certaines tâches simples

---

## 9. Décisions techniques figées

| Décision | Choix |
|----------|-------|
| Modèle principal | Gemini (family) |
| Tool Use | Function Calling natif |
| Orchestration | Backend dédié (pas uniquement client) |
| Mémoire long terme | Base de données + embeddings éventuels |
| Exécution de code | Sandbox sécurisée |
| Génération d'images | Modèle de génération d'images (Imagen ou équivalent) |
