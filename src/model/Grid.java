package model;
import java.util.Arrays;

public class Grid {
    private Cell[][] board; //grille 2D

    public Grid(int width, int height) {
        board = new Cell[width][height];
    }

    public boolean isValidPosition(int x , int y ){
        return x >= 0 && x < board.length && y >= 0 && y < board[0].length ;
    }

    public Cell getCell(int x , int y ){
        if(isValidPosition(x, y)){
            return board[x][y];
        }
        return null;
    }

    public void removeCell(int x , int y ){
        if(isValidPosition(x,y)){
            board[x][y] = null;
        }
    }

    /** Retourne un tableau contenant les cellules adjacentes à une cellule donnée */
    public Cell[] getCellAdjacente(Cell a) {
        Cell[] t = new Cell[4];
        int x = a.getX();
        int y = a.getY();
    
        // Vérifier les positions valides avant d'accéder à la grille
        t[0] = isValidPosition(x + 1, y) ? board[x + 1][y] : null; // Droite ➡
        t[1] = isValidPosition(x - 1, y) ? board[x - 1][y] : null; // Gauche ⬅
        t[2] = isValidPosition(x, y - 1) ? board[x][y - 1] : null; // Haut ⬆
        t[3] = isValidPosition(x, y + 1) ? board[x][y + 1] : null; // Bas ⬇
    
        return t;
    }
    
    

    public void addCell(Cell cell, int x, int y) {
        if (isValidPosition(x, y) && board[x][y] == null) {
            board[x][y] = cell;
        }
    }

    public void moveCell(int x, int y, int newX, int newY) {
        if (isValidPosition(newX, newY) && board[x][y] != null && board[x][y].isMovable()) {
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
