package cl.zaror.alertas.data

import androidx.room.withTransaction
import cl.zaror.alertas.data.remote.*
import cl.zaror.alertas.domain.Roles
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import okhttp3.Credentials
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

class SincronizacionTest : StringSpec({
    "al sincronizar conserva evidencia local y depura solo los registros remotos" {
        val db = mockk<AppDatabase>()
        val alertas = mockk<AlertaDao>(relaxed = true)
        val fallas = mockk<FallaDao>(relaxed = true)
        val avisos = mockk<ComunicadoDao>(relaxed = true)
        every { db.usuarioDao() } returns mockk()
        every { db.alertaDao() } returns alertas
        every { db.fallaDao() } returns fallas
        every { db.comunicadoDao() } returns avisos
        val repo = Repositorio(db)
        val local = Alerta(id = 9, tipo = "Otro", descripcion = "Antes", latitud = -33.0,
            longitud = -70.0, fotoUri = "content://foto", autor = "Ana", fecha = 1, idRemoto = 4)
        val dto = AlertaDTO(4, "Alerta", "Cambio", "Otro", "Calle", "Resuelta")
        coEvery { alertas.remotas() } returns listOf(local)
        coEvery { fallas.remotas() } returns emptyList()
        coEvery { avisos.remotos() } returns emptyList()
        // Ejecuta los bloques contra DAO simulados; Room real se prueba en dispositivo.
        mockkStatic("androidx.room.RoomDatabaseKt")
        try {
            coEvery { db.withTransaction<Unit>(any()) } coAnswers {
                secondArg<suspend () -> Unit>().invoke()
            }
            repo.sincronizarAlertas(listOf(dto, dto.copy(id = 5)))
            repo.sincronizarFallas(listOf(FallaDTO(6, "Sirena", "Sin sonido", "Alta", null, 1, true)))
            repo.sincronizarComunicados(listOf(ComunicadoDTO(7, "Aviso", "Mensaje", null, 2)))
            coVerify {
                alertas.actualizar(local.copy(descripcion = "Cambio", estado = "Resuelta"))
                alertas.insertar(match { it.idRemoto == 5L && it.fotoUri == null })
                alertas.borrarRemotasAusentes(listOf(4L, 5L))
                fallas.insertar(match { it.idRemoto == 6L && it.resuelta })
                avisos.insertar(match { it.idRemoto == 7L && it.autor == "Directiva" })
            }
            repo.sincronizarAlertas(emptyList())
            repo.sincronizarFallas(emptyList())
            repo.sincronizarComunicados(emptyList())
            coVerify { alertas.borrarRemotas(); fallas.borrarRemotas(); avisos.borrarRemotos() }
        } finally {
            unmockkStatic("androidx.room.RoomDatabaseKt")
        }
    }

    "migra vecino local tras 401 y conserva la identidad al editar y recuperar" {
        val api = mockk<AuthApi>()
        val repo = AuthRemoteRepository(api)
        val correo = "ana@correo.cl"
        val clave = "Ejemplo123"
        val perfil = PerfilRemoto(correo, "VECINO")
        val auth = Credentials.basic(correo, clave)
        val error = HttpException(Response.error<Unit>(401, "".toResponseBody()))
        coEvery { api.perfil(auth) } throws error andThen perfil
        coEvery { api.registrar(RegistroRemotoRequest(correo, clave)) } returns perfil
        repo.autenticar(correo, clave, Roles.VECINO) shouldBe perfil
        coVerify(exactly = 1) { api.registrar(any()) }
        val datos = DatosPerfil("Ana", "911111111", "Calle Norte")
        coEvery { api.editar(datos) } returns perfil.copy(nombre = "Ana")
        repo.editar(datos).correo shouldBe correo
        coEvery { api.codigo() } returns CodigoRespaldo("A".repeat(32))
        val solicitud = Recuperacion(correo, repo.codigo(), "OtraClave1")
        coEvery { api.restablecer(solicitud) } returns Unit
        repo.restablecer(solicitud)
        coVerify { api.restablecer(solicitud) }
    }
})
