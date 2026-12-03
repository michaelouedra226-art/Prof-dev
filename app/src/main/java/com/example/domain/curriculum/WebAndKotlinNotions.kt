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

object WebAndKotlinNotions {
    val htmlCssNotions: List<Notion> = listOf(
        Notion(
            id = "html.structure",
            courseId = "html_css",
            title = "Structure sémantique HTML5",
            description = "Construire des pages accessibles avec les balises sémantiques.",
            prerequisites = emptyList(),
            estimatedMinutes = 12,
            orderIndex = 1,
            difficultyLabel = "Fondamental",
            language = ProgrammingLanguage.HTML_CSS,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Le squelette du web",
                    bodyMarkdown = "HTML décrit le sens du contenu (titres, paragraphes, navigation, boutons), pas son apparence. Une structure sémantique aide les navigateurs, les moteurs de recherche et les lecteurs d'écran.",
                    simplifiedMarkdown = "Pense au HTML comme à la charpente d'une maison : chaque balise indique le rôle d'un bloc."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "Balises ouvrantes, fermantes et hiérarchie",
                    bodyMarkdown = "Une balise s'écrit `<nom>contenu</nom>`. Les balises sémantiques majeures sont `<header>`, `<main>`, `<section>`, `<article>`, `<footer>`, `<h1>` à `<h6>`, `<p>` et `<button>`.",
                    diagram = DiagramSpec(
                        title = "Arbre DOM sémantique",
                        mermaidCode = "graph TD\n  B[body] --> H[header]\n  B --> M[main]\n  M --> S[section]",
                        nodes = listOf(
                            DiagramNode("h1", "<body>", "Racine visible"),
                            DiagramNode("h2", "<header> / <main>", "Zones structurantes", isHighlighted = true),
                            DiagramNode("h3", "<h1>, <p>, <button>", "Contenu sémantique")
                        ),
                        altDescription = "Hiérarchie DOM montrant body contenant header et main."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Carte de profil HTML5",
                    bodyMarkdown = "Exemple propre avec titre et bouton d'action.",
                    examples = listOf(
                        CodeExample(
                            title = "Section de présentation",
                            explanation = "Séparation claire entre titre principal et paragraphe.",
                            language = ProgrammingLanguage.HTML_CSS,
                            code = "<main>\n  <h1>Portfolio</h1>\n  <p>Développeuse Android & Web.</p>\n  <button>Me contacter</button>\n</main>"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Aperçu HTML en direct",
                    bodyMarkdown = "Voici le rendu réel dans la WebView intégrée.",
                    htmlDemo = "<div style='font-family:sans-serif;padding:16px;border-radius:16px;background:#FFF0E6;color:#1A1A1A;'>" +
                        "<h2 style='margin:0 0 8px 0;color:#FF6B00;'>Carte Sémantique</h2>" +
                        "<p style='margin:0 0 12px 0;'>Un HTML propre est lisible partout.</p>" +
                        "<button style='background:#FF6B00;color:#fff;border:none;padding:10px 16px;border-radius:10px;font-weight:600;'>Action</button>" +
                        "</div>"
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice pratique",
                    bodyMarkdown = "Écris une section HTML sémantique et teste son aperçu.",
                    exercise = ExerciseSpec(
                        id = "ex_html_1",
                        title = "Carte d'accueil",
                        statement = "Crée une balise `<main>` contenant un titre `<h1>` et un paragraphe `<p>`.",
                        language = ProgrammingLanguage.HTML_CSS,
                        starterCode = "<main>\n  <!-- Ajoute un h1 et un p -->\n</main>",
                        hints = listOf(
                            "Place `<h1>Mon titre</h1>` à l'intérieur de `<main>`.",
                            "Ajoute ensuite `<p>Un court texte</p>` avant `</main>`."
                        ),
                        solutionCode = "<main>\n  <h1>Bienvenue</h1>\n  <p>Mon premier composant sémantique.</p>\n</main>",
                        requiredPatterns = listOf("<main>", "<h1>", "</h1>", "<p>", "</p>", "</main>")
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Choisis la bonne pratique sémantique.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_html_1",
                            type = QuizType.SINGLE_CHOICE,
                            prompt = "Quelle balise utiliser pour une action cliquable qui soumet ou déclenche une action sur la page ?",
                            options = listOf("<div>", "<button>", "<span>", "<p>"),
                            correctIndex = 1,
                            explanationFr = "`<button>` est accessible au clavier et reconnu nativement par les lecteurs d'écran."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "À éviter en HTML.",
                    bulletPoints = listOf(
                        "Utiliser `<div>` pour tout alors qu'une balise sémantique (`<header>`, `<button>`) existe.",
                        "Sauter des niveaux de titres (passer directement de `<h1>` à `<h4>`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Accessibilité dès le premier jour.",
                    bulletPoints = listOf(
                        "Un seul `<h1>` principal par page.",
                        "Toujours ajouter un attribut `alt` descriptif aux images."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "HTML5 donne du sens et de l'accessibilité au document grâce aux balises structurantes."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Tu peux maintenant habiller cette structure avec le Box Model CSS."
                )
            )
        ),
        Notion(
            id = "css.boxmodel",
            courseId = "html_css",
            title = "CSS Box Model et Flexbox",
            description = "Maîtriser les marges, bordures, paddings et l'alignement flexible.",
            prerequisites = listOf("html.structure"),
            estimatedMinutes = 15,
            orderIndex = 2,
            difficultyLabel = "Intermédiaire",
            language = ProgrammingLanguage.HTML_CSS,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Chaque élément est une boîte",
                    bodyMarkdown = "En CSS, tout élément HTML occupe une boîte rectangulaire composée de quatre couches : contenu, padding, bordure et margin.",
                    simplifiedMarkdown = "`padding` = espace intérieur ; `margin` = espace extérieur entre deux cartes."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "box-sizing et display: flex",
                    bodyMarkdown = "Avec `box-sizing: border-box;`, la largeur déclarée inclut padding et bordure.\nAvec `display: flex; gap: 12px;`, les enfants s'alignent en ligne ou en colonne facilement.",
                    diagram = DiagramSpec(
                        title = "Les 4 couches du Box Model",
                        mermaidCode = "graph LR\n  M[Margin] --> B[Border] --> P[Padding] --> C[Content]",
                        nodes = listOf(
                            DiagramNode("bm1", "Margin", "Espace externe"),
                            DiagramNode("bm2", "Border + Padding", "Cadre et respiration interne", isHighlighted = true),
                            DiagramNode("bm3", "Content", "Texte ou image")
                        ),
                        altDescription = "Couches concentriques du modèle de boîte CSS : margin, border, padding et content."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Carte stylisée en Flexbox",
                    bodyMarkdown = "Style minimaliste avec coins arrondis et espacement.",
                    examples = listOf(
                        CodeExample(
                            title = "Conteneur Flex",
                            explanation = "Aligne deux cartes côte à côte avec un écart de 12px.",
                            language = ProgrammingLanguage.HTML_CSS,
                            code = "<style>\n  .row { display: flex; gap: 12px; }\n  .card { padding: 16px; border-radius: 16px; background: #FFF0E6; }\n</style>\n<div class='row'><div class='card'>A</div><div class='card'>B</div></div>"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Démonstration Box Model + Flex",
                    bodyMarkdown = "Observe l'espacement interne (`padding`) et externe (`gap`).",
                    htmlDemo = "<div style='display:flex;gap:12px;font-family:sans-serif;'>" +
                        "<div style='flex:1;padding:16px;border:2px solid #FF6B00;border-radius:16px;background:#FFF0E6;color:#1A1A1A;'><strong>Bloc 1</strong><br/>padding: 16px</div>" +
                        "<div style='flex:1;padding:16px;border:2px solid #1A1A1A;border-radius:16px;background:#FFFFFF;color:#1A1A1A;'><strong>Bloc 2</strong><br/>gap: 12px</div>" +
                        "</div>"
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice pratique",
                    bodyMarkdown = "Crée une carte avec `padding` et `border-radius`.",
                    exercise = ExerciseSpec(
                        id = "ex_css_1",
                        title = "Carte minimaliste",
                        statement = "Ajoute `display: flex;` et `padding: 16px;` dans le bloc `<style>` pour styliser `.carte`.",
                        language = ProgrammingLanguage.HTML_CSS,
                        starterCode = "<style>\n  .boite {\n    /* Ajoute display: flex et gap: 12px */\n  }\n  .carte {\n    /* Ajoute padding: 16px */\n    background: #FFF0E6;\n  }\n</style>\n<div class='boite'><div class='carte'>Bonjour CSS</div></div>",
                        hints = listOf(
                            "Dans `.boite`, écris `display: flex; gap: 12px;`.",
                            "Dans `.carte`, écris `padding: 16px; border-radius: 12px;`."
                        ),
                        solutionCode = "<style>\n  .boite {\n    display: flex;\n    gap: 12px;\n  }\n  .carte {\n    padding: 16px;\n    border-radius: 12px;\n    background: #FFF0E6;\n  }\n</style>\n<div class='boite'><div class='carte'>Bonjour CSS</div></div>",
                        requiredPatterns = listOf("display:", "flex", "padding:", "16px")
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Distingue padding et margin.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_css_1",
                            type = QuizType.SINGLE_CHOICE,
                            prompt = "Quelle propriété crée de l'espace entre le texte d'un bouton et sa bordure ?",
                            options = listOf("margin", "padding", "gap", "z-index"),
                            correctIndex = 1,
                            explanationFr = "`padding` contrôle l'espace intérieur entre le contenu et la bordure."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "Points à vérifier.",
                    bulletPoints = listOf(
                        "Oublier le point-virgule `;` entre deux déclarations CSS.",
                        "Confondre `justify-content` (axe principal) et `align-items` (axe croisé) en Flexbox."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "CSS maintenable.",
                    bulletPoints = listOf(
                        "Utilise `gap` dans les conteneurs Flex au lieu de multiplier les marges latérales.",
                        "Applique `box-sizing: border-box;` globalement pour éviter les débordements."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "Le Box Model gère les espaces internes/externes et Flexbox orchestre l'alignement responsif."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Prêt à ajouter de l'interactivité avec JavaScript."
                )
            )
        )
    )

    val jsNotions: List<Notion> = listOf(
        Notion(
            id = "js.variables",
            courseId = "javascript",
            title = "let, const et fonctions fléchées",
            description = "Écrire du JavaScript moderne sûr et expressif.",
            prerequisites = emptyList(),
            estimatedMinutes = 14,
            orderIndex = 1,
            difficultyLabel = "Fondamental",
            language = ProgrammingLanguage.JAVASCRIPT,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "Donner vie aux pages et applications",
                    bodyMarkdown = "JavaScript rend les interfaces interactives. Aujourd'hui, on déclare les variables avec `const` et `let` plutôt que l'ancien `var`.",
                    simplifiedMarkdown = "Utilise `const` par défaut, et `let` uniquement si la variable doit être réassignée."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "const, let et comparaisons strictes ===",
                    bodyMarkdown = "`const` empêche la réassignation de la référence. `let` l'autorise.\nToujours utiliser `===` (égalité stricte avec vérification de type) plutôt que `==`.",
                    diagram = DiagramSpec(
                        title = "Choix entre const et let",
                        mermaidCode = "graph TD\n  A[Nouvelle variable] -->|Valeur fixe| B[const]\n  A -->|Sera modifiée| C[let]",
                        nodes = listOf(
                            DiagramNode("j1", "const (défaut)", "Référence immuable", isHighlighted = true),
                            DiagramNode("j2", "let", "Pour compteurs / états"),
                            DiagramNode("j3", "=== strict", "Compare valeur ET type")
                        ),
                        altDescription = "Règle de choix entre const par défaut et let si réassignation nécessaire."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Exemples modernes ES6+",
                    bodyMarkdown = "Template literals et arrow functions.",
                    examples = listOf(
                        CodeExample(
                            title = "Fonction fléchée",
                            explanation = "Syntaxe concise pour transformer une valeur.",
                            language = ProgrammingLanguage.JAVASCRIPT,
                            code = "const doubler = (n) => n * 2;\nconsole.log(doubler(7));",
                            expectedOutput = "14"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "Template literals",
                    bodyMarkdown = "Les backticks `` ` `` permettent l'interpolation `\${...}`.",
                    examples = listOf(
                        CodeExample(
                            title = "Message dynamique",
                            explanation = "Interpolation directe dans une chaîne.",
                            language = ProgrammingLanguage.JAVASCRIPT,
                            code = "const nom = \"Yanis\";\nconsole.log(`Bienvenue \${nom}`);",
                            expectedOutput = "Bienvenue Yanis"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice pratique",
                    bodyMarkdown = "Écris une constante et une fonction fléchée.",
                    exercise = ExerciseSpec(
                        id = "ex_js_1",
                        title = "Calcul de remise",
                        statement = "Déclare `const prix = 50;` et une fonction fléchée `const avecRemise = (p) => p - 10;`, puis affiche avec `console.log(avecRemise(prix));`.",
                        language = ProgrammingLanguage.JAVASCRIPT,
                        starterCode = "const prix = 50;\n// Écris avecRemise et console.log\n",
                        hints = listOf(
                            "Écris `const avecRemise = (p) => p - 10;`.",
                            "Termine par `console.log(avecRemise(prix));`."
                        ),
                        solutionCode = "const prix = 50;\nconst avecRemise = (p) => p - 10;\nconsole.log(avecRemise(prix));",
                        requiredPatterns = listOf("const ", "=>", "console.log("),
                        expectedConsoleSnippet = "40"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Vérifie la portée et `===`.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_js_1",
                            type = QuizType.CODE_PREDICTION,
                            prompt = "Que retourne `5 === \"5\"` en JavaScript ?",
                            options = listOf("true", "false", "undefined", "NaN"),
                            correctIndex = 1,
                            explanationFr = "`===` compare la valeur ET le type. `number` et `string` étant différents, le résultat est `false`."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "Pièges classiques JS.",
                    bulletPoints = listOf(
                        "Utiliser `==` qui convertit silencieusement les types (`\"0\" == 0` vaut `true`).",
                        "Tenter de réassigner une variable déclarée avec `const` (`TypeError`)."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "JavaScript moderne.",
                    bulletPoints = listOf(
                        "Toujours déclarer avec `const` en premier choix.",
                        "Bannir `var` pour éviter les bugs de portée."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "`const` / `let`, `===` et les fonctions fléchées constituent la base d'un JavaScript propre et prévisible."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Explore ensuite les tableaux (`.map`, `.filter`) ou le parcours Kotlin."
                )
            )
        )
    )

    val kotlinNotions: List<Notion> = listOf(
        Notion(
            id = "kotlin.basics",
            courseId = "kotlin",
            title = "val, var et Null Safety en Kotlin",
            description = "Découvrir les fondamentaux sûrs de Kotlin pour Android.",
            prerequisites = emptyList(),
            estimatedMinutes = 15,
            orderIndex = 1,
            difficultyLabel = "Fondamental",
            language = ProgrammingLanguage.KOTLIN,
            sections = listOf(
                NotionSection(
                    type = NotionSectionType.INTRODUCTION,
                    headline = "La sécurité dès la compilation",
                    bodyMarkdown = "Kotlin est le langage officiel d'Android. Sa force majeure est d'empêcher les erreurs de référence nulle (`NullPointerException`) avant même de lancer l'application.",
                    simplifiedMarkdown = "`val` ne change pas (immuable) ; `var` peut changer. Un `?` autorise explicitement `null`."
                ),
                NotionSection(
                    type = NotionSectionType.THEORY,
                    headline = "val vs var et opérateurs ?. / ?:",
                    bodyMarkdown = "• `val nom: String = \"Amina\"` (immuable, recommandé)\n• `var score: Int = 0` (mutable)\n• `String?` peut valoir `null`, `String` jamais.\n• `nom?.length ?: 0` utilise l'opérateur Elvis `?:` pour fournir une valeur par défaut.",
                    diagram = DiagramSpec(
                        title = "Null Safety Kotlin",
                        mermaidCode = "graph LR\n  A[String] -->|Jamais null| B[Accès direct]\n  C[String?] -->|Peut être null| D[?. et ?: Elvis]",
                        nodes = listOf(
                            DiagramNode("k1", "val (immuable)", "Prioritaire en Kotlin"),
                            DiagramNode("k2", "Type?", "Nullable explicite"),
                            DiagramNode("k3", "?. et ?:", "Chaîne sûre + défaut", isHighlighted = true)
                        ),
                        altDescription = "Séparation entre types non-nullables et types nullables protégés par ?. et ?:."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXAMPLES,
                    headline = "Exemples Kotlin idiomatiques",
                    bodyMarkdown = "Protection élégante contre `null`.",
                    examples = listOf(
                        CodeExample(
                            title = "Opérateur Elvis",
                            explanation = "Fournit un repli propre sans `if/else` verbeux.",
                            language = ProgrammingLanguage.KOTLIN,
                            code = "val pseudo: String? = null\nval affichage = pseudo ?: \"Invité\"\nprintln(affichage)",
                            expectedOutput = "Invité"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.DEMONSTRATION,
                    headline = "data class concise",
                    bodyMarkdown = "Kotlin génère automatiquement `equals`, `hashCode`, `toString` et `copy`.",
                    examples = listOf(
                        CodeExample(
                            title = "Modèle immuable",
                            explanation = "Déclaration en une ligne.",
                            language = ProgrammingLanguage.KOTLIN,
                            code = "data class NotionStat(val titre: String, val score: Int)\nval stat = NotionStat(\"Variables\", 100)\nprintln(stat)",
                            expectedOutput = "NotionStat(titre=Variables, score=100)"
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.EXERCISE,
                    headline = "Exercice pratique",
                    bodyMarkdown = "Utilise `val` et l'opérateur Elvis `?:`.",
                    exercise = ExerciseSpec(
                        id = "ex_kt_1",
                        title = "Nom d'affichage sécurisé",
                        statement = "Avec `val bio: String? = null`, déclare `val texte = bio ?: \"Aucune bio\"` et affiche-le avec `println(texte)`.",
                        language = ProgrammingLanguage.KOTLIN,
                        starterCode = "val bio: String? = null\n// Utilise ?: et println\n",
                        hints = listOf(
                            "Écris `val texte = bio ?: \"Aucune bio\"`.",
                            "Termine par `println(texte)`."
                        ),
                        solutionCode = "val bio: String? = null\nval texte = bio ?: \"Aucune bio\"\nprintln(texte)",
                        requiredPatterns = listOf("val ", "?:", "println("),
                        expectedConsoleSnippet = "Aucune bio"
                    )
                ),
                NotionSection(
                    type = NotionSectionType.QUIZ,
                    headline = "Vérification",
                    bodyMarkdown = "Teste ta compréhension de la Null Safety.",
                    quiz = listOf(
                        QuizQuestionSpec(
                            id = "q_kt_1",
                            type = QuizType.SINGLE_CHOICE,
                            prompt = "Pourquoi faut-il éviter `!!` en Kotlin ?",
                            options = listOf(
                                "Il ralentit la compilation",
                                "Il provoque un crash NullPointerException si la valeur est null",
                                "Il est réservé aux boucles",
                                "Il convertit en String"
                            ),
                            correctIndex = 1,
                            explanationFr = "`!!` force le déballage et fait planter l'application si l'objet vaut `null`. Préfère `?.` et `?:`."
                        )
                    )
                ),
                NotionSection(
                    type = NotionSectionType.COMMON_MISTAKES,
                    headline = "Erreurs fréquentes",
                    bodyMarkdown = "Pièges courants des débutants Kotlin.",
                    bulletPoints = listOf(
                        "Abuser de `!!` au lieu de traiter le cas `null` proprement.",
                        "Déclarer avec `var` des valeurs qui ne changent jamais."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.BEST_PRACTICES,
                    headline = "Bonnes pratiques",
                    bodyMarkdown = "Style Kotlin professionnel.",
                    bulletPoints = listOf(
                        "Privilégie toujours `val` et l'immutabilité.",
                        "Exploite `?.`, `?:` et `when` pour un code expressif et sûr."
                    )
                ),
                NotionSection(
                    type = NotionSectionType.SUMMARY,
                    headline = "Résumé",
                    bodyMarkdown = "Kotlin combine concision (`val`, `data class`) et sécurité stricte (`?`, `?.`, `?:`) dès la compilation."
                ),
                NotionSection(
                    type = NotionSectionType.REVISION,
                    headline = "Révision",
                    bodyMarkdown = "Tu as posé des bases solides pour le développement Android moderne."
                )
            )
        )
    )
}
