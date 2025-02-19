package model;

public class Grid {
    private Cell[][] board; // Grille 2D
    private int width, height; 

    public Grid(int width, int height) {
        this.width = width;
        this.height = height;
        this.board = new Cell[width][height];
    }

    
    public void addCell(Cell cell, int x, int y) {
        if (isValidPosition(x, y)) {
            board[x][y] = cell;
        }
    }

    
    public void removeCell(int x, int y) {
        if (isValidPosition(x, y)) {
            board[x][y] = null; // 
        }
    }

    
    public Cell[] getCellAdjacente(Cell a) {
        Cell[] t = new Cell[4];
        int x = a.getX();
        int y = a.getY();

        // Vérifier les positions valides avant d'accéder à la grille
        t[0] = isValidPosition(x, y + 1) ? board[x][y + 1] : null; // Droite
        t[1] = isValidPosition(x, y - 1) ? board[x][y - 1] : null; // Gauche
        t[2] = isValidPosition(x - 1, y) ? board[x - 1][y] : null; // Haut
        t[3] = isValidPosition(x + 1, y) ? board[x + 1][y] : null; // Bas

        return t;
    }

    
    public void moveCell(int x, int y, int newX, int newY) {
        if (isValidPosition(x, y) && isValidPosition(newX, newY) && board[x][y] != null && board[x][y].isMovable()) {
            board[newX][newY] = board[x][y];
            board[x][y] = null;
        }
    }

    
    public void display() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (board[i][j] != null) {
                    System.out.print(board[i][j].getType() + " ");
                } else {
                    System.out.print("EMPTY ");
                }
            }
            System.out.println();
        }
    }

    
    private boolean isValidPosition(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
