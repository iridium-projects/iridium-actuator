plugins {
    alias(iridiumLibs.plugins.iridium.extension)
    id("iridium.java")
    id("iridium.publish")
    id("iridium.test")
}

iridiumExtension {
    mirrorProcessor.set(false)
}

dependencies {
    api(iridiumLibs.iridium.openapi)
    annotationProcessor(iridiumLibs.iridium.openapi)
}
