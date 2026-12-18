package network;

import java.util.List;

import SharedByClientAndServer.GameCommand;
import SharedByClientAndServer.PlayerInfo;

public interface GameNetworkListener {
    default void onWaiting(int currentPlayers, int requiredPlayers){}

    default void onGameStarted(int gameId, List<PlayerInfo> players, int currentPlayerId){}
    default void onGameCommand(GameCommand command){}
    default void onConnectionLost(){}
}
