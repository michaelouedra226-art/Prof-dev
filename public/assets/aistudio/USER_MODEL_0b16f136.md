# USER_MODEL.md — Modèle Utilisateur

---

## 1. Objectif

Le User Model est la représentation interne complète de l'utilisateur que l'IA utilise pour personnaliser toute l'expérience.

---

## 2. Composantes

### 2.1 Identité & Préférences
- Nom / prénom
- Langue
- Fuseau horaire
- Style d'apprentissage préféré
- Rythme préféré
- Objectifs (court / moyen / long terme)
- Disponibilité déclarée

### 2.2 Niveau & Compétences
- Niveau global estimé
- Maîtrise par notion
- Forces identifiées
- Faiblesses identifiées
- Technologies déjà connues

### 2.3 Historique d'apprentissage
- Notions travaillées
- Temps passé
- Exercices réussis / échoués
- Patterns d'erreurs récurrents
- Projets réalisés

### 2.4 État émotionnel & comportemental
- Signaux de frustration
- Signaux de confiance
- Taux d'abandon de session
- Moments de la journée les plus productifs

### 2.5 Mémoire conversationnelle
- Préférences exprimées ("je préfère les exemples concrets")
- Analogies qui ont bien fonctionné
- Sujets qui intéressent particulièrement l'utilisateur

---

## 3. Mise à jour du modèle

Le modèle est mis à jour :
- Après chaque session significative
- Après chaque évaluation de maîtrise
- Quand l'utilisateur exprime explicitement une préférence
- Quand un pattern d'erreur est détecté

---

## 4. Utilisation par l'IA

À chaque interaction, l'Agent reçoit un **résumé intelligent** du User Model (pas tout le dump brut) afin de rester dans les limites de contexte tout en restant pertinent.
