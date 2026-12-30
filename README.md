[![CI Status](https://github.com/turansky/seskar/workflows/CI/badge.svg)](https://github.com/turansky/seskar/actions)
[![CI Status](https://github.com/turansky/seskar/workflows/gradle%20plugin/badge.svg)](https://github.com/turansky/seskar/actions)
[![Gradle Plugin Portal](https://img.shields.io/gradle-plugin-portal/v/io.github.turansky.seskar?logo=gradle)](https://plugins.gradle.org/plugin/io.github.turansky.seskar)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.turansky.seskar/seskar-core?logo=apache-maven)](https://central.sonatype.com/artifact/io.github.turansky.seskar/seskar-core)
[![Kotlin](https://img.shields.io/badge/kotlin-2.5.0-blue.svg?logo=kotlin)](http://kotlinlang.org)

# Seskar

Seskar is a Gradle plugin that provides useful additions for Kotlin/JS projects.

## Setup

To add Seskar to your project, you need to add the following configuration to your project's `build.gradle.kts`:

```kotlin
plugins {
    kotlin("multiplatform") version "2.5.0"
    id("io.github.turansky.seskar") version "4.80.0"
}
```

### Kotlin/JS requirements

* Target -`es2015`
    * [example](https://github.com/JetBrains/kotlin-wrappers/blob/fdc8fb9b8ac2b13ba151449e13977a0327e7e3df/examples/buildSrc/src/main/kotlin/kotlin-conventions.gradle.kts#L35)
* Granularity - `per-file`
    * [example](https://github.com/JetBrains/kotlin-wrappers/blob/fdc8fb9b8ac2b13ba151449e13977a0327e7e3df/examples/gradle.properties#L7)

## Lazy functions

Puts a function in a separate JS chunk. The chunk will be loaded when the function is called the first time.

#### Setup

Add the dependency `kotlin-js` of [Kotlin Wrappers](https://github.com/JetBrains/kotlin-wrappers) to your project.

```kotlin
// root settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }

    versionCatalogs {
        create("kotlinWrappers") {
            val wrappersVersion = "%LAST_WRAPPERS_VERSION%"
            from("org.jetbrains.kotlin-wrappers:kotlin-wrappers-catalog:$wrappersVersion")
        }
    }
}
```

```kotlin
// build.gradle.kts
sourceSets {
    jsMain {
        dependencies {
            implementation(kotlinWrappers.js)
        }
    }
}
```

#### Usage

```kotlin
// App.kt
suspend fun main() {
    console.log("App start!")

    val value = if (Random.nextDouble() > 0.5) {
        createCalculationWithHeavyLibrary()
    } else {
        42
    }

    console.log("Value: $value")
}
```

```kotlin
// createCalculationWithHeavyLibrary.kt
import js.lazy.Lazy
import js.lazy.LazyFunction

/**
 * Function will be located in separate JS chunk
 */
@Lazy
val createCalculationWithHeavyLibrary = LazyFunction<Int> {
    val calculator = HeavyCalculator()
    calculator.calculate()
}
```

## React

#### Lazy components

```kotlin
// Content.kt
@Lazy
val Content = FC {
    MyHeavyComponent1()
    MyHeavyComponent2()
}
```

```kotlin
// App.kt
val App = FC {
    Header()

    Suspense {
        Content()
    }

    Footer()
}
```

##### Examples

2. [Lazy app](/tests/react-lazy-components/app)
2. [Kotlin Wrappers Example](https://github.com/JetBrains/kotlin-wrappers/tree/master/examples/react-lazy-modules-webpack)

#### Conditional rendering

Seskar generates keys for child elements to prevent problems with conditional rendering.
As a result, in the following example `Content` child state won't be reset after `showHeader` property change.

```kotlin
val App = FC {
    val showHeader = useShowHeader()

    if (showHeader)
        Header() // generated: key = "@rdk/5"

    Content()    // generated: key = "@rdk/7"
    Footer()     // generated: key = "@rdk/8"
}
```

#### Dependencies

When a project uses the Kotlin/JS compiler, `value classes` are autoboxed. If a `value class` is used as a dependency
of a React hook (e.g., in `useMemo`, `useState` or `useEffect`), a new class will be created on every rendering pass,
which causes infinite re-rendering.

To prevent this, Seskar disables autoboxing for `value class` dependencies in hooks.
It also converts `Long` values to `String`.

Seskar supports `Duration` by default.

##### Example

```kotlin
value class Count(
    private val value: Int,
)

val Counter = FC {
    val count: Count = useCount()

    useEffect(count) {
        println("Count changed: $count")
    }
}
```

##### Without plugin

```javascript
function Counter() {
    var count = useCount()

    useEffect(
        () => {
            println(`Count changed: $count`)
        },
        // AUTOBOXING
        [new Count(count)],
    )
}
```

##### With plugin

```javascript
function Counter() {
    var count = useCount()

    useEffect(
        () => {
            println(`Count changed: $count`)
        },
        // NO AUTOBOXING
        [count],
    )
}
```
