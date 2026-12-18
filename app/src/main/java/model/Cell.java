package model;

public class Cell {

    private int num;
    private Token token;
    private int row;
    private int col;

    public Cell(int row, int col, int num){
        this.row = row;
        this.col = col;
        this.num = num;
        this.token = null;
    }

    public Cell(){

    }
    public void placeToken(Token token) {
        if(!isEmpty()){
            throw new IllegalStateException("This cell already has a token.");
        }
        this.token = token;
    }

    public int getNumber(){
        return num;
    }

    public Token getToken(){
        return token;
    }

    public Token removeToken(){
        Token removedToken = token;
        token = null;
        return removedToken;
    }

    public boolean isEmpty() {
        return token == null;
    }

    public int getRow(){
        return row;
    }

    public int getColumn(){
        return col;
    }
}
