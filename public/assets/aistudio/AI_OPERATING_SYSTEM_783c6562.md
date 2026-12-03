# AI_OPERATING_SYSTEM.md — L'IA comme Système d'Exploitation

> **Principe fondateur :** L'IA n'est pas une fonctionnalité de l'application.  
> L'IA **est** le système d'exploitation de l'application.

---

## 1. Définition

Dans cette application, l'Intelligence Artificielle occupe le rôle que le kernel + le shell + le gestionnaire de fenêtres occupent dans un système d'exploitation classique.

L'utilisateur n'interagit pas avec une interface statique.  
Il interagit avec un **système vivant** piloté en temps réel par l'Agent.

```mermaid
graph TB
    subgraph "Couche Utilisateur"
        U[Utilisateur]
    end

    subgraph "Couche Présentation (Render Engine)"
        RE[Render Engine]
        UI[Composants Dynamiques]
    end

    subgraph "Couche Système (AI OS)"
        ORCH[Orchestrateur]
        AGENT[Agent Principal]
        DE[Decision Engine]
        MEM[Memory System]
        TOOLS[Tool Registry]
    end

    subgraph "Couche Ressources"
        CONTENT[Contenus Pédagogiques]
        DB[(Base de données)]
        SANDBOX[Sandbox Code]
        VISUAL[Visual Generation]
    end

    U --> RE
    RE --> ORCH
    ORCH --> AGENT
    AGENT --> DE
    AGENT --> MEM
    AGENT --> TOOLS
    TOOLS --> CONTENT
    TOOLS --> DB
    TOOLS --> SANDBOX
    TOOLS --> VISUAL
    TOOLS --> RE
```

---

## 2. Ce que l'IA contrôle réellement

| Domaine | Niveau de contrôle | Exemple concret |
|---------|--------------------|-----------------|
| Navigation | Total | L'IA peut ouvrir n'importe quel écran ou notion |
| Contenu affiché | Total | L'IA décide quels composants sont rendus |
| Progression | Total | L'IA décide quand débloquer et quand bloquer |
| Interface | Très élevé | L'IA peut masquer/afficher/réorganiser des éléments |
| Exercices & Quiz | Total | Création à la volée |
| Visuels | Total | Génération d'images, schémas, animations |
| Éditeur de code | Total | Ouverture, pré-remplissage, correction |
| Mémoire | Total | Lecture et écriture du profil utilisateur |
| Paramètres | Partiel | Peut suggérer ou appliquer certains réglages |
| Notifications | Élevé | Peut programmer des rappels intelligents |

---

## 3. Conséquences architecturales

### 3.1 L'UI est un client de l'IA
L'interface mobile n'est **pas** une application classique avec des écrans figés.  
C'est un **client de rendu** qui interprète les instructions de l'IA.

### 3.2 État de vérité unique
L'état de vérité de l'application réside dans :
1. La mémoire de l'IA (User Model + Session)
2. La base de données de progression
3. Les décisions du Decision Engine

L'UI reflète cet état. Elle ne le possède pas.

### 3.3 Pas de "pages" statiques
Les écrans sont des **compositions dynamiques** générées ou orchestrées par l'IA via le Render Engine.

---

## 4. Boucle de contrôle principale

```mermaid
sequenceDiagram
    participant U as Utilisateur
    participant RE as Render Engine
    participant OS as AI Operating System
    participant DE as Decision Engine
    participant Tools as Tools

    U->>RE: Action / Message
    RE->>OS: Événement + Contexte UI actuel
    OS->>DE: Demande de décision
    DE->>OS: Plan d'actions
    OS->>Tools: Exécution des outils nécessaires
    Tools-->>OS: Résultats
    OS->>RE: Instructions de rendu (composants + contenu)
    RE->>U: Nouvelle UI + Feedback
```

---

## 5. Règles non négociables de l'AI OS

1. **L'IA a toujours le dernier mot pédagogique**  
   Même si l'utilisateur demande à avancer, le Progression Engine + Decision Engine peuvent refuser.

2. **Toute action visible passe par un outil**  
   Aucune modification d'UI ou de progression ne se fait "en dur" dans le code client sans passer par l'Agent.

3. **L'utilisateur ne voit jamais les mécanismes**  
   Pas de logs d'outils, pas de "function calling visible", pas de JSON.

4. **Le système doit rester prévisible et sûr**  
   Malgré le pouvoir de l'IA, des garde-fous stricts (pédagogie, sécurité, performance) s'appliquent.

5. **Dégradation gracieuse**  
   Si l'IA est indisponible, l'application doit pouvoir afficher le dernier état connu et proposer un mode dégradé limité.

---

## 6. Différence avec les applications classiques

| Aspect | Application classique | Cette application (AI OS) |
|--------|-----------------------|---------------------------|
| Qui décide du prochain écran ? | Le code + navigation | L'IA |
| Qui décide du contenu d'un écran ? | Le développeur (XML/Compose) | L'IA + Render Engine |
| Qui décide si l'utilisateur peut avancer ? | Règles codées en dur | Decision Engine + Maîtrise |
| Qui crée les exercices ? | Contenu pré-écrit | L'IA à la volée |
| Qui s'adapte au niveau ? | Quelques if/else | Mémoire + Decision Engine continus |

---

## 7. Implications pour Google AI Studio

Quand tu génères du code :

- Ne crée **jamais** de navigation rigide du type `Navigator.push(CourseScreen(id: 7))` comme seul moyen d'avancer.
- Toute navigation pédagogique importante doit pouvoir être déclenchée par un outil de l'IA.
- Les écrans doivent être capables de recevoir des **instructions de composition** du Render Engine.
- L'état global doit être synchronisé avec le backend / l'Agent.

---

## 8. Critères d'acceptation

- [ ] L'IA peut ouvrir n'importe quelle notion sans que l'utilisateur passe par un menu
- [ ] L'IA peut injecter un composant (schéma, quiz, éditeur) dans l'écran actuel
- [ ] L'IA peut empêcher la progression si la maîtrise n'est pas prouvée
- [ ] Aucun écran pédagogique critique n'est entièrement statique
- [ ] Le client mobile se comporte comme un terminal intelligent de l'AI OS
