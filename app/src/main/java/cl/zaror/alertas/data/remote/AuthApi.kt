package cl.zaror.alertas.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class RegistroRemotoRequest(
    val correo: String, val clave: String,
    val nombre: String? = null, val telefono: String? = null, val direccion: String? = null
)
data class PerfilRemoto(
    val correo: String, val rol: String,
    val nombre: String? = null, val telefono: String? = null, val direccion: String? = null
)

data class DatosPerfil(val nombre: String, val telefono: String, val direccion: String)
data class CodigoRespaldo(val codigo: String)
data class Recuperacion(val correo: String, val codigo: String, val clave: String)

interface AuthApi {
    @retrofit2.http.PUT("auth/me")
    suspend fun editar(@Body datos: DatosPerfil): PerfilRemoto

    @POST("auth/codigo")
    suspend fun codigo(): CodigoRespaldo

    @POST("auth/restablecer")
    suspend fun restablecer(@Body datos: Recuperacion)

    @POST("auth/register")
    suspend fun registrar(@Body solicitud: RegistroRemotoRequest): PerfilRemoto

    @GET("auth/me")
    suspend fun perfil(@Header("Authorization") autorizacion: String): PerfilRemoto
}
