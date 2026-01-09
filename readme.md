# GlobalLogic Challenge - API REST de Usuarios

Esta API permite el registro y autenticación de usuarios mediante **JWT**. Incluye validaciones de negocio, persistencia en base de datos H2 y pruebas unitarias automáticas.

## Arquitectura y Diseño
Se aplicó una arquitectura en capas para separar responsabilidades:
* **Controller**: Expone los endpoints REST y gestiona la comunicación con el cliente.
* **Service**: Capa de orquestación de procesos de negocio.
* **Mapper**: Componente encargado de la transformación de DTOs a Entidades y viceversa, centralizando la lógica de encriptación y generación de tokens.
* **Repository**: Abstracción de persistencia mediante Spring Data JPA.
* **Validation**: Reglas de validación personalizadas para garantizar la integridad de los datos.
* **Security**: Gestión de seguridad mediante `PasswordEncoder` (BCrypt) y tokens JWT.

## Instalación y Ejecución

1. **Clonar el repositorio:**
   git clone <url-del-repo>

2. **Construir el proyecto:**
   ./gradlew build

3. **Ejecutar la aplicación:**
   ./gradlew bootRun

## Testing y Cobertura (Jacoco)
Para asegurar la calidad del código, se utilizaron Spock Framework y Jacoco.

* **Ejecutar tests:** ./gradlew test
* **Ver Reporte de Cobertura:** Una vez ejecutados los tests, abre en tu navegador: build/reports/jacoco/index.html

## Documentación de Endpoints

### 1. Sign Up (Registro)
**POST /api/sign-up**

Valida que el correo no esté registrado.
Encripta la contraseña con BCrypt.
Genera el primer Token de acceso.

**Cuerpo de la petición (JSON):**
{
"name": "Julio",
"email": "julio@ejemplo.com",
"password": "Password12",
"phones": [
{ "number": "123456", "citycode": "1", "countrycode": "56" }
]
}

### 2. Login
**GET /api/login**

* **Header requerido:** Authorization: Bearer <token>
* Actualiza la fecha de último acceso (lastLogin) y genera un nuevo token.

## Configuración (application.yml)
La configuración del sistema se encuentra en src/main/resources/application.yml, donde puedes modificar:

* El puerto de la aplicación.
* La clave secreta del JWT (jwt.secret).
* La configuración de la base de datos H2.

## Decisiones de Diseño y Arquitectura
Para el desarrollo de esta solución se utilizaron las siguientes tecnologías y patrones, basados en las mejores prácticas de la industria:

1. @RestControllerAdvice (Manejo Global de Errores)
   Se implementó un manejador de excepciones global para desacoplar la lógica de negocio del manejo de errores.

Por qué: Permite interceptar excepciones como MethodArgumentNotValidException (validaciones de campos) y devolver un formato de respuesta JSON estandarizado y limpio, tal como lo requiere el desafío, evitando exponer trazas de error internas al cliente.

2. Entidades y DTOs
   Se separó la estructura de datos de la base de datos (Entities) de los objetos de entrada/salida (DTOs).

Por qué: Esta separación (Pattern Data Transfer Object) protege la integridad del modelo de datos y permite evolucionar la API sin romper contratos con los clientes externos.

3. UUID (Identificadores Únicos)
   Se optó por el uso de UUID (Universally Unique Identifier) en lugar de IDs numéricos autoincrementales.

Por qué: Los UUIDs proporcionan mayor seguridad al no ser predecibles (evitando ataques de enumeración) y facilitan la escalabilidad en sistemas distribuidos.

4. JWT (JSON Web Token)
   Se utilizó JWT para la autenticación de los endpoints protegidos.

Por qué: Es el estándar de la industria para autenticación stateless. Permite que el servidor no tenga que almacenar sesiones en memoria, delegando la responsabilidad de la identidad al token firmado que viaja con el cliente.

5. BCrypt (Seguridad de Contraseñas)
   Las contraseñas no se almacenan en texto plano; se utiliza el algoritmo de hash BCrypt.

Por qué: BCrypt incluye un "salt" aleatorio y es resistente a ataques de fuerza bruta por su factor de trabajo ajustable, cumpliendo con los estándares de seguridad modernos.

6. Lombok (@Builder, @Data)
   Se utilizó la librería Lombok para reducir el código repetitivo (boilerplate).

Por qué: El patrón Builder facilita la creación de objetos inmutables y mejora significativamente la legibilidad del código en las capas de servicio.
---
Desarrollado para el proceso de selección de GlobalLogic.