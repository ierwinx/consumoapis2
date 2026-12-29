# Consumo de APIs con Spring `RestClient`

Este proyecto usa versiones modernas de Java y Spring Boot para aprender, de forma sencilla, cómo consumir servicios HTTP desde una aplicación Java usando `RestClient`.

## Objetivo

El foco es entender cómo hacer peticiones a una API REST sin complicar el ejemplo. Las clases `AlumnosApi` y `TokenApi` reúnen las llamadas HTTP y muestran cómo configurar rutas, parámetros, cuerpos de petición, encabezados de autenticación y respuestas con `RestClient`.

La aplicación también incluye una interfaz web sencilla para mostrar algunos resultados y acciones. El HTML y CSS son secundarios: el diseño visual no es el objetivo del proyecto; lo importante es aprender el consumo de servicios.

## Tecnologías

- Java 27, configurado mediante Gradle Toolchains.
- Spring Boot 4.2.1.
- Spring `RestClient` para consumir los servicios HTTP.
- Spring MVC y Thymeleaf para las vistas de ejemplo.
- Spring HATEOAS y Spring Data Commons para representar resultados paginados.
- Gradle Wrapper para compilar y ejecutar el proyecto.

## Cómo funciona

- `TokenApi` envía las credenciales al servicio de autenticación y obtiene un token.
- `TokenService` reutiliza el token y lo renueva antes de que expire.
- `AlumnosApi` usa `RestClient` para consultar, paginar, guardar, actualizar y eliminar alumnos; agrega el token Bearer a las peticiones.
- `ClienteConfig` configura los clientes `RestClient`, la URL base y los tiempos de espera.
- `HomeService` usa `AlumnosApi` y adapta las respuestas para la aplicación.
- `HomeController` y las plantillas Thymeleaf muestran una interfaz de ejemplo.

## Requisitos

- JDK 27.
- Para probar este proyecto, también necesitas tener en ejecución el [backend de las APIs de prueba](https://github.com/ierwinx/apispruebas), que proporciona los servicios de alumnos y autenticación. Sigue las instrucciones de su repositorio y asegúrate de que esté disponible en `http://localhost:8080` (la dirección predeterminada de este proyecto).

Las credenciales se leen de las variables de entorno `ESCUELA_CORREO` y `ESCUELA_CONTRASENA`. No las guardes en el repositorio.

## Ejecutar

En macOS o Linux, desde la raíz del proyecto:

```bash
export ESCUELA_CORREO="tu-correo"
export ESCUELA_CONTRASENA="tu-contrasena"
./gradlew bootRun
```

En Windows, configura esas variables de entorno y ejecuta:

```bat
gradlew.bat bootRun
```

La aplicación queda disponible en `http://localhost:8081`.

## Dónde empezar a explorar

Para seguir una petición, empieza en `AlumnosApi` o `TokenApi` y observa cómo se construyen las llamadas con `RestClient`. Después revisa `ClienteConfig` para ver la configuración y `HomeService` para entender cómo se usan los clientes. Las plantillas en `src/main/resources/templates` solo acompañan el ejemplo con una interfaz web básica.