plugins {
    alias(kfc.plugins.library)
    alias(libs.plugins.seskar)
}

dependencies {
    commonMainImplementation(kotlinWrappers.js)
    commonMainImplementation(kotlinWrappers.web)

    commonTestImplementation(libs.kotlin.test)
}

// TODO: remove after wrappers update
kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xallow-kotlin-package")
        optIn.add("kotlin.ExperimentalMultiplatform")
    }
}
