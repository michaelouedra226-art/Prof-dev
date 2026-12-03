package com.example

import com.example.domain.curriculum.CurriculumCatalog
import com.example.domain.curriculum.PythonKnowledgeBase
import com.example.domain.engine.CodeExerciseValidator
import com.example.domain.engine.DecisionEngine
import com.example.domain.engine.DecisionIntent
import com.example.domain.engine.ProgressionEngine
import com.example.domain.engine.ProgressionGateResult
import com.example.domain.model.ErrorPatternRecord
import com.example.domain.model.MasteryLevel
import com.example.domain.model.NotionMasteryRecord
import com.example.domain.model.NotionSectionType
import com.example.domain.model.ProgrammingLanguage
import com.example.domain.model.UserLearningProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AetherEnginesTest {

    @Test
    fun curriculumCatalog_everyNotionHasAllTenRequiredSectionsAndValidPrerequisites() {
        val allIds = CurriculumCatalog.allNotions.map { it.id }.toSet()
        assertTrue(CurriculumCatalog.allNotions.isNotEmpty())

        CurriculumCatalog.allNotions.forEach { notion ->
            val sectionTypes = notion.sections.map { it.type }.toSet()
            assertEquals(
                "Notion ${notion.id} must have all 10 pedagogical sections",
                NotionSectionType.entries.toSet(),
                sectionTypes
            )
            notion.prerequisites.forEach { prereq ->
                assertTrue("Unknown prerequisite $prereq in ${notion.id}", prereq in allIds)
            }
        }
    }

    @Test
    fun progressionEngine_blocksNextNotionUntilPrerequisiteIsCompetent() {
        val initialMastery = emptyMap<String, NotionMasteryRecord>()
        assertTrue(ProgressionEngine.checkGate("python.variables", initialMastery) is ProgressionGateResult.Allowed)
        assertTrue(ProgressionEngine.checkGate("python.conditions", initialMastery) is ProgressionGateResult.BlockedByPrerequisites)

        val seenOnly = mapOf(
            "python.variables" to NotionMasteryRecord(
                notionId = "python.variables",
                masteryLevel = MasteryLevel.FAMILIAR
            )
        )
        assertTrue(ProgressionEngine.checkGate("python.conditions", seenOnly) is ProgressionGateResult.BlockedByPrerequisites)

        val competent = mapOf(
            "python.variables" to NotionMasteryRecord(
                notionId = "python.variables",
                masteryLevel = MasteryLevel.COMPETENT
            )
        )
        assertTrue(ProgressionEngine.checkGate("python.conditions", competent) is ProgressionGateResult.Allowed)
    }

    @Test
    fun progressionEngine_prioritizesMarkedForReviewOrSpacedRepetition() {
        val mastery = mapOf(
            "python.variables" to NotionMasteryRecord(
                notionId = "python.variables",
                masteryLevel = MasteryLevel.MASTERED,
                markedForReview = true
            )
        )
        val recommended = ProgressionEngine.recommendNextNotion(
            profile = UserLearningProfile(focusLanguageId = "python", onboardingCompleted = true),
            masteryMap = mastery
        )
        assertEquals("python.variables", recommended.id)
    }

    @Test
    fun codeExerciseValidator_detectsMissingColonAndValidatesSolution() {
        val notion = CurriculumCatalog.getNotion("python.conditions")!!
        val exercise = notion.sections.mapNotNull { it.exercise }.first()

        val badResult = CodeExerciseValidator.validateExercise(
            code = "temperature = 32\nif temperature >= 30\n    print(\"Chaud\")",
            exercise = exercise
        )
        assertFalse(badResult.isValid)
        assertEquals("missing_colon", badResult.detectedErrorType)

        val goodResult = CodeExerciseValidator.validateExercise(
            code = exercise.solutionCode,
            exercise = exercise
        )
        assertTrue(goodResult.isValid)
    }

    @Test
    fun codeExerciseValidator_rejectsUnsafeKotlinNotNullAssertion() {
        val result = CodeExerciseValidator.runFreeCode(
            code = "val x: String? = null\nprintln(x!!)",
            language = ProgrammingLanguage.KOTLIN
        )
        assertFalse(result.isValid)
        assertEquals("unsafe_not_null_assertion", result.detectedErrorType)
    }

    @Test
    fun decisionEngine_triggersSimplifyAndDiagramOnConfusion() {
        val notion = CurriculumCatalog.getNotion("python.variables")!!
        val plan = DecisionEngine.decideForMessage(
            userMessage = "Je n'ai pas compris comment marche une variable",
            currentNotion = notion,
            masteryLevel = MasteryLevel.SEEN,
            recentErrors = emptyList(),
            profile = null
        )
        assertEquals(DecisionIntent.SIMPLIFY_AND_VISUALIZE, plan.intent)
        assertTrue(plan.shouldSimplifyTheory)
        assertTrue(plan.shouldInjectDiagram)
    }

    @Test
    fun decisionEngine_slowsDownOnRepeatedErrors() {
        val notion = CurriculumCatalog.getNotion("python.conditions")!!
        val plan = DecisionEngine.decideForMessage(
            userMessage = "Aide-moi sur mon exercice",
            currentNotion = notion,
            masteryLevel = MasteryLevel.FAMILIAR,
            recentErrors = listOf(
                ErrorPatternRecord(
                    notionId = "python.conditions",
                    errorType = "missing_colon",
                    description = "Oubli de :",
                    frequency = 3
                )
            ),
            profile = null
        )
        assertEquals(DecisionIntent.SLOW_DOWN_AND_SUPPORT, plan.intent)
        assertTrue(plan.shouldOpenEditor)
    }

    @Test
    fun apiKeyCipher_masksShortAndLongKeysSafely() {
        assertEquals("", com.example.data.local.ApiKeyCipher.maskApiKey("   "))
        assertEquals("••••••••", com.example.data.local.ApiKeyCipher.maskApiKey("short"))
        assertEquals("AIza••••••••7890", com.example.data.local.ApiKeyCipher.maskApiKey("AIzaSyDummyKey1234567890"))
    }

    @Test
    fun pythonCurriculum_includesFullTextbookProgression() {
        val pythonNotions = CurriculumCatalog.notionsForCourse("python")
        assertTrue(pythonNotions.size >= 9)
        assertTrue(pythonNotions.any { it.id == "python.strings" })
        assertTrue(pythonNotions.any { it.id == "python.files_exceptions" })
        assertTrue(pythonNotions.any { it.id == "python.oop" })
        assertTrue(pythonNotions.any { it.id == "python.data_tools" })
    }

    @Test
    fun codeExerciseValidator_detectsPythonTextbookPitfalls() {
        val sortAssign = CodeExerciseValidator.runFreeCode(
            code = "notes = [3, 1, 2]\nnotes = notes.sort()\nprint(notes)",
            language = ProgrammingLanguage.PYTHON
        )
        assertFalse(sortAssign.isValid)
        assertEquals("in_place_none_assignment", sortAssign.detectedErrorType)

        val mutableDefault = CodeExerciseValidator.runFreeCode(
            code = "def ajouter(x, items=[]):\n    items.append(x)\n    return items",
            language = ProgrammingLanguage.PYTHON
        )
        assertFalse(mutableDefault.isValid)
        assertEquals("mutable_default_argument", mutableDefault.detectedErrorType)
    }

    @Test
    fun pythonKnowledgeBase_retrievesTargetedTextbookEntriesAndFormatsPrompt() {
        val oopMatches = PythonKnowledgeBase.retrieveForPrompt("Je ne comprends pas super() et __init__")
        assertEquals("py_kb_oop_inheritance", oopMatches.first().id)

        val regexMatches = PythonKnowledgeBase.retrieveForPrompt("Comment extraire avec re.findall et json.loads ?")
        assertEquals("py_kb_regex_json_sql", regexMatches.first().id)

        val injectedPrompt = PythonKnowledgeBase.formatContextForGemini(
            query = "Quelle différence entre sort() et sorted() ?",
            notionId = "python.lists"
        )
        assertTrue(injectedPrompt.contains("Think Python"))
        assertTrue(injectedPrompt.contains("Python for Everybody"))
        assertTrue(injectedPrompt.contains("OpenStax"))
        assertTrue(injectedPrompt.contains("sorted"))
    }
}
