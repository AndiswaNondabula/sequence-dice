package model;

public class Rules {


    public Rules(){

    }
    public boolean canPlaceToken(Board board, Dice dice){

        if(dice.getTotal()==11){
            return !board.isFull();
        }
        int sum = dice.getTotal();

        for(int row=0; row <6; row++){

            for(int col=0; col<6; col++){

                Cell cell = board.getCell(row, col);
                int num = cell.getNumber();

                if(num == sum && cell.isEmpty()){
                    return true;
                }
            }
        }
        return false;
    }

    public boolean canReplaceToken(Board board, Dice dice, Player player, boolean teamGame){

        int sum = dice.getTotal();
        for(int row =0; row<6; row++){
            for(int col = 0; col<6; col++){
                Cell cell = board.getCell(row, col);
                int num = cell.getNumber();

                if(num == sum && !cell.isEmpty()){
                    Token token = cell.getToken();
                    Player owner = token.getPlayerOwner();

                    if(teamGame){
                        if(owner.getTeam() != player.getTeam())
                            return true;
                    }
                    else{
                        if(owner!= player){
                            return true;
                        }
                    }

                }


            }
        }
        return false;
    }

    public boolean canRemoveToken(Board board, Dice dice, Player player, boolean teamGame){

        int sum = dice.getTotal();

        for(int row = 0; row<6; row++){
            for(int col =0; col<6; col++){
                Cell cell = board.getCell(row, col);
                int num = cell.getNumber();

                if(sum == 10 && (num!=2 && num != 12) && !cell.isEmpty()){

                    Token token = cell.getToken();
                    Player owner = token.getPlayerOwner();

                     if(teamGame){
                         if(owner.getTeam() != player.getTeam()){
                             return true;
                         }
                     }
                     else{
                         if(owner!= player){
                             return true;
                         }
                     }

                }
            }
        }
        return false;
    }

    public boolean checkWinner(Board board, Player player, boolean teamGame, int numOfPlayers){

        int reqSequence;

        if(numOfPlayers == 2){
            reqSequence =5;
        } else{
            reqSequence =6;
        }
        for(int row=0; row<6; row++){
            for(int col=0; col<6; col++){
                if(hasSequence(board, player, teamGame, row,col, 0,1, reqSequence)){
                    return true;
                }

                if(hasSequence(board, player, teamGame, row,col, 1,0, reqSequence)){
                    return true;
                }

                if(hasSequence(board, player, teamGame, row,col, 1,1, reqSequence)){
                    return true;
                }

                if(hasSequence(board, player, teamGame, row,col, 1,-1, reqSequence)){
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasSequence(Board board, Player player, boolean teamGame, int row, int col, int rowDir, int colDir, int reqSequence){
        int count = 0;

        for(int i =0; i<reqSequence; i++){
            int newRow = row + (i*rowDir);
            int newCol = col + (i*colDir);

            if(newRow<0|| newRow>=6 || newCol<0 || newCol>=6){
                break;
            }

            Cell cell = board.getCell(newRow, newCol);

            if(cell.isEmpty()){break;}

            Token token = cell.getToken();
            Player owner = token.getPlayerOwner();

            if(teamGame){
                if(owner.getTeam() == player.getTeam()){
                    count++;
                }else{break;}
            }

            else{
                if(owner == player){
                    count++;
                }else{break;}
            }
        }
        return count>=reqSequence;
    }
}
