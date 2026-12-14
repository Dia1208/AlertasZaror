# Alertas Zaror | Guía de pruebas en Android

**Duración:** 35–50 minutos. **Necesitas:** APK de prueba, Android 8 o superior, internet y servidor encendido. Para comprobar sincronización, pide a tu compañero que abra el emulador al mismo tiempo.

**Antes de empezar:** acuerden una ventana de pruebas. La app escribe en el servidor compartido. Usen datos ficticios, una foto de un objeto y el prefijo `PRUEBA NO REAL 1540` (cambien 1540 por la hora). No modifiquen registros ajenos. Las fallas y avisos quedan publicados: si el grupo no lo autorizó, prueben los formularios sin enviarlos y anoten «pendiente».

Marca cada casilla solo si se cumple el resultado esperado. Si algo falla, anota el número y continúa con las pruebas independientes. No envíes contraseñas, códigos, direcciones reales ni fotos de personas.

## 1. Instalar y entrar como vecina

- [ ] 01. Instala `Alertas-Zaror-Prueba.apk` y abre la app. Debe aparecer el inicio de sesión sin cierres ni pantalla en blanco. Si Android indica conflicto de firma, avisa antes de desinstalar: podrías perder datos locales.
- [ ] 02. Prueba correo `ana@` y contraseña vacía. Debe impedir entrar. Prueba también un correo válido con clave equivocada: no debe abrir la sesión.
- [ ] 03. En Registro prueba, uno por uno: nombre `A1`, correo `ana@`, teléfono `123`, dirección `Sol` y clave `abc`. Cada campo debe impedir el registro o indicar cómo corregirlo.
- [ ] 04. Registra `Ana Prueba`, un correo de prueba único, `912345678`, `Pasaje Prueba 123` y una clave propia de al menos ocho caracteres con mayúscula y número. Debe permitir registrarse sin elegir rol.
- [ ] 05. Intenta registrarte otra vez con el mismo correo. Debe rechazar el duplicado. Inicia sesión con la cuenta original: debe indicar Vecino/a.
- [ ] 06. Recorre Alertas, Fallas, Avisos y Servidor. Actualiza cada lista y vuelve a Alertas. Comprueba que puedes leer los textos y no se superponen los botones.

## 2. Perfil y recuperación — solo con tu cuenta de prueba

- [ ] 07. En Perfil escribe teléfono `812345678` y borra la dirección. Guardar debe quedar bloqueado. Cierra sin guardar y vuelve a abrir: deben mantenerse los datos anteriores.
- [ ] 08. Cambia el nombre a `Ana Vecina`, teléfono a `923456789` y dirección a `Pasaje Prueba 456`. Guarda, cierra sesión y vuelve a entrar. Comprueba los tres valores en Perfil.
- [ ] 09. En Perfil genera un código A, guárdalo en privado y cierra el diálogo. Genera otro B. Cierra sesión. No tomes capturas de los códigos.
- [ ] 10. En «Olvidé mi contraseña», prueba un código corto y una clave débil. El formulario debe bloquear el envío. Después usa el código A con una clave válida: debe rechazarlo porque B lo reemplazó.
- [ ] 11. Usa B con una contraseña nueva y válida. Debe confirmar el cambio. Verifica que la contraseña anterior ya no funciona y la nueva sí.
- [ ] 12. Cierra sesión e intenta reutilizar B con otra contraseña. Debe rechazarlo. Entra con la clave del paso 11 y genera otro respaldo privado si conservarás la cuenta.

## 3. Alerta, cámara y ubicación

- [ ] 13. Como vecina abre «Activar alarma». Sin tipo, con descripción `Hola` o con más de 200 caracteres, no debe permitir enviar. Prueba una descripción válida de 10 a 200 caracteres.
- [ ] 14. Solicita cámara y ubicación y deniega cada permiso. La app debe seguir abierta y permitir volver al formulario. No envíes todavía.
- [ ] 15. En Ajustes de Android → Aplicaciones → Alertas Zaror → Permisos, habilita cámara y ubicación aproximada durante el uso. Vuelve a abrir el formulario si Android reinició la app.
- [ ] 16. Abre la cámara, cancela, vuelve a abrirla y fotografía un objeto. Comprueba la vista previa, pulsa «Quitar foto» y adjunta otra. Solo debe quedar la última.
- [ ] 17. Con ubicación activada, pulsa «Adjuntar ubicación aproximada». Comprueba si aparece una referencia o coordenadas. Si prefieres no compartir tu ubicación, haz esta prueba en el emulador con ubicación simulada y cancela antes de enviar.
- [ ] 18. Con autorización, elige «Otro» y escribe `PRUEBA NO REAL 1540 — revisión de la aplicación`. Envía una sola vez. Debe aparecer una alerta activa en Alertas y, tras actualizar, en Servidor. Anota la hora para reconocerla.
- [ ] 19. Abre el detalle. Comprueba descripción, autor, estado y foto si la adjuntaste. Como vecina no debes poder resolver ni eliminar. En Fallas y Avisos tampoco debes poder reportar ni publicar.
- [ ] 20. Pide a tu compañero que actualice en otro dispositivo. Debe encontrar una sola copia de la misma alerta. Si no tienes segundo dispositivo, marca esta prueba como pendiente.

## 4. Probar los otros tres roles

Pide al responsable las claves vigentes por privado. Cierra la sesión antes de cambiar de cuenta. No cambies el perfil ni la contraseña de las cuentas compartidas.

| Rol | Correo | Crear alerta | Cambiar estado | Eliminar | Gestionar fallas | Publicar avisos |
|---|---|---|---|---|---|---|
| Vecino/a | Tu cuenta | Sí | No | No | No | No |
| Supervisor | alejandro@supervisor.cl | No | Sí | No | No | No |
| Encargado/a | alejandro@encargado.cl | Sí | Sí | Sí | Sí | No |
| Directiva | alejandro@directiva.cl | Sí | Sí | Sí | No | Sí |

- [ ] 21. Supervisor: verifica el rol y que no aparezca el botón para crear alertas. En Servidor busca tu prueba. Debe poder cambiar el estado, sin opción de eliminar. Fallas y Avisos son de consulta.
- [ ] 22. Supervisor: marca la prueba como resuelta. Actualiza Alertas y Servidor en ambos dispositivos. Debe cambiar el estado sin perder descripción ni foto. En Servidor pulsa «Reactivar» y comprueba que vuelve a Activa.
- [ ] 23. Encargado/a: comprueba que aparecen crear, cambiar estado y eliminar. En Servidor pulsa eliminar sobre tu prueba y cancela. Debe seguir en la lista. En Avisos no debe aparecer Publicar.
- [ ] 24. Encargado/a → Fallas: prueba sin componente, sin prioridad y con detalle de menos de 10 o más de 200 caracteres. Debe impedir guardar. Con autorización usa Sirena, Baja y `PRUEBA NO REAL 1540 — revisión sin falla real`. Guarda, actualiza y marca únicamente esa falla como resuelta.
- [ ] 25. Directiva: comprueba que puede gestionar alertas, pero no reportar ni resolver fallas. Si se hizo el paso 24, actualiza Fallas y verifica el estado resuelto.
- [ ] 26. Directiva → Avisos: prueba título de 4 y 61 caracteres y mensaje de 9 y 301. Debe impedir publicar. Con autorización publica título `PRUEBA NO REAL 1540` y mensaje `Prueba de aplicación, no requiere acción`. Actualiza y verifica que aparezca una sola vez.
- [ ] 27. Vuelve a entrar como vecina. Actualiza Fallas y Avisos y comprueba los registros anteriores. No deben quedar botones exclusivos de la Directiva o el Encargado.

## 5. Conexión, persistencia y limpieza

- [ ] 28. Con las listas cargadas, activa modo avión y apaga Wi-Fi. Abre Alertas y revisa si conserva los datos locales. Actualiza Servidor: debe informar del fallo sin cerrarse ni quedar cargando indefinidamente.
- [ ] 29. Recupera internet y pulsa actualizar. La lista debe volver a cargar sin duplicados. Gira el celular, abre el teclado en Perfil y comprueba que puedes desplazarte y cerrar el formulario.
- [ ] 30. Como Encargado/a o Directiva entra en Servidor, identifica tu alerta por descripción y hora, pulsa Eliminar y confirma. Actualiza en ambos dispositivos: debe desaparecer de Servidor y de Alertas. No borres otros registros.
- [ ] 31. Cierra sesión. Pulsa Atrás: no debe volver al perfil ni a pantallas privadas. Vuelve a abrir la app y comprueba que puedes iniciar sesión.

## Resultado para enviar al equipo

    Celular y versión de Android:
    Fecha y hora:
    Aprobadas: __ / 31
    Fallaron (números):
    Pendientes (números y motivo):
    Por cada fallo: número, rol, pasos, qué esperabas y qué ocurrió.
    ¿Se eliminó la alerta de prueba?:
    ¿Quedaron avisos o fallas de prueba?:
    Capturas sin datos privados:
