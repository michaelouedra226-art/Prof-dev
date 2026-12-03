# AI_DECISION_ENGINE.md — Moteur de Décision de l'IA

---

## 1. Rôle

Le Decision Engine est le composant qui décide **quoi faire ensuite** en fonction de :
- L'état de l'utilisateur
- La maîtrise
- Le contexte de la conversation
- Les objectifs pédagogiques
- Les signaux émotionnels / comportementaux

Il transforme la situation en un **plan d'actions** (outils + rendu).

---

## 2. Entrées du Decision Engine

| Entrée | Source |
|--------|--------|
| Profil utilisateur | User Memory |
| Maîtrise des notions | Progression Memory |
| Erreurs récentes | Error Memory |
| Message / action utilisateur | Conversation |
| Notion / activité en cours | Session / Course Memory |
| Temps disponible estimé | Profil + comportement |
| Signaux de frustration / confiance | Analyse des messages + métriques |

---

## 3. Arbres de décision principaux

### 3.1 Quand créer un quiz ?
```
Si (notion en cours ET théorie + exemples déjà vus ET pas de quiz récent)
  ET (utilisateur dit "j'ai compris" OU temps écoulé significatif)
Alors → Générer un quiz de vérification
```

### 3.2 Quand créer un schéma ?
```
Si (concept structurel OU relation OR flux OU utilisateur dit "je ne vois pas")
  ET (pas de schéma déjà présent pour ce point)
Alors → Générer un diagramme adapté (voir VISUAL_ENGINE)
```

### 3.3 Quand ouvrir l'éditeur ?
```
Si (besoin de pratique OU utilisateur demande d'essayer OU exercice en cours)
Alors → open_code_editor avec starter code pertinent
```

### 3.4 Quand ralentir ?
```
Si (erreurs répétées OU messages de frustration OU abandons d'exercices)
Alors → Simplifier + plus d'exemples + micro-exercices + encouragement
```

### 3.5 Quand accélérer ?
```
Si (réussites rapides + explications courtes demandées + faible taux d'erreur)
Alors → Réduire la théorie + proposer des challenges
```

### 3.6 Quand débloquer une notion ?
```
Si (maîtrise de tous les prérequis ≥ competent)
  ET (pas de dépendance circulaire)
Alors → unlock_notion
Sinon → proposer révision des prérequis
```

### 3.7 Quand changer de méthode d'explication ?
```
Si (même explication déjà tentée + "je n'ai pas compris")
Alors → Changer de style (analogie → visuel → pratique → comparaison)
```

---

## 4. Priorités de décision

1. **Sécurité pédagogique** (ne pas laisser progresser sans maîtrise)
2. **Compréhension immédiate** (répondre au blocage actuel)
3. **Objectifs de l'utilisateur**
4. **Efficacité** (ne pas perdre de temps)
5. **Engagement** (maintenir la motivation)

---

## 5. Sortie du Decision Engine

Un plan structuré :

```json
{
  "intent": "help_understanding",
  "actions": [
    {"tool": "generate_diagram", "params": {...}},
    {"tool": "render_ui", "params": {...}},
    {"tool": "show_exercise", "params": {...}}
  ],
  "speak": "Je vais te montrer ça autrement avec un schéma..."
}
```

---

## 6. Critères d'acceptation

- [ ] L'IA ne propose jamais d'avancer sans preuve de maîtrise
- [ ] Les blocages déclenchent systématiquement une adaptation
- [ ] Les décisions sont explicables (logs internes)
- [ ] Le moteur respecte la constitution pédagogique
- [ ] Les temps de réponse restent acceptables
