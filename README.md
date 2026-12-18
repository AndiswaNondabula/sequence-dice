# Sequence Dice

**Android · Java · Board-game logic · TCP networking**

Sequence Dice is a university coursework project combining an Android board game with a Java publish-subscribe server. Players roll dice, place or modify tokens on a numbered board, and compete to form a winning line.

This repository contains the Practical 5 implementation: the **Android application** and its matching **Java server**. The current launcher opens a network lobby. It is an **academic multiplayer prototype** with implemented game logic and known integration issues; see [project status](docs/PROJECT_STATUS.md).

## Project highlights

| Area | What the source implements |
| --- | --- |
| Game model | A 6 × 6 board, dice, players, teams, token ownership, turn state and victory checks |
| Android interface | Animated dice, a clickable board, player-turn messages, rules and match reports |
| Player support | A model for 2–4 players; four-player matches use RED and BLUE teams |
| Networking | TCP sockets, Java object streams, topic subscriptions and background message handling |
| Matchmaking | A waiting queue, automatic match creation and a separate server thread for each session |
| Results | Match reports plus a device-local top-ten win leaderboard stored with SharedPreferences |

The project demonstrates object-oriented modelling, Android UI development, event handling, concurrency and communication between client and server processes.

## Game rules represented in the model

- Roll two six-sided dice. Opening rolls determine who starts, with rerolls for tied leaders.
- Place a token on an empty cell matching the dice total.
- If no matching empty cell exists, a matching opponent token can be replaced.
- A total of **10** allows removal of an opponent token, except on a 2 or 12 cell.
- A total of **11** allows placement on any empty cell.
- A total of **2 or 12** gives the current player another roll after the move in the Android model. The server's turn handling still needs to be aligned with this rule.
- Win with **five consecutive tokens** in a two-player game, or **six** in a three- or four-player game. Horizontal, vertical and diagonal lines count. Team sequences can combine both teammates' tokens.

These describe the retained model. The rules screen and network implementation have some differences documented in [project status](docs/PROJECT_STATUS.md).

## Repository guide

| Path | Purpose |
| --- | --- |
| `app/` | Android application, layouts, images and sample tests |
| `app/src/main/java/model/` | Board, dice, player, team and game-rule classes |
| `app/src/main/java/com/example/sequencediceprac1/` | Screens, board rendering, local leaderboard and match reports |
| `app/src/main/java/network/` | Android socket client, subscriptions and network manager |
| `app/src/main/java/SharedByClientAndServer/` | Shared message and command classes used by Android |
| `server/src/Server/` | TCP broker, client handlers, matchmaking and game sessions |
| `server/src/Client/` | Console clients for examining the protocol |
| `server/src/SharedByClientAndServer/` | Matching protocol classes used by the Java server |
| `gradle/` | Version catalogue and Gradle wrapper |
| `docs/PROJECT_STATUS.md` | Verification notes, limitations and next improvements |

The two copies of `SharedByClientAndServer` match in this snapshot. They belong to separate Android and Java builds and should be kept in sync when the protocol changes.

### Suggested code-reading order

1. [Board.java](app/src/main/java/model/Board.java) and [Rules.java](app/src/main/java/model/Rules.java) for the game structure.
2. [SequenceDice.java](app/src/main/java/model/SequenceDice.java) for game state and move handling.
3. [GameActivity.java](app/src/main/java/com/example/sequencediceprac1/GameActivity.java) for the Android board and network events.
4. [NetworkGameManager.java](app/src/main/java/network/NetworkGameManager.java) for client subscriptions and commands.
5. [MatchmakingCoordinator.java](server/src/Server/MatchmakingCoordinator.java) and [GameSession.java](server/src/Server/GameSession.java) for server coordination.

## Build configuration

| Setting | Value in the supplied project |
| --- | --- |
| Android application language | Java, source/target level 11 |
| Android build scripts | Kotlin DSL |
| Gradle wrapper | 8.9 |
| Android Gradle plugin | 8.7.3 |
| Compile SDK | 36 |
| Target SDK | 34 |
| Declared minimum SDK | 24 |
| Server | Plain Java; no external library dependencies |

**Android build compatibility needs attention:** the supplied project combines compile SDK 36 with Android Gradle plugin 8.7.3. The [official AGP 8.7 compatibility table](https://developer.android.com/build/releases/agp-8-7-0-release-notes#compatibility) lists API 35 as its maximum supported API level, Gradle 8.9 and JDK 17. The original build configuration is retained here; an Android build has not been verified. Align the plugin, Gradle and SDK versions using Android Studio before treating this as a reproducible Android build.

## Run the Java server

The backend compilation was checked with Java 21. Use a full JDK with `javac` available. From the repository root:

```text
mkdir server/out
javac -d server/out -sourcepath server/src server/src/Server/Main.java server/src/Client/ClientMain.java server/src/Client/ConsoleSequenceDiceClient.java
java -cp server/out Server.Main
```

The server listens on **TCP port 5050**. Keep that terminal open. See the [server guide](server/README.md) for its message flow and console tools.

## Android development walkthrough

This is a development walkthrough, not a record of a verified full match.

1. Open the repository root in Android Studio: choose the folder containing `settings.gradle.kts`.
2. Use JDK 17 for Gradle, install the required SDK, and resolve the build-compatibility item above before syncing and running the `app` configuration.
3. Start the Java server on the same computer as the Android emulators.
4. Run the app in an Android emulator. The lobby uses `10.0.2.2:5050`, the emulator address for a service on the development computer. See the [official emulator address guide](https://developer.android.com/studio/run/emulator-networking-address).
5. Tap **TAP TO CONTINUE**, then **START NEW GAME**. Enter a player name and tap **Find Game**.
6. Read the server's console output to see how many players the next match requires. It randomly chooses **2, 3 or 4**. Join from enough Android emulator instances to fill that match.
7. The intended flow continues through **ROLL FOR START**, followed by **ROLL DICE** and board moves. The known turn-synchronisation issues must be addressed before relying on complete-match behaviour.

The current UI has no server-address field or offline-mode selector. Physical devices require a reachable server address in the lobby code. Use the Android clients for the gameplay walkthrough; the included console game client has an unfinished event-routing path.

## Results and persistence

The report screen presents the winner, round count, token placement/removal totals and longest sequences. Win counts are stored on the device and the leaderboard shows the top ten names. It is not a shared or server-hosted leaderboard. Active matches are held in memory and cannot currently be resumed after a restart.

## Current status and next work

The main remaining work is to align client/server turn rules, improve connection recovery and replay, complete server-side move validation, align the Android build toolchain, and add meaningful gameplay/networking tests. The supplied Android tests are template examples.

Detailed findings and verification limits are in [PROJECT_STATUS.md](docs/PROJECT_STATUS.md). No emulator screenshots or completed-match results are claimed in this repository.

## Project context

University coursework presented in [Andiswa Nondabula's GitHub portfolio](https://github.com/AndiswaNondabula). The Android app and matching game server are kept together so the gameplay and communication code can be reviewed as one project.
