pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "ScanMaster"

include(":app")

include(
    ":core:core-ui",
    ":core:core-common",
    ":core:core-designsystem",
    ":core:core-navigation",
    ":core:core-database",
    ":core:core-domain",
    ":core:core-utils",
)

include(
    ":features:feature-splash",
    ":features:feature-onboarding",
    ":features:feature-home",
    ":features:feature-camera",
    ":features:feature-scanner",
    ":features:feature-editor",
    ":features:feature-ocr",
    ":features:feature-pdf",
    ":features:feature-files",
    ":features:feature-search",
    ":features:feature-settings",
    ":features:feature-tools",
)
