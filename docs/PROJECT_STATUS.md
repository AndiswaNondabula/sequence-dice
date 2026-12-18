# Project status

Sequence Dice is an academic prototype based on the Practical 5 submission. Its Android app includes the game model and interface; its Java server coordinates connections, matchmaking, dice events and turns.

The source has been reviewed for this portfolio presentation. The Android build, emulator interface and full multiplayer sessions have not been executed during preparation. The Java server compilation result is recorded in the [server guide](../server/README.md).

## Implemented areas

- A numbered board, players, teams, dice and token models.
- Placement, replacement, removal, skipped-turn and sequence checks in the Android model.
- Animated dice, a network lobby, match reports and a device-local leaderboard.
- Java TCP connections, serializable messages, subscriptions and publications.
- A matchmaking queue and separate game sessions, with opening-roll tie handling and sender/turn checks.

## Known limitations from source review

### 1. Client and server can disagree about the next turn

`SequenceDice.finishTurn()` keeps the same Android model player after a total of 2 or 12. `GameSession` broadcasts token actions and then advances its turn unconditionally. `GameActivity` updates the network player ID on `NEXT_TURN`, but does not reconcile the model's player index. These paths can diverge.

Sources: [SequenceDice.java](../app/src/main/java/model/SequenceDice.java), [GameActivity.java](../app/src/main/java/com/example/sequencediceprac1/GameActivity.java), [GameSession.java](../server/src/Server/GameSession.java).

### 2. The server does not hold the authoritative board

The session verifies the publishing client ID and current turn. It does not maintain a board or validate the requested square against the dice and token rules before relaying token actions. Dice requests also need server-side once-per-turn validation. A future version should make the server responsible for accepting legal moves and publishing consistent state.

Game completion is another ordering issue: after a move, the server advances before processing a later `GAME_OVER` command. The winning player's command can then fail the current-player check. Other Android clients also send completion commands, so this is an inconsistent completion path rather than proof that every match will hang.

Source: [GameSession.java](../server/src/Server/GameSession.java).

### 3. Disconnect and reconnect handling is incomplete

The server defines `playerDisconnected()`, but the socket-handler disconnect path does not call it. On Android, the receiving thread can mark the socket disconnected without notifying the screen. `disconnect()` also shuts down the outgoing executor while the network manager retains its client instance. A later join needs a correctly reinitialised connection and a defined recovery path.

Sources: [ClientHandler.java](../server/src/Server/ClientHandler.java), [GameSession.java](../server/src/Server/GameSession.java), [BrokerClient.java](../app/src/main/java/network/BrokerClient.java), [NetworkGameManager.java](../app/src/main/java/network/NetworkGameManager.java).

### 4. Replay still uses older setup screens

The main menu opens the network lobby, but the report's `PLAY AGAIN` button opens the older local setup screens. The current game screen expects network player information. There is no complete selectable offline/replay flow in this snapshot.

Sources: [MainActivity.java](../app/src/main/java/com/example/sequencediceprac1/MainActivity.java), [GameReportActivity.java](../app/src/main/java/com/example/sequencediceprac1/GameReportActivity.java), [GameActivity.java](../app/src/main/java/com/example/sequencediceprac1/GameActivity.java).

### 5. Rules text and leaderboard scope need clarification

The rules text mentions replacing a token with a total of 11 when the board is full. The model excludes 11 from replacement, so that behaviour is not implemented. The local leaderboard records the player whose move wins, including in team games; it does not increment both teammates separately. There is no persistent match history or active-match recovery.

Sources: [strings.xml](../app/src/main/res/values/strings.xml), [SequenceDice.java](../app/src/main/java/model/SequenceDice.java), [GameActivity.java](../app/src/main/java/com/example/sequencediceprac1/GameActivity.java), [LeaderboardManager.java](../app/src/main/java/com/example/sequencediceprac1/LeaderboardManager.java).

### 6. The console gameplay client has an event-routing issue

The console game client's game-event subscription invokes the personal-message handler instead of the game-event handler. It is useful for reviewing the protocol but is not a verified substitute for the Android gameplay interface. `ClientMain` is a separate generic publish-subscribe demonstration.

Source: [ConsoleSequenceDiceClient.java](../server/src/Client/ConsoleSequenceDiceClient.java).

### 7. Build configuration and tests need follow-up

The project retains compile SDK 36 and AGP 8.7.3. AGP 8.7 officially supports up to API 35; see the [Android compatibility documentation](https://developer.android.com/build/releases/agp-8-7-0-release-notes#compatibility). A compatible build toolchain and device test should be established before claiming a reproducible Android build. The minimum SDK setting alone does not verify behaviour on older devices.

The current tests are generated Android Studio examples checking arithmetic and the application ID. They do not cover game rules, turn synchronisation, connection handling or match completion.

## Next implementation priorities

1. Establish a supported Android build and record a successful emulator run.
2. Define one source of truth for turn progression, legal moves and match completion.
3. Add deterministic tests for special rolls, starting-roll ties, team wins and completion ordering.
4. Connect disconnect events to session cleanup and implement clean replay/rejoin.
5. Add a server-address setting, validate incoming messages and consolidate the shared protocol.
6. Capture screenshots and a short demonstration only after a full match has been verified.

## Source provenance

The Android files come from the Practical 5 `SequenceDice` folder. The matching Java code comes from `Broker Server for Sequence Dice`, placed under `server/` for clarity. The separate generic `Broker Server` exercise is not part of this package. The earlier Practical 3 version is not duplicated here.

Application and server source are preserved. Portfolio preparation adds documentation and ignore rules, and omits generated build output, IDE state and machine-specific local settings.
