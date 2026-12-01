# dressB

dressB es una aplicación de escritorio en Java para tener tu armario en el ordenador. Puedes guardar tus prendas con foto, organizarlas con filtros y categorías propias, y crear outfits combinándolas, a mano o al azar.

Es el proyecto del Grupo 4 de Ingeniería del Software (ICAI): Irene Guzmán, Martina Cantalapiedra, Sakshi, Laura Rodenas y Cristina Álvarez-Buiza.

## Qué hace

**Cuenta**
- Registro e inicio de sesión. Cada usuario solo ve su propio armario.

**Armario**
- Añadir, editar y borrar prendas, con foto (JPG, JPEG o PNG).
- Editar todos los datos de una prenda: tipo, estilo, temporada, color, marca, descripción y categorías.
- Ver las prendas en tarjetas con foto, y el detalle de cada una con doble clic.
- Marcar prendas como favoritas.
- Ver qué prendas no están en ningún outfit.
- Ordenar las prendas por antigüedad.

**Filtros y categorías**
- Filtrar por tipo con botones que muestran cuántas prendas hay de cada uno.
- Combinar varios filtros a la vez (tipo, estilo, temporada, color, marca y categoría).
- Crear y borrar categorías personalizadas.

**Outfits**
- Crear outfits con cualquier combinación de prendas, incluidos varios accesorios. La aplicación comprueba que cada prenda encaja según su tipo.
- Editar un outfit ya guardado.
- Marcar outfits como favoritos con un clic en la estrella y ver solo los favoritos.
- Generar un outfit aleatorio con las prendas del armario.

## Novedades del Sprint 3

- Enumeraciones para los atributos de las prendas (`TipoPrenda`, `EstiloPrenda`, `Temporada` y `CategoriaPrenda`).
- Edición completa de prendas y selector de categorías personalizadas.
- Borrado de categorías personalizadas, que ahora se guardan aunque no tengan prendas.
- Outfits flexibles, edición de outfits y outfits favoritos.
- Outfit aleatorio, implementado con el patrón Strategy.
- Marca de las prendas que no aparecen en ningún outfit.
- Interfaz renovada con un tema común (`Tema`): colores, fuentes DM Sans y Gasoek One, pestañas y tarjetas de prendas.

## Cómo ejecutarlo

Hace falta tener instalado el JDK 17 y Maven (viene incluido en IntelliJ IDEA).

1. Clonar el repositorio y abrirlo en IntelliJ. Maven descarga solo las dependencias del `pom.xml`.
2. Revisar la conexión a la base de datos en `src/main/resources/properties.xml` (`ddbb.connection`, `ddbb.user` y `ddbb.password`). La base de datos es PostgreSQL y está en una instancia EC2 de AWS, así que tu IP tiene que estar permitida en su grupo de seguridad.
3. Ejecutar la clase `JVentana`, que está en `src/main/java/icai/dtc/isw/ui`. Se abre la ventana de inicio de sesión.

No hace falta arrancar el servidor: la aplicación se conecta directamente a la base de datos.

También se puede generar el .jar y ejecutarlo:

```
mvn clean package
java -jar target/client_isw.jar
```

## Organización del código

| Paquete | Qué contiene |
|---|---|
| `ui` | Ventanas y componentes de la interfaz (Swing). `JVentana` es el punto de entrada. |
| `icai.dtc.isw` | Lógica y modelo: `Prenda`, `Outfit`, los gestores, las enumeraciones y el generador de outfits aleatorios. |
| `controler` | Registro e inicio de sesión de usuarios. |
| `dao` | Acceso a la base de datos con JDBC. |
| `domain` | Entidad `Usuario`. |
| `configuration` | Lectura de `properties.xml`. |

## Tests

Se ejecutan con `mvn test`, o en IntelliJ con clic derecho sobre `src/test` → *Run 'All Tests'*.

Cada funcionalidad tiene sus pruebas unitarias: prendas, edición de prendas, enumeraciones, favoritos, categorías, filtros, prendas sin usar, outfits favoritos, outfit aleatorio y fotos. Casi todas funcionan sin base de datos. Las de `GestorUsuariosTest` registran e inician sesión de verdad, así que necesitan conexión.

## Integración continua

Usamos GitHub Actions (carpeta `.github/workflows`):

- **Ejecutar tests con Maven**: lanza `mvn test` cada vez que se sube algo a `dev` o `main`, o se abre un Pull Request hacia ellas.
- **Build and Deploy (Main)**: al subir a `main`, genera el .jar y lo despliega con Docker en la instancia EC2 de AWS. Necesita los secrets `AWS_HOST`, `AWS_USER` y `AWS_SSH_KEY`.

## Ramas

Trabajamos con `main` (lo que se entrega) y `dev` (desarrollo). Para cada tarea creamos una rama `feature/...` desde `dev`, abrimos un Pull Request a `dev` que revisa otra compañera y, cuando se hace el merge, borramos la rama.

## Cuenta de prueba

- Correo: correovictoria@dressB.com
- Contraseña: victorialamejorponnosun10!
