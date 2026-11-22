# controlameesta

Decentralized peer-to-peer (P2P) contact discovery module for local networks (**Milestone: Contact Discovery**). Supports network scanning, username uniqueness negotiation, live contact list updates, and both CLI (SSH-friendly) and JavaFX GUI modes.

## Prerequisites

- **JDK 21**
- **Apache Maven 3.x**
- **Lua 5.4+** *(optional — only for the `./ce` wrapper and `e2e_test.lua`)*

<details>
<summary>Quick install commands</summary>

- **macOS (Homebrew):** `brew install openjdk@21 maven lua`
- **Ubuntu / Debian:** `sudo apt update && sudo apt install -y openjdk-21-jdk maven lua5.4`
- **Fedora / RHEL:** `sudo dnf install -y java-21-openjdk-devel maven lua`
- **Arch Linux:** `sudo pacman -S jdk21-openjdk maven lua` (or `paru -S jdk21-openjdk maven lua`)
- **Windows (Scoop):** `scoop install openjdk21 maven lua`

</details>

## Build & Run

### Using Maven (Standalone)

```sh
# Compile & package
mvn clean package

# Run CLI mode (recommended for SSH / headless testing)
mvn exec:java -Dexec.mainClass="app.Main" -Dexec.args="--cli"

# Run JavaFX GUI
mvn javafx:run

# Run unit tests (28 JUnit tests)
mvn test
```

**Custom UDP port** (default is `5000`; useful for running multiple peers on one machine):

```sh
mvn exec:java -Dexec.mainClass="app.Main" -Dexec.args="--cli" -Dport=5001
```

### Using `./ce` (Optional Lua Helper)

```sh
./ce             # Launch JavaFX GUI (port 5000)
./ce --cli       # Launch CLI mode
./ce -p 5001     # Override UDP port (works with GUI or --cli)
./ce --test      # Run mvn test and e2e_test.lua in parallel
```

## Quick Usage (CLI / SSH)

1. **Two machines on the same LAN (e.g., via SSH):** Run `mvn exec:java -Dexec.mainClass="app.Main" -Dexec.args="--cli"` on each machine (no `DISPLAY`/X11 needed, default UDP port `5000`).
2. **Two terminals on the same machine:** Use distinct ports (`-Dport=5001` and `-Dport=5002`).
3. Enter a username when prompted (checked across the network in ~1.5 s).
4. Available CLI commands: `list` (or `ls`), `rename <new_username>`, `info`, `logout`, `help`, `quit`.

## Authors

- **Tabatha Drumez**
- **Iker Saborit López**
