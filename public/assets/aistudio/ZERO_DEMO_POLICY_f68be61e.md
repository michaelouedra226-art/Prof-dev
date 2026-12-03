# ZERO_DEMO_POLICY.md — Politique Zéro Données Fictives

> **Règle absolue :** Aucune donnée fictive, placeholder imaginaire ou contenu de démonstration ne doit apparaître dans l'application destinée aux utilisateurs.

---

## 1. Interdictions strictes

Il est **strictement interdit** d'utiliser :

| Catégorie | Exemples interdits |
|-----------|-------------------|
| Utilisateurs fictifs | "John Doe", "Alice", avatars de démo |
| Badges / achievements fictifs | Badges déjà débloqués pour un nouvel utilisateur |
| Historique fictif | "Tu as terminé 12 leçons cette semaine" alors que c'est faux |
| Quiz / exercices factices | Questions avec réponses pré-remplies de démo |
| Cours fictifs | Titres de cours qui n'existent pas réellement |
| Lorem Ipsum | Tout texte placeholder |
| Données de progression inventées | Barres de progression à 60% pour un nouvel utilisateur |
| Messages de chat pré-écrits | Conversations d'exemple présentées comme réelles |
| Statistiques inventées | "3h de focus aujourd'hui" sans réalité |
| Projets d'exemple présentés comme ceux de l'utilisateur | - |

---

## 2. Ce qui est autorisé

| Élément | Condition |
|---------|-----------|
| Empty States | Professionnels, utiles, orientés action |
| Contenu pédagogique réel | Cours, notions, exercices validés |
| Exemples de code dans les leçons | Clairement identifiés comme exemples |
| Données de démonstration **uniquement** en mode debug / preview interne | Jamais en production |
| Onboarding guidé | Avec de vraies interactions, pas de faux historique |

---

## 3. Empty States obligatoires

Chaque liste ou zone vide doit avoir un Empty State soigné :

**Caractéristiques d'un bon Empty State :**
- Illustration ou icône légère (pas de Lorem)
- Titre clair
- Description courte et utile
- Call-to-action principal
- Éventuellement un CTA secondaire

**Exemples :**

- **Aucun projet :**  
  « Tu n'as pas encore de projet.  
  L'IA peut t'en proposer un adapté à ton niveau. »  
  → Bouton « Me proposer un projet »

- **Aucune notion terminée :**  
  « Ton parcours commence ici. »  
  → Bouton « Continuer l'apprentissage »

- **Chat vide :**  
  « Pose-moi n'importe quelle question sur le code.  
  Je suis là pour t'aider. »

---

## 4. Règles de développement

1. **Aucun mock hardcodé en production**  
   Les mocks sont autorisés uniquement dans les tests et le mode développeur.

2. **Feature flags**  
   Si une fonctionnalité n'est pas prête, elle est masquée, pas remplie de fausses données.

3. **Seeds de base de données**  
   Les seeds de développement ne doivent jamais être déployés en production.

4. **Revue de code**  
   Toute PR contenant des données fictives visibles par l'utilisateur est rejetée.

---

## 5. Checklist avant release

- [ ] Aucun nom d'utilisateur fictif visible
- [ ] Aucune barre de progression inventée
- [ ] Aucun badge pré-débloqué
- [ ] Aucun Lorem Ipsum
- [ ] Tous les Empty States sont professionnels
- [ ] Les comptes nouveaux démarrent vraiment à zéro
- [ ] Les statistiques reflètent la réalité

---

## 6. Sanctions

Tout manquement à cette politique est considéré comme un **bug bloquant** (P0).
