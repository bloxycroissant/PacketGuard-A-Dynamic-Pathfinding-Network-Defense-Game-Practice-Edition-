Here is your combined `README.md`, merging the **gdx-liftoff / Gradle / `lwjgl3`** technical notes cleanly into your full **PacketGuard** documentation (and fixing the typo `project.dsdsds`, the broken Markdown URL in the clone command, and updating `desktop` references to `lwjgl3`):

```markdown
# 🛡️ PacketGuard: A Dynamic Pathfinding Network Defense Game

A 2D cyber-tactical tower defense game developed in **Java ([libGDX](https://libgdx.com/))** and generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff) to provide real-time visualization of core **Graph Algorithms** and **Data Structures**. Players deploy, relocate, and upgrade defensive nodes on a top-down circuit-board grid to intercept waves of malicious data packets before they breach the central **Server Core**.

This project uses a template with simple application launchers and a main class extending `Game` that sets the first screen.

---

## 📖 Table of Contents
- [Overview](#-overview)
- [Project Background & Team](#-project-background--team)
- [Algorithm to Be Applied](#-algorithm-to-be-applied)
- [Basic Features of the Game](#-basic-features-of-the-game)
- [Mechanics of the Game](#-mechanics-of-the-game)
- [Defense Nodes & Threat Types](#-defense-nodes--threat-types)
- [Mascot Companion](#-mascot-companion)
- [Beneficiaries](#-beneficiaries)
- [Technical Architecture & Platforms](#-technical-architecture--platforms)
- [Getting Started & Installation](#-getting-started--installation)
- [Gradle Tasks & Flags](#-gradle-tasks--flags)
- [Project Directory Structure](#-project-directory-structure)
- [Contact the Creators](#-contact-the-creators)

---

## 🚀 Overview

Unlike static tower defense games that feature fixed lanes of travel, **PacketGuard** turns the entire 2D circuit grid into a living **Weighted Graph**. Every defensive node placed, moved, or upgraded dynamically shifts the edge weights of the grid—forcing incoming threats (**Malware, DDoS, Ransomware, Man-in-the-Middle**) to constantly recalculate their shortest path on the fly.

Players and instructors can also toggle the live **Algorithm Visualizer** (`VISUALIZER: ON/OFF`) to pause waves, step through pathfinding frame-by-frame, inspect heuristic scores ($f(n) = g(n) + h(n)$), and compare **$A^*$**, **Dijkstra’s**, and **BFS** in real time directly on the grid.

---

## 👤 Project Background & Team

- **Title of the Game:** PacketGuard: A Dynamic Pathfinding Network Defense Game
- **Project Type:** Desktop Educational Game — Data Structures and Algorithms (DSA) Final Project
- **Genre:** 2D Cyber-Tactical Tower Defense & Algorithm Visualizer
- **Target Audience:** CS/IT Students, Educators, Young Learners (10+), and Strategy Gamers
- **Instructor:** Ma’am Janice
- **Developed By:** **FANATIC FOUR**
  - **Christianne Denise S. Sabando** *(Group Leader)* — Project Lead, UI/UX Designer & Pathfinding Architect
  - **Aaron A. Layman** — Backend DSA, Security & Persistence Developer
  - **Miguel Carlos S. Amador** — Gameplay Logic, Combat & Sandbox Developer
  - **Jamaimah Janna P. Ramirez** — Educational Content, Audio/SFX & QA Lead

---

## 🧠 Algorithm to Be Applied

### Primary Algorithm Category: **Graph Algorithms**
- **$A^*$ (A-Star) Search**
- **Dijkstra’s Algorithm**
- **Breadth-First Search (BFS)**

### How It Works
Every tile on the 2D circuit board represents a **vertex (node)** in a **Weighted Graph** (`Adjacency List`), connected by **edges** with traversal weights:
- **BFS** explores unweighted paths layer by layer.
- **Dijkstra’s Algorithm** guarantees the lowest-cost weighted path using a **Min-Heap (Priority Queue)**.
- **$A^*$ (A-Star)** optimizes search efficiency by ranking frontier nodes using $f(n) = g(n) + h(n)$, combining actual distance traveled ($g(n)$) with a heuristic estimate to the Server Core ($h(n)$).

### How It Is Used in the Game
- **Dynamic Enemy Rerouting:** Placing, moving, or upgrading a defensive node recalculates edge weights in the graph, triggering instant path recalculation for all incoming malicious traffic.
- **Live Algorithm Comparison Visualizer:** Toggling `VISUALIZER: ON` allows users to step through pathfinding frame-by-frame, display live $f(n) = g(n) + h(n)$ values on grid vertices, switch between **$A^*$**, **Dijkstra’s**, and **BFS** on the same grid, and compare **Explored Vertices** and **Open List Size**.
- **Anti-Walling Reachability Guard (BFS):** Prevents invalid enclosures or infinite loops by running a fast **BFS** check before confirming any Firewall placement.

---

## ✨ Basic Features of the Game

- **Tactical 2D Circuit Grid & Defense Nodes:** Deploy **Firewalls**, **Antivirus Scanners**, **Encryption Relays**, and **Deep Scan Nodes** across a top-down neon circuit board.
- **Pause & Step-Through Visualizer:** Pause and step through waves, view real-time heuristic telemetry, and compare $A^*$, Dijkstra’s, and BFS side-by-side.
- **Interactive Lesson Notebook:** An in-game cybersecurity and algorithm field guide built using a **Doubly Linked List** for page navigation and a **Trie / HashMap** for instant keyword search.
- **Freeplay Sandbox Mode:** Custom-grid mode with unlimited bandwidth, custom threat wave spawning, algorithm toggling, and `.json` map import/export.
- **Branching Upgrade Tree:** An **N-ary Tree** system allowing players to upgrade defensive nodes into specialized cybersecurity tiers.
- **Anti-Cheat Integrity System:** Records actions sequentially in a **FIFO Queue**, hashes them with a **SHA-256 Action-Log Hash Chain**, and validates them with a checksum before saving scores to **SQLite**.

---

## 🕹️ Mechanics of the Game

### Rules & Procedures
1. **Preparation Phase:** Players spend bandwidth to place defensive nodes on the circuit grid (validated by the **BFS Anti-Walling Guard**).
2. **Wave Phase:** Malicious packets spawn from a **FIFO Queue**, are prioritized by threat severity in a **Min-Heap**, and follow the shortest calculated route toward the **Server Core**.
3. **Mid-Wave Adaptation:** Players may move or upgrade nodes during active waves to dynamically reroute threats on the fly.

### Player Interaction
- **Mouse Click:** Place, move, and upgrade defensive nodes on the 2D grid, toggle the **Visualizer**, switch between **$A^*$ / Dijkstra’s / BFS**, step through frames, open the **Lesson Notebook**, or build custom mazes in **Freeplay Mode**.

### Scoring, Challenges & Winning Conditions
- **Scoring:** Points are awarded based on remaining **Core Integrity (%)**, bandwidth efficiency, malicious packets intercepted, and total dynamic path reroutes triggered.
- **Challenges:** Escalating waves introduce faster, higher-severity threats (**Malware, DDoS, Ransomware, Man-in-the-Middle**) and tighter bandwidth budgets.
- **Winning Condition:** Survive all incoming threat waves while keeping **Server Core Integrity above 0%**. Upon victory, the engine verifies the run via the **SHA-256 action log** and saves the signed high score to **SQLite**.

---

## 🛡️ Defense Nodes & Threat Types

| Category | Type | Role / Behavior |
| :--- | :--- | :--- |
| **Defense Node** | **Firewall** | Acts as an obstacle and traversal retarder (raises edge weights). |
| **Defense Node** | **Antivirus Scanner** | Deals directed damage to nearby malicious packets. |
| **Defense Node** | **Encryption Relay** | Delays traversal speed and buffs adjacent defensive nodes. |
| **Defense Node** | **Deep Scan Node** | Provides priority targeting for high-severity threats. |
| **Threat Wave** | **Malware / DDoS / Ransomware / MitM** | Dynamically rerouting packets with escalating speed, priority, and durability. |

---

## 🤖 Mascot Companion

- **Ping the PacketBot:** The friendly cyber-guardian mascot who guides players through the tutorial briefing, explains algorithm telemetry, and reacts to incoming threat waves.

---

## 🎓 Beneficiaries

- **CS and IT Students:** An interactive laboratory for mastering **Graph Theory**, **$A^*$ vs. Dijkstra’s vs. BFS**, **Min-Heaps**, **Adjacency Lists**, **Trees**, and **Cryptographic Hashing** through live gameplay.
- **Educators:** A real-time lecture tool using **Visualizer Step Mode** and **Freeplay Sandbox** to build custom mazes and demonstrate shortest-path algorithm differences live.
- **Young Learners (10+) & Strategy Gamers:** A replayable tower defense game that teaches core cybersecurity concepts (firewalls, encryption, DDoS, malware).

---

## 🛠️ Technical Architecture & Platforms

### Modules / Platforms
- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3 (formerly called `desktop` in older docs).

### Tech Stack
- **Language & Framework:** Java + **libGDX** (`core` + `lwjgl3`)
- **Font Rendering:** **Freetype** extension for crisp `.ttf` HUD and $f(n)=g(n)+h(n)$ overlays
- **UI & Graphics:** libGDX `Scene2D`, `SpriteBatch`, and `ShapeRenderer`
- **Data Serialization:** Built-in libGDX `Json` / `JsonReader` for wave configs and Freeplay map import/export
- **Persistence:** **SQLite** (via JDBC) for signed high scores and stage progress
- **Security / Anti-Cheat:** Java `MessageDigest` (**SHA-256** Action-Log Hash Chain)

---

## ⚙️ Getting Started & Installation

To run **PacketGuard** locally on your machine:

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/your-username/PacketGuard.git](https://github.com/your-username/PacketGuard.git)
   cd PacketGuard
   ```

2. **Open in your IDE** (IntelliJ IDEA, Eclipse, or VS Code) as a **Gradle** project.

3. **Run the Desktop launcher:**
   ```bash
   ./gradlew lwjgl3:run
   ```
   *(On Windows, use `.\gradlew.bat lwjgl3:run`)*

---

## 🔧 Gradle Tasks & Flags

This project uses [Gradle](https://gradle.org/) to manage dependencies. The Gradle wrapper is included, so you can run tasks using `gradlew.bat` (Windows) or `./gradlew` (macOS/Linux).

Useful Gradle tasks and flags:
- `--continue`: When using this flag, errors will not stop the tasks from running.
- `--daemon`: Thanks to this flag, Gradle daemon will be used to run chosen tasks.
- `--offline`: When using this flag, cached dependency archives will be used.
- `--refresh-dependencies`: Forces validation of all dependencies (useful for snapshot versions).
- `build`: Builds sources and archives of every project.
- `cleanEclipse`: Removes Eclipse project data.
- `cleanIdea`: Removes IntelliJ project data.
- `clean`: Removes `build` folders, which store compiled classes and built archives.
- `eclipse`: Generates Eclipse project data.
- `idea`: Generates IntelliJ project data.
- `lwjgl3:jar`: Builds the application's runnable JAR, found at `lwjgl3/build/libs`.
- `lwjgl3:run`: Starts the application.
- `test`: Runs unit tests (if any).

> Note: Most tasks that are not specific to a single project can be run with a `name:` prefix, where `name` is replaced by the ID of a specific project (for example, `core:clean` removes the `build` folder only from the `core` project).

---

## 📂 Project Directory Structure

```text
PacketGuard/
├── assets/
│   ├── fonts/               # Custom .ttf fonts rendered via libGDX Freetype
│   ├── maps/                # Wave configs & Freeplay .json maps
│   ├── sounds/              # SFX & background audio
│   └── sprites/             # Circuit tiles, towers, packets & Ping the PacketBot
├── core/
│   └── src/com/fanaticfour/packetguard/
│       ├── dsa/             # CircuitGraph, PathfinderEngine (A*/Dijkstra/BFS), Min-Heap, Trie, DLL
│       ├── entities/        # Defense nodes & malicious packet waves
│       ├── screens/         # TitleScreen, GameScreen, Visualizer, NotebookScreen, SandboxScreen
│       ├── security/        # ReachabilityGuard (BFS) & IntegrityManager (SHA-256)
│       └── PacketGuardGame.java
├── lwjgl3/
│   └── src/com/fanaticfour/packetguard/
│       └── Lwjgl3Launcher.java
├── build.gradle
└── README.md
```

---

## 📬 Contact the Creators

For academic inquiries, collaboration, or references regarding **PacketGuard**:

- **Team:** **FANATIC FOUR** (Christianne Denise S. Sabando, Aaron A. Layman, Miguel Carlos S. Amador, Jamaimah Janna P. Ramirez)

*© 2026 FANATIC FOUR. All rights reserved.*
```