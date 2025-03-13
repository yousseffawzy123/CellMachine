package model;

public class Cell {
    private CellType type;
    private int x, y;
    private int orientation;
    private Grid grid;


    public Cell(CellType type, int x, int y, int orientation, Grid grid) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.orientation = orientation;
        this.grid = grid;
    }

    //getters&setters
    public CellType getType() { return type; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getOrientation() { return orientation; }
    public Grid getBoard(){
        return grid;
    }

    public void move(int dx, int dy){
        int newX = x + dx ;
        int newY = y + dy ;
        if(grid.isValidPosition(newX,newY) && grid.getCell(newX,newY) == null ){
            grid.moveCell(x, y, newX, newY);
            this.x = newX;
            this.y = newY;
            
        }
    }

    public boolean isValidPosition(int x , int y ){
        return grid.isValidPosition(x, y);
    }

    public Cell getCell(int x , int y ){
        return grid.getCell(x, y);
    }


    public void rotate(int angle ) { 
        orientation = (orientation + angle) % 360; 
    }

    //check si une cellule peut etre déplacée
    public boolean isMovable() {
        return type == CellType.MOVE || type == CellType.PUSH || type == CellType.SLIDE;
    }

    public void setX(int x) {
        this.x = x;
    }
    
    public void setY(int y) {
        this.y = y;
    }
    
}
