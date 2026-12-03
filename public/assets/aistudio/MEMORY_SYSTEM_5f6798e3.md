# MEMORY_SYSTEM.md — Système de Mémoire

---

## 1. Types de mémoire

| Type | Durée | Contenu | Stockage |
|------|-------|---------|----------|
| **Session** | Courte | Contexte de la conversation en cours | Mémoire volatile + cache |
| **Utilisateur** | Longue | Profil, préférences, historique | Base de données |
| **Parcours** | Longue | Maîtrise, progression | Base de données |
| **Erreurs** | Longue | Patterns d'erreurs | Base de données |
| **Sémantique** | Longue | Embeddings d'interactions importantes | Vector store (optionnel) |

---

## 2. Principes

1. **L'IA doit avoir l'impression de se souvenir de tout**
2. La mémoire est utilisée pour personnaliser, pas pour surveiller
3. L'utilisateur peut demander à voir ou effacer certaines données
4. Les données sensibles sont minimisées

---

## 3. Compression de contexte

Avant chaque appel au modèle, le système construit un **contexte optimisé** contenant :
- Résumé du profil
- Notion en cours + état
- 5-10 derniers échanges pertinents
- Erreurs récentes liées à la notion
- Objectifs actuels

---

## 4. Mémoire sémantique (évolution)

À terme, un vector store permettra de retrouver des interactions passées pertinentes ("la dernière fois que l'utilisateur a galéré avec les closures...").
