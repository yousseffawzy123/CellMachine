package model;
import java.util.ArrayList;
import java.util.List;

public class Grid {
    public Cell[][] board; //grille 2D
    int height;
    int width;
    int ZoneJoueurXdebut;
    int ZoneJoueurYdebut;
    int ZoneJoueurXfin;
    int ZoneJoueurYfin;

    public Grid(int width, int height) {
        board = new Cell[width][height];
        this.height = height;
        this.width = width;
    }

    public int getHeight(){
        return this.height;
    }

    public int getWidth(){
        return this.width;
    }

    public void definirZoneJoueur(int DebutX, int FinX, int DebutY, int FinY) {
        this.ZoneJoueurXdebut = DebutX;
        this.ZoneJoueurXfin = FinX;
        this.ZoneJoueurYdebut = DebutY;
        this.ZoneJoueurYfin = FinY;
    }

    public boolean ZoneJoueur(Cell cell) {
        int x = cell.getX();
        int y = cell.getY();
        return x >= ZoneJoueurXdebut && x <= ZoneJoueurXfin && y >= ZoneJoueurYdebut && y <= ZoneJoueurYfin;
    }

    public boolean ZoneEnemie(Cell cell) {
        return !ZoneJoueur(cell);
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

    //Generateur

    public Cell[] getSegmentDroit(Cell a){
        Cell cellDroite = a.getBoard().getCellAdjacente(a)[0];//On recupere la cellule à droite
        int taille = 0; //compteur taille du segment droit
        while(cellDroite!=null){
            taille+=1;
            cellDroite=cellDroite.getBoard().getCellAdjacente(cellDroite)[0];//On passe a la cellule suivante
        }
        cellDroite = a.getBoard().getCellAdjacente(a)[0];//On se remet à la première cellule
        Cell[] segmentDroit=new Cell[taille];
        for(int i=0;i<taille;i++){
            segmentDroit[i]=cellDroite;
            cellDroite=cellDroite.getBoard().getCellAdjacente(cellDroite)[0];
        }
        return segmentDroit;
    }

    public boolean segmentIsMovable(Cell[] segment){
        for(int i=0;i<segment.length;i++){
            if ((segment[i].isMovable()) || (segment[i].getType()==CellType.DIRECTIONAL)&&(segment[i].getOrientation()==90)){
                return true;
            }
        }
        return false;
    }

    public void deplacerSegment(Cell[] segment){
        for(int i=segment.length-1;i>=0;i--){
            segment[i].move(1,0); //On se decale de 1 vers la droite en partant de la fin du segment (A FAIRE POUR CHAQUE SENS AVEC ENUM AXES)
        }
    }


    public void generationCell(Cell a){
        Grid b = a.getBoard();
        Cell[] segmentDroit=b.getSegmentDroit(a);
        Cell cellGauche=b.getCellAdjacente(a)[1];
        if (segmentIsMovable(segmentDroit)){
            b.deplacerSegment(segmentDroit);
            b.addCell(new Cell(cellGauche.getType(), a.getX()+1, a.getY(), cellGauche.getOrientation(), a.getBoard()), a.getX()+1, a.getY());//On rajoute la cellule de gauche a droite du generateur

        }
    }
    public void executerToutesLesActions() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Cell cell = getCell(x, y);
                if (cell != null) {
                    cell.executerAction();  // Chaque cellule exécute son comportement
                }
            }
        }
        System.out.println("Toutes les actions ont été exécutées !");
    }
    
    
}

