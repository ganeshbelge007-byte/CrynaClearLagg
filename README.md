# CrynaClearLag 2.0.0

A configurable Paper cleanup plugin.

## Build
Requires JDK 25 and Maven. The project compiles against Java 21 bytecode for compatibility with Paper 1.21.x runtimes.

```bash
mvn clean package
```

Output: `target/CrynaClearLag-2.0.0.jar`

## Install
1. Put the JAR in the server's `plugins` folder.
2. Start the server once to generate `plugins/CrynaClearLag/config.yml`.
3. Edit the configuration and restart, or run `/clearlag reload`.

## Commands
- `/clearlag` or `/clag` — manually clear configured eligible entities.
- `/clearlag reload` — reload config and restart the automatic timer.
- `/clearlag help` — show help.

## Permissions
- `crynaclearlag.use` (default: op)
- `crynaclearlag.reload` (default: op)

## Compatibility note
This initial source targets the Paper 1.21.5 API and uses Java 21-compatible bytecode. It is not verified against every Paper release or any future version such as 26.4. Build and test against each target server version before advertising compatibility. Java 25 is used by the GitHub Actions build environment; it does not mean the resulting plugin requires Java 25.
