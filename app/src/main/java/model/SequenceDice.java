package model;

import observer.SequenceDiceListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SequenceDice {
    private Board board;
    private List<Player> players;
    private List<Team> teams;
    private Dice dice;
    private Rules rules;

    private int currPlayerIndex;


    private boolean gameOver;
    private boolean gameStarted;
    private boolean teamGame;

    private Player winner;
    private Team winningTeam;

    private List<SequenceDiceListener> listeners;
    private boolean determiningStartingPlayer;
    private List<Player> startingRollPlayers;
    private int startingRollIndex;
    private Map<Player, Integer> startingRoll;
    private boolean rolledThisTurn;

    private int roundsPlayed;
    private int tokensPlaced;
    private int tokensRemoved;
    private int startingPlayerIndex;

    private Map<Team, Integer> longestTeamSequences;
    private Map<Player, Integer> longestPlayerSequences;

    public SequenceDice(){
        board = new Board();
        players = new ArrayList<>();
        teams = new ArrayList<>();
        dice = new Dice();
        rules = new Rules();

        currPlayerIndex = 0;
        gameStarted = false;
        gameOver = false;
        teamGame = false;

        winner = null;
        winningTeam = null;

        listeners = new ArrayList<>();
        determiningStartingPlayer = false;
        startingRollPlayers = new ArrayList<>();
        startingRoll = new HashMap<>();
        startingRollIndex =0;

        rolledThisTurn = false;

        roundsPlayed = 0;
        tokensPlaced = 0;
        tokensRemoved = 0;
        startingPlayerIndex = -1;

        longestTeamSequences = new HashMap<>();
        longestPlayerSequences = new HashMap<>();
    }

    public Board getBoard(){
        return board;
    }

    public Dice getDice(){
        return dice;
    }

    public List<Player> getPlayers(){
        return players;
    }

    public List<Team> getTeams(){
        return teams;
    }

    public Player getCurrentPlayer(){
        return players.get(currPlayerIndex);
    }


    public boolean isGameStarted(){
        return gameStarted;
    }

    public boolean isGameOver(){
        return gameOver;
    }

    public Player getWinner(){ return winner;}

    public Team getWinningTeam(){ return winningTeam;}

    public int getRoundsPlayed() {
        return roundsPlayed;
    }

    public int getTokensPlaced() {
        return tokensPlaced;
    }

    public int getTokensRemoved() {
        return tokensRemoved;
    }

    public int getLongestSequence(Team team) {
        Integer value = longestTeamSequences.get(team);

        if (value == null) {
            return 0;
        }

        return value;
    }

    public int getLongestSequence(Player player) {
        Integer value = longestPlayerSequences.get(player);

        if (value == null) {
            return 0;
        }

        return value;
    }

    public boolean isTeamGame() {
        return teamGame;
    }
    public boolean hasRolledThisTurn(){
        return rolledThisTurn;
    }
    public boolean isDeterminingStartingPlayer(){
        return determiningStartingPlayer;
    }

    public Player getPlayerRollingForStart(){
        if(!determiningStartingPlayer || startingRollPlayers.isEmpty()){
            return null;
        }
        return startingRollPlayers.get(startingRollIndex);
    }

    public Player getStartingPlayer(){
        if(determiningStartingPlayer){
            return null;
        }
        return getCurrentPlayer();
    }

    public void addPlayer(Player player){ players.add(player); }

    public void addTeam(Team team){ teams.add(team); teamGame = true;}

    public void addListener(SequenceDiceListener listener){
        listeners.add(listener);
    }

    public void removeListener(SequenceDiceListener listener){
        listeners.remove(listener);
    }

    private void notifyGameStarted() {
        for (SequenceDiceListener listener : listeners) {
            listener.onGameStarted();
        }
    }

    private void notifyTurnStarted() {
        Player player = getCurrentPlayer();

        for (SequenceDiceListener listener : listeners) {
            listener.turnStarted(player);
        }
    }

    private void notifyDiceRolled() {
        for (SequenceDiceListener listener : listeners) {
            listener.diceRolled(dice.getDie1(), dice.getDie2(),dice.getTotal());
        }
    }

    private void notifyTokenPlaced(Cell cell, Player player) {
        for (SequenceDiceListener listener : listeners) {
            listener.tokenPlaced(player, cell.getRow(), cell.getColumn());
        }
    }

    private void notifyTokenRemoved(Cell cell, Player player) {
        for (SequenceDiceListener listener : listeners) {
            listener.tokenRemoved(player, cell.getRow(), cell.getColumn());
        }
    }

    private void notifyGameOver(Player winner) {
        for (SequenceDiceListener listener : listeners) {
            listener.gameOver(winner);
        }
    }


    public void startGame(){
        if(players.size() < 2 || players.size()>4){
            return;
        }

        gameStarted = true;
        gameOver = false;
        winner = null;
        winningTeam = null;
        rolledThisTurn = false;
        determiningStartingPlayer = true;

        startingRollPlayers.clear();
        startingRollPlayers.addAll(players);
        startingRoll.clear();
        startingRollIndex = 0;

        notifyGameStarted();
    }

    public void endGame() {
        gameOver = true;
    }

    public boolean rollForStartingPlayer(){
        if(!gameStarted|| gameOver || !determiningStartingPlayer){
            return false;
        }
        Player rollingPlayer = startingRollPlayers.get(startingRollIndex);
        dice.roll();

        int total = dice.getTotal();
        startingRoll.put(rollingPlayer, total);
        notifyDiceRolled();
        startingRollIndex++;

        if(startingRollIndex>=startingRollPlayers.size()){
            evaluateStartingRolls();
        }
        return true;
    }

    private void evaluateStartingRolls() {
        int highestRoll = -1;
        List<Player> highestPlayers = new ArrayList<>();
        for(Player player:startingRollPlayers){
            Integer roll = startingRoll.get(player);
            if(roll == null){continue;}

            if(roll>highestRoll){
                highestRoll = roll;
                highestPlayers.clear();
                highestPlayers.add(player);
            }else if(roll == highestRoll){
                highestPlayers.add(player);
            }
        }

        if(highestPlayers.size() == 1){
            Player startingPlayer = highestPlayers.get(0);
            currPlayerIndex = players.indexOf(startingPlayer);
            startingPlayerIndex = currPlayerIndex;

            roundsPlayed =1;

            determiningStartingPlayer = false;
            rolledThisTurn = false;
            startingRollPlayers.clear();
            startingRoll.clear();
            startingRollIndex =0;

            notifyTurnStarted();
            return;
        }

        startingRollPlayers.clear();
        startingRollPlayers.addAll(highestPlayers);
        startingRoll.clear();
        startingRollIndex = 0;
    }

    public void skipTurnIfNoValidMove() {
        if (!rolledThisTurn || gameOver || !gameStarted || determiningStartingPlayer) {
            return;
        }

        if (!getPlaceableCells().isEmpty()) {
            return;
        }

        if (!getReplaceableCells().isEmpty()) {
            return;
        }

        if (!getRemovableCells().isEmpty()) {
            return;
        }

        finishTurn();
    }
    public boolean rollDice(){
        if(!gameStarted||gameOver||determiningStartingPlayer||rolledThisTurn){
            return false;
        }
        dice.roll();
        rolledThisTurn = true;
        notifyDiceRolled();
        return true;
    }

    public void nextTurn(){
        currPlayerIndex++;
        if(currPlayerIndex>= players.size()){
            currPlayerIndex=0;
        }
        if(currPlayerIndex == startingPlayerIndex){
            roundsPlayed++;
        }
        rolledThisTurn=false;
        notifyTurnStarted();
    }


    public boolean canPlaceToken(){
        if(!rolledThisTurn){
            return false;
        }
        return rules.canPlaceToken(board, dice);
    }

    public boolean canReplaceToken() {
        if(!rolledThisTurn){
            return false;
        }
        return rules.canReplaceToken(board, dice, getCurrentPlayer(), teamGame);
    }

    public boolean canRemoveToken() {
        if(!rolledThisTurn){
            return false;
        }
        return rules.canRemoveToken(board, dice, getCurrentPlayer(), teamGame);
    }

    private void finishTurn() {
        int total = dice.getTotal();
        rolledThisTurn = false;
        if (total == 2 || total == 12) {
            notifyTurnStarted();
            return;
        }

        if (!gameOver) {
            nextTurn();
        }
    }

    public List<Cell> getPlaceableCells() {

        List<Cell> cells = new ArrayList<>();

        if(!rolledThisTurn){
            return cells;
        }

        int sum = dice.getTotal();

        if(sum==11){
            return getEmptyCells();
        }

        if(sum == 10){
            return cells;
        }

        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 6; col++) {
                Cell cell = board.getCell(row, col);
                if (cell.getNumber() == sum
                        && cell.isEmpty()) {

                    cells.add(cell);
                }
            }
        }

        return cells;
    }

    public List<Cell> getReplaceableCells() {
        List<Cell> cells = new ArrayList<>();

        if(!rolledThisTurn){
            return cells;
        }

        int sum = dice.getTotal();

        if(sum == 10||sum==11){
            return cells;
        }
        boolean emptyMatchingCellExists = false;

        for(int row = 0; row<6; row++){
            for(int col=0; col<6; col++){
                Cell cell = board.getCell(row,col);
                if(cell.getNumber() == sum && cell.isEmpty()){
                    emptyMatchingCellExists = true;
                    break;
                }
            }
            if(emptyMatchingCellExists){
                break;
            }
        }

        if(emptyMatchingCellExists){
            return cells;
        }

        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 6; col++) {
                Cell cell = board.getCell(row, col);

                if (cell.getNumber() == sum && !cell.isEmpty()) {
                    Player owner = cell.getToken().getPlayerOwner();

                    if (teamGame) {
                        if (owner.getTeam() != getCurrentPlayer().getTeam()) {
                            cells.add(cell);
                        }
                    } else {
                        if (owner != getCurrentPlayer()) {
                            cells.add(cell);
                        }
                    }
                }
            }
        }

        return cells;
    }

    public List<Cell> getRemovableCells() {

        List<Cell> cells = new ArrayList<>();

        if(!rolledThisTurn||dice.getTotal() != 10){
            return cells;
        }

        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 6; col++) {

                Cell cell = board.getCell(row, col);
                if (!cell.isEmpty() && cell.getNumber() != 2 && cell.getNumber() != 12) {

                    Player owner =
                            cell.getToken().getPlayerOwner();

                    if (teamGame) {
                        if (owner.getTeam() != getCurrentPlayer().getTeam()) {
                            cells.add(cell);
                        }

                    } else {
                        if (owner != getCurrentPlayer()) {
                            cells.add(cell);
                        }
                    }
                }
            }
        }

        return cells;
    }

    public List<Cell> getEmptyCells() {

        List<Cell> cells = new ArrayList<>();

        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 6; col++) {

                Cell cell = board.getCell(row, col);
                if (cell.isEmpty()) {
                    cells.add(cell);
                }
            }
        }

        return cells;
    }

    public boolean placeToken(Cell cell){
        if(!rolledThisTurn){
            return false;
        }

        if(!getPlaceableCells().contains(cell)){
            return false;
        }
        Player player = getCurrentPlayer();
        Token token = new Token(player);
        cell.placeToken(token);
        tokensPlaced++;
        updateLongestSequence();
        notifyTokenPlaced(cell, player);
        if(!checkForWinner()){
            finishTurn();
        }
        return true;
    }

    private void updateLongestSequence() {
        if(teamGame){
            for(Team team: teams){
                int curr = calculateTeamLongestSequence(team);
                int previous = longestTeamSequences.containsKey(team) ? longestTeamSequences.get(team) : 0;
                if(curr>previous){
                    longestTeamSequences.put(team, curr);
                }
            }
        }else{
            for(Player player: players){
                int curr = calculateLongestPlayerSequence(player);
                int previous = longestPlayerSequences.containsKey(player) ? longestPlayerSequences.get(player) : 0;
                if(curr>previous){
                    longestPlayerSequences.put(player, curr);
                }
            }
        }
    }

    private int calculateLongestPlayerSequence(Player player) {
        int longest = 0;
        int[][] directions ={{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for(int row = 0; row<6; row++){
            for(int col = 0; col<6; col++){
               for(int[] direction: directions){
                   int count = countPlayerSequence(player, row, col, direction[0], direction[1]);
                   if(count>longest){
                       longest = count;
                   }
               }
        }
            }

        return longest;
    }

    private int countPlayerSequence(Player player, int row, int col, int rowDir, int colDir) {
        int count = 0;

        int currentRow = row;
        int currentCol = col;

        while (currentRow >= 0 && currentRow < 6 && currentCol >= 0 && currentCol < 6) {

            Cell cell = board.getCell(currentRow, currentCol);

            if (cell.isEmpty()) {
                break;
            }

            Player owner =
                    cell.getToken()
                            .getPlayerOwner();

            if (owner != player) {
                break;
            }

            count++;

            currentRow += rowDir;
            currentCol += colDir;
        }

        return count;
    }



    private int calculateTeamLongestSequence(Team team) {
        int longest = 0;

        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int row = 0; row < 6; row++) {

            for (int col = 0; col < 6; col++) {

                for (int[] direction : directions) {

                    int count = countTeamSequence(team, row, col, direction[0], direction[1]);

                    if (count > longest) {
                        longest = count;
                    }
                }
            }
        }

        return longest;
    }

    private int countTeamSequence(Team team, int row, int col, int rowDir, int colDir) {
        int count = 0;

        int currentRow = row;
        int currentCol = col;

        while (currentRow >= 0 && currentRow < 6 && currentCol >= 0 && currentCol < 6) {

            Cell cell = board.getCell(currentRow, currentCol);

            if (cell.isEmpty()) {
                break;
            }

            Player owner = cell.getToken().getPlayerOwner();

            if (owner.getTeam() != team) {
                break;
            }

            count++;

            currentRow += rowDir;
            currentCol += colDir;
        }

        return count;
    }


    public boolean replaceToken(Cell cell) {
        if (!rolledThisTurn) {
            return false;
        }

        if (!getReplaceableCells().contains(cell)) {
            return false;
        }

        Player player = getCurrentPlayer();
        Player oldOwner = cell.getToken().getPlayerOwner();
        cell.removeToken();

        tokensRemoved++;

        Token token = new Token(player);

        cell.placeToken(token);
        tokensPlaced++;
        updateLongestSequence();

        notifyTokenRemoved(cell, oldOwner);
        notifyTokenPlaced(cell, player);

        if (!checkForWinner()) {
            finishTurn();
        }

        return true;
    }

    public boolean removeToken(Cell cell) {
        if (!rolledThisTurn) {
            return false;
        }

        if (!getRemovableCells().contains(cell)) {
            return false;
        }

        Player owner = cell.getToken().getPlayerOwner();
        cell.removeToken();
        tokensRemoved++;
        updateLongestSequence();
        notifyTokenRemoved(cell, owner);
        finishTurn();

        return true;
    }

    public boolean applyNetworkDice(int die1, int die2){
        if(!gameStarted|| gameOver || determiningStartingPlayer || rolledThisTurn){
            return false;
        }

        dice.setDice(die1, die2);
        rolledThisTurn = true;
        notifyDiceRolled();
        return true;
    }
    private boolean checkForWinner() {
        Player currentPlayer = getCurrentPlayer();
        boolean hasWon = rules.checkWinner(board, currentPlayer, teamGame, players.size());

        if (hasWon) {
            gameOver = true;
            winner = currentPlayer;

            if (teamGame) {
                winningTeam = currentPlayer.getTeam();
            }
            notifyGameOver(currentPlayer);
            return true;
        }
        return false;

    }
    public boolean applyNetworkStartingRoll(int die1, int die2) {

        if (!gameStarted || gameOver || !determiningStartingPlayer) {
            return false;
        }

        if (startingRollPlayers.isEmpty()) {
            return false;
        }

        Player rollingPlayer = startingRollPlayers.get(startingRollIndex);
        dice.setDice(die1, die2);
        int total = dice.getTotal();
        startingRoll.put(rollingPlayer, total);
        notifyDiceRolled();
        startingRollIndex++;

        if (startingRollIndex >= startingRollPlayers.size()) {
            evaluateStartingRolls();
        }


        return true;
    }
}
