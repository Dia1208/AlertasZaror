package cl.zaror.alertas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.zaror.alertas.data.remote.DatosPerfil
import cl.zaror.alertas.data.remote.Recuperacion
import cl.zaror.alertas.domain.Validaciones
import cl.zaror.alertas.viewmodel.AuthViewModel

@Composable
internal fun AccesoCuenta(vm: AuthViewModel, perfil: Boolean) {
    var abierto by remember { mutableStateOf(false) }
    TextButton(
        onClick = { vm.limpiarCuenta(); abierto = true },
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (perfil) LocalContentColor.current else MaterialTheme.colorScheme.primary
        )
    ) {
        Text(if (perfil) "Perfil" else "Olvidé mi contraseña")
    }
    if (!abierto) return
    val estado by vm.cuenta.collectAsStateWithLifecycle()
    val usuario = vm.usuario.value
    val etiquetas = if (perfil) listOf("Nombre", "Teléfono", "Dirección")
        else listOf("Correo", "Código de recuperación", "Nueva contraseña")
    val campos = remember {
        if (perfil) mutableStateListOf(usuario?.nombre.orEmpty(), usuario?.telefono.orEmpty(), usuario?.direccion.orEmpty())
        else mutableStateListOf(vm.login.value.correo.valor, "", "")
    }
    val errores = if (perfil) Validaciones.erroresPerfil(DatosPerfil(campos[0].trim(), campos[1].trim(), campos[2].trim()))
        else Validaciones.erroresRecuperacion(Recuperacion(campos[0], campos[1].trim(), campos[2]))
    val cerrar = { if (!estado.ocupado) { vm.limpiarCuenta(); abierto = false } }
    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text(if (perfil) "Mi perfil" else "Recuperar acceso") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!estado.recuperada && estado.codigo == null) {
                    if (!perfil) Text("Usa el código que guardaste desde Perfil.")
                    etiquetas.forEachIndexed { i, etiqueta ->
                        val error = errores[i]?.takeIf { campos[i].isNotEmpty() }
                        OutlinedTextField(
                            value = campos[i], onValueChange = { campos[i] = it },
                            label = { Text(etiqueta) }, singleLine = true, enabled = !estado.ocupado,
                            visualTransformation = if (!perfil && i > 0) PasswordVisualTransformation()
                                else VisualTransformation.None,
                            isError = error != null,
                            supportingText = error?.let { mensaje -> { Text(mensaje) } }
                        )
                    }
                    if (perfil) {
                        Text("Generar un código de recuperación invalida el anterior.")
                        OutlinedButton(onClick = vm::generarCodigo, enabled = !estado.ocupado) {
                            Text("Generar código")
                        }
                    }
                }
                estado.codigo?.let {
                    Text("Guárdalo en un lugar seguro antes de cerrar. Solo se muestra una vez.")
                    SelectionContainer { Text(it) }
                }
                estado.mensaje?.let { Text(it) }
                if (estado.ocupado) LinearProgressIndicator()
            }
        },
        confirmButton = {
            if (!estado.recuperada && estado.codigo == null) {
                Button(enabled = !estado.ocupado && errores.all { it == null }, onClick = {
                    if (perfil) vm.editarPerfil(campos[0], campos[1], campos[2])
                    else vm.recuperar(campos[0], campos[1], campos[2])
                }) { Text(if (perfil) "Guardar" else "Restablecer") }
            }
        },
        dismissButton = { TextButton(onClick = cerrar, enabled = !estado.ocupado) { Text("Cerrar") } }
    )
}
