@file:Suppress("UnstableApiUsage")

import com.github.burrunan.s3cache.AwsS3BuildCache

rootProject.name = "gradle-detekt-rules"

pluginManagement {
  repositories {
    mavenLocal { content { includeVersionByRegex(".*", ".*", ".*-LOCAL") } }
    google {
      mavenContent {
        includeGroupByRegex(".*android.*")
        includeGroupByRegex(".*google.*")
      }
    }
    // Google's copy of Maven Central, which doesn't rate-limit CI runners like Central does. Look
    // up plugin markers here too: the plugin portal redirects ones published to Central over there
    maven("https://maven-central.storage-download.googleapis.com/maven2/")
    // The mirror and the plugin portal cover every plugin marker, so don't look them up on Central
    mavenCentral {
      mavenContent { excludeModuleByRegex(".*", ".*\\.gradle\\.plugin") }
    }
    gradlePluginPortal()
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
      mavenContent { snapshotsOnly() }
    }
  }
}

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    mavenLocal { content { includeVersionByRegex(".*", ".*", ".*-LOCAL") } }
    google {
      mavenContent {
        includeGroupByRegex(".*android.*")
        includeGroupByRegex(".*google.*")
      }
    }
    // Google's copy of Maven Central, which doesn't rate-limit CI runners like Central does
    maven("https://maven-central.storage-download.googleapis.com/maven2/")
    mavenCentral()
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
      mavenContent { snapshotsOnly() }
    }
  }
}

plugins {
  id("com.github.burrunan.s3-build-cache") version "1.9.12"
  id("com.gradle.develocity") version "4.6.2"
  id("io.github.gmazzo.publications.report") version "1.4.2"
  id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

develocity {
  buildScan.publishing.onlyIf { false }
}

val url = providers.environmentVariable("S3_BUILD_CACHE_ENDPOINT").filter(String::isNotBlank)
val cacheBucket = providers.environmentVariable("S3_BUILD_CACHE_BUCKET").filter(String::isNotBlank)

if (url.isPresent && cacheBucket.isPresent) {
  logger.lifecycle("Remote caching enabled")
  buildCache.remote<AwsS3BuildCache> {
    endpoint = url.get()
    bucket = cacheBucket.get()
    region = "auto"
    forcePathStyle = true
    isReducedRedundancy = false
    isPush = true
  }
} else {
  logger.warn("Remote caching disabled!")
}

enableFeaturePreview("STABLE_CONFIGURATION_CACHE")
