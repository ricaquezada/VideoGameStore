# VideoGameStore

Aplicación de escritorio para administrar una tienda de videojuegos. Está hecha con **JavaFX**, arquitectura **MVC**, patrón **DAO/Repository** y base de datos **MySQL**.

El proyecto mantiene el CRUD simple de la primera versión de GameVerso y agrega el registro de **clientes**. Cada videojuego queda asociado a un cliente.

## Funcionalidades

- Registrar, actualizar, eliminar y listar videojuegos.
- Buscar por código, nombre, tipo, plataforma, cliente o RUT.
- Ver el detalle de un videojuego.
- Seleccionar el cliente de cada videojuego desde un `ComboBox`.
- Registrar un cliente nuevo con el botón **Nuevo cliente**.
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
│   ├── ClienteController.java
│   └── DetalleController.java
├── dao/
│   ├── VideoJuegoDAO.java
│   ├── VideoJuegoDAOImpl.java
│   └── PersitenciaException.java
├── model/
│   ├── VideoJuego.java
│   ├── JuegoFisico.java
│   ├── JuegoDigital.java
│   ├── JuegoDeColeccion.java
│   ├── Cliente.java
│   ├── Plataforma.java
│   ├── Calculable.java
│   └── Reservable.java
└── repository/VideoJuegoRepository.java
```

## Documentación

- `docs/mer.md`: modelo entidad-relación y normalización.
- `sql/videogamestore_db.sql`: script de creación y datos de ejemplo.
