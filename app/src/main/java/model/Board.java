package model;

public class Board {
    private Cell[][] cells;
    private static final int SIZE = 6;

    public Board(){
        cells = new Cell[SIZE][SIZE];

        int[][] boardNumbers = {
                {2, 3, 4, 5, 6, 2},
                {6, 7, 8, 9, 7, 3},
                {5, 6, 12, 12, 8, 4},
                {4, 8, 12, 12, 9, 5},
                {3, 7, 9, 8, 7, 6},
                {2, 6, 5, 4, 3, 2}
        };

        for(int row = 0; row<SIZE; row++){
            for(int col = 0; col < SIZE; col++){
                cells[row][col] = new Cell(row, col, boardNumbers[row][col]);
            }
        }
    }

//    public void printBoard() {
//
//        for (int row = 0; row < SIZE; row++) {
//            for (int col = 0; col < SIZE; col++) {
//                Cell cell = cells[row][col];
//                if (cell.isEmpty()) {
//                    System.out.printf("%-8s", cell.getNumber());
//                }
//                else {
//                    System.out.printf("%-8s", cell.getToken().getPlayerOwner().getTokenColor());
//                }
//            }
//
//            System.out.println();
//        }
//    }

    public Cell getCell(int row, int col){
        return cells[row][col];
    }

    public void placeToken(int row, int col, Token token){
        cells[row][col].placeToken(token);
    }

    public void removeToken(){}

    public boolean isFull(){
        for(int row = 0; row < SIZE; row++){
            for(int col=0; col<SIZE; col++){
                if(cells[row][col].isEmpty()){
                    return false;
                }
            }
        }

        return true;
    }
}
