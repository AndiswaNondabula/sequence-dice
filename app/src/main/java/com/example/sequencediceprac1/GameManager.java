package com.example.sequencediceprac1;
import model.SequenceDice;
public class GameManager {
    private static SequenceDice game;
    public static SequenceDice getGame(){
        if(game == null){game = new SequenceDice();
        }
        return game;
    }

    public static void newGame(){
        game = new SequenceDice();
    }
}
