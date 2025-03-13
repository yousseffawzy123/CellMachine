package model;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
        if (isValidPosition(newX, newY) && board[x][y] != null) {
            board[newX][newY] = board[x][y];
            board[x][y] = null;
            board[newX][newY].setX(newX);
            board[newX][newY].setY(newY);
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

    //calcule le poids des segments 
    public int[] computeWeights(Cell[] segment) {
        int[] weights = new int[segment.length];
        int weight = 0;
    
        for (int i = 0; i < segment.length; i++) {
            if (segment[i] != null) {
                if (segment[i].getType() == CellType.PUSH_LEFT) weight--;   // '<'
                if (segment[i].getType() == CellType.PUSH_RIGHT) weight++;  // '>'
            }
            weights[i] = weight;
        }
        return weights;
    }
    /*Le cas horizontal */

    //gestion des déplacements horizontaux
    public void processHorizontalMovements() {
        for (int y = 0; y < board[0].length; y++) {  // Parcours chaque ligne
            List<Cell> segment = new ArrayList<>();
            List<Integer> positions = new ArrayList<>();

            for (int x = 0; x < board.length; x++) {
                if (board[x][y] != null && board[x][y].isMovable()) {
                    segment.add(board[x][y]);
                    positions.add(x);
                } else {
                    if (!segment.isEmpty()) {
                        moveHorizontalSegment(segment, positions, y);
                        segment.clear();
                        positions.clear();
                    }
                }
            }
            if (!segment.isEmpty()) {
                moveHorizontalSegment(segment, positions, y);
            }
        }
    }

    //déplacement des segments horizontaux 
    private void moveHorizontalSegment(List<Cell> segment, List<Integer> positions, int y) {
        int[] weights = computeWeights(segment.toArray(new Cell[0]));
        
        // (Cas a) Trouver le plus grand préfixe négatif
        int i;
        for (i = 0; i < weights.length; i++) {
            if (weights[i] < 0) break;
        }
        
        if (i < weights.length) {  // On a un poids négatif → Déplacer vers la gauche
            for (int j = 0; j <= i; j++) {
                int x = positions.get(j);
                if (isValidPosition(x - 1, y) && board[x - 1][y] == null) {
                    board[x - 1][y] = board[x][y];
                    board[x][y] = null;
                }
            }
            return;
        }
    
        // (Cas c) Trouver le plus grand préfixe de poids nul
        int lastZeroIndex = -1;
        for (i = 0; i < weights.length; i++) {
            if (weights[i] == 0) lastZeroIndex = i;
        }
        
        if (lastZeroIndex == weights.length - 1) return; // (Cas b) Rien ne bouge
        
        // Déplacement vers la droite du suffixe après lastZeroIndex
        for (int j = lastZeroIndex + 1; j < weights.length; j++) {
            int x = positions.get(j);
            if (isValidPosition(x + 1, y) && board[x + 1][y] == null) {
                board[x + 1][y] = board[x][y];
                board[x][y] = null;
            }
        }
    }

    /*Le cas vertical */

    //gestion des déplacements verticaux
    public void processVerticalMovements() {
        for (int x = 0; x < board.length; x++) {  // Parcours chaque colonne
            List<Cell> segment = new ArrayList<>();
            List<Integer> positions = new ArrayList<>();
    
            for (int y = 0; y < board[0].length; y++) {
                if (board[x][y] != null && board[x][y].isMovable()) {
                    segment.add(board[x][y]);
                    positions.add(y);
                } else {
                    if (!segment.isEmpty()) {
                        moveVerticalSegment(segment, positions, x);
                        segment.clear();
                        positions.clear();
                    }
                }
            }
            if (!segment.isEmpty()) {
                moveVerticalSegment(segment, positions, x);
            }
        }
    }

    //déplacement des segments verticaux 
    private void moveVerticalSegment(List<Cell> segment, List<Integer> positions, int x) {
        int[] weights = computeWeights(segment.toArray(new Cell[0]));
        
        // (Cas a) Trouver le plus grand préfixe négatif
        int i;
        for (i = 0; i < weights.length; i++) {
            if (weights[i] < 0) break;
        }
        
        if (i < weights.length) {  // On a un poids négatif → Déplacer vers le haut
            for (int j = 0; j <= i; j++) {
                int y = positions.get(j);
                if (isValidPosition(x, y - 1) && board[x][y - 1] == null) {
                    board[x][y - 1] = board[x][y];
                    board[x][y] = null;
                }
            }
            return;
        }
    
        // (Cas c) Trouver le plus grand préfixe de poids nul
        int lastZeroIndex = -1;
        for (i = 0; i < weights.length; i++) {
            if (weights[i] == 0) lastZeroIndex = i;
        }
        
        if (lastZeroIndex == weights.length - 1) return; // (Cas b) Rien ne bouge
        
        // Déplacement vers le bas du suffixe après lastZeroIndex
        for (int j = lastZeroIndex + 1; j < weights.length; j++) {
            int y = positions.get(j);
            if (isValidPosition(x, y + 1) && board[x][y + 1] == null) {
                board[x][y + 1] = board[x][y];
                board[x][y] = null;
            }
        }
    }
}
