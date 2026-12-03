# Modelo Entidad-Relación (MER) Normalizado (3FN) - VetCare Sur

## Diagrama Entidad-Relación

```text
+-----------------------------------+          +------------------------------------------+
|           PROPIETARIO             |          |           ATENCION_VETERINARIA           |
+-----------------------------------+          +------------------------------------------+
| PK | rut             VARCHAR(12)  | 1      * | PK | codigo          VARCHAR(8)          |
|    | nombre_completo VARCHAR(100) |----------| FK | rut_propietario VARCHAR(12)         |
|    | telefono        CHAR(9)      |          |    | tipo_atencion   ENUM                |
+-----------------------------------+          |    | nombre_mascota  VARCHAR(60)         |
                                               |    | especie         ENUM                |
                                               |    | peso_kg         DECIMAL(5,2)        |
                                               |    | estado          ENUM                |
                                               |    | es_urgencia     BOOLEAN (NULL)      |
                                               |    | especialidad    ENUM (NULL)         |
                                               |    | tipo_corte      ENUM (NULL)         |
                                               |    | largo_pelaje    ENUM (NULL)         |
                                               |    | costo_total     INT                 |
                                               +------------------------------------------+
```

## Justificación de Normalización (3FN)
1. **Primera Forma Normal (1FN):** Todos los atributos contienen valores atómicos (no existen grupos repetitivos ni listas separadas por comas en una misma columna) y cada tabla cuenta con una clave primaria definida (`rut` en `propietario` y `codigo` en `atencion_veterinaria`).
2. **Segunda Forma Normal (2FN):** Ambas tablas tienen claves primarias simples (de un solo atributo), por lo que no existen dependencias funcionales parciales.
3. **Tercera Forma Normal (3FN):** Los atributos descriptivos del dueño (`nombre_completo`, `telefono`) dependen exclusivamente de `rut` en la tabla `propietario`, eliminando cualquier dependencia transitiva desde `codigo` en `atencion_veterinaria`.
