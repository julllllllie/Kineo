package es.uam.esalud.kineo

/**
 * Clave de API web del proyecto de Firebase.
 *
 * Se obtiene en la consola de Firebase al registrar una app web: icono del
 * engranaje → Configuración del proyecto → Tus apps → icono </>. Es el valor
 * de `apiKey` en el bloque `firebaseConfig` (guion, parte 2.4).
 *
 * Esta clave no es una contraseña: identifica el proyecto de Firebase al que
 * se dirigen las peticiones, y cualquiera que tenga la aplicación puede
 * extraerla. La seguridad no depende de ocultarla, sino de lo que el proyecto
 * permite hacer con ella.
 */
const val FIREBASE_API_KEY = "AIzaSyDtDVRgEphSmGgEnBTRsgF7o5yeloG9Gvk"
const val FIREBASE_PROJECT_ID = "kineo-2026"