# SMART_UI.md — Interface Pilotée par l'IA

---

## 1. Définition

La Smart UI est une interface capable de se **reconfigurer en temps réel** sous le contrôle de l'IA, sans navigation vers un nouvel écran, afin de maximiser la compréhension de l'utilisateur.

---

## 2. Exemple canonique

**Utilisateur :** « Je n'ai pas compris »

L'IA peut, **sans changer d'écran** :

1. Masquer la section théorique trop dense
2. Générer et afficher un schéma simplifié
3. Injecter une animation étape par étape
4. Ouvrir l'éditeur avec un exemple minimal
5. Proposer un mini-quiz de diagnostic
6. Afficher un bouton « Explique-moi autrement »

Tout cela se passe dans le même contexte visuel.

---

## 3. Capacités de la Smart UI

| Capacité | Description |
|----------|-------------|
| **Show / Hide** | Afficher ou masquer des sections |
| **Replace** | Remplacer un composant par un autre |
| **Inject** | Insérer un nouveau composant à un endroit précis |
| **Highlight** | Mettre en évidence une zone |
| **Reorder** | Changer l'ordre des blocs |
| **Simplify** | Remplacer un contenu complexe par une version simplifiée |
| **Expand / Collapse** | Contrôler l'état d'ouverture des sections |
| **Focus** | Faire défiler et focus un élément |
| **Morph** | Transformer un composant en un autre avec animation |

---

## 4. Mécanisme technique

L'IA émet des commandes via le Render Engine :

```json
{
  "smart_ui": {
    "actions": [
      {
        "op": "hide",
        "target": "theory_section_2"
      },
      {
        "op": "inject_after",
        "target": "introduction",
        "component": {
          "type": "diagram",
          "engine": "mermaid",
          "code": "..."
        }
      },
      {
        "op": "open_editor",
        "language": "python",
        "code": "..."
      }
    ]
  }
}
```

---

## 5. Règles d'utilisation

1. **Ne jamais désorienter**  
   Les changements doivent être animés et compréhensibles.

2. **Toujours laisser une porte de sortie**  
   L'utilisateur doit pouvoir revenir à la version précédente.

3. **Un changement = un objectif pédagogique clair**  
   Pas de modifications gratuites.

4. **Préserver le contexte**  
   L'utilisateur doit comprendre où il se trouve.

5. **Limiter le nombre d'actions simultanées**  
   Maximum 3-4 modifications majeures à la fois.

---

## 6. Scénarios courants

| Situation | Actions Smart UI typiques |
|-----------|---------------------------|
| « Je n'ai pas compris » | Simplifier + schéma + mini-exercice |
| Utilisateur bloque sur un exercice | Afficher indices progressifs + ouvrir éditeur annoté |
| Utilisateur réussit facilement | Proposer un challenge plus difficile inline |
| Longue théorie | Découper + quiz intermédiaire |
| Erreur de code | Highlight de la ligne + explication + suggestion |

---

## 7. Critères d'acceptation

- [ ] L'IA peut modifier l'UI actuelle sans navigation
- [ ] Les modifications sont animées
- [ ] L'utilisateur peut annuler / revenir
- [ ] Aucun état d'UI incohérent n'est possible
- [ ] Les performances restent fluides (60fps)
