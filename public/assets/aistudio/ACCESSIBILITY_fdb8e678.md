# ACCESSIBILITY.md — Accessibilité

---

## 1. Engagement

L'application doit être utilisable par le plus grand nombre, y compris les personnes en situation de handicap.

Cible : **WCAG 2.1 niveau AA** minimum.

---

## 2. Contraste

- Texte normal : ratio ≥ 4.5:1
- Texte large : ratio ≥ 3:1
- Composants interactifs : ratio suffisant avec le fond
- Vérifié en thème clair **et** sombre

---

## 3. TalkBack / VoiceOver

- Tous les éléments interactifs ont un label sémantique
- Les images importantes ont une description
- Les schémas ont une alternative textuelle
- L'ordre de focus est logique
- Les changements dynamiques (Smart UI) sont annoncés quand pertinent

---

## 4. Taille de police

- Support du scaling système (Dynamic Type / fontScale)
- Pas de texte tronqué ou de layout cassé jusqu'à 200% au moins
- Zones de tap qui grandissent correctement

---

## 5. Cibles de touch

- Minimum 48 × 48 dp
- Espacement suffisant entre les cibles

---

## 6. Navigation

- Support de la navigation au clavier / D-pad (tablettes, TV éventuelle)
- Focus visible
- Pas de piège de focus

---

## 7. Motion

- Respect de `prefers-reduced-motion`
- Pas d'animations essentielles uniquement en mouvement

---

## 8. Contenu pédagogique

- Les diagrammes importants ont une description
- Les exercices sont réalisables avec un lecteur d'écran
- Les feedbacks de succès/erreur ne reposent pas uniquement sur la couleur

---

## 9. Checklist d'acceptation

- [ ] Contrastes validés (clair + sombre)
- [ ] TalkBack peut parcourir un cours complet
- [ ] Font scaling ne casse pas les écrans principaux
- [ ] Toutes les images significatives ont un alt
- [ ] Reduced motion fonctionne
- [ ] Aucune information uniquement par la couleur
