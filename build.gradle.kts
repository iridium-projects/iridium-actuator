plugins {
    alias(libs.plugins.iridium.extension)
    alias(libs.plugins.iridium.test)
}

iridiumExtension {
    mirrorProcessor.set(false)
}

dependencies {
    api("cc.asylum:iridium-web")
    api("cc.asylum:iridium-openapi:0.0.1")
    annotationProcessor("cc.asylum:iridium-web")
    annotationProcessor("cc.asylum:iridium-openapi:0.0.1")
}

repositories {
    mavenCentral()
}
