# DEPLOYMENT.md — Déploiement

---

## 1. Environnements

- **Development**
- **Staging**
- **Production**

---

## 2. Mobile

- Android : Google Play (internal → closed → production)
- iOS : TestFlight → App Store
- Versioning sémantique
- Feature flags pour les déploiements progressifs

---

## 3. Backend

- Déploiements via CI/CD
- Migrations de base de données versionnées
- Rollback possible
- Monitoring et alertes

---

## 4. Contenus & Prompts

- Les contenus pédagogiques et les prompts sont versionnés
- Possibilité de déployer de nouveaux contenus sans nouvelle version de l'app (dans la mesure du possible)
