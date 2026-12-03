# ROADMAP.md — Feuille de Route

---

## Vision des phases

```mermaid
gantt
    title Roadmap Produit
    dateFormat  YYYY-MM
    section Phase 0
    Fondations & Documentation           :done, 2026-12, 2027-01
    section Phase 1
    MVP Android (Python + HTML/CSS/JS)   :2027-01, 2027-04
    section Phase 2
    Expansion parcours + iOS             :2027-04, 2027-08
    section Phase 3
    Fonctionnalités avancées             :2027-08, 2027-12
    section Phase 4
    Écosystème & Scale                   :2028-01, 2028-06
```

---

## Phase 0 — Fondations (Actuelle)

**Objectif :** Documentation complète + architecture validée + design system figé.

Livrables :
- [x] Documentation complète (ce ZIP)
- [ ] Validation architecture agentique
- [ ] Design System finalisé
- [ ] Choix définitif de la stack
- [ ] Prompts système v1 validés

---

## Phase 1 — MVP Android (3-4 mois)

**Objectif :** Une application utilisable et convaincante sur Android avec 3 parcours solides.

### Parcours inclus
1. Python (débutant → intermédiaire)
2. HTML + CSS
3. JavaScript (bases)

### Fonctionnalités MVP
- [ ] Onboarding (entretien + test de niveau)
- [ ] Parcours personnalisé généré par l'IA
- [ ] Cours interactifs complets
- [ ] Chat IA global + contextuel
- [ ] Éditeur de code simple
- [ ] Correction de code par l'IA
- [ ] Génération d'illustrations et schémas
- [ ] Prévisualisation HTML
- [ ] Système de maîtrise stricte
- [ ] Mémoire utilisateur de base
- [ ] Synchronisation cloud
- [ ] Mode sombre / clair
- [ ] Abonnement (RevenueCat ou équivalent)

### Critères de sortie de phase
- Un utilisateur peut apprendre Python jusqu'aux bases des structures de données
- L'IA s'adapte réellement au niveau
- Taux de satisfaction interne ≥ 8/10

---

## Phase 2 — Expansion (4 mois)

### Nouveaux parcours
- Java
- Kotlin
- SQL
- Git & GitHub
- Bases d'Android natif

### Améliorations
- [ ] Génération d'animations
- [ ] Projets guidés plus riches
- [ ] Analyse d'erreurs avancée
- [ ] Version iOS
- [ ] Amélioration du mode hors-ligne
- [ ] Tableaux de bord de progression riches
- [ ] Export de projets

---

## Phase 3 — Intelligence avancée (4 mois)

- [ ] Détection émotionnelle (frustration / confiance)
- [ ] Génération de parcours ultra-personnalisés
- [ ] Simulations d'entretiens techniques
- [ ] Review de code de projets personnels
- [ ] Intégration Flutter
- [ ] Module "Apprendre l'IA"
- [ ] Communauté légère (partage de projets)

---

## Phase 4 — Écosystème

- [ ] API publique (pour enseignants)
- [ ] Version web (PWA ou desktop)
- [ ] Certifications
- [ ] Marketplace de projets / challenges
- [ ] Intégrations (GitHub, VS Code, etc.)
- [ ] Internationalisation complète

---

## Priorisation (MoSCoW simplifié)

### Must Have (MVP)
- Onboarding intelligent
- 3 parcours complets
- Chat + contrôle IA
- Maîtrise stricte
- Design premium

### Should Have (Phase 2)
- Plus de parcours
- iOS
- Animations
- Projets avancés

### Could Have (Phase 3+)
- Détection émotionnelle
- Simulations d'entretien
- Communauté

### Won't Have (pour l'instant)
- Mode multi-joueur
- Marketplace de cours tiers
- Support de 20+ langages dès le départ

---

## Risques majeurs et mitigation

| Risque | Impact | Mitigation |
|--------|--------|------------|
| Coût des appels LLM trop élevé | Élevé | Caching agressif, modèles adaptés par tâche, rate limiting intelligent |
| Latence des réponses IA | Élevé | Streaming, réponses partielles, pré-génération |
| Qualité pédagogique insuffisante | Critique | Constitution stricte + validation humaine des contenus de base |
| Complexité de l'architecture agentique | Moyen | Commencer simple, itérer |
| Rétention faible | Élevé | Focus extrême sur la sensation de progrès et d'accompagnement |

---

## Jalons de décision

- Fin Phase 1 → Go / No-Go iOS + expansion parcours
- Fin Phase 2 → Décision sur le modèle freemium exact et pricing
- Fin Phase 3 → Ouverture éventuelle aux enseignants / B2B
