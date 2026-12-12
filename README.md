# SaludoPlugin

Plugin para servidores **Paper 26.3** (Java 25) que personaliza la bienvenida y añade un comando para saludar a otros jugadores.

## Funciones

- **Bienvenida configurable**: reemplaza el mensaje de entrada. Muestra un mensaje distinto la primera vez que alguien entra al servidor.
- **`/hola <jugador>`**: manda un saludo a otro jugador. Tiene un tiempo de espera para evitar spam y no permite saludarse a uno mismo.
- **`/hola recargar`**: recarga `config.yml` sin reiniciar el servidor (solo administradores).
- Todos los textos están en `config.yml` y usan formato [MiniMessage](https://docs.advntr.dev/minimessage/format.html).

## Permisos

| Permiso | Para qué sirve | Por defecto |
|---|---|---|
| `saludo.usar` | Usar `/hola <jugador>` | Todos |
| `saludo.admin` | Usar `/hola recargar` | OP |

## Compilar

```bash
./gradlew build
```

El `.jar` queda en `build/libs/`. Cópialo a la carpeta `plugins/` del servidor.

## Detalles técnicos

- Comandos registrados con **Brigadier** mediante el `LifecycleManager` de Paper, con autocompletado de jugadores.
- Mensajes con **Adventure / MiniMessage** y marcadores (`<jugador>`, `<remitente>`, `<segundos>`).
- Descriptor moderno `paper-plugin.yml`.
- Compilado con Gradle (Kotlin DSL) y toolchain de Java 25.
