# GlobalLogic Challenge - API REST de Usuarios

Esta API permite el registro y autenticación de usuarios mediante **JWT**. Incluye validaciones de negocio, persistencia en base de datos H2 y pruebas unitarias automáticas.

## 🛠 Arquitectura y Diseño
Se aplicó una arquitectura en capas para separar responsabilidades:
* **Controller**: Endpoints REST.
* **Service**: Lógica de negocio y orquestación.
* **Repository**: Interacción con la base de datos (Spring Data JPA).
* **Validation**: Reglas de validación personalizadas.
* **Security**: Manejo de tokens mediante JWT.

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

---
Desarrollado para el proceso de selección de GlobalLogic.