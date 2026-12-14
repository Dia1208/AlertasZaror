# Alertas Zaror — revisión local de entrega

Base Android `1e114c1`, backend `2615a85`. Referencia: resumen de la pauta en el chat compartido. Faltan los PDF originales para validar el alcance exacto.

| Área | Evidencia y comprobación pendiente |
| --- | --- |
| Interfaz | Kotlin, Compose, Material 3, navegación con transiciones y formularios. Probar en pantalla pequeña y con teclado abierto. |
| Arquitectura | ViewModels, StateFlow, Room y Retrofit. Ejemplo de polimorfismo: `AlertaApi` admite el cliente Retrofit y la implementación simulada `ApiDeLectura`. |
| Recursos | Cámara y ubicación declaradas; falta comprobar acceso concedido, rechazado y GPS desactivado. Probar también Nominatim sin conexión. |
| Datos | CRUD de alertas; fallas y comunicados tienen operaciones parciales. Un servicio Spring Boot. Confirmar con el docente si exige más servicios o CRUD en cada entidad. |
| Pruebas | 40 unitarias Android; 3 de interfaz con API simulada en Pixel 6 Android 14; 18 del backend con H2 y pruebas de servicio. Las pruebas no certifican AWS ni MySQL. |
| Cobertura | 439/540 líneas de cuatro ViewModels; 597/729 al incluir validaciones y cinco repositorios. No representa toda la aplicación. |
| Entrega | APK 1.3 (`versionCode` 4) verificada con firma v2 y el mismo certificado que la 1.2. Confirmar con el docente el canal privado de entrega del JKS. |
| Equipo | README con tres integrantes. El historial de la rama base no acredita por sí solo aportes de los tres. Confirmar autorización, evidencia individual, Trello, entrega AVA y formulario de cada integrante. |

## Prueba de aceptación antes de integrar

1. El backend actualizado ya está desplegado en AWS. Se comprobó con una cuenta temporal el registro, la edición del perfil, la recuperación y el rechazo de la contraseña anterior y del código usado. Para repetir el recorrido sin afectar al servidor compartido, usar una base de pruebas y apuntar `RetrofitInstance.kt` a ese entorno.
2. Registrar un vecino, guardar cambios de perfil y comprobarlos al iniciar sesión en otro dispositivo. Generar código, cerrar sesión, cambiar contraseña y comprobar que no se reutiliza.
3. Crear una alerta con foto y ubicación. Cambiar su estado como Supervisor y confirmar que el resto de datos se conserva. Probar eliminación con Encargado y verificar sincronización en Room.
4. Probar fallas con Encargado y comunicados con Directiva. Confirmar que los demás roles solo consultan esos módulos.
5. Verificar el plazo antes de publicar cambios. Instalar el APK de entrega y repetir el recorrido con el servidor actualizado.
