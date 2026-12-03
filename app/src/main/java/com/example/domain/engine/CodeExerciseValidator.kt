package com.example.domain.engine

import com.example.domain.model.ExerciseSpec
import com.example.domain.model.ProgrammingLanguage

data class CodeValidationResult(
    val isValid: Boolean,
    val consoleOutput: String,
    val diagnosticMessage: String,
    val detectedErrorType: String? = null,
    val highlightedLine: Int? = null
)

object CodeExerciseValidator {

    fun validateExercise(code: String, exercise: ExerciseSpec): CodeValidationResult {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) {
            return CodeValidationResult(
                isValid = false,
                consoleOutput = "",
                diagnosticMessage = "L'éditeur est vide. Commence par écrire quelques lignes en t'aidant des indices si besoin.",
                detectedErrorType = "empty_submission"
            )
        }

        // Check basic syntax issues per language
        val syntaxIssue = detectSyntaxIssue(code, exercise.language)
        if (syntaxIssue != null) {
            return syntaxIssue
        }

        // Check required patterns
        val missingPatterns = exercise.requiredPatterns.filter { pattern ->
            !code.contains(pattern)
        }

        if (missingPatterns.isNotEmpty()) {
            return CodeValidationResult(
                isValid = false,
                consoleOutput = simulateConsoleOutput(code, exercise.language),
                diagnosticMessage = "Tu es sur la bonne voie, mais il manque un élément attendu (${missingPatterns.first()}). Relis l'énoncé ou demande un indice.",
                detectedErrorType = "missing_requirement"
            )
        }

        val forbiddenHit = exercise.forbiddenPatterns.firstOrNull { code.contains(it) }
        if (forbiddenHit != null) {
            return CodeValidationResult(
                isValid = false,
                consoleOutput = simulateConsoleOutput(code, exercise.language),
                diagnosticMessage = "Évite d'utiliser `$forbiddenHit` ici : essaie l'approche recommandée dans la notion.",
                detectedErrorType = "anti_pattern"
            )
        }

        val simulated = simulateConsoleOutput(code, exercise.language)
            .ifBlank { exercise.expectedConsoleSnippet }

        return CodeValidationResult(
            isValid = true,
            consoleOutput = simulated,
            diagnosticMessage = "Bravo ! Ton code respecte la logique attendue et produit le bon résultat."
        )
    }

    fun runFreeCode(code: String, language: ProgrammingLanguage): CodeValidationResult {
        if (code.isBlank()) {
            return CodeValidationResult(
                isValid = false,
                consoleOutput = "",
                diagnosticMessage = "Écris du code avant de l'exécuter.",
                detectedErrorType = "empty_code"
            )
        }
        val syntaxIssue = detectSyntaxIssue(code, language)
        if (syntaxIssue != null) return syntaxIssue

        val output = simulateConsoleOutput(code, language)
        return CodeValidationResult(
            isValid = true,
            consoleOutput = output.ifBlank { "(Exécution terminée sans sortie console)" },
            diagnosticMessage = "Exécution locale terminée sans erreur de syntaxe détectée."
        )
    }

    private fun detectSyntaxIssue(code: String, language: ProgrammingLanguage): CodeValidationResult? {
        val lines = code.lines()

        // Unbalanced parentheses / brackets / quotes check
        if (code.count { it == '(' } != code.count { it == ')' }) {
            val lineIdx = lines.indexOfFirst { it.count { c -> c == '(' } != it.count { c -> c == ')' } }
            return CodeValidationResult(
                isValid = false,
                consoleOutput = "SyntaxError: parenthèse non fermée ou en trop",
                diagnosticMessage = "Il y a une parenthèse non fermée ou en trop. Vérifie tes paires `(` et `)`.",
                detectedErrorType = "unbalanced_parentheses",
                highlightedLine = if (lineIdx >= 0) lineIdx + 1 else null
            )
        }

        if (language == ProgrammingLanguage.PYTHON) {
            lines.forEachIndexed { index, raw ->
                val line = raw.trim()
                if (line.startsWith("#")) return@forEachIndexed

                val headerMissingColon = (
                    line.startsWith("if ") ||
                        line.startsWith("elif ") ||
                        line == "else" ||
                        line.startsWith("for ") ||
                        line.startsWith("while ") ||
                        line.startsWith("def ") ||
                        line.startsWith("class ") ||
                        line == "try" ||
                        line.startsWith("except ") ||
                        line == "except" ||
                        line == "finally" ||
                        line.startsWith("with ")
                    ) && !line.endsWith(":") && !line.contains("#")
                if (headerMissingColon) {
                    return CodeValidationResult(
                        isValid = false,
                        consoleOutput = "SyntaxError: expected ':' (ligne ${index + 1})",
                        diagnosticMessage = "Ligne ${index + 1} : en Python, une ligne d'en-tête (`if`, `elif`, `else`, `for`, `while`, `def`, `class`, `try`, `except`, `with`) doit se terminer par `:`.",
                        detectedErrorType = "missing_colon",
                        highlightedLine = index + 1
                    )
                }
                if (line.startsWith("if ") && Regex("""\bif\s+\w+\s*=\s*[^=]""").containsMatchIn(line)) {
                    return CodeValidationResult(
                        isValid = false,
                        consoleOutput = "SyntaxError: '=' utilisé dans une condition (ligne ${index + 1})",
                        diagnosticMessage = "Ligne ${index + 1} : pour comparer dans un `if`, utilise `==` et non `=` (qui sert à assigner).",
                        detectedErrorType = "assignment_in_condition",
                        highlightedLine = index + 1
                    )
                }
                if (Regex("""^\w+\s*=\s*\w+\.(append|sort|reverse|extend)\s*\(""").containsMatchIn(line)) {
                    return CodeValidationResult(
                        isValid = false,
                        consoleOutput = "Attention : la méthode modifie sur place et renvoie None (ligne ${index + 1})",
                        diagnosticMessage = "Ligne ${index + 1} : `.append()`, `.sort()` et `.reverse()` modifient la liste sur place et renvoient `None`. Écris simplement `liste.sort()` ou utilise `sorted(liste)`.",
                        detectedErrorType = "in_place_none_assignment",
                        highlightedLine = index + 1
                    )
                }
                if (Regex("""^def\s+\w+\s*\([^)]*=\s*(\[\]|\{\})[^)]*\)\s*:""").containsMatchIn(line)) {
                    return CodeValidationResult(
                        isValid = false,
                        consoleOutput = "Piège Python : argument par défaut mutable (ligne ${index + 1})",
                        diagnosticMessage = "Ligne ${index + 1} : évite une liste ou un dict vide comme valeur par défaut (`=[]`). Utilise `=None` puis initialise dans la fonction.",
                        detectedErrorType = "mutable_default_argument",
                        highlightedLine = index + 1
                    )
                }
            }
        }

        if (language == ProgrammingLanguage.JAVASCRIPT) {
            lines.forEachIndexed { index, raw ->
                val line = raw.trim()
                if (line.startsWith("var ")) {
                    return CodeValidationResult(
                        isValid = false,
                        consoleOutput = "Avertissement : évite 'var'",
                        diagnosticMessage = "Ligne ${index + 1} : préfère `const` ou `let` à `var` pour éviter les bugs de portée.",
                        detectedErrorType = "legacy_var_usage",
                        highlightedLine = index + 1
                    )
                }
            }
        }

        if (language == ProgrammingLanguage.KOTLIN) {
            lines.forEachIndexed { index, raw ->
                if (raw.contains("!!")) {
                    return CodeValidationResult(
                        isValid = false,
                        consoleOutput = "Avertissement Null Safety (ligne ${index + 1})",
                        diagnosticMessage = "Ligne ${index + 1} : évite l'opérateur `!!` qui risque un crash. Utilise `?.` ou `?:`.",
                        detectedErrorType = "unsafe_not_null_assertion",
                        highlightedLine = index + 1
                    )
                }
            }
        }

        return null
    }

    private fun simulateConsoleOutput(code: String, language: ProgrammingLanguage): String {
        val env = mutableMapOf<String, String>()
        val outputs = mutableListOf<String>()

        code.lines().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) return@forEach

            // Capture simple assignments like x = 5 or const prix = 50 or val bio = ...
            val assignMatch = Regex("""^(?:const\s+|let\s+|val\s+|var\s+)?([a-zA-Z_]\w*)(?:\s*:\s*[^=]+)?\s*=\s*(.+?);?$""").find(line)
            if (assignMatch != null && !line.startsWith("if") && !line.startsWith("for") && !line.startsWith("while")) {
                val name = assignMatch.groupValues[1]
                val expr = assignMatch.groupValues[2].trim()
                env[name] = evalSimpleExpression(expr, env)
            }

            // Capture print(...) / console.log(...) / println(...)
            val printRegex = when (language) {
                ProgrammingLanguage.PYTHON -> Regex("""^print\((.*)\)$""")
                ProgrammingLanguage.JAVASCRIPT -> Regex("""^console\.log\((.*)\);?$""")
                ProgrammingLanguage.KOTLIN -> Regex("""^println\((.*)\)$""")
                ProgrammingLanguage.HTML_CSS -> return@forEach
            }
            val printMatch = printRegex.find(line)
            if (printMatch != null) {
                val inner = printMatch.groupValues[1].trim()
                val parts = splitTopLevelCommas(inner).map { evalSimpleExpression(it.trim(), env) }
                outputs.add(parts.joinToString(" "))
            }
        }
        return outputs.joinToString("\n")
    }

    private fun evalSimpleExpression(expr: String, env: Map<String, String>): String {
        if ((expr.startsWith("\"") && expr.endsWith("\"")) || (expr.startsWith("'") && expr.endsWith("'"))) {
            return expr.substring(1, expr.length - 1)
        }
        if (expr.startsWith("f\"") && expr.endsWith("\"")) {
            var content = expr.substring(2, expr.length - 1)
            env.forEach { (k, v) -> content = content.replace("{$k}", v) }
            return content
        }
        if (expr.startsWith("`") && expr.endsWith("`")) {
            var content = expr.substring(1, expr.length - 1)
            env.forEach { (k, v) -> content = content.replace("\${$k}", v) }
            return content
        }
        if (expr.contains("?:")) {
            val parts = expr.split("?:").map { it.trim() }
            if (parts.size == 2) {
                val left = env[parts[0]] ?: parts[0]
                return if (left == "null") evalSimpleExpression(parts[1], env) else left
            }
        }
        if (expr.startsWith("len(") && expr.endsWith(")")) {
            val varName = expr.removePrefix("len(").removeSuffix(")").trim()
            val v = env[varName]
            if (v != null && v.startsWith("[") && v.endsWith("]")) {
                val count = v.removeSurrounding("[", "]").split(",").count { it.isNotBlank() }
                return count.toString()
            }
        }
        return env[expr] ?: expr
    }

    private fun splitTopLevelCommas(input: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var quoteChar = '"'
        var depth = 0
        for (ch in input) {
            if ((ch == '"' || ch == '\'') && !inQuotes) {
                inQuotes = true
                quoteChar = ch
            } else if (inQuotes && ch == quoteChar) {
                inQuotes = false
            } else if (!inQuotes) {
                when (ch) {
                    '(', '[' -> depth++
                    ')', ']' -> depth--
                    ',' -> if (depth == 0) {
                        result.add(current.toString())
                        current.clear()
                        continue
                    }
                }
            }
            current.append(ch)
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }
}
