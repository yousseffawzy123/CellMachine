package model;

public enum CellType {
    ENEMY {
        public void action(Cell a){
<<<<<<< HEAD
            Cell[] t=board.getCellAdjacente(a);
=======
            Cell[] t=a.getBoard().getCellAdjacente(a);
>>>>>>> bba5cce (ajout du comportement de trash)
            for(int i=0;i<t.length;i++){
                if (t[i].type!=null){
                    a.supprimer();
                }
            }
        }
    },        //cellule ennemie (doit être détruite)
    TRASH {
        @Override
<<<<<<< HEAD
        public void action(Cell a){}
=======
        public void action(Cell a){
            cell[] t = a.getBoard().getCellAdjacente(a);
            for (int i =0;i<t.length;i++){
                if(t[i]!= null && t[i].getType() !=null){
                    a.board.removeCell(t[i].getX(),t[i].getY());
                }
            } 
        }
>>>>>>> bba5cce (ajout du comportement de trash)
    },        //cellule qui supprime d'autres cellules
    WALL{
        @Override
        public void action(Cell a){}
    },         //mur, immobile
    DIRECTIONAL{
        @Override
        public void action(Cell a){}
    },  //déplaçable vers la droite uniquement
    SLIDE {
        @Override
        public void action(Cell a){}
    },        //déplaçable horizontalement uniquement
    PUSH {
        @Override
        public void action(Cell a){}

    },         //déplaçable dans toutes les directions
    MOVE {
        @Override
        public void action(Cell a){}

    },       //cellule mobile (se déplace seule)
    SPINNER_DIRECT {
        @Override
        public void action(Cell a){
<<<<<<< HEAD
            Cell[] t = board.getCellAdjacente(a);
=======
            Cell[] t = a.getBoard().getCellAdjacente(a);
>>>>>>> bba5cce (ajout du comportement de trash)
            for(int i=0;i<t.length;i++){
                t[i].rotateDirect();
            }
        }
    }, //fait tourner d'autres cellules dans un sens
        
    SPINNER_INDIRECT {
        @Override
        public void action(Cell a){
<<<<<<< HEAD
            Cell[] t = board.getCellAdjacente(a);
=======
            Cell[] t =a.getBoard().getCellAdjacente(a);
>>>>>>> bba5cce (ajout du comportement de trash)
            for (int i=0;i<t.length;i++){
                t[i].rotateIndirect();
            }
        }
    }, //fait tourner dans l'autre sens
    GENERATOR {
        @Override
        public void action(Cell a){}
    };    //génère une nouvelle cellule à côté d'elle

    public abstract void action(Cell a);
}
