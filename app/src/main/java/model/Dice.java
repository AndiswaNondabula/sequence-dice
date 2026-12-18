package model;

import java.util.Random;

public class Dice {
    private int die1;
    private int die2;
    private Random random;

    public Dice(){
        random = new Random();
    }

    public void roll(){
        die1 = random.nextInt(6) +1;
        die2 = random.nextInt(6) +1;
    }

    public int getDie1(){
        return die1;
    }

    public int getDie2(){
        return die2;
    }

    public int getTotal(){
        return die1 + die2;
    }

    public void setDice(int die1, int die2){
        if(die1<1||die1>6 || die2<1 || die2>6){
            throw new IllegalArgumentException("Dice values must be between 1 and 6.");
        }
        this.die1=die1;
        this.die2=die2;
    }
}
