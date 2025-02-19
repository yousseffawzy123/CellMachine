package model;

public class Cell {
    public CellType type;
    private int x, y;
    private int orientation;
    private Grid board;

    public Cell(CellType type, int x, int y, int orientation,Grid board) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.orientation = orientation;
        this.board=board;
    }
    //getters&setters
    public CellType getType() { return type; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getOrientation() { return orientation; }
    public grid getBoard() {return board;}

<<<<<<< HEAD
=======

>>>>>>> bba5cce (ajout du comportement de trash)
    public void rotateDirect() { 
        orientation = (orientation + 90) % 360; 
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
<<<<<<< HEAD
        this.type=null;
=======
        if (board != null) {
            board.removeCell(x,y);
        }
>>>>>>> bba5cce (ajout du comportement de trash)
    }
    
}

