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
        int i = cell.getI();
        int j = cell.getJ();
        return i >= ZoneJoueurXdebut && i <= ZoneJoueurXfin && j >= ZoneJoueurYdebut && j <= ZoneJoueurYfin;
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

    public void removeCell(int i , int j ){
        if(isValidPosition(i,j)){
            board[i][j] = null;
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
            board[newI][newJ] = board[i][j];
            board[i][j] = null;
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
                int i = fixed + axis.di() * variable;
                int j = fixed + axis.dj() * variable;
    
                if (board[i][j] != null && board[i][j].isMovable()) {
                    segment.add(board[i][j]);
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
        int x;
        for (x = 0; x < weights.length; x++) {
            if (weights[x] < 0) break;
        }
    
        if (x < weights.length) {  // Déplacement vers la gauche ou le haut
            for (int y = 0; y <= x; y++) {
                int variable = positions.get(y);
                int newVar = variable - 1;
    
                int i = fixed + axis.di() * newVar;
                int j = fixed + axis.dj() * newVar;
    
                if (isValidPosition(i, j) && board[i][j] == null) {
                    board[i][j] = board[fixed + axis.di() * variable][fixed + axis.dj() * variable];
                    board[fixed + axis.di() * variable][fixed + axis.dj() * variable] = null;
                }
            }
            return;
        }
    
        // (Cas c) Trouver le plus grand préfixe de poids nul
        int lastZeroIndex = -1;
        for (x = 0; x < weights.length; x++) {
            if (weights[x] == 0) lastZeroIndex = x;
        }
    
        if (lastZeroIndex == weights.length - 1) return; // (Cas b) Rien ne bouge
    
        // Déplacement vers la droite ou le bas
        for (int y = lastZeroIndex + 1; y < weights.length; y++) {
            int variable = positions.get(y);
            int newVar = variable + 1;
    
            int i = fixed + axis.di() * newVar;
            int j = fixed + axis.dj() * newVar;
    
            if (isValidPosition(i, j) && board[i][j] == null) {
                board[i][j] = board[fixed + axis.di() * variable][fixed + axis.dj() * variable];
                board[fixed + axis.di() * variable][fixed + axis.dj() * variable] = null;
            }
        }
    }

    //l'algorithme de Spinner 
    public void processSpinners() {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[0].length; j++) {
                Cell cell = board[i][j];
                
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
    for (int x = 0; x < width; x++) {
        for (int y = 0; y < height; y++) {
            Cell cell = getCell(x, y);
            if (cell != null) {
                // Appeler l'action selon le type de cellule
                cell.executerAction();  
            }
        }
    }
}

    
    
    
}
