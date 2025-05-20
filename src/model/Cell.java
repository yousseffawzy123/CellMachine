package model;

public class Cell {
    private CellType type;
    private int i, j;
    private int orientation;
    private Grid grid;
    private Boolean justGenerated = false;


    public Cell(CellType type, int i, int j, int orientation, Grid grid) {
        this.type = type;
        this.i = i;
        this.j = j;
        this.orientation = orientation;
        this.grid = grid;
    }
    //getters&setters
    public CellType getType() { return type; }
    public int getI() { return i; }
    public int getJ() { return j; }
    public void setI(int newI){
        this.i = newI;
    }
    public void setJ(int newJ){
        this.j = newJ;
    }
    public int getOrientation() { return orientation; }
    public Grid getBoard(){
        return grid;
    }

    public boolean isJustGenerated(){
        return justGenerated;
    }

    public void setJustGenerated(boolean val){
        this.justGenerated=val;

    }

    public void move(int dx, int dy) {
        int newX = i + dx;
        int newY = j + dy;
    
        if (grid.isValidPosition(newX, newY)) {
            Cell targetCell = grid.getCell(newX, newY);
    
            // Si la cellule cible est un ennemi, supprimez-la
            if (targetCell != null && targetCell.getType() == CellType.ENEMY) {
                grid.removeCell(newX, newY);
                System.out.println("❌ Ennemi éliminé par " + this.getType() + " à (" + newX + ", " + newY + ")");
            }
    
            // Déplacer la cellule si la case est vide ou si elle contenait un ennemi
            if (targetCell == null || targetCell.getType() == CellType.ENEMY) {
                grid.moveCell(i, j, newX, newY);
                this.i = newX;
                this.j = newY;
            }
        }
    }

    public boolean isValidPosition(int i , int j ){
        return grid.isValidPosition(i, j);
    }

    public Cell getCell(int i , int j ){
        return grid.getCell(i, j);
    }


    public void rotate(int angle ) { 
        orientation = (orientation + angle) % 360; 
        System.out.println("Nouvelle orientation de la cellule à (" + this.i + ", " + this.j + ") : " + this.orientation + "°");
    }

    public void rotateIndirect() {
        orientation = (orientation - 90) % 360;
    }

    //check si une cellule peut etre déplacée
    public boolean isMovable() {
        return type == CellType.MOVE || type == CellType.PUSH || type == CellType.PUSH
        || type == CellType.SLIDE || type == CellType.DIRECTIONAL || type == CellType.GENERATOR 
        || type == CellType.SPINNER_DIRECT;
    }
    
    //Executer l'action d'une cellule
    public void executerAction() {
        System.out.println("Exécution de l'action pour la cellule à (" + i + ", " + j + ")");
        if (type != null) {
            type.action(this);
        } else {
            System.out.println("Aucune action définie pour ce type de cellule.");
        }
    }
    
    public void supprimer() {
        System.out.println("Suppression de la cellule de type " + type + " à (" + i + ", " + j + ")");
        this.type = null;
    }
    
}



