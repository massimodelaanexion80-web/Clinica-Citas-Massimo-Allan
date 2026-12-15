# Informe de consolidación del proyecto de clínica

**Fecha:** 12/12/2026  
**Fuente:** `Clinica_Citas_Integrado_Massimo_Allan(2).zip` (carpeta completa enviada por Massimo).

## Hallazgos

1. El archivo original contiene una carpeta del proyecto duplicada en dos niveles; ambas copias de los archivos principales coinciden byte a byte. La versión de entrega usa una única carpeta raíz.
2. El ZIP original incluye `.idea` (configuración local) y `target` (compilados y reportes); se excluyeron de la entrega.
3. Hay dos exportaciones Postman con el mismo nombre de colección; se conserva `postman/Clinica_Citas_REST.postman_collection.json` como plantilla canónica y se elimina la exportación extra. La exportación extra puede incluir configuraciones de prueba específicas de una sesión: se recomienda conservar respaldo del ZIP original si se desea.
4. `sql/crear_bd.sql` y `base_datos.sql` crean la misma BD `clinica_citas` y no borran datos. `consultas_verificacion.sql` consulta la BD principal, no la BD local de pruebas. Son compatibles en lo observado, aunque `base_datos.sql` es redundante. Se conserva para no alterar referencias existentes.
5. `application.properties` usa variables de entorno para MySQL y administrador; no contiene contraseñas literales. `ddl-auto=update` se conserva **solo para desarrollo local**.
6. Maven del proyecto declara Java 21. Los resultados enviados mostraron nueve pruebas superadas ejecutándose con JDK 27; no corresponde cambiar la versión sin necesidad.
7. La documentación anterior decía que Maven, MySQL y Postman estaban pendientes. Se corrigió basándose en las pruebas ya realizadas por Massimo.

## Cambios aplicados (solo paquete de entrega)

- Carpeta raíz única; exclusión de `.idea`, `target` y la exportación duplicada de Postman.
- `README.md` actualizado: estado real de las verificaciones, precauciones y cómo abrir el paquete.
- `docs/COMPROBACIONES_REALIZADAS.md` y `docs/CAMBIOS_E_INTEGRACION.md` actualizados.
- `postman/Clinica_Citas_Local.postman_environment.json`: fecha de ejemplo borrada para que se elija una fecha futura válida. Los campos de contraseña siguen vacíos.
- `docs/REPORTE_CONSOLIDACION.md` (este archivo).

**Código Java, pruebas JUnit, HTML, CSS, `pom.xml` y scripts SQL: no modificados.**

## Pruebas y límites

- Resultado **previo del usuario:** Maven `BUILD SUCCESS`, JUnit 9/9, MySQL y Postman funcionales.
- **No se ejecutaron nuevamente en este entorno** las pruebas Maven del ZIP consolidado. Las modificaciones no alteran el código ni dependencias, pero el destinatario debe comprobar su propia instalación.
- No se migran bases ni se incluyen pacientes/citas; la base principal para la entrega es `clinica_citas`.
- Se necesita validación del docente para horario provisional de la clínica.

## Pasos de entrega recomendados

1. Conservar el ZIP original como respaldo.
2. Descomprimir este ZIP, abrir la **carpeta interna que contiene `pom.xml`** en IntelliJ.
3. Configurar MySQL y las variables `DB_URL`, `DB_USER`, `DB_PASSWORD`, `CLINICA_ADMIN_EMAIL` y `CLINICA_ADMIN_PASSWORD`.
4. Ejecutar Maven > Lifecycle > test; después probar login paciente/admin y GET/POST/PATCH con fecha futura.
5. No compartir archivos `.env`, contraseñas ni exportaciones Postman con datos reales.
