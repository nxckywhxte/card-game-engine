package io.github.nxckywhxte.card.game.engine.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.api.tasks.testing.Test
import org.gradle.external.javadoc.StandardJavadocDocletOptions
import org.gradle.jvm.toolchain.JavaLanguageVersion

class JavaConventionsPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply("java")
        project.group = "io.github.nxckywhxte"
        project.extensions.configure(JavaPluginExtension::class.java) {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(25))
            }       
        }
        project.tasks.withType(JavaCompile::class.java).configureEach {
            options.encoding = "UTF-8"
            options.compilerArgs.addAll(
                listOf(
                    "-Xlint:all",
                    "-Werror"
                )
            )
        }
        project.tasks.withType(Javadoc::class.java).configureEach {
            val options = options as StandardJavadocDocletOptions
            options.encoding = "UTF-8"
            options.charSet = "UTF-8"
            options.docEncoding = "UTF-8"
            options.locale = "ru_RU"
            options.addStringOption("Xdoclint:all,-missing", "-quiet")
        }
        project.tasks.withType(Test::class.java).configureEach {
            useJUnitPlatform()
            systemProperty("file.encoding", "UTF-8")
        }
    }
}