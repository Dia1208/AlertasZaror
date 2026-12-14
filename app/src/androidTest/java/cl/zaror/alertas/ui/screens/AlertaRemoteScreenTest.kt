package cl.zaror.alertas.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.zaror.alertas.data.remote.NuevaAlertaRequest
import cl.zaror.alertas.data.remote.AlertaApi
import cl.zaror.alertas.data.remote.AlertaDTO
import cl.zaror.alertas.data.remote.AlertaRemoteRepository
import cl.zaror.alertas.viewmodel.AlertaRemoteViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class AlertaRemoteScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun muestraLaAlertaRecibida() {
        val apiSimulada = object : ApiDeLectura {
            override suspend fun listarAlertas(): List<AlertaDTO> {
                return listOf(
                    AlertaDTO(
                        id = 1L,
                        titulo = "Incendio en el sector",
                        descripcion = "Humo detectado por un vecino",
                        tipo = "Incendio",
                        ubicacion = "Sector norte",
                        estado = "Activa"
                    )
                )
            }
        }

        mostrarPantalla(apiSimulada)

        composeRule
            .onNodeWithText("Incendio en el sector")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Estado: Activa")
            .assertIsDisplayed()
    }

    @Test
    fun muestraElErrorCuandoFallaLaConexion() {
        val apiSimulada = object : ApiDeLectura {
            override suspend fun listarAlertas(): List<AlertaDTO> {
                throw IOException("Sin conexión")
            }
        }

        mostrarPantalla(apiSimulada)

        composeRule
            .onNodeWithText("No se pudieron cargar las alertas. Revisa la conexión.")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Actualizar alertas")
            .assertIsDisplayed()
    }

    @Test
    fun supervisorCambiaEstadoSinEliminar() {
        mostrarPantalla(object : ApiDeLectura {
            override suspend fun listarAlertas() =
                listOf(AlertaDTO(1, "Aviso", "Detalle", "Otro", "Calle", "Activa"))
        }, supervisor = true)
        composeRule.onNodeWithText("Marcar resuelta").assertIsDisplayed()
        composeRule.onNodeWithText("Eliminar").assertDoesNotExist()
    }

    private fun mostrarPantalla(api: AlertaApi, supervisor: Boolean = false) {
        val repositorio = AlertaRemoteRepository(api)

        val fabrica = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                if (modelClass != AlertaRemoteViewModel::class.java) {
                    throw IllegalArgumentException("ViewModel desconocido")
                }

                return AlertaRemoteViewModel(repositorio) as T
            }
        }

        composeRule.setContent {
            val vm: AlertaRemoteViewModel = viewModel(
                factory = fabrica
            )

            MaterialTheme {
                AlertaRemoteScreen(vm = vm, puedeGestionar = supervisor, puedeEliminar = false)
            }
        }
    }
}
private interface ApiDeLectura : AlertaApi {
    override suspend fun buscarAlerta(id: Long) = listarAlertas().first { it.id == id }
    override suspend fun crearAlerta(solicitud: NuevaAlertaRequest): AlertaDTO = error("Operación inesperada")
    override suspend fun actualizarAlerta(id: Long, solicitud: NuevaAlertaRequest): AlertaDTO = error("Operación inesperada")
    override suspend fun eliminarAlerta(id: Long): Unit = error("Operación inesperada")
}
