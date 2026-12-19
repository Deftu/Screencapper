plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

polyfrost {
    oneconfig()
    fabricApi = false
}

dependencies {
    polyfrost.propOrNull("deps.argentum")?.let { modCompileOnly("dev.rdh:argentum:$it") { isTransitive = false } }
}
