
# ExtraFlagsKuveru

Plugin desarrollado para Kuveru Network.

El proyecto reúne diferentes sistemas para el servidor, principalmente relacionados con PvP, protección de objetos, recompensas e inventarios.

## Información

- **Autor:** _Fran19
- **Minecraft:** 1.21.11
- **Software:** Paper
- **Java:** 21
- **WorldGuard:** 7
- **Base de datos:** SQLite
- **Build:** Maven

## Funciones

- Sistema de recompensas al derrotar a otro jugador.
- Separación de objetos entre consumibles y equipamiento.
- Recompensas almacenadas en shulkers.
- Protección de shulkers mediante identificación de propietario.
- Bloqueo de aperturas y usos no autorizados.
- Registro de inventarios.
- Sistema de restauración de inventarios.
- Menú principal del plugin.
- Mensajes personalizados por regiones.
- Sistema Anti-Void.
- Configuración independiente mediante archivos YAML.

## Estructura

```text
ExtraFlagsKuveru/
├── pom.xml
├── README.md
├── .gitignore
├── .github/
│   └── workflows/
│       └── main.yml
└── src/
    └── main/
        ├── java/
        │   └── com/kuveru/extraflags/
        │       ├── ExtraFlagsKuveru.java
        │       ├── inventory/
        │       ├── menu/
        │       ├── protection/
        │       └── rewards/
        └── resources/
            ├── plugin.yml
            ├── config.yml
            ├── messages.yml
            └── rewards.yml
```

## Requisitos

- Java 21
- Paper 1.21.11
- WorldGuard 7
- WorldEdit
- Maven

## Compilar

Clonar el repositorio:

```bash
git clone https://github.com/Fran19-ARG/ExtraFlagsKuveru.git
```

Entrar al proyecto:

```bash
cd ExtraFlagsKuveru
```

Compilar con Maven:

```bash
mvn clean package
```

El JAR se genera en:

```text
target/ExtraFlagsKuveru.jar
```

## Instalación

Copiar el archivo generado a la carpeta `plugins` del servidor y reiniciarlo.

La configuración se encuentra en:

```text
plugins/ExtraFlagsKuveru/
```

## Comandos

| Comando | Función |
|---|---|
| `/efk reload` | Recarga la configuración |
| `/kuverumenu` | Abre el menú principal |

---

Desarrollado por **_Fran19** para **Kuveru Network**.
