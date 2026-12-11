import com.github.javaparser.printer.concretesyntaxmodel.CsmElement.string
import kotlin.reflect.KProperty
import me.modmuss50.mpp.ReleaseType

plugins {
    id("dev.kikugie.stonecutter")
    id("me.modmuss50.mod-publish-plugin") version "2.1.1"
}

stonecutter active "26.4-fabric"

val modrinthLogoLink: String by project

val versionType: String by project
val githubBranch: String by project
stonecutter parameters {
    val loader = current.project.split("-")[1]
    val legacy = current.parsed <= "1.8.9"
    val modern = !legacy
    val ornithe = legacy && loader == "fabric"

    constants {
        this["legacy"] = legacy
        this["modern"] = modern
        this["ornithe"] = ornithe
    }

    replacements {
        string(modern) {
            replace("Minecraft.getInstance().executeTask", "Minecraft.getInstance().schedule")
        }
    }

    val shared = mutableMapOf<String, Any?>()
    extra[current.project] = shared

    class Declare<T>(private val value: T) {
        operator fun provideDelegate(thisRef: Any?, property: KProperty<*>): Declare<T> {
            shared[property.name] = value
            return this
        }

        operator fun getValue(thisRef: Any?, property: KProperty<*>): T = value
    }
    val modName by Declare(extra["mod.name"])
    val modId by Declare(extra["mod.id"])
    val modDescription by Declare(extra["mod.description"])
    val modIcon by Declare(extra["modIcon"])
    val fabricLoaderVersion by Declare(properties.getAs<String>("versions.fabricloader"))
    val oneconfigVersion by Declare(properties.getAs<String>("versions.oneconfig"))
    val hypixelModApiVersion by Declare(properties.getAs<String>("versions.hypixelmodapi"))
    val rangedVersion by Declare(properties.getAs<String>("versioning") == "range")
    val maxMc by Declare(if (rangedVersion) properties.getAs<String>("mc.max") else null)
    val minecraftTarget by Declare(if (rangedVersion) "${current.version}-$maxMc" else current.version)
    val finalFileName by Declare("$modName-$version+$minecraftTarget-$loader.jar")

    val modrinthReadme by Declare(rootProject.file("README.md").readText()
        .replace("src/main/resources/assets/yedelmod/yedelmod.png", modrinthLogoLink)
    )
}

publishMods {
    github {
        accessToken.set(providers.environmentVariable("GITHUB_TOKEN"))
        repository.set("Yedelo/${project.property("mod.name")}")
        commitish.set(githubBranch)
        tagName.set(version)
        allowEmptyFiles.set(true)
        changelog.set(rootProject.file("CHANGELOG.md").readText())
        type.set(ReleaseType.of(versionType))
    }
}