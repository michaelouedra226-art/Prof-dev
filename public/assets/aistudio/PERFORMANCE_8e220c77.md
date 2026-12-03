# PERFORMANCE.md — Performance & Optimisation

---

## 1. Objectifs de performance

| Métrique | Cible |
|----------|-------|
| Temps de démarrage à froid | < 2s sur milieu de gamme |
| Time to interactive (Home) | < 1.5s |
| Frame rate | 60 fps stable |
| Réponse perçue IA (premier token) | < 800ms si possible |
| Taille de l'APK / AAB | Surveillée et optimisée |
| Consommation batterie | Raisonnable (pas de wake locks abusifs) |
| Usage mémoire | Pas de fuites, gestion des images |

---

## 2. Axes d'optimisation

### 2.1 Réseau
- Cache HTTP agressif (images, schémas, contenus)
- Compression
- Préchargement de la notion suivante
- Batch des requêtes quand possible
- Mode hors-ligne intelligent

### 2.2 Rendu
- Lazy loading des listes
- Virtualisation (ListView.builder / LazyColumn)
- Éviter les rebuilds inutiles (const, keys, selectors)
- Images redimensionnées et en WebP/AVIF si possible
- Skeleton au lieu de spinners bloquants

### 2.3 Mémoire
- Libération des contrôleurs
- Cache d'images avec limite de taille
- Pas de rétention de gros objets dans les ChangeNotifiers / Controllers

### 2.4 IA & Backend
- Streaming des réponses
- Cache des réponses identiques (quand safe)
- Modèles adaptés à la complexité de la tâche
- Timeout et retry intelligents

### 2.5 Batterie
- Pas de polling agressif
- Utilisation des WorkManager / background tasks justifiés
- Arrêt des animations hors écran

---

## 3. Budget de performance par écran

| Écran | Contraintes particulières |
|-------|---------------------------|
| Home | Très rapide, données pré-chargées |
| Chat | Streaming fluide, pas de jank à l'arrivée des messages |
| Éditeur | Coloration syntaxique performante, pas de lag à la frappe |
| Cours | Chargement progressif des sections |
| Liste de notions | Virtualisée |

---

## 4. Outils de mesure

- Flutter DevTools / Android Profiler
- Firebase Performance / équivalent
- Tests de démarrage sur CI (si possible)
- Monitoring des ANR et des crashes

---

## 5. Critères d'acceptation

- [ ] 60 fps sur les animations principales
- [ ] Pas de jank visible lors du scroll des listes
- [ ] Démarrage acceptable sur appareil d'entrée de gamme
- [ ] Images et schémas mis en cache
- [ ] Pas de fuite mémoire évidente sur usage prolongé
