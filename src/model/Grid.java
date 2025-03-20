package model;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Grid {
    public Cell[][] board; //grille 2D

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

    //applique l'algorithme de déplacement
    public void processMovements(Axes axis) {
        int width = board.length;
        int height = board[0].length;
    
        for (int fixed = 0; fixed < (axis == Axes.HORIZONTAL ? height : width); fixed++) {
            List<Cell> segment = new ArrayList<>();
            List<Integer> positions = new ArrayList<>();
    
            for (int variable = 0; variable < (axis == Axes.HORIZONTAL ? width : height); variable++) {
                int x = fixed + axis.di() * variable;
                int y = fixed + axis.dj() * variable;
    
                if (board[x][y] != null && board[x][y].isMovable()) {
                    segment.add(board[x][y]);
                    positions.add(variable);
                } else {
                    if (!segment.isEmpty()) {
                        moveSegment(segment, positions, fixed, axis);
                        segment.clear();
                        positions.clear();
                    }
                }
            }
            if (!segment.isEmpty()) {
                moveSegment(segment, positions, fixed, axis);
            }
        }
    }
    
    //déplace les cellules 
    private void moveSegment(List<Cell> segment, List<Integer> positions, int fixed, Axes axis) {
        int[] weights = computeWeights(segment.toArray(new Cell[0]));
    
        // (Cas a) Trouver le plus grand préfixe négatif
        int i;
        for (i = 0; i < weights.length; i++) {
            if (weights[i] < 0) break;
        }
    
        if (i < weights.length) {  // Déplacement vers la gauche ou le haut
            for (int j = 0; j <= i; j++) {
                int variable = positions.get(j);
                int newVar = variable - 1;
    
                int x = fixed + axis.di() * newVar;
                int y = fixed + axis.dj() * newVar;
    
                if (isValidPosition(x, y) && board[x][y] == null) {
                    board[x][y] = board[fixed + axis.di() * variable][fixed + axis.dj() * variable];
                    board[fixed + axis.di() * variable][fixed + axis.dj() * variable] = null;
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
    
        // Déplacement vers la droite ou le bas
        for (int j = lastZeroIndex + 1; j < weights.length; j++) {
            int variable = positions.get(j);
            int newVar = variable + 1;
    
            int x = fixed + axis.di() * newVar;
            int y = fixed + axis.dj() * newVar;
    
            if (isValidPosition(x, y) && board[x][y] == null) {
                board[x][y] = board[fixed + axis.di() * variable][fixed + axis.dj() * variable];
                board[fixed + axis.di() * variable][fixed + axis.dj() * variable] = null;
            }
        }
    }

    //l'algorithme de Spinner 
    public void processSpinners() {
        for (int x = 0; x < board.length; x++) {
            for (int y = 0; y < board[0].length; y++) {
                Cell cell = board[x][y];
                
                //vérifier que la cellule n'est pas un spinner lui-même
                if (cell != null && cell.getType() != CellType.SPINNER_DIRECT && cell.getType() != CellType.SPINNER_INDIRECT) {
                    
                    //récupérer les cellules adjacentes
                    Cell[] adjacentCells = getCellAdjacente(cell);
                    int directCount = 0;
                    int indirectCount = 0;
    
                    //compter les spinners directs et indirects autour de la cellule
                    for (Cell adj : adjacentCells) {
                        if (adj != null) {
                            if (adj.getType() == CellType.SPINNER_DIRECT) {
                                directCount++;
                            } else if (adj.getType() == CellType.SPINNER_INDIRECT) {
                                indirectCount++;
                            }
                        }
                    }
    
                    //calcul de l'effet du spinner
                    int totalSpinners = directCount + indirectCount;
                    if (totalSpinners == 1 || totalSpinners == 3) {
                        cell.rotate(indirectCount > directCount ? -90 : 90);
                    } else if (totalSpinners == 2) {
                        cell.rotate(180);
                    }
                    //si 4 spinners, aucune rotation
                }
            }
        }
    }
    
}
