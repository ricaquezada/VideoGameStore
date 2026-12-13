# Modelo Entidad-Relación — VideoGameStore

```mermaid
erDiagram
    PLATAFORMA ||--o{ VIDEOJUEGO : "se vende en"
    CLIENTE ||--o{ VIDEOJUEGO : "compra"

    PLATAFORMA {
        INT id_plataforma PK
        VARCHAR nombre UK
    }

    CLIENTE {
        INT id_cliente PK
        VARCHAR rut UK
        VARCHAR nombre
        VARCHAR correo
    }

    VIDEOJUEGO {
        INT id PK
        INT id_plataforma FK
        INT id_cliente FK
        VARCHAR codigo UK
        VARCHAR nombre
        INT precio
        INT id_tipo
        VARCHAR estado
        VARCHAR condicion
        VARCHAR idioma
        DECIMAL tamano_descarga
        VARCHAR tienda_digital
        VARCHAR extras
        BOOLEAN reservado
    }
```

## Relaciones

- **Una plataforma tiene muchos videojuegos** (1:N). La clave foránea `videojuego.id_plataforma` referencia a `plataforma.id_plataforma`.
- **Un cliente tiene muchos videojuegos** (1:N). La clave foránea `videojuego.id_cliente` referencia a `cliente.id_cliente`.
- `id_tipo` distingue el subtipo del modelo: `1` = Físico, `2` = Digital, `3` = Coleccionista.

## Identificador único

`videojuego.codigo` tiene el formato `AAA999`: tres letras de A a Z y tres números, por ejemplo `ZEL001` o `GTA002`. Es único (restricción `UNIQUE`) y no se modifica después de registrar el videojuego.

## Estado

`videojuego.estado` es una lista cerrada con tres valores, en este orden:

1. `Ingresado`
2. `Disponible`
3. `Vendido`

Todo registro nuevo empieza en `Ingresado`.

## Atributos propios de cada subtipo

| Subtipo | Atributos propios | Cuándo se usan |
|---|---|---|
| Físico (`id_tipo = 1`) | `condicion`, `idioma` | Condición del ejemplar y idioma del juego |
| Digital (`id_tipo = 2`) | `tamano_descarga`, `tienda_digital` | Tamaño en GB y tienda donde se adquirió |
| Coleccionista (`id_tipo = 3`) | `extras`, `reservado` | Contenido extra y si está reservado |

Los atributos que no corresponden al tipo quedan en `NULL`.

## Normalización (3FN)

- **1FN:** todos los atributos son atómicos (no hay listas ni valores repetidos en una celda).
- **2FN:** las claves primarias de `videojuego`, `cliente` y `plataforma` son simples, por lo que no existen dependencias parciales.
- **3FN:** el nombre de la plataforma y los datos del cliente no se repiten en `videojuego`; se guardan una sola vez en sus tablas y se referencian con claves foráneas. No hay dependencias transitivas.

El script `sql/videogamestore_db.sql` crea exactamente estas tablas, con sus claves primarias, claves foráneas y restricciones `CHECK` de precio, tipo, estado, tamaño de descarga, idioma y tienda.
