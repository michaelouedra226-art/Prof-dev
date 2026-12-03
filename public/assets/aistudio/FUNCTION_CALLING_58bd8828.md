# FUNCTION_CALLING.md — Appels de Fonctions

---

## 1. Principe

L'Agent utilise le **function calling** natif de Gemini pour invoquer des outils.

L'utilisateur ne voit jamais les appels.

---

## 2. Format

Les outils sont déclarés avec :
- Nom
- Description claire
- Paramètres (JSON Schema)
- Requis / optionnels

---

## 3. Exemples de déclarations

```json
{
  "name": "open_code_editor",
  "description": "Ouvre l'éditeur de code intégré avec un langage et un code de départ optionnel",
  "parameters": {
    "type": "object",
    "properties": {
      "language": {
        "type": "string",
        "enum": ["python", "javascript", "html", "css", "java", "kotlin", "sql"]
      },
      "initial_code": { "type": "string" },
      "instructions": { "type": "string" }
    },
    "required": ["language"]
  }
}
```

```json
{
  "name": "update_mastery",
  "description": "Met à jour le niveau de maîtrise d'une notion après une preuve de compréhension",
  "parameters": {
    "type": "object",
    "properties": {
      "notion_id": { "type": "string" },
      "new_level": {
        "type": "string",
        "enum": ["familiar", "competent", "mastered", "expert"]
      },
      "evidence": { "type": "string" }
    },
    "required": ["notion_id", "new_level", "evidence"]
  }
}
```

---

## 4. Gestion des résultats

- Les résultats d'outils sont réinjectés dans le contexte de l'Agent
- L'Agent génère ensuite la réponse finale à l'utilisateur
- Les erreurs d'outils sont gérées gracieusement

---

## 5. Sécurité

- Validation stricte des paramètres
- Sandbox pour l'exécution de code
- Rate limiting
- Audit des appels sensibles (update_mastery, etc.)
