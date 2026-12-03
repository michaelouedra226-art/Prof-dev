# AI_MEMORY.md — Système de Mémoire de l'IA (Détaillé)

---

## 1. Vue d'ensemble des mémoires

```mermaid
graph TB
    subgraph "Mémoires Volatiles"
        SM[Session Memory]
        CM[Conversation Memory]
    end

    subgraph "Mémoires Persistantes"
        UM[User Memory]
        PM[Progression Memory]
        EM[Error Memory]
        AM[Application Memory]
    end

    SM --> Agent
    CM --> Agent
    UM --> Agent
    PM --> Agent
    EM --> Agent
    AM --> Agent
```

---

## 2. Détail par type de mémoire

### 2.1 Conversation Memory
- **Contenu :** Messages de la conversation en cours
- **Durée :** Session + quelques heures
- **Usage :** Continuité du dialogue, références aux messages précédents
- **Limite :** Fenêtre glissante + résumé automatique

### 2.2 Session Memory
- **Contenu :** État de l'écran, notion ouverte, exercices en cours, variables temporaires
- **Durée :** Jusqu'à fermeture de l'app ou timeout
- **Usage :** Reprise exacte, Smart UI

### 2.3 User Memory (Long terme)
- **Contenu :** Profil d'apprentissage, préférences, objectifs, style, forces/faiblesses
- **Durée :** Permanente (jusqu'à suppression compte)
- **Usage :** Personnalisation profonde de toutes les interactions

### 2.4 Progression Memory
- **Contenu :** Maîtrise par notion, historique de pratique, scores
- **Durée :** Permanente
- **Usage :** Decision Engine, recommandations, déblocages

### 2.5 Error Memory
- **Contenu :** Patterns d'erreurs récurrents, concepts fragiles
- **Durée :** Permanente (avec décroissance possible)
- **Usage :** Révision ciblée, adaptation des explications

### 2.6 Application Memory
- **Contenu :** Préférences d'UI, paramètres, état de synchronisation
- **Durée :** Permanente
- **Usage :** Confort et cohérence de l'expérience

### 2.7 Course / Notion Memory
- **Contenu :** Position exacte dans une notion, sections vues, exercices tentés
- **Durée :** Permanente
- **Usage :** Reprise précise

---

## 3. Quand utiliser chaque mémoire

| Situation | Mémoires prioritaires |
|-----------|-----------------------|
| Répondre à un message | Conversation + User + Error |
| Décider de la prochaine activité | Progression + User + Error |
| Adapter une explication | User + Error + Conversation |
| Reprendre après une pause | Session + Course + Progression |
| Générer un exercice | Progression + Error + User |
| Smart UI « je n'ai pas compris » | Conversation + Course + Error |

---

## 4. Compression et résumés

Pour rester dans les limites de tokens :
- Les anciennes conversations sont résumées
- Le profil utilisateur est injecté sous forme de résumé structuré
- Seules les erreurs pertinentes pour la notion en cours sont chargées

---

## 5. Droits de l'utilisateur

- Voir les données principales de son profil
- Corriger certaines préférences
- Demander la suppression de l'historique de chat
- Exporter ses données (RGPD)

---

## 6. Critères d'acceptation

- [ ] L'IA se souvient des préférences exprimées plusieurs sessions plus tôt
- [ ] L'IA ne redemande pas des informations déjà fournies
- [ ] Les erreurs récurrentes sont utilisées pour adapter les exercices
- [ ] La reprise après crash / fermeture est précise
- [ ] Aucune donnée sensible n'est loggée inutilement
