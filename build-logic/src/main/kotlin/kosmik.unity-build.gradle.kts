import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.tasks.Copy
import java.io.File

data class UnityTarget(
    val name: String,
    val task: String,
    val output: String,
    val destination: String,
    val extensions: Set<String>,
    val copyHeaders: Boolean = false,
    val copyAll: Boolean = false,
)

data class UnityArtifact(val target: UnityTarget, val directory: File)

data class UnityPluginBuild(
    val modulePath: String,
    val packageDirectory: File,
    val artifacts: List<UnityArtifact>,
)

val unityTargets = listOf(
    UnityTarget("android", "bundleAndroidMainAar", "outputs/aar",
        "Runtime/Plugins/Android", setOf("aar")),
    UnityTarget("macos", "linkReleaseSharedMacosArm64", "bin/macosArm64/releaseShared",
        "Runtime/Plugins/macOS", setOf("dylib"), copyHeaders = true),
    UnityTarget("windows", "linkReleaseSharedMingwX64", "bin/mingwX64/releaseShared",
        "Runtime/Plugins/Windows", setOf("dll"), copyHeaders = true),
    UnityTarget("linux", "linkReleaseSharedLinuxX64", "bin/linuxX64/releaseShared",
        "Runtime/Plugins/Linux", setOf("so"), copyHeaders = true),
    UnityTarget("ios", "linkReleaseStaticIosArm64", "bin/iosArm64/releaseStatic",
        "Runtime/Plugins/iOS", setOf("a"), copyHeaders = true),
    UnityTarget("ios-simulator", "linkReleaseStaticIosSimulatorArm64", "bin/iosSimulatorArm64/releaseStatic",
        "Artifacts~/iOSSimulator", setOf("a"), copyHeaders = true),
    UnityTarget("web", "jsBrowserDistribution", "dist/js/productionExecutable",
        "Artifacts~/WebGL", setOf("js", "mjs"), copyAll = true),
)

fun Project.unityPluginBuild(): UnityPluginBuild? {
    val name = providers.gradleProperty("module").orNull ?: return null
    if (!name.matches(Regex("[a-z][a-z0-9-]*"))) {
        throw GradleException("Invalid feature name: $name")
    }

    val feature = findProject(":feature:$name")
        ?: throw GradleException("Unknown KMP module: :feature:$name")
    val packageDirectory = layout.projectDirectory
        .dir("unity/com.dandelion.kosmik.$name").asFile
    if (!packageDirectory.resolve("package.json").isFile) {
        throw GradleException("Unity package is missing: $packageDirectory/package.json")
    }

    val allNames = unityTargets.map { it.name }.toSet()
    val requested = providers.gradleProperty("platforms").orNull
        ?.split(',')?.map { it.trim().lowercase() }?.toSet() ?: allNames
    if (requested.isEmpty() || !allNames.containsAll(requested)) {
        throw GradleException("Unknown platform(s): ${requested - allNames}. Choose: ${allNames.joinToString()}")
    }

    val os = System.getProperty("os.name").lowercase()
    val arch = System.getProperty("os.arch").lowercase()
    if (requested.any { it in setOf("macos", "ios", "ios-simulator") } &&
        !(os.contains("mac") && arch in setOf("aarch64", "arm64"))) {
        throw GradleException(
            "Apple targets require an Apple Silicon macOS host. " +
                "Use -Pplatforms=android,windows,linux,web for a non-Apple build."
        )
    }

    return UnityPluginBuild(
        feature.path,
        packageDirectory,
        unityTargets.filter { it.name in requested }.map { target ->
            UnityArtifact(target, feature.layout.buildDirectory.dir(target.output).get().asFile)
        }
    )
}

val compileUnityPlugin = tasks.register("compileUnityPlugin") {
    group = "unity"
    description = "Compile release libraries for a feature (-Pmodule=files)."

    val build = project.unityPluginBuild()
    if (build == null) {
        doLast {
            throw GradleException("Specify a feature name: -Pmodule=files")
        }
        return@register
    }
    val artifacts = build.artifacts
    dependsOn(artifacts.map { "${build.modulePath}:${it.target.task}" })

    doLast {
        artifacts.forEach { artifact ->
            val target = artifact.target
            val binaries = artifact.directory.walkTopDown()
                .onEnter { !it.name.endsWith(".dSYM") }
                .filter { file -> file.isFile && file.extension in target.extensions }
                .toList()
            check(binaries.isNotEmpty()) {
                "No ${target.name} library was produced in ${artifact.directory}"
            }
            if (!target.copyAll) {
                check(binaries.size == 1) {
                    "Expected a single ${target.name} library, found: $binaries"
                }
            }
            logger.lifecycle("${target.name}: ${binaries.joinToString { it.name }}")
        }
    }
}

tasks.register<Copy>("buildUnityPlugin") {
    group = "unity"
    description = "Compile and stage Unity package libraries (-Pmodule=files)."
    dependsOn(compileUnityPlugin)

    val build = project.unityPluginBuild()
    if (build == null) {
        into(project.layout.buildDirectory.dir("unity-unconfigured"))
        return@register
    }
    into(build.packageDirectory)
    duplicatesStrategy = DuplicatesStrategy.FAIL
    includeEmptyDirs = false
    exclude("**/*.dSYM", "**/*.dSYM/**")

    build.artifacts.forEach { artifact ->
        val target = artifact.target
        from(artifact.directory) {
            if (!target.copyAll) {
                include(target.extensions.map { "**/*.$it" })
                if (target.name == "android") {
                    val aarName = "${build.modulePath.substringAfterLast(':')}.aar"
                    rename { aarName }
                }
            }
            into(target.destination)
        }

        if (target.copyHeaders) {
            from(artifact.directory) {
                include("**/*.h")
                into("Artifacts~/Headers/${target.name}")
            }
        }
    }
}
