# Auditoría de seguridad IsaFlor

## Alcance

Revisión estática de configuración y código Spring Boot. No se modificaron
componentes de la aplicación ni se consultaron valores de secretos. No se
realizaron pruebas dinámicas ni se verificó la configuración efectiva del
proxy o firewall de Render.

## Hallazgos

| # | Severity | File | Lines | Vulnerability | Confidence |
|---|----------|------|-------|---------------|------------|
| 1 | 🟡 MEDIUM | docker-compose.yml; src/main/resources/application.properties | 8-9; 9-10 | El puerto 10000 se publica en el host y Spring escucha en 0.0.0.0 sin TLS configurado en la aplicación. Si es accesible directamente desde una red no confiable sin proxy TLS o firewall, el tráfico HTTP podría exponer credenciales o tokens. La exposición efectiva no fue verificada. | 8/10 |

## Correcto y comprobado en código

- Los roles reales son `CLIENTE` y `ADMINISTRADOR`; no se encontró un rol
  `USUARIO`. El registro asigna `cliente` en `UsuarioService.registrarCliente`.
- `JwtService` requiere una clave Base64 de al menos 32 bytes, genera tokens
  firmados con expiración y valida firma y claims al parsearlos.
- `JwtAuthenticationFilter` rechaza tokens Bearer inválidos o expirados.
- `SecurityConfig` usa `BCryptPasswordEncoder`; `AuthService` verifica
  contraseñas mediante `PasswordEncoder.matches`.
- La origin `https://isa-flor.vercel.app` figura en la configuración CORS.
- Las rutas administrativas revisadas requieren `ADMINISTRADOR`; las rutas no
  configuradas explícitamente terminan denegadas.
- JWT y credenciales de base de datos se reciben mediante variables de entorno.
  Los valores de esas variables no fueron inspeccionados.

## Observaciones y pruebas manuales pendientes

- El filtro JWT está instalado globalmente. Un encabezado Bearer inválido o
  expirado produce 401 incluso en una ruta que de otro modo es pública; sin ese
  encabezado, se aplican las reglas `permitAll` correspondientes.
- La revisión estática no determina si el puerto 10000 es alcanzable desde
  redes no confiables ni si Render fuerza HTTPS mediante un proxy. Verificarlo
  en el entorno desplegado y confirmar que no exista una ruta HTTP directa.
- Probar en el entorno la matriz de roles y el acceso cruzado a pedidos, pagos
  y detalles usando tokens reales de cliente y administrador.
- Probar tokens expirados e inválidos y solicitudes públicas con y sin
  encabezado Authorization.

## Recomendaciones

- Mantener el servicio detrás de HTTPS y bloquear el acceso externo directo al
  puerto de aplicación; exponerlo solo mediante el proxy TLS o una red interna.
- Conservar los secretos únicamente en la configuración segura del entorno de
  despliegue y evitar imprimirlos en logs.
- Mantener pruebas de integración que verifiquen denegación de operaciones
  administrativas a clientes y aislamiento de recursos entre usuarios.
