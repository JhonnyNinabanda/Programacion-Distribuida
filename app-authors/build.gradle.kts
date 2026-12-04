plugins {
    id("java")
    id("io.quarkus") version "3.40.1.1"
    id("io.freefair.lombok") version "9.8.3"
}

group = "com.programacion.distribuida"
version = "unspecified"

repositories {
    mavenCentral()
}

val quarkusVersion = "3.40.1.1"

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

dependencies {

    implementation(
        enforcedPlatform(
            "io.quarkus.platform:quarkus-bom:$quarkusVersion"
        )
    )

    implementation("io.quarkus:quarkus-arc")

    implementation("io.quarkus:quarkus-hibernate-orm-panache")

    implementation("io.quarkus:quarkus-hibernate-orm")

    implementation("io.quarkus:quarkus-jdbc-postgresql")

    implementation("io.quarkus:quarkus-rest")

    implementation("io.quarkus:quarkus-rest-jsonb")

    // Control de cambio de Base de Datos
    implementation("io.quarkus:quarkus-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")

    //Service Discovery
    implementation("io.smallrye.reactive:smallrye-mutiny-vertx-consul-client")

    implementation("io.smallrye.stork:stork-service-discovery-static-list")

    implementation("io.smallrye.stork:stork-service-discovery-consul")


}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}
