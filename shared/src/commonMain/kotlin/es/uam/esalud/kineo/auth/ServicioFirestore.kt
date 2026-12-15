package es.uam.esalud.kineo.auth

import es.uam.esalud.kineo.datos.Ejercicio
import es.uam.esalud.kineo.datos.RegistroEjercicio
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import es.uam.esalud.kineo.datos.Asignacion
import es.uam.esalud.kineo.datos.Paciente
import io.ktor.http.content.TextContent
import es.uam.esalud.kineo.datos.Profesional
import es.uam.esalud.kineo.datos.Mensaje
import io.ktor.client.request.post

class ServicioFirestore(projectId: String) {

    private val cliente = HttpClient {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    private val base =
        "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents"

    /** Catálogo de ejercicios: pares (id, ejercicio). */
    suspend fun cargarEjercicios(idToken: String): List<Pair<String, Ejercicio>> =
        try {
            val respuesta = cliente.get("$base/ejercicios?pageSize=200") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
            }
            println("Firestore ejercicios: ${respuesta.status}")
            if (!respuesta.status.isSuccess()) emptyList()
            else documentos(respuesta.bodyAsText()).map { d ->
                d.id() to Ejercicio(
                    title = d.texto("title"),
                    descripcion = d.texto("descripcion"),
                    categoria = d.texto("categoria"),
                    img = d.primerTexto("img"),
                    duracion = d.numero("time"),
                    videoUrl = d.texto("videoUrl")
                )
            }
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            emptyList()
        }

    suspend fun guardarRegistro(uid: String, idToken: String, r: RegistroEjercicio): Boolean =
        try {
            val respuesta = cliente.patch("$base/users/$uid/registros/${r.asignacionId}") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
                contentType(ContentType.Application.Json)
                setBody(
                    DocRegistro(
                        CamposRegistro(
                            dolor = ValorEntero(r.dolor.toString()),
                            comentario = ValorTexto(r.comentario)
                        )
                    )
                )
            }
            println("Firestore guardar: ${respuesta.status}")
            respuesta.status.isSuccess()
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            false
        }

    suspend fun cargarRegistros(uid: String, idToken: String): Map<String, RegistroEjercicio> =
        try {
            val respuesta = cliente.get("$base/users/$uid/registros") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
            }
            println("Firestore registros: ${respuesta.status}")
            if (!respuesta.status.isSuccess()) emptyMap()
            else documentos(respuesta.bodyAsText()).associate { d ->
                val id = d.id()
                id to RegistroEjercicio(
                    asignacionId = id,
                    dolor = d.campo("dolor")?.get("integerValue")?.jsonPrimitive?.contentOrNull
                        ?.toIntOrNull() ?: 0,
                    comentario = d.texto("comentario")
                )
            }
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            emptyMap()
        }
    private suspend fun escribir(
        ruta: String, idToken: String, doc: JsonObject, campos: List<String> = emptyList()
    ): Boolean =
        try {
            val query = if (campos.isEmpty()) ""
            else "?" + campos.joinToString("&") { "updateMask.fieldPaths=$it" }
            val r = cliente.patch("$base/$ruta$query") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
                setBody(TextContent(doc.toString(), ContentType.Application.Json))
            }
            println("Firestore escribir $ruta: ${r.status}")
            r.status.isSuccess()
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            false
        }

    suspend fun guardarPerfil(
        uid: String, idToken: String, nombre: String, rol: String, email: String
    ): Boolean =
        escribir(
            "users/$uid", idToken,
            buildJsonObject {
                putJsonObject("fields") {
                    put("nombre", valorTexto(nombre))
                    put("rol", valorTexto(rol))
                    put("email", valorTexto(email))
                }
            },
            campos = listOf("nombre", "rol", "email")
        )

    /** Pacientes que han elegido a este médico. */
    suspend fun cargarPacientes(idToken: String, medicoUid: String): List<Paciente> =
        try {
            val r = cliente.get("$base/users?pageSize=300") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
            }
            println("Firestore pacientes: ${r.status}")
            if (!r.status.isSuccess()) emptyList()
            else documentos(r.bodyAsText())
                .filter { it.texto("rol") == "paciente" && it.texto("medicoId") == medicoUid }
                .map { Paciente(it.id(), it.texto("nombre").ifBlank { "Sin nombre" }) }
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            emptyList()
        }

    /** Médicos registrados. */
    suspend fun cargarProfesionales(idToken: String): List<Profesional> =
        try {
            val r = cliente.get("$base/users?pageSize=300") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
            }
            println("Firestore profesionales: ${r.status}")
            if (!r.status.isSuccess()) emptyList()
            else documentos(r.bodyAsText())
                .filter { it.texto("rol") == "medico" }
                .map {
                    Profesional(
                        nombre = it.texto("nombre").ifBlank { "Sin nombre" },
                        uid = it.id(),
                        email = it.texto("email")
                    )
                }
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            emptyList()
        }

    /** El médico asigna un ejercicio del catálogo a un paciente. */
    suspend fun asignarEjercicio(
        pacienteUid: String, idToken: String, exerciseId: String, sets: Int, reps: Int
    ): Boolean {
        val id = "a" + kotlin.random.Random.nextLong(1, Long.MAX_VALUE)
        return escribir(
            "users/$pacienteUid/asignaciones/$id", idToken,
            buildJsonObject {
                putJsonObject("fields") {
                    put("exerciseId", valorTexto(exerciseId))
                    put("status", valorTexto("active"))
                    put("sets", valorEntero(sets))
                    put("reps", valorEntero(reps))
                    put("time", valorEntero(0))
                    put("notes", valorTexto(""))
                }
            }
        )
    }

    /** Asignaciones del paciente. */
    suspend fun cargarAsignaciones(uid: String, idToken: String): List<Asignacion> =
        try {
            val r = cliente.get("$base/users/$uid/asignaciones") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
            }
            println("Firestore asignaciones: ${r.status}")
            if (!r.status.isSuccess()) emptyList()
            else documentos(r.bodyAsText()).map { d ->
                Asignacion(
                    id = d.id(),
                    exerciseId = d.texto("exerciseId"),
                    status = d.texto("status"),
                    sets = d.entero("sets"),
                    reps = d.entero("reps"),
                    time = d.entero("time"),
                    notes = d.texto("notes")
                )
            }.filter { it.status == "active" }
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            emptyList()
        }
    /** El paciente guarda qué médico ha elegido. */
    suspend fun guardarMedico(uid: String, idToken: String, medicoId: String): Boolean =
        escribir(
            "users/$uid", idToken,
            buildJsonObject {
                putJsonObject("fields") { put("medicoId", valorTexto(medicoId)) }
            },
            campos = listOf("medicoId")
        )

    /** Devuelve el uid del médico elegido, o "" si no hay. */
    suspend fun cargarMedicoId(uid: String, idToken: String): String =
        try {
            val r = cliente.get("$base/users/$uid") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
            }
            if (!r.status.isSuccess()) ""
            else Json.parseToJsonElement(r.bodyAsText()).jsonObject.texto("medicoId")
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            ""
        }

    /** Envía un mensaje a la conversación del paciente (users/{duenoUid}/mensajes). */
    suspend fun enviarMensaje(
        duenoUid: String, idToken: String, autorUid: String, autorNombre: String, texto: String
    ): Boolean =
        try {
            val doc = buildJsonObject {
                putJsonObject("fields") {
                    put("autorUid", valorTexto(autorUid))
                    put("autorNombre", valorTexto(autorNombre))
                    put("texto", valorTexto(texto))
                }
            }
            val r = cliente.post("$base/users/$duenoUid/mensajes") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
                setBody(TextContent(doc.toString(), ContentType.Application.Json))
            }
            println("Firestore enviar mensaje: ${r.status}")
            r.status.isSuccess()
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            false
        }

    /** Mensajes de la conversación, del más antiguo al más reciente. */
    suspend fun cargarMensajes(duenoUid: String, idToken: String): List<Mensaje> =
        try {
            val r = cliente.get("$base/users/$duenoUid/mensajes?pageSize=300") {
                header(HttpHeaders.Authorization, "Bearer $idToken")
            }
            if (!r.status.isSuccess()) emptyList()
            else documentos(r.bodyAsText()).map {
                Mensaje(
                    autorUid = it.texto("autorUid"),
                    autorNombre = it.texto("autorNombre"),
                    texto = it.texto("texto"),
                    creado = it["createTime"]?.jsonPrimitive?.contentOrNull ?: ""
                )
            }.sortedBy { it.creado }
        } catch (e: Exception) {
            println("Firestore error: ${e.message}")
            emptyList()
        }

}

// --- Lectura del JSON de Firestore (cada valor viene envuelto con su tipo) ---
/** Lee un número aunque en Firestore esté guardado como entero, decimal o texto. */
private fun JsonObject.numero(nombre: String): Int {
    val c = campo(nombre) ?: return 0
    c["integerValue"]?.jsonPrimitive?.contentOrNull?.toIntOrNull()?.let { return it }
    c["doubleValue"]?.jsonPrimitive?.contentOrNull?.toDoubleOrNull()?.let { return it.toInt() }
    c["stringValue"]?.jsonPrimitive?.contentOrNull?.toIntOrNull()?.let { return it }
    return 0
}
private fun valorTexto(s: String) = buildJsonObject { put("stringValue", s) }
private fun valorEntero(i: Int) = buildJsonObject { put("integerValue", i.toString()) }

private fun JsonObject.entero(nombre: String): Int =
    campo(nombre)?.get("integerValue")?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
private fun documentos(texto: String): List<JsonObject> =
    Json.parseToJsonElement(texto).jsonObject["documents"]?.jsonArray
        ?.map { it.jsonObject } ?: emptyList()

private fun JsonObject.id(): String =
    (this["name"]?.jsonPrimitive?.contentOrNull ?: "").substringAfterLast("/")

private fun JsonObject.campo(nombre: String): JsonObject? =
    this["fields"]?.jsonObject?.get(nombre)?.jsonObject

private fun JsonObject.texto(nombre: String): String =
    campo(nombre)?.get("stringValue")?.jsonPrimitive?.contentOrNull ?: ""

/** Sirve tanto para un texto como para una lista (coge el primer elemento). */
private fun JsonObject.primerTexto(nombre: String): String {
    val c = campo(nombre) ?: return ""
    c["stringValue"]?.jsonPrimitive?.contentOrNull?.let { return it }
    return c["arrayValue"]?.jsonObject?.get("values")?.jsonArray
        ?.firstOrNull()?.jsonObject?.get("stringValue")?.jsonPrimitive?.contentOrNull ?: ""
}

// --- Formato de escritura ---
@Serializable private data class ValorEntero(val integerValue: String)
@Serializable private data class ValorTexto(val stringValue: String = "")
@Serializable private data class CamposRegistro(val dolor: ValorEntero, val comentario: ValorTexto)
@Serializable private data class DocRegistro(val fields: CamposRegistro)