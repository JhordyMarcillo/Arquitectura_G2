plugins { id("com.android.application") version "8.7.3" apply false }

// aapt2 no admite rutas de mas de 260 caracteres: la carpeta build va en una ruta corta.
val carpetaCorta = (System.getenv("LOCALAPPDATA") ?: System.getProperty("java.io.tmpdir")) + "/TicketPremiumRest/android"
allprojects { layout.buildDirectory.set(file("$carpetaCorta/${project.name}")) }
