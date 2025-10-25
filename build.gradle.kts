plugins {
    kotlin("jvm") version "1.9.22"
    kotlin("plugin.serialization") version "1.9.22"
    id("com.google.protobuf") version "0.9.4" // For gRPC later
    application
}

group = "com.school.finance"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

// Versions
val akkaVersion = "2.6.20"
val akkaHttpVersion = "10.2.10"
val ktorVersion = "2.3.7"
val kotlinxSerializationVersion = "1.6.2"
val logbackVersion = "1.4.14"
val grpcVersion = "1.60.0"
val grpcKotlinVersion = "1.4.1"
val protobufVersion = "3.25.1"

dependencies {
    // Kotlin stdlib & coroutines
    implementation(kotlin("stdlib"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")

    // Akka Typed Actor & Streams
    implementation("com.typesafe.akka:akka-actor-typed_2.13:$akkaVersion")
    implementation("com.typesafe.akka:akka-stream_2.13:$akkaVersion")

    // Akka Persistence (Event Sourcing)
    implementation("com.typesafe.akka:akka-persistence-typed_2.13:$akkaVersion")
    implementation("com.typesafe.akka:akka-persistence-query_2.13:$akkaVersion")

    // Serialization (JSON)
    implementation("com.typesafe.akka:akka-serialization-jackson_2.13:$akkaVersion")

    // HTTP Support
    implementation("com.typesafe.akka:akka-http_2.13:$akkaHttpVersion")
    implementation("com.typesafe.akka:akka-http-spray-json_2.13:$akkaHttpVersion")

    // Akka JDBC Persistence
    implementation("com.lightbend.akka:akka-persistence-jdbc_2.13:5.0.4")
    implementation("com.typesafe.slick:slick_2.13:3.5.0")
    implementation("com.typesafe.slick:slick-hikaricp_2.13:3.5.0")
    implementation("org.postgresql:postgresql:42.7.1")

    // Ktor (optional)
    implementation("io.ktor:ktor-server-core:$ktorVersion")
    implementation("io.ktor:ktor-server-netty:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
    implementation("io.ktor:ktor-server-call-logging:$ktorVersion")
    implementation("io.ktor:ktor-server-status-pages:$ktorVersion")

    // Logging
    implementation("ch.qos.logback:logback-classic:$logbackVersion")
    implementation("com.typesafe.akka:akka-slf4j_2.13:$akkaVersion")

    // gRPC (future)
    implementation("io.grpc:grpc-netty:$grpcVersion")
    implementation("io.grpc:grpc-protobuf:$grpcVersion")
    implementation("io.grpc:grpc-stub:$grpcVersion")
    implementation("io.grpc:grpc-kotlin-stub:$grpcKotlinVersion")
    implementation("com.google.protobuf:protobuf-kotlin:$protobufVersion")

    // Testing
    testImplementation("com.typesafe.akka:akka-actor-testkit-typed_2.13:$akkaVersion")
    testImplementation("com.typesafe.akka:akka-persistence-testkit_2.13:$akkaVersion")
    testImplementation("io.ktor:ktor-server-test-host:$ktorVersion")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation(kotlin("test"))
}


tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(17) // Use Java 17 or higher
}

application {
    mainClass.set("com.school.finance.MainKt")
}

// gRPC Configuration (for future use)
protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:$protobufVersion"
    }
    plugins {
        create("grpc") {
            artifact = "io.grpc:protoc-gen-grpc-java:$grpcVersion"
        }
        create("grpckt") {
            artifact = "io.grpc:protoc-gen-grpc-kotlin:$grpcKotlinVersion:jdk8@jar"
        }
    }
    generateProtoTasks {
        all().forEach { task ->
            task.plugins {
                create("grpc")
                create("grpckt")
            }
            task.builtins {
                create("kotlin")
            }
        }
    }
}

// Source sets for generated gRPC code
sourceSets {
    main {
        proto {
            srcDir("src/main/proto")
        }
    }
}