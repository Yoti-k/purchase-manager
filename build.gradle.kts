// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Корневой build.gradle.kts
plugins {
    alias(libs.plugins.android.application) apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false // <-- ДОБАВИТЬ СЮДА
    id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false // <-- ДОБАВИТЬ СЮДА
}