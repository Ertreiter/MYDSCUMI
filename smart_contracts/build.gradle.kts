
import org.web3j.gradle.plugin.Web3jExtension

plugins {
    id("java")
    id("org.web3j") version "4.9.8"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.web3j:core:4.9.8")
}

configure<Web3jExtension> {
    soliditySourceDir = project.file("contracts")
    outputDir = project.file("generated")
    generatedPackageName = "com.example.mydscumi.data.contracts.generated"
}
