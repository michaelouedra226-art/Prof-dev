# APP_BIBLE.md — Source de Vérité Unique

> Ce document est la **Bible** du projet. En cas de conflit entre documents, celui-ci prévaut.

---

## 1. Identité du produit

| Élément | Valeur |
|---------|--------|
| **Nom de code** | Aether Tutor (temporaire) / à définir |
| **Positionnement** | Application mobile premium d'apprentissage de la programmation assistée par IA |
| **Catégorie** | Éducation / Productivité / Développement |
| **Plateforme cible** | Android (priorité) puis iOS |
| **Modèle économique** | Freemium premium (abonnement mensuel/annuel + essai) |
| **Différenciation clé** | L'IA est le professeur personnel qui contrôle toute l'expérience |

---

## 2. Promesse produit

> « Tu as un professeur personnel qui te connaît parfaitement, s'adapte à ton rythme, et ne te laisse jamais avancer tant que tu n'as pas vraiment compris. »

L'utilisateur ne "suit pas un cours".  
Il a une conversation continue avec un mentor expert qui orchestre chaque aspect de son apprentissage.

---

## 3. Principes non négociables

### 3.1 L'IA est le centre
- L'IA décide du prochain contenu.
- L'IA peut interrompre, créer, modifier, lancer des outils.
- L'utilisateur ne configure jamais manuellement un parcours complexe.
- Tous les écrans peuvent être influencés dynamiquement par l'IA.

### 3.2 Connaissance totale de l'utilisateur
L'IA dispose en permanence de :
- Niveau réel (évalué, pas déclaré)
- Historique complet des erreurs
- Préférences de style d'apprentissage
- Rythme et disponibilité
- Objectifs à court, moyen et long terme
- Projets en cours
- Points de blocage récurrents
- État émotionnel détecté (frustration, confiance, ennui)

### 3.3 Pédagogie stricte
L'IA **ne doit jamais** :
- Halluciner ou inventer une réponse technique
- Enseigner une mauvaise pratique
- Laisser passer une erreur sans correction
- Passer à la notion suivante si la précédente n'est pas maîtrisée
- Donner une réponse trop complexe sans vérification de compréhension

Ordre de priorité des sources de connaissance :
1. Ressources pédagogiques intégrées et validées
2. Documentation officielle des technologies
3. Connaissances générales du modèle (Gemini)

### 3.4 Expérience utilisateur invisible
L'utilisateur ne voit **jamais** :
- Les appels de fonctions
- Les outils internes
- Les prompts système
- Les décisions de routage de l'agent
- Les évaluations internes de son niveau

Il voit uniquement le résultat : un cours fluide, des exercices adaptés, des explications claires, des illustrations pertinentes.

---

## 4. Fonctionnalités cœur (Must-Have)

| Fonctionnalité | Description |
|----------------|-------------|
| Entretien initial + Test intelligent | Détermine le niveau réel et crée le parcours |
| Parcours personnalisé dynamique | Adapté en temps réel |
| Cours interactifs complets | Introduction → Théorie → Exemples → Démos → Exercices → Quiz → Projets → Erreurs fréquentes → Bonnes pratiques → Résumé |
| Chat IA omniprésent | Disponible depuis n'importe où |
| Génération visuelle | Images, schémas, diagrammes, animations, prévisualisations HTML |
| Éditeur de code intégré | Avec correction en temps réel par l'IA |
| Projets guidés | De la conception à la réalisation |
| Mémoire long terme | L'IA se souvient de tout |
| Multi-parcours | HTML, CSS, JS, Python, Java, Kotlin, SQL, Git, Android, Flutter, IA, etc. |

---

## 5. Ce que l'application n'est PAS

- Un clone de Mimo, SoloLearn, ou Codecademy
- Une simple liste de leçons linéaires
- Un chatbot générique avec des cours collés à côté
- Une application où l'utilisateur choisit manuellement "Chapitre 7 - Les listes"
- Un outil qui laisse l'utilisateur avancer s'il n'a pas compris

---

## 6. Métriques de succès

### Produit
- Taux de rétention J7 / J30
- Temps moyen de session
- Taux de complétion des notions (maîtrise réelle, pas juste "vu")
- Nombre moyen d'interactions IA par session
- Score de satisfaction (NPS)

### Pédagogie
- Réduction du taux d'erreurs sur notions déjà vues
- Temps moyen pour maîtriser une notion
- Taux de réussite aux projets finaux

---

## 7. Contraintes techniques majeures

- Application mobile native ou cross-platform performante
- Latence des réponses IA la plus faible possible
- Mode hors-ligne partiel (contenu déjà téléchargé + mémoire locale)
- Confidentialité maximale des données d'apprentissage
- Coût des appels LLM maîtrisé (caching, routing intelligent, modèles adaptés)

---

## 8. Glossaire interne

| Terme | Définition |
|-------|------------|
| **Notion** | Unité atomique de connaissance (ex: "variables en Python") |
| **Maîtrise** | État où l'utilisateur a prouvé sa compréhension (pas seulement vu) |
| **Parcours** | Séquence ordonnée de notions pour une technologie |
| **Session** | Période continue d'utilisation |
| **Intervention IA** | Action proactive de l'IA (question, exercice, schéma...) |
| **Mémoire** | Ensemble des données connues sur l'utilisateur |
| **Outil** | Capacité callable par l'IA (générer image, ouvrir éditeur, etc.) |
| **Constitution pédagogique** | Ensemble de règles strictes que l'IA doit respecter |

---

## 9. Décisions d'architecture figées

1. Architecture **agentique** (Agent + Tools + Memory + Orchestrator)
2. L'IA a le pouvoir de modifier l'UI (via function calling)
3. Progression **stricte par maîtrise** (pas de "skip")
4. Design System **minimaliste premium** (blanc + orange)
5. Priorité Android, puis iOS
6. Backend nécessaire pour synchronisation, mémoire long terme et génération

---

**Ce document doit être lu et accepté par toute personne travaillant sur le projet.**
