# Veterinaria ORT

Trabajo final de **Programación en Nuevas Tecnologías 1**. Monolito MVC en **Java + Spring Boot** con
**MySQL** (en Docker). Gestiona dueños, mascotas, veterinarios, la **agenda de turnos**, los **estudios**
(análisis de sangre, orina, radiografías, ecografías) y la **historia clínica** de cada mascota, con
**roles** de usuario y una **landing** pública.

Documento funcional (alcance, pantallas, modelos y validaciones):
[`docs/Documento_Funcional_Veterinaria.docx`](docs/Documento_Funcional_Veterinaria.docx)

## Cómo levantarlo

1. **Base de datos en Docker Desktop**
   - Images → buscar `mysql` → **Pull** → **Run**.
   - En *Optional settings*:
     - **Host port: `3306`** (⚠️ si queda vacío, la app no encuentra la base);
     - variables de entorno `MYSQL_ROOT_PASSWORD` = `root` y `MYSQL_DATABASE` = `veterinaria`.
2. **Crear las tablas y los datos de ejemplo**
   - En el contenedor → **Exec**:
     ```
     mysql -u root -p        (clave: root)
     ```
   - Pegar todo el contenido de **`script.sql`**.
3. **Levantar la aplicación**: Run sobre `VeterinariaApplication` en IntelliJ/Eclipse, o
   `./mvnw spring-boot:run` (Java 21).
4. Abrir **http://localhost:8080** (la landing) → **Ingresar**, con alguno de estos usuarios:

   | Rol | Usuario | Clave | Qué puede hacer |
   |---|---|---|---|
   | ADMIN | `admin@veterinaria.com` | `admin1234` | Todo |
   | RECEPCION | `recepcion@veterinaria.com` | `vet1234` | Dar y cancelar turnos, ABM de mascotas y dueños, ver estudios |
   | VETERINARIO | `sosa@veterinaria.com` | `sosa1234` | Atender turnos, pedir estudios y cargar resultados, ver historia clínica |

## Estructura

```
src/main/java/ar/edu/ort/veterinaria/
├── model/        Entidades (@Entity): Dueno, Mascota, Veterinario, Turno, Estudio, Usuario
├── dto/          Lo que llega en el body de cada petición
├── repository/   Interfaces JpaRepository
├── service/      Validaciones y reglas de negocio
└── controller/   Endpoints (/api/...) que responden con ResponseEntity
src/main/resources/
├── application.yaml   Conexión a la base
└── static/            Pantallas: HTML + CSS + JavaScript (fetch)
script.sql             Tablas + datos de ejemplo
```
