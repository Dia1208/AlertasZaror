package cl.zaror.alertas.viewmodel

import cl.zaror.alertas.data.Repositorio
import cl.zaror.alertas.data.Usuario
import cl.zaror.alertas.data.remote.AuthRemoteRepository
import cl.zaror.alertas.data.remote.PerfilRemoto
import cl.zaror.alertas.domain.Roles
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.slot
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest : StringSpec({

    "supervisor conserva rol al editar y puede recuperar acceso con un respaldo" {
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val repo = mockk<Repositorio>()
            val remoto = mockk<AuthRemoteRepository>()
            val vm = AuthViewModel(repo, remoto)
            try {
                val correo = "prueba@correo.cl"
                val local = Usuario(nombre = "Ana", correo = correo, telefono = "912345678",
                    direccion = "Pasaje Norte", claveHash = "hash", rol = Roles.VECINO)
                val guardado = slot<Usuario>()
                coEvery { repo.usuarioPorCorreo(correo) } returns local
                coEvery { repo.actualizarUsuario(capture(guardado)) } returns Unit
                coEvery { remoto.autenticar(correo, "Anterior123", Roles.VECINO) } returns
                    PerfilRemoto(correo, "SUPERVISOR")
                vm.onLoginCorreo(correo)
                vm.onLoginClave("Anterior123")
                vm.iniciarSesion()
                advanceUntilIdle()
                vm.usuario.value?.rol shouldBe Roles.SUPERVISOR
                coEvery { remoto.editar(any()) } returns
                    PerfilRemoto(correo, "SUPERVISOR", "Ana Sur", "911111111", "Pasaje Sur")
                vm.editarPerfil("Ana Sur", "911111111", "Pasaje Sur")
                advanceUntilIdle()
                guardado.captured.nombre shouldBe "Ana Sur"
                vm.usuario.value shouldBe guardado.captured
                val codigo = "A".repeat(32)
                coEvery { remoto.codigo() } returns codigo
                vm.generarCodigo()
                advanceUntilIdle()
                vm.cuenta.value.codigo shouldBe codigo
                vm.cerrarSesion()
                vm.cuenta.value.codigo shouldBe null
                coEvery { remoto.restablecer(any()) } returns Unit
                vm.recuperar(correo, "corto", "Nueva123")
                advanceUntilIdle()
                vm.cuenta.value.recuperada shouldBe false
                vm.recuperar(correo, codigo, "Nueva123")
                advanceUntilIdle()
                vm.cuenta.value.recuperada shouldBe true
                vm.usuario.value shouldBe null
            } finally {
                vm.cerrarSesion()
                Dispatchers.resetMain()
            }
        }
    }

    "registra como Vecino aunque se intente elegir otro rol" {
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))

            try {
                val repositorio = mockk<Repositorio>()
                val remoto = mockk<AuthRemoteRepository>()
                val usuarioRegistrado = slot<Usuario>()

                coEvery { repositorio.correoRegistrado(any()) } returns false
                coEvery { remoto.registrarVecino(any(), any(), any(), any(), any()) } returns
                    PerfilRemoto("ana@correo.cl", "VECINO")

                coEvery {
                    repositorio.registrar(capture(usuarioRegistrado))
                } returns true

                val vm = AuthViewModel(repositorio, remoto)

                vm.onNombre("Ana Vecina")
                vm.onCorreo("ana@correo.cl")
                vm.onTelefono("912345678")
                vm.onDireccion("Población Zaror")
                vm.onClave("Zaror2026")

                // Simula un intento de cambiar el rol desde otra parte del código.
                vm.onRol(Roles.DIRECTIVA)

                vm.registrar()
                advanceUntilIdle()

                usuarioRegistrado.captured.rol shouldBe Roles.VECINO
                vm.registro.value.exito shouldBe true
            } finally {
                Dispatchers.resetMain()
            }
        }
    }

    "inicia sesión con correo normalizado y permite cerrarla" {
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val repo = mockk<Repositorio>()
                val remoto = mockk<AuthRemoteRepository>()
                val usuario = Usuario(nombre = "Ana", correo = "ana@correo.cl", telefono = "912345678",
                    direccion = "Pasaje Norte", claveHash = "hash", rol = Roles.VECINO)
                coEvery { repo.usuarioPorCorreo("ana@correo.cl") } returns usuario
                coEvery { repo.actualizarUsuario(any()) } returns Unit
                coEvery { remoto.autenticar(any(), any(), any()) } returns PerfilRemoto("ana@correo.cl", "VECINO")
                val vm = AuthViewModel(repo, remoto)
                vm.onLoginCorreo(" ANA@CORREO.CL ")
                vm.onLoginClave("Zaror2026")
                vm.iniciarSesion()
                advanceUntilIdle()
                vm.usuario.value?.correo shouldBe usuario.correo
                vm.usuario.value?.rol shouldBe usuario.rol
                vm.login.value shouldBe LoginState()
                vm.cerrarSesion()
                vm.usuario.value shouldBe null
            } finally {
                Dispatchers.resetMain()
            }
        }
    }

    "muestra error de credenciales sin iniciar sesión" {
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val repo = mockk<Repositorio>()
                val remoto = mockk<AuthRemoteRepository>()
                coEvery { repo.usuarioPorCorreo(any()) } returns null
                coEvery { remoto.autenticar(any(), any(), any()) } throws IllegalArgumentException("Credenciales incorrectas")
                val vm = AuthViewModel(repo, remoto)
                vm.iniciarSesion()
                vm.login.value.correo.error shouldBe "El correo es obligatorio"
                vm.onLoginCorreo("ana@correo.cl")
                vm.onLoginClave("Incorrecta1")
                vm.iniciarSesion()
                advanceUntilIdle()
                vm.usuario.value shouldBe null
                vm.login.value.mensaje shouldBe "No se pudo iniciar sesión. Revisa la cuenta y la conexión"
            } finally {
                Dispatchers.resetMain()
            }
        }
    }

    "permite entrar desde otro teléfono si la cuenta existe en el servidor" {
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val repo = mockk<Repositorio>()
                val remoto = mockk<AuthRemoteRepository>()
                val guardado = slot<Usuario>()
                coEvery { repo.usuarioPorCorreo("ana@correo.cl") } answers {
                    if (guardado.isCaptured) guardado.captured else null
                }
                coEvery { repo.registrar(capture(guardado)) } returns true
                coEvery { remoto.autenticar("ana@correo.cl", any(), null) } returns
                    PerfilRemoto("ana@correo.cl", "VECINO", "Ana Vecina", "912345678", "Pasaje Norte")
                val vm = AuthViewModel(repo, remoto)
                vm.onLoginCorreo("ana@correo.cl")
                vm.onLoginClave("Zaror2026")
                vm.iniciarSesion()
                advanceUntilIdle()
                vm.usuario.value?.correo shouldBe "ana@correo.cl"
                vm.usuario.value?.rol shouldBe Roles.VECINO
                vm.usuario.value?.nombre shouldBe "Ana Vecina"
                vm.usuario.value?.direccion shouldBe "Pasaje Norte"
                vm.cerrarSesion()
            } finally {
                Dispatchers.resetMain()
            }
        }
    }

    "rechaza correo duplicado y permite limpiar el formulario" {
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val repo = mockk<Repositorio>()
                val remoto = mockk<AuthRemoteRepository>()
                coEvery { repo.correoRegistrado(any()) } returns true
                coEvery { repo.registrar(any()) } returns false
                val vm = AuthViewModel(repo, remoto)
                vm.registrar()
                vm.registro.value.nombre.error shouldBe "El nombre es obligatorio"
                vm.onNombre("Ana Vecina")
                vm.onCorreo("ana@correo.cl")
                vm.onTelefono("912345678")
                vm.onDireccion("Pasaje Norte")
                vm.onClave("Zaror2026")
                vm.registrar()
                advanceUntilIdle()
                vm.registro.value.mensaje shouldBe "Ese correo ya está registrado"
                vm.registro.value.exito shouldBe false
                vm.limpiarRegistro()
                vm.registro.value shouldBe RegistroState()
            } finally {
                Dispatchers.resetMain()
            }
        }
    }
})
