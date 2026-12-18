package com.example.sequencediceprac1;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import SharedByClientAndServer.GameCommand;
import SharedByClientAndServer.GameCommandType;
import SharedByClientAndServer.PlayerInfo;

import enums.TokenColor;

import model.Board;
import model.Cell;
import model.Player;
import model.SequenceDice;
import model.Team;

import network.GameNetworkListener;
import network.NetworkGameManager;


public class GameActivity extends AppCompatActivity implements GameNetworkListener {

    private SequenceDice game;
    private GridLayout boardGrid;
    private TextView currentPlayerText;
    private ImageView die1Image;
    private ImageView die2Image;
    private TextView diceTotalText;
    private Button rollButton;
    private NetworkGameManager network;

    private boolean winnerShown = false;
    private boolean diceAnimating = false;

    private int currentNetworkPlayerId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        game = GameManager.getGame();
        boardGrid = findViewById(R.id.boardGrid);
        currentPlayerText = findViewById(R.id.currentPlayerText);
        die1Image = findViewById(R.id.die1Image);
        die2Image = findViewById(R.id.die2Image);
        diceTotalText = findViewById(R.id.diceTotal);

        rollButton = findViewById(R.id.rollButton);
        network = NetworkGameManager.getInstance();
        network.setListener(this);
        currentNetworkPlayerId = NetworkGameSetup.getCurrentPlayerId();

        System.out.println("ANDROID CLIENT ID = " + network.getClientId());
        System.out.println("CURRENT TURN CLIENT ID = " + currentNetworkPlayerId);

        initialiseNetworkGame();
        createBoard();
        diceTotalText.setText("Total: -");

        rollButton.setOnClickListener(v -> {
                System.out.println("ROLL BUTTON CLICKED");
                System.out.println("Button enabled = " + rollButton.isEnabled());
                System.out.println("My client ID = " + network.getClientId());
                System.out.println("Current player ID = " + currentNetworkPlayerId);
                animateDiceRoll();
        });

        updateCurrentPlayer();
        updateRollButton();
        System.out.println("AFTER UPDATE: Roll enabled = " + rollButton.isEnabled());
    }


    private void initialiseNetworkGame() {

        List<PlayerInfo> infos = NetworkGameSetup.getPlayers();

        if (infos == null || infos.isEmpty()) {
            Toast.makeText(this, "No players received.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Team redTeam = null;
        Team blueTeam = null;

        if (infos.size() == 4) {
            redTeam = new Team(1, TokenColor.RED);
            blueTeam = new Team(2, TokenColor.BLUE);
            game.addTeam(redTeam);
            game.addTeam(blueTeam);
        }


        for (PlayerInfo info : infos) {

            Player player = new Player(info.getName(), info.getColour());

            if (infos.size() == 4) {

                if ("RED".equals(info.getColour())) {
                    player.setTeam(redTeam);
                    redTeam.addPlayer(player);
                }
                else {
                    player.setTeam(blueTeam);
                    blueTeam.addPlayer(player);
                }
            }
            game.addPlayer(player);
        }
        game.startGame();
    }


    @Override
    public void onGameCommand(GameCommand command) {
        runOnUiThread(() -> processGameCommand(command));
    }


    @Override
    public void onConnectionLost() {

        runOnUiThread(() -> {
            Toast.makeText(this, "Connection to server lost.", Toast.LENGTH_LONG).show();
            finish();
        });
    }


    private void processGameCommand(GameCommand command) {
        switch (command.getType()) {
            case START_ROLL_TURN:
                currentNetworkPlayerId = command.getInt("currentPlayerId");
                updateCurrentPlayer();
                updateRollButton();
                break;

            case START_ROLL_RESULT:
                applyStartingRollResult(command);
                break;

            case STARTING_PLAYER_SELECTED:
                currentNetworkPlayerId = command.getInt("currentPlayerId");

                String startingName = command.getString("name");
                int highest = command.getInt("highestRoll");

                Toast.makeText(this, startingName + " rolled highest (" + highest + ") and starts!", Toast.LENGTH_LONG).show();

                currentPlayerText.setText(startingName + " starts the game!");

                updateRollButton();
                break;

            case ROLL_DICE:
                applyDiceRoll(command);
                break;

            case PLACE_TOKEN:
                applyTokenPlacement(command);
                break;

            case REMOVE_TOKEN:
                applyTokenRemoval(command);
                break;

            case REPLACE_TOKEN:
                applyTokenReplacement(command);
                break;

            case SKIP_TURN:
                applySkipTurn();
                break;

            case NEXT_TURN:
                currentNetworkPlayerId = command.getInt("currentPlayerId");
                updateCurrentPlayer();
                updateRollButton();
                break;

            case GAME_OVER:
                showWinner();
                network.disconnect();
                break;

            case PLAYER_DISCONNECTED:
                Toast.makeText(this, "A player disconnected. Game ended.", Toast.LENGTH_LONG).show();
                network.disconnect();
                finish();
                break;

            default:
                break;
        }
    }



    private void animateDiceRoll() {

        if (!isMyTurn()) {
            Toast.makeText(this, "It is not your turn.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (diceAnimating) {
            return;
        }


        if (game.isGameOver()) {
            return;
        }


        if (!game.isDeterminingStartingPlayer() && game.hasRolledThisTurn()) {
            Toast.makeText(this, "You already rolled.", Toast.LENGTH_SHORT).show();
            return;
        }


        diceAnimating = true;
        rollButton.setEnabled(false);
        final int animationDuration = 800;
        final int frameDelay = 90;
        final long startTime = System.currentTimeMillis();
        Handler handler = new Handler(Looper.getMainLooper());

        handler.post(new Runnable() {
                    @Override
                    public void run() {
                        long elapsed = System.currentTimeMillis() - startTime;

                        if (elapsed < animationDuration) {
                            int temporaryDie1 = (int) (Math.random() * 6) + 1;
                            int temporaryDie2 = (int) (Math.random() * 6) + 1;
                            die1Image.setImageResource(getDiceImage(temporaryDie1));
                            die2Image.setImageResource(getDiceImage(temporaryDie2));
                            handler.postDelayed(this, frameDelay);
                        }
                        else {
                            requestDiceRoll();
                            diceAnimating = false;
                        }
                    }
                });
    }


    private void requestDiceRoll() {
        GameCommandType type;

        if (game.isDeterminingStartingPlayer()) {
            type = GameCommandType.START_ROLL_REQUEST;
        } else {
            type = GameCommandType.ROLL_DICE;
        }

        GameCommand command = new GameCommand(
                type,
                network.getGameId(),
                network.getClientId()
        );

        network.sendCommand(command);
    }



    private void applyDiceRoll(GameCommand command) {

        int die1 = command.getInt("die1");
        int die2 = command.getInt("die2");
        boolean applied = game.applyNetworkDice(die1, die2);


        if (!applied) {
            return;
        }


        die1Image.setImageResource(getDiceImage(die1));
        die2Image.setImageResource(getDiceImage(die2));
        diceTotalText.setText("Total: " + (die1 + die2));

        boolean noMove = game.getPlaceableCells().isEmpty() && game.getReplaceableCells().isEmpty() && game.getRemovableCells().isEmpty();

        if (noMove && isMyTurn()) {
            sendSkipTurn();
        }
        refreshBoard();
    }


    private void createBoard() {

        Board board = game.getBoard();

        for (int row = 0; row < 6; row++) {

            for (int col = 0; col < 6; col++) {

                Cell cell = board.getCell(row, col);
                Button button = new Button(this);
                button.setText(String.valueOf(cell.getNumber()));


                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.height = 100;

                params.columnSpec = GridLayout.spec(col, 1f);

                params.rowSpec = GridLayout.spec(row);
                button.setLayoutParams(params);
                button.setTag(cell);


                button.setOnClickListener(
                        v -> {
                            Cell selectedCell = (Cell) v.getTag();
                            handleCellClick(selectedCell);});
                boardGrid.addView(button);
            }
        }
    }


    private void handleCellClick(Cell cell) {
        if (!isMyTurn()) {
            Toast.makeText(this, "It is not your turn.", Toast.LENGTH_SHORT).show();
            return;
        }


        if (!game.hasRolledThisTurn()) {
            Toast.makeText(this, "Roll first.", Toast.LENGTH_SHORT).show();
            return;
        }

        int total = game.getDice().getTotal();

        if (total == 10) {

            if (game.getRemovableCells().contains(cell)) {
                sendCellCommand(GameCommandType.REMOVE_TOKEN, cell);

            }
            else {
                Toast.makeText(this, "Choose a removable opponent token.", Toast.LENGTH_SHORT).show();
            }

            return;
        }


        if (total == 11) {
            if (game.getPlaceableCells().contains(cell)) {
                sendCellCommand(GameCommandType.PLACE_TOKEN, cell);
            }
            return;
        }


        if (game.getPlaceableCells().contains(cell)) {
            sendCellCommand(GameCommandType.PLACE_TOKEN, cell);
            return;
        }

        if (game.getReplaceableCells().contains(cell)) {
            sendCellCommand(GameCommandType.REPLACE_TOKEN, cell);
            return;
        }

        Toast.makeText(this, "Invalid move.", Toast.LENGTH_SHORT).show();
    }


    private void sendCellCommand(GameCommandType type, Cell cell) {
        GameCommand command = new GameCommand(type, network.getGameId(), network.getClientId());
        command.put("row", cell.getRow());
        command.put("column", cell.getColumn());

        network.sendCommand(command);
    }


    private void sendSkipTurn() {
        GameCommand command = new GameCommand(GameCommandType.SKIP_TURN, network.getGameId(), network.getClientId());
        network.sendCommand(command);
    }


    private void applyTokenPlacement(GameCommand command) {

        Cell cell = getCommandCell(command);
        game.placeToken(cell);

        checkGameFinished();
        refreshBoard();
    }


    private void applyTokenRemoval(GameCommand command) {
        Cell cell = getCommandCell(command);
        game.removeToken(cell);
        refreshBoard();
    }


    private void applyTokenReplacement(GameCommand command) {

        Cell cell = getCommandCell(command);
        game.replaceToken(cell);
        checkGameFinished();
        refreshBoard();
    }


    private void applySkipTurn() {
        game.skipTurnIfNoValidMove();
        refreshBoard();
    }


    private Cell getCommandCell(GameCommand command) {

        int row = command.getInt("row");

        int column = command.getInt("column");
        return game.getBoard().getCell(row, column);
    }


    private void checkGameFinished() {

        if (game.isGameOver()) {
            GameCommand command = new GameCommand(GameCommandType.GAME_OVER, network.getGameId(), network.getClientId());
            Player winner = game.getWinner();

            if (winner != null) {
                command.put("winner", winner.getName());
            }
            network.sendCommand(command);
        }
    }


    private boolean isMyTurn() {
        return currentNetworkPlayerId == network.getClientId();
    }


    private void updateRollButton() {
        boolean myTurn = currentNetworkPlayerId == network.getClientId();
        boolean enable = myTurn && !game.isGameOver();

        rollButton.setEnabled(enable);
        rollButton.setClickable(enable);

        if (!myTurn) {
            rollButton.setText("WAITING...");
        }
        else if (game.isDeterminingStartingPlayer()) {
            rollButton.setText("ROLL FOR START");
        }
        else {
            rollButton.setText("ROLL DICE");
        }
    }

    private void updateCurrentPlayer() {
        if (game.isGameOver()) {
            return;
        }

        if (game.isDeterminingStartingPlayer()) {
            Player rollingPlayer = game.getPlayerRollingForStart();

            if (rollingPlayer == null) {
                return;
            }

            if (isMyTurn()) {
                currentPlayerText.setText("Your starting roll");
            }
            else {
                currentPlayerText.setText(rollingPlayer.getName() + " is rolling to determine who starts...");
            }

            return;
        }

        Player current = game.getCurrentPlayer();

        if (isMyTurn()) {
            currentPlayerText.setText("YOUR TURN - " + current.getName());
        }
        else {
            currentPlayerText.setText("Waiting for " + current.getName());
        }
    }


    private void refreshBoard() {

        for (int i = 0; i < boardGrid.getChildCount(); i++) {
            Button button = (Button) boardGrid.getChildAt(i);
            Cell cell = (Cell) button.getTag();
            button.setText(String.valueOf(cell.getNumber()));
            updateCell(button, cell);
        }


        if (game.isGameOver()) {
            showWinner();
        }
        else {
            updateCurrentPlayer();
        }
    }


    private void updateCell(Button button, Cell cell) {

        if (cell.isEmpty()) {
            button.setBackgroundColor(Color.LTGRAY);
            return;
        }


        String colour = cell.getToken().getPlayerOwner().getTokenColor();


        switch (colour) {
            case "RED":
                button.setBackgroundColor(Color.RED);
                break;

            case "BLUE":
                button.setBackgroundColor(Color.BLUE);
                break;

            case "GREEN":
                button.setBackgroundColor(Color.GREEN);
                break;

            case "YELLOW":
                button.setBackgroundColor(Color.YELLOW);
                break;
        }
    }




    private void showWinner() {

        if (winnerShown) {
            return;
        }

        winnerShown = true;
        Player winner = game.getWinner();


        if (winner != null) {
            LeaderboardManager.recordWin(this, winner.getName());
        }


        rollButton.setEnabled(false);


        Intent intent = new Intent(this, GameReportActivity.class);
        startActivity(intent);
        finish();
    }


    private int getDiceImage(
            int value) {

        switch (value) {

            case 1:
                return R.drawable.ic_dice_1;

            case 2:
                return R.drawable.ic_dice_2;

            case 3:
                return R.drawable.ic_dice_3;

            case 4:
                return R.drawable.ic_dice_4;

            case 5:
                return R.drawable.ic_dice_5;

            case 6:
                return R.drawable.ic_dice_6;

            default:
                return R.drawable.ic_dice_1;
        }
    }


    private void applyStartingRollResult(GameCommand command) {
        int die1 = command.getInt("die1");
        int die2 = command.getInt("die2");
        int total = command.getInt("total");

        boolean applied = game.applyNetworkStartingRoll(die1, die2);

        if (!applied) {
            System.out.println("Could not apply starting roll.");
            return;
        }

        die1Image.setImageResource(getDiceImage(die1));
        die2Image.setImageResource(getDiceImage(die2));

        diceTotalText.setText("Total: " + total);

        Toast.makeText(this, "Starting roll: " + die1 + " + " + die2 + " = " + total, Toast.LENGTH_SHORT).show();

        rollButton.setEnabled(false);
    }

}