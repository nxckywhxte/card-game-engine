package io.github.nxckywhxte.card.game.engine.buildlogic

import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import kotlin.io.path.extension

class ArchitectureGuardPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val checkTask = project.tasks.register("verifyArchitectureGuard") {
            group = "verification"
            description = "Проверяет отсутствие неконтролируемых блоков synchronized в исходниках модуля."

            doLast {
                val srcDir = project.layout.projectDirectory.dir("src/main/java").asFile
                if (!srcDir.exists()) {
                    return@doLast
                }

                val violations = mutableListOf<String>()
                srcDir.walkTopDown()
                    .filter { it.isFile && it.toPath().extension == "java" }
                    .forEach { file ->
                        val lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)
                        lines.forEachIndexed { index, line ->
                            if (line.contains("synchronized")) {
                                violations.add("${project.path}:${file.name}:${index + 1}: запрещённый блок synchronized")
                            }
                        }
                    }

                if (violations.isNotEmpty()) {
                    throw GradleException(
                        "Обнаружены нарушения архитектурных правил:\n" + violations.joinToString("\n")
                    )
                }
            }
        }

        project.tasks.matching { it.name == "check" }.configureEach {
            dependsOn(checkTask)
        }
    }
}