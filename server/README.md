# Sequence Dice Java Server

The backend for the Sequence Dice Android coursework project. It uses TCP sockets, Java object serialization and a custom publish-subscribe broker to connect players, form games and exchange game commands.

**Status:** multiplayer prototype. The server and console clients compile, but complete multiplayer gameplay has not been validated. Read the [project status and known limitations](../docs/PROJECT_STATUS.md) before using it as a demonstration.

## Architecture

| Component | Responsibility |
| --- | --- |
| `Server.Main` | Starts the broker server and matchmaking coordinator. |
| `Server.BrokerServer` | Accepts TCP connections on port `5050` and assigns client IDs. |
| `Server.ClientHandler` | Runs on a separate thread per connection; handles subscriptions, publications and disconnects. |
| `Server.PubSubBroker` | Routes publications to topic subscribers using concurrent collections. |
| `Server.MatchmakingCoordinator` | Collects players in a blocking queue and creates sessions for randomly selected groups of 2, 3 or 4 players. |
| `Server.GameSession` | Coordinates starting rolls, resolves ties, generates dice values and relays game actions and turn events. |

Four-player sessions assign alternating red and blue teams. Two- and three-player sessions assign individual colours. The server prints how many players the next session needs; two connected clients will remain waiting if that session requires three or four.

## Build and start

Use a full **JDK** with `java` and `javac` available; **Java 21** was used for the compilation check. The backend uses the Java standard library and has no separate dependency installation step.

Run the following from the **repository root**, where `app/` and `server/` are visible. Create the output directory once:

```shell
mkdir server/out
```

Compile the server and both console tools:

```shell
javac -d server/out -sourcepath server/src server/src/Server/Main.java server/src/Client/ClientMain.java server/src/Client/ConsoleSequenceDiceClient.java
```

Start the server and leave that terminal open:

```shell
java -cp server/out Server.Main
```

Use `Ctrl+C` to stop the demonstration. The TCP port is currently set in `src/Server/Main.java`; changing a port requires updating the clients to match and recompiling.

## Android connection

The Android lobby currently connects to `10.0.2.2:5050`, the host-computer address used by the standard Android Emulator. See the [official emulator address guide](https://developer.android.com/studio/run/emulator-networking-address). Start the Java server on the same computer as the emulator. Open the Android app, choose its start-game action, enter a player name and select **Find Game**.

The connection call is in [`NetworkLobbyActivity.java`](../app/src/main/java/com/example/sequencediceprac1/NetworkLobbyActivity.java). A physical device needs that host value changed to a reachable address for the computer running the server, with TCP port `5050` accessible on the local network. No server-address entry field is implemented in the app.

The manifest includes the Internet permission and declares the network lobby. Android deployment, multiple-emulator play and physical-device connections were not tested during this preparation.

## Shared protocol

The files in `src/SharedByClientAndServer/` are also present in the Android application's package of the same name. Both copies currently match and must stay aligned when the protocol changes.

| File | Purpose |
| --- | --- |
| `Message.java` and `RequestType.java` | Connection, subscription, publication and disconnect messages. |
| `GameCommand.java` and `GameCommandType.java` | Game actions and events, with named payload values. |
| `PlayerInfo.java` | Player ID, display name and colour. |
| `Subscriber.java` | Callback interface for delivered publications. |

Topic names include `sequence.join`, `sequence.client.<id>`, and `sequence.game.<id>.commands` / `.events`.

## Console tools

In a separate terminal at the repository root:

```shell
java -cp server/out Client.ClientMain
```

This is a general broker demonstration. Its menu publishes, subscribes and unsubscribes on the `hello` topic. It connects to `localhost:5050`.

`Client.ConsoleSequenceDiceClient` is an unfinished game-protocol client. It has a separate entry point:

```shell
java -cp server/out Client.ConsoleSequenceDiceClient
```

Its game-event subscription currently points to the personal-message handler, leaving the game-command handler unused. Treat it as development code; it is not a verified alternative for playing a complete game.

## Known limitations

- The server checks the sending client ID and turn, but it does not maintain or validate the board. Token moves are relayed to client-side game models.
- The server always advances after a token action, while the Android model gives another turn after totals of 2 or 12. These rules can cause the network turn and client model to diverge.
- Game-over messages can arrive after the server has advanced the turn. The winner's completion message can then be rejected by the current-player check.
- The server's player-disconnection event method is not connected to socket cleanup. Reconnection and game-session cleanup are incomplete.
- Initial game events have no readiness acknowledgement or replay, so event subscriptions and the Android lobby-to-game transition can race.
- The transport uses unauthenticated Java object serialization. Keep demonstrations local; public deployment requires further security work.

## Validation performed

The server and both console entry points compiled successfully using the Java 21 compiler module, producing 20 class files in a separate check directory. Compatibility with older JDKs has not been verified. No server/socket execution or end-to-end game test was performed. Source code was preserved.
