package com.example.domain.curriculum

import com.example.domain.model.CodeExample
import com.example.domain.model.DiagramNode
import com.example.domain.model.DiagramSpec
import com.example.domain.model.ExerciseSpec
import com.example.domain.model.Notion
import com.example.domain.model.NotionSection
import com.example.domain.model.NotionSectionType
import com.example.domain.model.ProgrammingLanguage
import com.example.domain.model.QuizQuestionSpec
import com.example.domain.model.QuizType

object PythonNotions {
    val notions: List<Notion> = listOf(
        Notion(
            id = "python.variables",
            courseId = "python",
            title = "Variables et types de base",
            description = "Stocker, nommer et manipuler des informations en mémoire.",
            prerequisites = emptyList(),
            estimatedMinutes = 12,
            orderIndex = 1,
            difficultyLabel = "Fondamental",
            language = ProgrammingLanguage.PYTHON,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Pourquoi a-t-on besoin de variables ?",
                    bodyMarkdown = "Un programme manipule en permanence des informations : un score, un prénom, un prix. Une variable est une étiquette nommée qui référence une valeur en mémoire pour la réutiliser et la transformer.",
                    simplifiedMarkdown = "Imagine une boîte étiquetée : l'étiquette est le nom de la variable, ce qu'il y a dedans est la valeur."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "Assignation, nommage et types essentiels",
                    bodyMarkdown = "En Python, on crée une variable avec l'opérateur `=`. Le nom utilise le snake_case (minuscules et underscores) et ne commence jamais par un chiffre.\n\nLes 4 types de base :\n• `str` : texte entre guillemets\n• `int` : nombre entier\n• `float` : nombre décimal\n• `bool` : `True` ou `False`",
                    simplifiedMarkdown = "Retiens la formule : `nom_variable = valeur`. Python devine automatiquement s'il s'agit d'un texte (`\"Alice\"`), d'un entier (`25`) ou d'un booléen (`True`).",
                    diagram = DiagramSpec(
                        title = "Cycle d'assignation en mémoire",
                        mermaidCode = "graph LR\n  N[Nom: score] -->|référence| V[Valeur: 42 (int)]",
                        nodes = listOf(
                            DiagramNode("n1", "score", "Identifiant (snake_case)"),
                            DiagramNode("n2", "=", "Assignation", isHighlighted = true),
                            DiagramNode("n3", "42", "Objet int en mémoire")
                        ),
                        altDescription = "Schéma montrant l'étiquette score pointant vers l'entier 42 en mémoire."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Exemples concrets",
                    bodyMarkdown = "Observe comment chaque type se déclare et s'affiche avec `print()`.",
                    examples = listOf(
                        CodeExample(
                            title = "Profil utilisateur",
                            explanation = "Déclaration d'une chaîne, d'un entier et d'un booléen.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "prenom = \"Amina\"\nage = 24\nest_active = True\nprint(prenom, age, est_active)",
                            expectedOutput = "Amina 24 True"
                        ),
                        CodeExample(
                            title = "Calcul avec f-string",
                            explanation = "Les f-strings insèrent directement des variables dans du texte.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "prix_ht = 20.0\ntva = 1.2\ntotal = prix_ht * tva\nprint(f\"Total TTC : {total} €\")",
                            expectedOutput = "Total TTC : 24.0 €"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Réassignation dynamique",
                    bodyMarkdown = "Une variable peut recevoir une nouvelle valeur calculée à partir d'elle-même.",
                    examples = listOf(
                        CodeExample(
                            title = "Incrémentation d'un compteur",
                            explanation = "Python évalue d'abord le côté droit (`compteur + 1`) avant de réassigner.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "compteur = 0\ncompteur = compteur + 1\nprint(compteur)",
                            expectedOutput = "1"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "À toi de jouer",
                    bodyMarkdown = "Mets en pratique l'assignation et l'affichage.",
                    exercise = ExerciseSpec(
                        id = "ex_py_var_1",
                        title = "Fiche produit",
                        statement = "Crée une variable `produit` contenant `\"Clavier\"`, une variable `quantite` égale à `3`, puis affiche le résultat avec `print(produit, quantite)`.",
                        language = ProgrammingLanguage.PYTHON,
                        starterCode = "# Déclare tes variables ci-dessous\nproduit = \"\"\nquantite = 0\n",
                        hints = listOf(
                            "Assigne la chaîne \"Clavier\" à `produit` et l'entier 3 à `quantite`.",
                            "N'oublie pas d'appeler `print(produit, quantite)` à la dernière ligne.",
                            "Vérifie l'orthographe exacte : `produit = \"Clavier\"`."
                        ),
                        solutionCode = "produit = \"Clavier\"\nquantite = 3\nprint(produit, quantite)",
                        requiredPatterns = listOf("produit", "Clavier", "quantite", "3", "print("),
                        expectedConsoleSnippet = "Clavier 3"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification de compréhension",
                    bodyMarkdown = "Réponds sans deviner : vérifions les nuances.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_py_var_1",
                            type = QuizType.CODE_PREDICTION,
                            prompt = "Qu'affiche ce code ?",
                            codeSnippet = "a = 5\nb = a\na = 10\nprint(b)",
                            options = listOf("10", "5", "a", "Une erreur"),
                            correctIndex = 1,
                            explanationFr = "`b` pointe vers la valeur `5` au moment de l'assignation. Changer `a` ensuite ne modifie pas `b`."
                        ),
                        QuizQuestionSpec(
                            id = "q_py_var_2",
                            type = QuizType.SINGLE_CHOICE,
                            prompt = "Quel nom de variable respecte les conventions Python ?",
                            options = listOf("2eme_score", "score total", "score_total", "class"),
                            correctIndex = 2,
                            explanationFr = "`score_total` utilise le snake_case valide. `2eme_score` commence par un chiffre, `score total` a un espace, `class` est un mot réservé."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes à éviter",
                    bodyMarkdown = "Voici les pièges les plus courants sur les variables.",
                    bulletPoints = listOf(
                        "Oublier les guillemets autour d'un texte (`nom = Amina` provoque `NameError`).",
                        "Confondre `=` (assigner une valeur) et `==` (comparer deux valeurs).",
                        "Utiliser un mot réservé comme `list`, `str`, `for` ou `class` comme nom de variable."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Un code lisible fait gagner du temps à tout le monde.",
                    bulletPoints = listOf(
                        "Choisis des noms explicites : `prix_unitaire` plutôt que `p` ou `x`.",
                        "Reste cohérent avec le snake_case tout au long du fichier."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "L'essentiel à retenir",
                    bodyMarkdown = "Une variable associe un nom clair à une valeur typée (`str`, `int`, `float`, `bool`) via `=`. On peut la réassigner et l'insérer dans du texte avec `f\"...\"`."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Ancrage rapide",
                    bodyMarkdown = "Avant de débloquer les conditions, assure-toi d'avoir validé l'exercice pratique et le quiz ci-dessus."
                )
            )
        ),
        Notion(
            id = "python.conditions",
            courseId = "python",
            title = "Conditions et logique booléenne",
            description = "Prendre des décisions avec if, elif, else et les opérateurs logiques.",
            prerequisites = listOf("python.variables"),
            estimatedMinutes = 15,
            orderIndex = 2,
            difficultyLabel = "Fondamental",
            language = ProgrammingLanguage.PYTHON,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Faire choisir le programme",
                    bodyMarkdown = "Un programme utile réagit aux situations : accorder l'accès si le mot de passe est correct, appliquer une réduction selon l'âge, afficher une alerte si le stock est vide.",
                    simplifiedMarkdown = "Les conditions posent une question vrai/faux au programme pour choisir quel chemin exécuter."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "if, elif, else et indentation",
                    bodyMarkdown = "En Python, l'indentation (4 espaces) définit ce qui appartient au bloc conditionnel. Chaque ligne `if`, `elif` ou `else` se termine obligatoirement par `:`.\n\nComparateurs : `==`, `!=`, `<`, `<=`, `>`, `>=`.\nLogique : `and`, `or`, `not`.",
                    simplifiedMarkdown = "Retiens : `if condition:` suivi de 4 espaces. Si ce n'est pas vrai, `elif` teste une autre option, et `else:` gère tout le reste.",
                    diagram = DiagramSpec(
                        title = "Branchement conditionnel",
                        mermaidCode = "graph TD\n  A[note >= 10 ?] -->|True| B[Validé]\n  A -->|False| C[À revoir]",
                        nodes = listOf(
                            DiagramNode("c1", "note >= 10 ?", "Expression booléenne", isHighlighted = true),
                            DiagramNode("c2", "True -> Bloc if", "Exécuté si vrai"),
                            DiagramNode("c3", "False -> Bloc else", "Exécuté sinon")
                        ),
                        altDescription = "Arbre de décision binaire menant au bloc if si vrai, sinon au bloc else."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Exemples de décisions",
                    bodyMarkdown = "L'ordre des `elif` compte : Python s'arrête dès la première condition vraie.",
                    examples = listOf(
                        CodeExample(
                            title = "Mention d'examen",
                            explanation = "Plusieurs paliers évalués du plus strict au plus large.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "note = 15\nif note >= 16:\n    print(\"Très bien\")\nelif note >= 12:\n    print(\"Assez bien\")\nelse:\n    print(\"Continue\")",
                            expectedOutput = "Assez bien"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Combiner avec and / or",
                    bodyMarkdown = "`and` exige que les deux conditions soient vraies ; `or` exige qu'au moins une soit vraie.",
                    examples = listOf(
                        CodeExample(
                            title = "Contrôle d'accès",
                            explanation = "Vérification combinée d'âge et d'autorisation.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "age = 20\na_billet = True\nif age >= 18 and a_billet:\n    print(\"Accès autorisé\")",
                            expectedOutput = "Accès autorisé"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice guidé",
                    bodyMarkdown = "Écris une structure conditionnelle complète.",
                    exercise = ExerciseSpec(
                        id = "ex_py_cond_1",
                        title = "Alerte température",
                        statement = "Avec `temperature = 32`, affiche `\"Chaud\"` si `temperature >= 30`, sinon affiche `\"Agréable\"`.",
                        language = ProgrammingLanguage.PYTHON,
                        starterCode = "temperature = 32\n# Écris ton bloc if / else ci-dessous\n",
                        hints = listOf(
                            "Commence par `if temperature >= 30:` sans oublier les deux-points.",
                            "Indente le `print(\"Chaud\")` de 4 espaces, puis ajoute `else:`.",
                            "Vérifie que tu utilises `>=` et non `=`."
                        ),
                        solutionCode = "temperature = 32\nif temperature >= 30:\n    print(\"Chaud\")\nelse:\n    print(\"Agréable\")",
                        requiredPatterns = listOf("if ", "temperature", "30", ":", "else:", "print("),
                        expectedConsoleSnippet = "Chaud"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification de compréhension",
                    bodyMarkdown = "Teste ton analyse logique.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_py_cond_1",
                            type = QuizType.CODE_PREDICTION,
                            prompt = "Que va afficher ce code ?",
                            codeSnippet = "x = 12\nif x > 5:\n    print(\"A\")\nelif x > 10:\n    print(\"B\")",
                            options = listOf("A", "B", "A puis B", "Rien"),
                            correctIndex = 0,
                            explanationFr = "Python s'arrête à la première condition vraie (`x > 5`). Le `elif` suivant n'est pas évalué."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "Points de vigilance classiques.",
                    bulletPoints = listOf(
                        "Oublier `:` à la fin de `if`, `elif` ou `else` (`SyntaxError`).",
                        "Écrire `if x = 5:` au lieu de `if x == 5:`.",
                        "Mélanger tabulations et espaces dans l'indentation."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Pour des conditions lisibles.",
                    bulletPoints = listOf(
                        "Écris `if est_valide:` plutôt que `if est_valide == True:`.",
                        "Garde la logique plate en évitant d'imbriquer 4 niveaux de `if`."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "`if`, `elif` et `else` orientent l'exécution grâce aux comparaisons (`==`, `!=`, `<`, `>`) et aux opérateurs (`and`, `or`, `not`)."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Assure-toi que le quiz et l'exercice sont validés avant de passer aux boucles."
                )
            )
        ),
        Notion(
            id = "python.loops",
            courseId = "python",
            title = "Boucles for et while",
            description = "Répéter des traitements proprement sans dupliquer de code.",
            prerequisites = listOf("python.conditions"),
            estimatedMinutes = 16,
            orderIndex = 3,
            difficultyLabel = "Intermédiaire",
            language = ProgrammingLanguage.PYTHON,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Éviter la répétition manuelle",
                    bodyMarkdown = "Afficher 100 messages ou additionner 1000 valeurs à la main est impensable. Les boucles automatisent la répétition tant qu'une séquence ou une condition tient.",
                    simplifiedMarkdown = "`for` parcourt un nombre connu d'éléments ; `while` répète tant qu'une condition reste vraie."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "for avec range() et boucle while",
                    bodyMarkdown = "`for i in range(5):` génère les entiers `0, 1, 2, 3, 4` (la borne haute est exclue).\n`while condition:` continue tant que la condition est vraie ; il faut donc faire évoluer la variable de contrôle pour éviter la boucle infinie.",
                    diagram = DiagramSpec(
                        title = "Cycle d'une boucle while",
                        mermaidCode = "graph TD\n  A[Condition vraie ?] -->|Oui| B[Exécuter corps]\n  B --> C[Mettre à jour variable]\n  C --> A\n  A -->|Non| D[Sortie]",
                        nodes = listOf(
                            DiagramNode("l1", "Tester la condition", "Avant chaque tour", isHighlighted = true),
                            DiagramNode("l2", "Exécuter le bloc", "Instructions indentées"),
                            DiagramNode("l3", "Mettre à jour", "Évite la boucle infinie")
                        ),
                        altDescription = "Boucle de test conditionnel, exécution et mise à jour avant retour au test."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Exemples comparés",
                    bodyMarkdown = "Deux façons complémentaires de compter.",
                    examples = listOf(
                        CodeExample(
                            title = "Boucle for sur range",
                            explanation = "Parcourt 1, 2, 3 (borne 4 exclue).",
                            language = ProgrammingLanguage.PYTHON,
                            code = "for numero in range(1, 4):\n    print(\"Étape\", numero)",
                            expectedOutput = "Étape 1\nÉtape 2\nÉtape 3"
                        ),
                        CodeExample(
                            title = "Boucle while",
                            explanation = "Compte à rebours maîtrisé.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "vies = 3\nwhile vies > 0:\n    print(vies)\n    vies -= 1",
                            expectedOutput = "3\n2\n1"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Accumulateur dans une boucle",
                    bodyMarkdown = "On utilise souvent une variable somme initialisée à 0 avant la boucle.",
                    examples = listOf(
                        CodeExample(
                            title = "Somme des entiers",
                            explanation = "Cumul progressif de 1 à 4.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "total = 0\nfor n in range(1, 5):\n    total += n\nprint(total)",
                            expectedOutput = "10"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice pratique",
                    bodyMarkdown = "Écris une boucle `for` propre.",
                    exercise = ExerciseSpec(
                        id = "ex_py_loop_1",
                        title = "Table de multiplication",
                        statement = "Utilise une boucle `for` avec `range(1, 6)` pour afficher le double (`i * 2`) de chaque nombre.",
                        language = ProgrammingLanguage.PYTHON,
                        starterCode = "# Parcours i de 1 à 5 inclus\n",
                        hints = listOf(
                            "Utilise `for i in range(1, 6):`.",
                            "À l'intérieur du bloc indenté, appelle `print(i * 2)`."
                        ),
                        solutionCode = "for i in range(1, 6):\n    print(i * 2)",
                        requiredPatterns = listOf("for ", "in range", "print("),
                        expectedConsoleSnippet = "2\n4\n6\n8\n10"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Attention aux bornes de `range`.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_py_loop_1",
                            type = QuizType.CODE_PREDICTION,
                            prompt = "Combien de lignes affiche `for i in range(3): print(i)` ?",
                            options = listOf("2 lignes (0, 1)", "3 lignes (0, 1, 2)", "3 lignes (1, 2, 3)", "4 lignes (0 à 3)"),
                            correctIndex = 1,
                            explanationFr = "`range(3)` commence à `0` et s'arrête avant `3`, produisant `0`, `1` et `2`."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "À surveiller à chaque boucle.",
                    bulletPoints = listOf(
                        "Oublier d'incrémenter/décrémenter la variable dans un `while` (boucle infinie).",
                        "Croire que `range(1, 5)` inclut `5` (il s'arrête à `4`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Clarté avant tout.",
                    bulletPoints = listOf(
                        "Préfère `for` quand tu connais la collection ou le nombre d'itérations.",
                        "Donne un nom parlant à la variable d'itération (`utilisateur`, `note`, `ligne`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "`for` itère sur une séquence (`range`, liste), `while` itère tant qu'une condition reste vraie."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Prêt pour les fonctions une fois la boucle maîtrisée."
                )
            )
        ),
        Notion(
            id = "python.functions",
            courseId = "python",
            title = "Fonctions et modularité",
            description = "Découper la logique en blocs réutilisables avec def et return.",
            prerequisites = listOf("python.loops"),
            estimatedMinutes = 18,
            orderIndex = 4,
            difficultyLabel = "Intermédiaire",
            language = ProgrammingLanguage.PYTHON,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Structurer son programme",
                    bodyMarkdown = "Une fonction encapsule une tâche précise sous un nom clair. On l'écrit une fois, puis on l'appelle autant de fois que nécessaire avec différents paramètres.",
                    simplifiedMarkdown = "Une fonction est une recette réutilisable : tu lui donnes des ingrédients (paramètres) et elle te renvoie un plat (`return`)."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "def, paramètres et return",
                    bodyMarkdown = "Syntaxe : `def nom_fonction(param1, param2):`.\n\nDifférence cruciale :\n• `print()` affiche à l'écran mais renvoie `None`.\n• `return` renvoie une valeur exploitable par le reste du programme et termine immédiatement la fonction.",
                    diagram = DiagramSpec(
                        title = "Entrée -> Traitement -> Sortie",
                        mermaidCode = "graph LR\n  A[Arguments] --> B[Fonction def]\n  B -->|return| C[Résultat réutilisable]",
                        nodes = listOf(
                            DiagramNode("f1", "Arguments", "Entrées passées à l'appel"),
                            DiagramNode("f2", "Corps def", "Traitement isolé", isHighlighted = true),
                            DiagramNode("f3", "return valeur", "Sortie capturable")
                        ),
                        altDescription = "Diagramme d'une fonction recevant des arguments et retournant un résultat."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Exemples concrets",
                    bodyMarkdown = "Comparaison entre valeur retournée et affichage.",
                    examples = listOf(
                        CodeExample(
                            title = "Calcul de moyenne",
                            explanation = "La fonction retourne le résultat pour qu'on puisse le réutiliser.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "def calculer_aire(largeur, hauteur):\n    return largeur * hauteur\n\naire = calculer_aire(5, 3)\nprint(aire)",
                            expectedOutput = "15"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Paramètre par défaut",
                    bodyMarkdown = "Un paramètre optionnel possède une valeur par défaut.",
                    examples = listOf(
                        CodeExample(
                            title = "Salutation personnalisable",
                            explanation = "Si `titre` est omis, Python utilise `\"Apprenant\"`.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "def saluer(nom=\"Apprenant\"):\n    return f\"Bonjour, {nom} !\"\n\nprint(saluer(\"Léo\"))",
                            expectedOutput = "Bonjour, Léo !"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "À toi de coder",
                    bodyMarkdown = "Écris une fonction qui retourne une valeur.",
                    exercise = ExerciseSpec(
                        id = "ex_py_func_1",
                        title = "Convertisseur minutes -> secondes",
                        statement = "Définis une fonction `en_secondes(minutes)` qui retourne `minutes * 60`, puis affiche `en_secondes(3)`.",
                        language = ProgrammingLanguage.PYTHON,
                        starterCode = "def en_secondes(minutes):\n    # Retourne le nombre de secondes\n    pass\n\nprint(en_secondes(3))\n",
                        hints = listOf(
                            "Remplace `pass` par `return minutes * 60`.",
                            "Attention à ne pas utiliser `print` à la place de `return` dans la fonction."
                        ),
                        solutionCode = "def en_secondes(minutes):\n    return minutes * 60\n\nprint(en_secondes(3))",
                        requiredPatterns = listOf("def en_secondes", "return ", "60", "print("),
                        expectedConsoleSnippet = "180"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Piège classique entre `print` et `return`.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_py_func_1",
                            type = QuizType.CODE_PREDICTION,
                            prompt = "Que vaut `res` après ces lignes ?",
                            codeSnippet = "def doubler(n):\n    print(n * 2)\n\nres = doubler(4)",
                            options = listOf("8", "None", "4", "Erreur de syntaxe"),
                            correctIndex = 1,
                            explanationFr = "La fonction utilise `print` sans `return`. En Python, une fonction sans `return` renvoie `None`."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "À éviter absolument.",
                    bulletPoints = listOf(
                        "Confondre `print()` et `return`.",
                        "Oublier les parenthèses lors de l'appel (`en_secondes` au lieu de `en_secondes(3)`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Conçois des fonctions propres.",
                    bulletPoints = listOf(
                        "Une fonction = une responsabilité claire, nommée par un verbe d'action.",
                        "Évite de modifier des variables globales à l'intérieur d'une fonction."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "`def` déclare la fonction, les paramètres reçoivent les données et `return` renvoie le résultat."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Dernière étape du tronc Python : les listes et dictionnaires."
                )
            )
        ),
        Notion(
            id = "python.lists",
            courseId = "python",
            title = "Listes et dictionnaires",
            description = "Organiser des collections ordonnées et des paires clé-valeur.",
            prerequisites = listOf("python.functions"),
            estimatedMinutes = 20,
            orderIndex = 5,
            difficultyLabel = "Intermédiaire",
            language = ProgrammingLanguage.PYTHON,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Manipuler plusieurs valeurs ensemble",
                    bodyMarkdown = "Plutôt que de créer `note1`, `note2`, `note3`, les structures de données regroupent plusieurs éléments dans un seul conteneur manipulable par boucle.",
                    simplifiedMarkdown = "Une `list` est une suite numérotée (`[10, 20]`). Un `dict` associe une clé à une valeur (`{\"nom\": \"Amina\"}`)."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "Indexation, append() et clés",
                    bodyMarkdown = "Liste (`list`) : crochets `[]`, indexation à partir de `0`, ajout via `.append(element)`.\nDictionnaire (`dict`) : accolades `{}`, accès sécurisé via `.get(\"cle\")`.",
                    diagram = DiagramSpec(
                        title = "Indexation d'une liste vs Clé de dictionnaire",
                        mermaidCode = "graph TD\n  L[Liste langages] --> I0[0: Python]\n  L --> I1[1: Kotlin]",
                        nodes = listOf(
                            DiagramNode("d1", "Index 0 -> \"Python\"", "Liste : accès par position"),
                            DiagramNode("d2", "Index 1 -> \"Kotlin\"", "Taille : len(liste)"),
                            DiagramNode("d3", "Clé \"score\" -> 95", "Dict : accès par nom", isHighlighted = true)
                        ),
                        altDescription = "Comparaison entre accès par index numérique dans une liste et par clé nommée dans un dictionnaire."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Exemples pratiques",
                    bodyMarkdown = "Parcours d'une liste et lecture d'un dictionnaire.",
                    examples = listOf(
                        CodeExample(
                            title = "Liste de tâches",
                            explanation = "Ajout d'un élément et parcours direct avec `for`.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "taches = [\"Lire\", \"Coder\"]\ntaches.append(\"Tester\")\nfor t in taches:\n    print(t)",
                            expectedOutput = "Lire\nCoder\nTester"
                        ),
                        CodeExample(
                            title = "Dictionnaire profil",
                            explanation = "Accès par clé.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "profil = {\"nom\": \"Sami\", \"niveau\": 2}\nprint(profil[\"nom\"])",
                            expectedOutput = "Sami"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Accès sécurisé avec .get()",
                    bodyMarkdown = "`.get()` évite un crash `KeyError` si la clé est absente.",
                    examples = listOf(
                        CodeExample(
                            title = "Valeur par défaut sur dict",
                            explanation = "Retourne 0 si \"points\" n'existe pas encore.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "joueur = {\"pseudo\": \"Nora\"}\nprint(joueur.get(\"points\", 0))",
                            expectedOutput = "0"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice pratique",
                    bodyMarkdown = "Manipule une liste avec `.append()`.",
                    exercise = ExerciseSpec(
                        id = "ex_py_list_1",
                        title = "Panier de langages",
                        statement = "Crée `langages = [\"Python\", \"HTML\"]`, ajoute `\"Kotlin\"` avec `.append()`, puis affiche `len(langages)`.",
                        language = ProgrammingLanguage.PYTHON,
                        starterCode = "langages = [\"Python\", \"HTML\"]\n# Ajoute Kotlin puis affiche la longueur\n",
                        hints = listOf(
                            "Appelle `langages.append(\"Kotlin\")`.",
                            "Affiche la taille avec `print(len(langages))`."
                        ),
                        solutionCode = "langages = [\"Python\", \"HTML\"]\nlangages.append(\"Kotlin\")\nprint(len(langages))",
                        requiredPatterns = listOf("langages", ".append(", "Kotlin", "len(", "print("),
                        expectedConsoleSnippet = "3"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Vérifie les index en Python.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_py_list_1",
                            type = QuizType.CODE_PREDICTION,
                            prompt = "Que retourne `fruits[-1]` pour `fruits = [\"pomme\", \"kiwi\", \"mangue\"]` ?",
                            options = listOf("\"pomme\"", "\"mangue\"", "Une erreur", "\"kiwi\""),
                            correctIndex = 1,
                            explanationFr = "En Python, l'index `-1` désigne toujours le dernier élément de la liste."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "Pièges courants sur les collections.",
                    bulletPoints = listOf(
                        "Accéder à `liste[len(liste)]` : l'index maximum est `len(liste) - 1` (`IndexError`).",
                        "Oublier que `.append()` modifie la liste sur place et retourne `None` (ne fais pas `x = x.append(y)`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Choisir la bonne structure.",
                    bulletPoints = listOf(
                        "Utilise une liste pour une collection ordonnée, un dictionnaire pour des attributs nommés.",
                        "Préfère `for element in liste:` à `for i in range(len(liste)):` quand l'index est inutile."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "Listes (`[]`, ordonnées par index) et dictionnaires (`{}`, clé-valeur) forment la base de la manipulation de données en Python."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Solide base en collections ! Passe maintenant aux chaînes, fichiers et à la POO Python."
                )
            )
        ),
        Notion(
            id = "python.strings",
            courseId = "python",
            title = "Chaînes, découpage et f-strings",
            description = "Exploiter l'immuabilité des str, le slicing [debut:fin:pas] et le formatage f-string.",
            prerequisites = listOf("python.lists"),
            estimatedMinutes = 16,
            orderIndex = 6,
            difficultyLabel = "Intermédiaire",
            language = ProgrammingLanguage.PYTHON,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Manipuler du texte proprement",
                    bodyMarkdown = "Les journaux, e-mails, fichiers CSV et réponses d'API arrivent sous forme de texte. Python offre des outils concis pour nettoyer, découper et formater des chaînes.",
                    simplifiedMarkdown = "Une `str` est une suite de caractères en lecture seule : on peut la découper avec `[debut:fin]` et la formater avec `f\"...\"`."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "Immuabilité, slicing et formatage",
                    bodyMarkdown = "Une chaîne (`str`) est **immuable** : `.strip()`, `.lower()` ou `.replace()` renvoient une nouvelle chaîne sans modifier l'originale.\n\n• Découpage `s[debut:fin:pas]` (borne `fin` exclue) ; `s[::-1]` inverse le texte.\n• f-strings avancées : `f\"{prix:.2f} €\"` (2 décimales), `f\"{n:02d}\"` (zéro initial).",
                    simplifiedMarkdown = "Retiens : `s[0:3]` prend les indices 0, 1, 2. Et `f\"{note:.1f}\"` formate un nombre avec 1 décimale.",
                    diagram = DiagramSpec(
                        title = "Anatomie d'un slice s[debut:fin]",
                        mermaidCode = "graph LR\n  A[P:0] --> B[y:1] --> C[t:2] --> D[h:3] --> E[o:4] --> F[n:5]",
                        nodes = listOf(
                            DiagramNode("s1", "s[0:2] -> 'Py'", "Début inclus (0), fin exclue (2)"),
                            DiagramNode("s2", "s[-1] -> 'n'", "Index négatif depuis la fin", isHighlighted = true),
                            DiagramNode("s3", "s[::-1] -> 'nohtyP'", "Pas négatif = inversion")
                        ),
                        altDescription = "Diagramme illustrant les indices positifs et négatifs dans le découpage d'une chaîne Python."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Nettoyage et extraction",
                    bodyMarkdown = "Enchaîne `.strip()` et `.split()` pour extraire des données textuelles propres.",
                    examples = listOf(
                        CodeExample(
                            title = "Extraction d'un domaine e-mail",
                            explanation = "Utilisation de `.strip()` puis `.find()` et slicing (Python for Everybody).",
                            language = ProgrammingLanguage.PYTHON,
                            code = "ligne = \"  amina@python.org  \".strip()\narobase = ligne.find(\"@\")\ndomaine = ligne[arobase + 1:]\nprint(domaine)",
                            expectedOutput = "python.org"
                        ),
                        CodeExample(
                            title = "Formatage f-string",
                            explanation = "Arrondi propre à 2 décimales avec `:.2f` (OpenStax).",
                            language = ProgrammingLanguage.PYTHON,
                            code = "prix = 19.5\nprint(f\"Montant : {prix:.2f} €\")",
                            expectedOutput = "Montant : 19.50 €"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Séparer puis joindre",
                    bodyMarkdown = "`.split()` découpe en liste ; `\", \".join(liste)` reconstruit une chaîne propre.",
                    examples = listOf(
                        CodeExample(
                            title = "Reconstruire une liste de mots",
                            explanation = "Transformation d'une phrase en mots puis assemblage.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "mots = \"Python est clair\".split()\nprint(\"-\".join(mots))",
                            expectedOutput = "Python-est-clair"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice pratique",
                    bodyMarkdown = "Nettoie et découpe une chaîne.",
                    exercise = ExerciseSpec(
                        id = "ex_py_str_1",
                        title = "Normalisation d'un code",
                        statement = "À partir de `brut = \"  python  \"`, stocke la version nettoyée et en majuscules dans `propre` via `.strip().upper()`, puis affiche `propre`.",
                        language = ProgrammingLanguage.PYTHON,
                        starterCode = "brut = \"  python  \"\n# Nettoie et mets en majuscules\n",
                        hints = listOf(
                            "Appelle `propre = brut.strip().upper()`.",
                            "N'oublie pas `print(propre)` à la fin."
                        ),
                        solutionCode = "brut = \"  python  \"\npropre = brut.strip().upper()\nprint(propre)",
                        requiredPatterns = listOf(".strip()", ".upper()", "propre", "print("),
                        expectedConsoleSnippet = "PYTHON"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Teste ta maîtrise du slicing.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_py_str_1",
                            type = QuizType.CODE_PREDICTION,
                            prompt = "Qu'affiche `mot = \"Python\"; print(mot[1:4])` ?",
                            options = listOf("\"Pyt\"", "\"yth\"", "\"ytho\"", "\"tho\""),
                            correctIndex = 1,
                            explanationFr = "L'indice 1 ('y') est inclus et l'indice 4 ('o') est exclu : on obtient `\"yth\"`."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "Pièges liés à l'immuabilité des `str`.",
                    bulletPoints = listOf(
                        "Tenter `mot[0] = \"J\"` provoque `TypeError` car une chaîne est immuable.",
                        "Appeler `texte.strip()` sans stocker le retour (`texte = texte.strip()`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Lisibilité textuelle.",
                    bulletPoints = listOf(
                        "Privilégie les f-strings (`f\"{nom} : {score:.2f}\"`) aux concaténations `+` + `str(...)`.",
                        "Utilise `.join()` plutôt qu'une boucle de concaténation `s += mot`."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "Les `str` sont immuables : on extrait avec `[debut:fin]`, on nettoie avec `.strip()`/`.split()` et on formate avec `f\"...\"`."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Prêt pour les tuples, fichiers et la gestion robuste d'erreurs."
                )
            )
        ),
        Notion(
            id = "python.files_exceptions",
            courseId = "python",
            title = "Fichiers, tuples et exceptions",
            description = "Lire des fichiers avec with open(), déballer des tuples et sécuriser avec try/except.",
            prerequisites = listOf("python.strings"),
            estimatedMinutes = 20,
            orderIndex = 7,
            difficultyLabel = "Intermédiaire",
            language = ProgrammingLanguage.PYTHON,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Rendre tes programmes robustes",
                    bodyMarkdown = "Dans le monde réel, un fichier peut manquer ou un utilisateur peut saisir du texte au lieu d'un nombre. `try/except` et `with open(...)` protègent ton programme contre les plantages brutaux.",
                    simplifiedMarkdown = "Les tuples groupent des valeurs fixes ; `with open` ferme automatiquement tes fichiers ; `try/except` rattrape les erreurs prévues."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "Tuples, Context Managers et Exceptions",
                    bodyMarkdown = "• **Tuple** `(x, y)` : séquence immuable, idéale pour le déballage (`a, b = b, a`) et `enumerate()` / `zip()`.\n• **Fichier** : `with open(\"data.txt\", encoding=\"utf-8\") as f:` garantit la fermeture.\n• **Exceptions** : `try:` entoure le code risqué, `except ValueError:` capture l'erreur ciblée, `raise ValueError(...)` signale une donnée invalide.",
                    diagram = DiagramSpec(
                        title = "Flux try / except sécurisé",
                        mermaidCode = "graph TD\n  A[Bloc try] -->|Succès| B[Continuer]\n  A -->|ValueError| C[Bloc except]",
                        nodes = listOf(
                            DiagramNode("e1", "try:", "Tentative risquée", isHighlighted = true),
                            DiagramNode("e2", "except ValueError:", "Rattrapage ciblé"),
                            DiagramNode("e3", "finally / with:", "Libération garantie")
                        ),
                        altDescription = "Diagramme d'exécution d'un bloc try/except avec fermeture sécurisée."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Exemples tirés des manuels",
                    bodyMarkdown = "Conversion protégée et parcours avec `enumerate`.",
                    examples = listOf(
                        CodeExample(
                            title = "Validation d'entrée avec try/except",
                            explanation = "Motif défensif de Python for Everybody.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "saisie = \"abc\"\ntry:\n    nombre = int(saisie)\n    print(nombre * 2)\nexcept ValueError:\n    print(\"Entrée numérique attendue\")",
                            expectedOutput = "Entrée numérique attendue"
                        ),
                        CodeExample(
                            title = "Déballage avec enumerate",
                            explanation = "Obtenir rang et élément proprement (Think Python Ch. 12).",
                            language = ProgrammingLanguage.PYTHON,
                            code = "for idx, lettre in enumerate([\"a\", \"b\"]):\n    print(idx, lettre)",
                            expectedOutput = "0 a\n1 b"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Motif gardien sur ligne lue",
                    bodyMarkdown = "Toujours vérifier qu'une ligne découpée n'est pas vide avant d'accéder à `mots[0]`.",
                    examples = listOf(
                        CodeExample(
                            title = "Court-circuit protecteur",
                            explanation = "Si la ligne est vide, `len(mots) > 0` est `False` et `mots[0]` n'est pas évalué.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "mots = \"\".split()\nif len(mots) > 0 and mots[0] == \"From\":\n    print(mots[1])\nelse:\n    print(\"Ligne ignorée\")",
                            expectedOutput = "Ligne ignorée"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice guidé",
                    bodyMarkdown = "Protège une conversion entière avec `try/except ValueError`.",
                    exercise = ExerciseSpec(
                        id = "ex_py_exc_1",
                        title = "Convertisseur sécurisé",
                        statement = "Écris un bloc `try / except ValueError` pour convertir `texte = \"42\"` avec `int(texte)` et afficher le résultat, ou `\"Erreur\"` dans le `except`.",
                        language = ProgrammingLanguage.PYTHON,
                        starterCode = "texte = \"42\"\n# Protège int(texte) avec try / except ValueError\n",
                        hints = listOf(
                            "Commence par `try:` puis indente `valeur = int(texte)` et `print(valeur)`.",
                            "Ajoute `except ValueError:` suivi de `print(\"Erreur\")`."
                        ),
                        solutionCode = "texte = \"42\"\ntry:\n    valeur = int(texte)\n    print(valeur)\nexcept ValueError:\n    print(\"Erreur\")",
                        requiredPatterns = listOf("try:", "except", "int(", "print("),
                        expectedConsoleSnippet = "42"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Comprendre tuples et exceptions.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_py_exc_1",
                            type = QuizType.SINGLE_CHOICE,
                            prompt = "Quelle syntaxe crée un tuple contenant un seul entier `5` ?",
                            options = listOf("(5)", "[5]", "(5,)", "{5}"),
                            correctIndex = 2,
                            explanationFr = "En Python, c'est la virgule qui fait le tuple : `(5,)` est un tuple, alors que `(5)` vaut simplement l'entier `5`."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "Pièges classiques en gestion d'erreurs.",
                    bulletPoints = listOf(
                        "Écrire `except:` nu (attrape aussi `KeyboardInterrupt` ou masque des bugs de code).",
                        "Oublier `encoding=\"utf-8\"` lors de l'ouverture d'un fichier contenant des accents."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Code propre et sûr.",
                    bulletPoints = listOf(
                        "Utilise toujours `with open(...) as f:` au lieu de `open()` + `close()` manuel.",
                        "Cible l'exception la plus précise possible (`ValueError`, `KeyError`, `FileNotFoundError`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "Les tuples permettent le déballage sûr (`enumerate`, `zip`), `with open` sécurise les fichiers et `try/except` gère les erreurs attendues."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Cap sur l'extraction Regex, JSON et Data Science, ou explore la POO juste en parallèle !"
                )
            )
        ),
        Notion(
            id = "python.oop",
            courseId = "python",
            title = "Programmation orientée objet",
            description = "Concevoir des classes avec __init__, __str__, méthodes, self et héritage super().",
            prerequisites = listOf("python.functions", "python.lists"),
            estimatedMinutes = 22,
            orderIndex = 8,
            difficultyLabel = "Avancé",
            language = ProgrammingLanguage.PYTHON,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Modéliser des concepts métier",
                    bodyMarkdown = "Quand un programme grandit, regrouper données (attributs) et comportements (méthodes) au sein d'une `class` rend le code modulaire, lisible et réutilisable.",
                    simplifiedMarkdown = "Une classe est le plan d'une maison ; chaque objet créé avec `MaClasse(...)` est une maison construite sur ce plan."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "class, __init__, self et héritage",
                    bodyMarkdown = "• `def __init__(self, ...):` initialise les attributs de chaque instance via `self`.\n• `def __str__(self):` définit la représentation affichée par `print(objet)`.\n• **Héritage** : `class Enfant(Parent):` réutilise et spécialise `Parent`, en appelant `super().__init__(...)`.",
                    diagram = DiagramSpec(
                        title = "Classe -> Instance -> Méthodes",
                        mermaidCode = "graph TD\n  C[Classe Compte] -->|instanciation| I[objet c1]\n  I --> A[self.solde = 100]\n  I --> M[deposer(50)]",
                        nodes = listOf(
                            DiagramNode("o1", "class Compte", "Modèle abstrait"),
                            DiagramNode("o2", "__init__(self)", "Initialise l'état", isHighlighted = true),
                            DiagramNode("o3", "super()", "Appelle le parent")
                        ),
                        altDescription = "Diagramme montrant l'instanciation d'une classe via __init__ et l'accès aux attributs via self."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Classe claire avec __init__ et __str__",
                    bodyMarkdown = "Exemple inspiré d'OpenStax et Think Python Ch. 15-17.",
                    examples = listOf(
                        CodeExample(
                            title = "Classe Tache",
                            explanation = "Encapsule titre et état d'avancement avec méthode dédiée.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "class Tache:\n    def __init__(self, titre):\n        self.titre = titre\n        self.terminee = False\n\n    def valider(self):\n        self.terminee = True\n\nt = Tache(\"Lire Think Python\")\nt.valider()\nprint(t.terminee)",
                            expectedOutput = "True"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Héritage avec super()",
                    bodyMarkdown = "Une sous-classe hérite des méthodes du parent et ajoute ses propres attributs.",
                    examples = listOf(
                        CodeExample(
                            title = "CompteEpargne héritant de Compte",
                            explanation = "`super().__init__` délègue l'initialisation commune.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "class Compte:\n    def __init__(self, solde):\n        self.solde = solde\n\nclass CompteEpargne(Compte):\n    def __init__(self, solde, taux):\n        super().__init__(solde)\n        self.taux = taux\n\nc = CompteEpargne(1000, 0.03)\nprint(c.solde, c.taux)",
                            expectedOutput = "1000 0.03"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice pratique",
                    bodyMarkdown = "Définis une classe simple avec `__init__` et une méthode.",
                    exercise = ExerciseSpec(
                        id = "ex_py_oop_1",
                        title = "Classe Compteur",
                        statement = "Crée une classe `Compteur` avec `__init__(self)` initialisant `self.valeur = 0`, une méthode `incrementer(self)` qui ajoute 1 à `self.valeur`, puis instancie `c = Compteur()`, appelle `c.incrementer()` et affiche `c.valeur`.",
                        language = ProgrammingLanguage.PYTHON,
                        starterCode = "class Compteur:\n    def __init__(self):\n        self.valeur = 0\n\n    # Ajoute incrementer(self)\n",
                        hints = listOf(
                            "Dans `def incrementer(self):`, écris `self.valeur += 1`.",
                            "En dehors de la classe : `c = Compteur()`, `c.incrementer()`, `print(c.valeur)`."
                        ),
                        solutionCode = "class Compteur:\n    def __init__(self):\n        self.valeur = 0\n\n    def incrementer(self):\n        self.valeur += 1\n\nc = Compteur()\nc.incrementer()\nprint(c.valeur)",
                        requiredPatterns = listOf("class Compteur:", "def __init__(self", "def incrementer(self", "self.valeur", "print("),
                        expectedConsoleSnippet = "1"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Rôle de `self` en Python.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_py_oop_1",
                            type = QuizType.SINGLE_CHOICE,
                            prompt = "Que représente le paramètre `self` dans une méthode Python ?",
                            options = listOf("La classe parente", "L'instance courante sur laquelle la méthode est appelée", "Un mot-clé obligatoire pour toutes les fonctions", "Une variable globale"),
                            correctIndex = 1,
                            explanationFr = "`self` reçoit automatiquement la référence à l'objet précis (`c`) qui appelle la méthode (`c.incrementer()`)."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "À surveiller en POO.",
                    bulletPoints = listOf(
                        "Oublier `self` dans la signature d'une méthode (`TypeError: takes 0 positional arguments but 1 was given`).",
                        "Déclarer une liste mutable directement sur la classe (`items = []`) au lieu de `self.items = []` dans `__init__`."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Design objet propre.",
                    bulletPoints = listOf(
                        "Nomme tes classes en `PascalCase` (`CompteBancaire`) et les méthodes en `snake_case`.",
                        "Préfère la composition ou des classes Mixin ciblées à des héritages multiples profonds."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "Les classes encapsulent état (`__init__`) et comportement (`self`), tout en permettant la réutilisation via `super()`."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Tu sais maintenant structurer un vrai programme orienté objet en Python."
                )
            )
        ),
        Notion(
            id = "python.data_tools",
            courseId = "python",
            title = "Compréhensions, Regex et JSON",
            description = "Écrire du Python idiomatique : compréhensions, expressions régulières re et données JSON.",
            prerequisites = listOf("python.files_exceptions"),
            estimatedMinutes = 20,
            orderIndex = 9,
            difficultyLabel = "Avancé",
            language = ProgrammingLanguage.PYTHON,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Passer au Python expressif et connecté",
                    bodyMarkdown = "Pour traiter des données réelles (API web, journaux, jeux de données Data Science), Python combine les compréhensions concises, le module `re` et `json`.",
                    simplifiedMarkdown = "Transforme des listes en une ligne, extrais des motifs avec `re` et lis du JSON comme un dictionnaire Python."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "Compréhensions, raw strings r'...' et json",
                    bodyMarkdown = "• **Compréhension** : `[x * 2 for x in nums if x > 0]` crée une liste filtrée et transformée.\n• **Regex (`re`)** : `re.findall(r\"\\d+\", texte)` extrait toutes les séquences de chiffres (toujours utiliser `r\"...\"`).\n• **JSON** : `json.loads(chaine)` transforme une réponse JSON en `dict`/`list` Python.",
                    diagram = DiagramSpec(
                        title = "Pipeline de traitement de données",
                        mermaidCode = "graph LR\n  A[Texte brut / JSON] --> B[json.loads / re.findall]\n  B --> C[Compréhension filtrée]\n  C --> D[Résultat propre]",
                        nodes = listOf(
                            DiagramNode("p1", "JSON / Texte", "Entrée brute"),
                            DiagramNode("p2", "re / json.loads", "Extraction structurée", isHighlighted = true),
                            DiagramNode("p3", "[expr for x if ...]", "Filtrage Pythonique")
                        ),
                        altDescription = "Pipeline de transformation : texte ou JSON vers dictionnaire puis compréhension filtrée."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Compréhension et décodage JSON",
                    bodyMarkdown = "Des motifs utilisés quotidiennement en développement Python et Data.",
                    examples = listOf(
                        CodeExample(
                            title = "Compréhension avec filtre",
                            explanation = "Garde uniquement les scores >= 10 et les double (Think Python Ch. 19).",
                            language = ProgrammingLanguage.PYTHON,
                            code = "notes = [8, 12, 16]\nvalides = [n for n in notes if n >= 10]\nprint(valides)",
                            expectedOutput = "[12, 16]"
                        ),
                        CodeExample(
                            title = "Extraction avec re.findall",
                            explanation = "Raw string `r\"\\d+\"` pour trouver tous les nombres (PY4E Ch. 11).",
                            language = ProgrammingLanguage.PYTHON,
                            code = "import re\nextrait = re.findall(r\"\\d+\", \"Port 8080 et code 200\")\nprint(extrait)",
                            expectedOutput = "['8080', '200']"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Parser du JSON proprement",
                    bodyMarkdown = "`json.loads()` convertit instantanément un texte JSON en dictionnaire exploitable.",
                    examples = listOf(
                        CodeExample(
                            title = "Lecture d'un profil JSON",
                            explanation = "Accès sécurisé avec `.get()` après `json.loads()`.",
                            language = ProgrammingLanguage.PYTHON,
                            code = "import json\npayload = '{\"user\": \"Nora\", \"niveau\": 4}'\ndata = json.loads(payload)\nprint(data.get(\"user\"))",
                            expectedOutput = "Nora"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice pratique",
                    bodyMarkdown = "Écris une compréhension de liste filtrée.",
                    exercise = ExerciseSpec(
                        id = "ex_py_data_1",
                        title = "Filtrer les entiers pairs",
                        statement = "À partir de `nombres = [1, 2, 3, 4, 5, 6]`, construis `pairs` par compréhension de liste contenant les nombres pairs (`n % 2 == 0`), puis affiche `pairs`.",
                        language = ProgrammingLanguage.PYTHON,
                        starterCode = "nombres = [1, 2, 3, 4, 5, 6]\n# Écris ta compréhension de liste ci-dessous\n",
                        hints = listOf(
                            "Forme générale : `[n for n in nombres if condition]`.",
                            "La condition de parité est `n % 2 == 0`."
                        ),
                        solutionCode = "nombres = [1, 2, 3, 4, 5, 6]\npairs = [n for n in nombres if n % 2 == 0]\nprint(pairs)",
                        requiredPatterns = listOf("[", "for ", " in ", "if ", "% 2", "print("),
                        expectedConsoleSnippet = "[2, 4, 6]"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Regex et compréhensions.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_py_data_1",
                            type = QuizType.SINGLE_CHOICE,
                            prompt = "Pourquoi préfixe-t-on une regex Python par `r` comme dans `r\"\\d+\"` ?",
                            options = listOf("Pour accélérer la compilation C", "Pour créer une raw string où \\ n'est pas interprété comme échappement Python", "Pour activer la recherche insensible à la casse", "Pour rendre le motif optionnel"),
                            correctIndex = 1,
                            explanationFr = "Une raw string (`r'...'`) transmet littéralement `\\d` au moteur `re` sans que Python n'essaie d'interpréter `\\` avant."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "Pièges courants sur les données et regex.",
                    bulletPoints = listOf(
                        "Écrire une compréhension imbriquée illisible sur 3 niveaux (préfère une boucle claire).",
                        "Oublier le quantifieur non-gourmand `+?` lors de l'extraction entre balises (`r\"<.+?>\"`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Clarté et maintenabilité.",
                    bulletPoints = listOf(
                        "Combine `json.loads(...)` avec `.get()` pour tolérer les champs optionnels d'API.",
                        "Pour des données tabulaires volumineuses, passe ensuite à NumPy (`ndarray`) et Pandas (`DataFrame`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "Compréhensions, `re` (raw strings) et `json` complètent l'arsenal Python pour automatiser et analyser des données réelles."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Félicitations ! Tu maîtrises tout le parcours Python de base jusqu'aux outils de données."
                )
            )
        )
    )
}
