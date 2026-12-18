package com.example.sequencediceprac1;

import model.Cell;

public class CellPosition {

    private final Cell cell;
    private final int row;
    private final int column;
    public CellPosition(Cell cell, int row, int column) {

        this.cell = cell;
        this.row = row;
        this.column = column;
    }

    public Cell getCell() {
        return cell;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
}