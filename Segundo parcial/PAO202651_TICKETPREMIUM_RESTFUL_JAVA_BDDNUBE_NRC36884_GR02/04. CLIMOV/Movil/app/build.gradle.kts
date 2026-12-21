plugins { id("com.android.application") }

android {
    namespace = "ec.edu.monster.movil"
    compileSdk = 35
    buildToolsVersion = "36.0.0"
    defaultConfig {
        applicationId = "ec.edu.monster.ticketpremium.restjava"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // El codigo compartido (DTO, cliente REST y mapas) es el mismo de los demas clientes.
    sourceSets["main"].java.srcDir("../../../04. SERVIDOR/comun/src/main/java")
}

dependencies { implementation("com.google.code.gson:gson:2.11.0") }
