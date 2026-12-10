plugins {
    alias(libs.plugins.iridium.extension)
    alias(libs.plugins.iridium.test)
}

iridiumExtension {
    mirrorProcessor.set(false)
}

dependencies {
    api("cc.asylum:iridium-web")
    annotationProcessor("cc.asylum:iridium-web")
}

repositories {
    mavenCentral()
}
