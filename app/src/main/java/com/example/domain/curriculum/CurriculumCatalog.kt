package com.example.domain.curriculum

import com.example.domain.model.Course
import com.example.domain.model.Notion
import com.example.domain.model.ProgrammingLanguage

object CurriculumCatalog {
    val courses: List<Course> = listOf(
        Course(
            id = "python",
            title = "Python",
            subtitle = "Fondamentaux → Structures de données",
            language = ProgrammingLanguage.PYTHON,
            difficultyRange = "Débutant à Intermédiaire",
            orderIndex = 1
        ),
        Course(
            id = "html_css",
            title = "HTML & CSS",
            subtitle = "Structure sémantique et Flexbox moderne",
            language = ProgrammingLanguage.HTML_CSS,
            difficultyRange = "Débutant",
            orderIndex = 2
        ),
        Course(
            id = "javascript",
            title = "JavaScript",
            subtitle = "Variables modernes, fonctions et logique",
            language = ProgrammingLanguage.JAVASCRIPT,
            difficultyRange = "Débutant à Intermédiaire",
            orderIndex = 3
        ),
        Course(
            id = "kotlin",
            title = "Kotlin",
            subtitle = "Fondamentaux sûrs pour Android",
            language = ProgrammingLanguage.KOTLIN,
            difficultyRange = "Débutant à Intermédiaire",
            orderIndex = 4
        )
    )

    val allNotions: List<Notion> =
        PythonNotions.notions + WebAndKotlinNotions.htmlCssNotions + WebAndKotlinNotions.jsNotions + WebAndKotlinNotions.kotlinNotions

    fun getNotion(notionId: String): Notion? = allNotions.firstOrNull { it.id == notionId }

    fun getCourse(courseId: String): Course? = courses.firstOrNull { it.id == courseId }

    fun notionsForCourse(courseId: String): List<Notion> =
        allNotions.filter { it.courseId == courseId }.sortedBy { it.orderIndex }
}
