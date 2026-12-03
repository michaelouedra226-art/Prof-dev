# SECURITY.md — Sécurité & Confidentialité

---

## 1. Principes

1. **Minimisation des données**
2. **Confidentialité par défaut**
3. **Transparence envers l'utilisateur**
4. **Sécurité de l'exécution de code**
5. **Protection contre les abus**

---

## 2. Données utilisateur

- Les données d'apprentissage sont considérées comme sensibles
- Chiffrement en transit (TLS) et au repos
- Possibilité pour l'utilisateur d'exporter ses données
- Pas de revente de données

---

## 3. Exécution de code

- Tout code utilisateur s'exécute dans un **sandbox isolé**
- Pas d'accès réseau non contrôlé
- Limites de temps et de ressources
- Pas d'accès au système de fichiers de l'hôte

---

## 4. Appels LLM

- Pas d'envoi de données inutiles
- Filtrage des contenus sensibles si nécessaire
- Logging minimal et anonymisé

---

## 5. Authentification & Autorisation

- Authentification sécurisée (OAuth / email + magic link / etc.)
- Tokens à durée de vie limitée
- Gestion des sessions

---

## 6. Conformité

- RGPD / équivalents
- Politique de confidentialité claire
- Consentement explicite pour certaines collectes
