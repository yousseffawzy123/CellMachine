package model;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public int getZoneJoueurXdebut() { 
        return ZoneJoueurXdebut; 
    }
    public int getZoneJoueurXfin()   { 
        return ZoneJoueurXfin; 
    }
    public int getZoneJoueurYdebut() { 
        return ZoneJoueurYdebut;
     }
    public int getZoneJoueurYfin()   { 
        return ZoneJoueurYfin; 
    }

    public boolean ZoneJoueur(Cell cell) {
        int x = cell.getI();
        int y = cell.getJ();
        return x >= ZoneJoueurXdebut && x <= ZoneJoueurXfin && y >= ZoneJoueurYdebut && y <= ZoneJoueurYfin;
    }

    public boolean ZoneEnemie(Cell cell) {
        return !ZoneJoueur(cell);
    }

    public boolean isValidPosition(int i , int j ){
        return i >= 0 && i < board.length && j >= 0 && j < board[0].length ;
    }

    public Cell getCell(int i , int j ){
        if(isValidPosition(i, j)){
            return board[i][j];
        }
        return null;
    }

    public void removeCell(int i, int j) {
        if (isValidPosition(i, j)) {
            System.out.println("Suppression de la cellule à (" + i + ", " + j + ")");
            board[i][j] = null;  // Supprime la cellule de la grille
        } else {
            System.out.println("Position invalide pour suppression à (" + i + ", " + j + ")");
        }
    }
    
    
    
    /** Retourne un tableau contenant les cellules adjacentes à une cellule donnée */
    public Cell[] getCellAdjacente(Cell a) {
        Cell[] t = new Cell[4];
        int i = a.getI();
        int j = a.getJ();
    
        // Vérifier les positions valides avant d'accéder à la grille
        t[0] = isValidPosition(i + 1, j) ? board[i + 1][j] : null; // Droite ➡
        t[1] = isValidPosition(i - 1, j) ? board[i - 1][j] : null; // Gauche ⬅
        t[2] = isValidPosition(i, j - 1) ? board[i][j - 1] : null; // Haut ⬆
        t[3] = isValidPosition(i, j + 1) ? board[i][j + 1] : null; // Bas ⬇
    
        return t;
    }
    
    

    public void addCell(Cell cell, int i, int j) {
        if (isValidPosition(i, j) && board[i][j] == null) {
            board[i][j] = cell;
        }
    }

 
    public void moveCell(int i, int j, int newI, int newJ) {
        if (isValidPosition(newI, newJ) && board[i][j] != null && board[i][j].isMovable()) {
            Cell cell = board[i][j];
            board[newI][newJ] = cell; // Déplace la cellule dans la grille
            board[i][j] = null; // Vide l'ancienne position
            cell.setI(newI); // Met à jour la position interne de la cellule
            cell.setJ(newJ);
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
        if(axis == Axes.HORIZONTAL) {
            // Pour chaque ligne (i fixe) et colonne variable
            for (int i = 0; i < getWidth(); i++) {
                List<Cell> segment = new ArrayList<>();
                List<Integer> positions = new ArrayList<>();
                for (int j = 0; j < getHeight(); j++) {
                    if (getCell(i, j) != null && getCell(i, j).isMovable()) {
                        segment.add(getCell(i, j));
                        positions.add(j);
                    } else if (!segment.isEmpty()) {
                        moveSegment(segment, positions, i, axis);
                        segment.clear();
                        positions.clear();
                    }
                }
                if (!segment.isEmpty()) {
                    moveSegment(segment, positions, i, axis);
                }
            }
        } else { // Axe vertical
            // Pour chaque colonne (j fixe) et ligne variable
            for (int j = 0; j < getHeight(); j++) {
                List<Cell> segment = new ArrayList<>();
                List<Integer> positions = new ArrayList<>();
                for (int i = 0; i < getWidth(); i++) {
                    if (getCell(i, j) != null && getCell(i, j).isMovable()) {
                        segment.add(getCell(i, j));
                        positions.add(i);
                    } else if (!segment.isEmpty()) {
                        moveSegment(segment, positions, j, axis);
                        segment.clear();
                        positions.clear();
                    }
                }
                if (!segment.isEmpty()) {
                    moveSegment(segment, positions, j, axis);
                }
            }
        }
    }
    
    //déplace les cellules 
    private void moveSegment(List<Cell> segment, List<Integer> positions, int fixed, Axes axis) {
        int[] weights = computeWeights(segment.toArray(new Cell[0]));
        int index = 0;
    
        // Cas pour un déplacement négatif (vers la gauche pour horizontal ou vers le haut pour vertical)
        for (; index < weights.length; index++) {
            if (weights[index] < 0) {
                break;
            }
        }
    
        if (index < weights.length) {  // Au moins un élément à déplacer vers la gauche/haut
            for (int posIndex = 0; posIndex <= index; posIndex++) {
                int pos = positions.get(posIndex);
                int newPos = pos - 1;
                if (axis == Axes.HORIZONTAL) {
                    // Pour l'axe horizontal, fixed représente la ligne, et newPos la colonne
                    if (isValidPosition(fixed, newPos) && board[fixed][newPos] == null) {
                        Cell cell = board[fixed][pos];
                        board[fixed][newPos] = cell;
                        board[fixed][pos] = null;
                        cell.setJ(newPos);  // MAJ de la colonne de la cellule
                    }
                } else {  
                    // Pour l'axe vertical, fixed représente la colonne, et newPos la ligne
                    if (isValidPosition(newPos, fixed) && board[newPos][fixed] == null) {
                        Cell cell = board[pos][fixed];
                        board[newPos][fixed] = cell;
                        board[pos][fixed] = null;
                        cell.setI(newPos);  // MAJ de la ligne de la cellule
                    }
                }
            }
            return;
        }
        
        // Cas pour un déplacement positif (vers la droite pour horizontal ou vers le bas pour vertical)
        int lastZeroIndex = -1;
        for (index = 0; index < weights.length; index++) {
            if (weights[index] == 0) {
                lastZeroIndex = index;
            }
        }
        if (lastZeroIndex == weights.length - 1) {
            return; // Rien à déplacer
        }
        for (int posIndex = lastZeroIndex + 1; posIndex < weights.length; posIndex++) {
            int pos = positions.get(posIndex);
            int newPos = pos + 1;
            if (axis == Axes.HORIZONTAL) {
                // Pour l'axe horizontal : fixed est la ligne, newPos est la nouvelle colonne
                if (isValidPosition(fixed, newPos) && board[fixed][newPos] == null) {
                    Cell cell = board[fixed][pos];
                    board[fixed][newPos] = cell;
                    board[fixed][pos] = null;
                    cell.setJ(newPos);  // MAJ de la colonne
                }
            } else {
                // Pour l'axe vertical : fixed est la colonne, newPos est la nouvelle ligne
                if (isValidPosition(newPos, fixed) && board[newPos][fixed] == null) {
                    Cell cell = board[pos][fixed];
                    board[newPos][fixed] = cell;
                    board[pos][fixed] = null;
                    cell.setI(newPos);  // MAJ de la ligne
                }
            }
        }
    }
    
    //l'algorithme de Spinner 
    public void processSpinners() {
        // Map pour stocker, pour chaque cellule, l'incrément de rotation à appliquer
        Map<Cell, Integer> rotationMap = new HashMap<>();
    
        // Parcours et calcul de l'incrément de rotation
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                Cell cell = board[i][j];
                if (cell != null && cell.getType() != CellType.SPINNER_DIRECT && cell.getType() != CellType.SPINNER_INDIRECT) {
                    Cell[] adjacentCells = getCellAdjacente(cell);
                    int directCount = 0;
                    int indirectCount = 0;
                    for (Cell adj : adjacentCells) {
                        if (adj != null) {
                            if (adj.getType() == CellType.SPINNER_DIRECT) {
                                directCount++;
                            } else if (adj.getType() == CellType.SPINNER_INDIRECT) {
                                indirectCount++;
                            }
                        }
                    }
                    int totalSpinners = directCount + indirectCount;
                    int rotationChange = 0;
                    if (totalSpinners == 1 || totalSpinners == 3) {
                        rotationChange = (indirectCount > directCount) ? -90 : 90;
                    } else if (totalSpinners == 2) {
                        rotationChange = 180;
                    }
                    if (rotationChange != 0) {
                        rotationMap.put(cell, rotationChange);
                    }
                }
            }
        }
    
        // Appliquer la rotation à chaque cellule concernée une seule fois
        for (Map.Entry<Cell, Integer> entry : rotationMap.entrySet()) {
            Cell cell = entry.getKey();
            int rotationChange = entry.getValue();
            cell.rotate(rotationChange);
            System.out.println("Rotation de " + rotationChange + "° appliquée à la cellule à (" + cell.getI() + ", " + cell.getJ() + ")");
        }
    }

    //Generateur

    public Cell[] getSegmentDroit(Cell a){
        int orientation = a.getOrientation();
        int indiceOrientation=0; //indice dans le tableau de cellule adjacente en fonction de l'orientation : 0 si orientation à 0 degré
        Cell cellDroite = null;
        switch (orientation){
            case 0 :
                cellDroite = a.getBoard().getCellAdjacente(a)[0];//On recupere la cellule à droite en fonction de l'orientation
                break;
            case 90 :
                cellDroite = a.getBoard().getCellAdjacente(a)[3];
                indiceOrientation=3;
                break;
            case 180 : 
                cellDroite = a.getBoard().getCellAdjacente(a)[1];
                indiceOrientation=1;
                break;
            case 270 :
                cellDroite = a.getBoard().getCellAdjacente(a)[2];
                indiceOrientation=2;
                break;
        }
        int taille = 0; //compteur taille du segment droit
        while(cellDroite!=null){
            taille+=1;
            cellDroite=cellDroite.getBoard().getCellAdjacente(cellDroite)[indiceOrientation];//On passe a la cellule suivante
        }
        cellDroite = a.getBoard().getCellAdjacente(a)[indiceOrientation];//On se remet à la première cellule
        Cell[] segmentDroit=new Cell[taille];
        for(int i=0;i<taille;i++){
            segmentDroit[i]=cellDroite;
            cellDroite=cellDroite.getBoard().getCellAdjacente(cellDroite)[indiceOrientation];
            System.out.println("Segment"+i+"type"+segmentDroit[i].getType());
        }
        return segmentDroit;
    }

    public boolean segmentIsMovable(Cell[] segment){
        for(int i=0;i<segment.length;i++){
            if ((segment[i].isMovable()) || (segment[i].getType()==CellType.DIRECTIONAL)&&(segment[i].getOrientation()==0)){
                return true;
            }
        }
        return false;
    }

    public void deplacerSegment(Cell[] segment){
        int orientation = segment[0].getOrientation();
        System.out.println("GenerateurOrientation ="+orientation);
        for(int i=segment.length-1;i>=0;i--){
            switch(orientation){
                case 0:
                    if(isValidPosition(segment[i].getI()+1, segment[i].getJ())){
                        segment[i].move(1,0); //On se decale de 1 vers la droite en partant de la fin du segment
                    }
                    break;
                case 90 : 
                    if(isValidPosition(segment[i].getI(), segment[i].getJ()+1)){
                        segment[i].move(0,1); //On se decale de 1 vers le bas en partant de la fin du segment
                    }
                    break;
                case 180 :
                    if(isValidPosition(segment[i].getI()-1, segment[i].getJ())){
                        segment[i].move(-1,0); //On se decale de 1 vers la gauche en partant de la fin du segment
                    }
                    break;
                case 270 :
                    if(isValidPosition(segment[i].getI(), segment[i].getJ()-1)){
                        segment[i].move(0,-1); //On se decale de 1 vers la droite en partant de la fin du segment
                    }
                    break;
            }
        }
    }


    public void generationCell(Cell a){
        Grid b = a.getBoard();
        int orientation=a.getOrientation();
        Cell[] segmentDroit=b.getSegmentDroit(a);
        Cell cellGauche=null;
        if (segmentIsMovable(segmentDroit)){
            b.deplacerSegment(segmentDroit);
            switch(orientation){
                case 0 :
                    cellGauche=b.getCellAdjacente(a)[1];//Cellule a gauche
                    b.addCell(new Cell(cellGauche.getType(), a.getI()+1, a.getJ(), cellGauche.getOrientation(), a.getBoard()), a.getI()+1, a.getJ());//On rajoute la cellule de gauche a droite du generateur
                    break;
                case 90 : 
                    cellGauche=b.getCellAdjacente(a)[2];//Cellule en haut
                    b.addCell(new Cell(cellGauche.getType(), a.getI(), a.getJ()+1, cellGauche.getOrientation(), a.getBoard()), a.getI(), a.getJ()+1);//On rajoute la cellule du haut en bas du generateur
                    break;
                case 180 : 
                    cellGauche=b.getCellAdjacente(a)[0];//Cellule a droite
                    b.addCell(new Cell(cellGauche.getType(), a.getI()-1, a.getJ(), cellGauche.getOrientation(), a.getBoard()), a.getI()-1, a.getJ());//On rajoute la cellule de droite a gauche du generateur
                    break;
                case 270 : 
                    cellGauche=b.getCellAdjacente(a)[3];//Cellule en bas
                    b.addCell(new Cell(cellGauche.getType(), a.getI(), a.getJ()-1, cellGauche.getOrientation(), a.getBoard()), a.getI(), a.getJ()-1);//On rajoute la cellule du bas en haut du generateur
                    break;
            }
        }
    }
    public void executerToutesLesActions() {
        // Création d'un snapshot des cellules présentes au début du cycle
        List<Cell> initialCells = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Cell c = board[x][y];
                if (c != null) {
                    initialCells.add(c);
                }
            }
        }
    
        // Exécuter l'action de chaque cellule du snapshot une seule fois
        for (Cell c : initialCells) {
            if (c != null && c.getBoard() == this) {
                c.executerAction();
            }
        }
    }
    
    
    
}


