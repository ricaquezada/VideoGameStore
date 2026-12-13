# VideoGameStore

Aplicación de escritorio para administrar una tienda de videojuegos. Está hecha con **JavaFX**, arquitectura **MVC**, patrón **DAO/Repository** y base de datos **MySQL**.

Cada videojuego queda asociado a un cliente. Los datos de ejemplo son ficticios y la aplicación no consume servicios externos: toda la información se guarda en MySQL.

## Funcionalidades

- Registrar videojuegos desde un formulario en una vista secundaria.
- Editar el videojuego seleccionado en ese mismo formulario, con el código bloqueado.
- Eliminar (con confirmación) y listar videojuegos.
- Buscar por código, nombre, tipo, plataforma, cliente o RUT.
- Filtrar por tipo (Todos, Físico, Digital, Coleccionista) combinado con la búsqueda.
- Ver en todo momento la cantidad de videojuegos y la suma de su precio final.
- Distinguir cada estado en la tabla con un color propio.
- Ver el detalle de un videojuego.
- Seleccionar el cliente de cada videojuego desde un `ComboBox`.
- Registrar un cliente nuevo con el botón **Nuevo cliente**.
- Todas las vistas usan la hoja de estilos propia `styles.css`.
- Persistencia en MySQL mediante `PreparedStatement` y parámetros.

## Tipos de videojuego y precios

| Tipo | Regla de precio final |
|---|---|
| Físico | Precio base + $2.990 de envío |
| Digital | Precio base con 10% de descuento |
| Coleccionista | Precio base + 20% |

Cada tipo tiene al menos dos datos propios:

| Tipo | Datos propios |
|---|---|
| Físico | Condición e idioma |
| Digital | Tamaño de descarga y tienda digital |
| Coleccionista | Extras y reservado |

## Identificador único

El código de cada videojuego tiene el formato **3 letras de A a Z + 3 números**, por ejemplo `ZEL001` o `GTA002`.

- Se guarda siempre en mayúsculas.
- No se repite: la tabla `videojuego` tiene una restricción `UNIQUE` sobre `codigo`.
- No se puede modificar después de registrado: al seleccionar un juego el campo queda bloqueado y la sentencia `UPDATE` no incluye la columna `codigo`.

## Estado del videojuego

Los estados, en orden, son:

**Ingresado → Disponible → Vendido**

Todo videojuego nuevo se registra en **Ingresado**. El estado se muestra en la tabla principal y en el detalle, y puede actualizarse al editar el videojuego.

## Validaciones

Los datos se validan en el modelo antes de llegar a la base de datos. Si un valor no cumple, la aplicación muestra un mensaje que indica qué corregir.

| Dato | Validación |
|---|---|
| Código | Obligatorio, formato `AAA999` y único. No se puede modificar al editar. |
| Nombre | Obligatorio, máximo 100 caracteres. |
| Precio | Entero entre $1.000 y $10.000.000. |
| Físico: condición | Lista cerrada: `Nuevo` o `Usado`. |
| Físico: idioma | Lista cerrada: `Español`, `Inglés` o `Multilenguaje`. |
| Digital: tamaño | Decimal entre 0.1 y 500 GB. |
| Digital: tienda | Lista cerrada: `Steam`, `Epic Games`, `PlayStation Store`, `Xbox Store` o `Nintendo eShop`. |
| Coleccionista: extras | Obligatorio, máximo 150 caracteres. |
| Estado | Lista cerrada: `Ingresado`, `Disponible` o `Vendido`. |
| Cliente: RUT | Obligatorio, máximo 20 caracteres y único. |
| Cliente: nombre | Obligatorio, máximo 80 caracteres. |
| Cliente: correo | Obligatorio, con formato `nombre@example.com`, máximo 100 caracteres. |

Las tablas `videojuego` y `cliente` repiten los rangos y las listas con restricciones `CHECK`, para que la base de datos también rechace datos inválidos. Los códigos y RUT duplicados se informan con un mensaje específico.

## Datos ficticios y caso original

- Los clientes, RUT, correos y registros de ejemplo son inventados. Los correos usan el dominio reservado `example.com`.
- La aplicación no consume servicios externos ni API: solo se conecta a la base MySQL local.
- El caso es una tienda de videojuegos propuesta por la pareja para esta evaluación. No es el caso de referencia (Taller Mecánico MotorSur) ni un caso trabajado como ejemplo en clases o en una evaluación anterior.

## Diseño orientado a objetos

- `VideoJuego` es la clase base abstracta con los datos comunes (código, nombre, precio, plataforma y cliente).
- `JuegoFisico`, `JuegoDigital` y `JuegoDeColeccion` heredan de `VideoJuego` y sobrescriben `getTipo()` y `calcularPrecioFinal()`.
- `Calculable` es una interfaz con el comportamiento común `calcularPrecioFinal()`. La implementan los tres tipos a través de `VideoJuego`.
- `Reservable` es una interfaz con el comportamiento propio de los juegos de colección (`isReservado()` y `setReservado()`).
- El detalle de un videojuego llama a `calcularPrecioFinal()` sin preguntar el tipo: cada objeto responde con su propia regla (polimorfismo).

## Base de datos

1. Inicia MySQL (por ejemplo, desde XAMPP).
2. Importa `sql/videogamestore_db.sql` en phpMyAdmin o por consola:

```bash
mysql -u root < sql/videogamestore_db.sql
```

3. La conexión está en `src/main/java/cl/duoc/gameverso/conexion/ConexionBD.java`:

```java
jdbc:mysql://localhost:3306/videogamestore_db
usuario: root
clave: (vacía)
```

## Ejecutar

Con IntelliJ IDEA:

1. Abre el proyecto y espera a que Maven descargue las dependencias.
2. Ejecuta `cl.duoc.gameverso.Launcher`.

Con Maven:

```bash
mvn javafx:run
```

## Estructura

```
src/main/java/cl/duoc/gameverso/
├── App.java / Launcher.java
├── conexion/ConexionBD.java
├── controller/
│   ├── MainController.java
│   ├── FormularioController.java
│   ├── ClienteController.java
│   └── DetalleController.java
├── dao/
│   ├── VideoJuegoDAO.java
│   ├── VideoJuegoDAOImpl.java
│   └── PersistenciaException.java
├── model/
│   ├── VideoJuego.java
│   ├── JuegoFisico.java
│   ├── JuegoDigital.java
│   ├── JuegoDeColeccion.java
│   ├── Cliente.java
│   ├── Plataforma.java
│   ├── Calculable.java
│   └── Reservable.java
├── repository/
│   └── VideoJuegoRepository.java
└── util/
    ├── EstiloPlataforma.java
    ├── Formato.java
    └── Tema.java

src/main/resources/cl/duoc/gameverso/
├── view/
│   ├── MainView.fxml
│   ├── FormularioView.fxml
│   ├── ClienteView.fxml
│   └── DetalleView.fxml
└── css/styles.css
```

## Documentación

- `docs/mer.md`: modelo entidad-relación y normalización.
- `sql/videogamestore_db.sql`: script de creación y datos de ejemplo.
