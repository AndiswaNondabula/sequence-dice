package observer;

import model.Player;

public interface SequenceDiceListener {
    void onGameStarted();
    void turnStarted(Player player);
    void diceRolled(int die1, int die2, int total);
    void tokenPlaced(Player player, int row, int col);
    void tokenRemoved(Player player, int row, int col);
    void gameOver(Player winner);
}
