# ARCUSUR · Encuestas y análisis de titulados y empleadores

Sistema web para la Carrera de Ingeniería de Sistemas (UMSS). Recoge las respuestas de titulados y empleadores, las analiza y ayuda a decidir sobre la malla, los posgrados y la relación con las empresas.

## Acceso en línea

**https://tss-actividad2-production.up.railway.app**

- Inicio de sesión: la dirección principal.
- Encuestas (sin iniciar sesión): [/index.html](https://tss-actividad2-production.up.railway.app/index.html)

### Credenciales de revisión

| Usuario | Contraseña |
|---|---|
| `administrador` | `administrador` |

## Qué permite hacer

- Responder las encuestas en línea.
- Importar respuestas desde Excel (Microsoft Forms y Google Forms).
- Ver el resumen ejecutivo y los resultados de titulados y empleadores.
- Revisar la calidad de los datos, pruebas estadísticas y cruces de variables.
- Simular si un posgrado alcanzaría el mínimo de inscritos.
- Consultar, editar, eliminar y exportar respuestas.

Cada cuenta ve solo sus propias respuestas y simulaciones.

## Tecnologías

| Parte | Herramienta |
|---|---|
| Servidor | Java 17 y Spring Boot |
| Interfaz | HTML, CSS y JavaScript |
| Base de datos | PostgreSQL en Supabase |
| Cálculos | Apache Commons Math |
| Despliegue | Railway, con Dockerfile |

## Estructura de carpetas

```text
src/
├── main/java/arcusur/        Base del sistema (Java)
├── main/resources/
│   ├── application.properties   Configuración
│   └── static/               Pantallas (HTML, CSS, JavaScript)
└── test/                     Pruebas de los cálculos
```

## Por qué estas herramientas

**Java es la base del sistema.** Recibe y valida las respuestas, controla el acceso, guarda los datos, hace los cálculos estadísticos y ejecuta la simulación.

**JavaScript se usa en el navegador.** Muestra las pantallas y gráficos, responde a los botones y pide los resultados a Java sin recargar la página. También aplica los umbrales que convierten los resultados en lecturas y decisiones (favorable, atender o crítico).

**PostgreSQL guarda la información.** Los datos quedan fuera del servidor de la aplicación, así que no se pierden al reiniciar o volver a desplegar.
