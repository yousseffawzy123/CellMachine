package model;

public class Cell {
    public CellType type;
    private int i, j;
    private int orientation;
    private Grid grid;


    public Cell(CellType type, int i, int j, int orientation, Grid grid) {
        this.type = type;
        this.i = i;
        this.j = j;
        this.orientation = orientation;
        this.grid = grid;
    }
    //getters&setters
    public CellType getType() { return type; }
    public int getX() { return i; }
    public int getY() { return j; }
    public int getOrientation() { return orientation; }
    public Grid getBoard(){
        return grid;
    }

    public void move(int di, int dj){
        int newI = i + di ;
        int newJ = j + dj ;
        if(grid.isValidPosition(newI,newJ) && grid.getCell(newI,newJ) == null ){
            grid.moveCell(i, j, newI, newJ);
            this.i = newI;
            this.j = newJ;
            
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
    }

    public void rotateIndirect() {
        orientation = (orientation - 90) % 360;
    }

    //check si une cellule peut etre déplacée
    public boolean isMovable() {
        return type == CellType.MOVE || type == CellType.PUSH || type == CellType.SLIDE;
    }
    //Executer l'action d'une cellule
    public void executerAction(){
        type.action(this);
    }
    //supprimer une cellule
    public void supprimer(){
        this.type=null;
    }
    
}
