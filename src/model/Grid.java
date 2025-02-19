package model;
import java.util.Arrays;

public class Grid {
    public Cell[][] board; //grille 2D

    public Grid(int width, int height) {
        board = new Cell[width][height];
    }

    public void addCell(Cell cell, int x, int y) {
        board[x][y] = cell;
    }

    public Cell[] getCellAdjacente(Cell a){
        Cell[] t=new Cell[4];
        t[0]=board[a.getX()][a.getY()+1]; //Droite
        t[1]=board[a.getX()][a.getY()-1]; //Gauche
        t[2]=board[a.getX()-1][a.getY()]; //Haut
        t[3]=board[a.getX()+1][a.getY()]; //Bas
        return t;
    }

    public void moveCell(int x, int y, int newX, int newY) {
        if (board[x][y] != null && board[x][y].isMovable()) {
            board[newX][newY] = board[x][y];
            board[x][y] = null;
        }
    }

    public void display() {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                if (board[i][j] != null) {
                    System.out.print(board[i][j].getType() + " ");
                } else {
                    System.out.print("EMPTY ");
                }
            }
            System.out.println();
        }
    }
}
