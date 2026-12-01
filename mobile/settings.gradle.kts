rootProject.name = "Airmedy"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        // BitChord's SF Symbols vectors are published only through JitPack.
        maven("https://jitpack.io") {
            content {
                includeGroup("com.github.cosmictaserdev-creator.Jetpack_SF_Symbols")
            }
        }
    }
}

include(":androidApp")
include(":sharedLogic")
