package model;

public enum CellType {
    ENEMY {
        @Override
        public void action(Cell a) {
            Cell[] t = a.getBoard().getCellAdjacente(a);
            for (Cell cell : t) {
                if (cell != null && (cell.getType() == CellType.PUSH_RIGHT || cell.getType() == CellType.MOVE)) {  
                    a.getBoard().removeCell(a.getX(), a.getY()); // Ennemi ne meurt que s'il est touché
                    System.out.println("❌ Ennemi éliminé à (" + a.getX() + ", " + a.getY() + ")");
                    break;
                }
            }
        }
    },

    TRASH {
        @Override
        public void action(Cell a) {
            Cell[] t = a.getBoard().getCellAdjacente(a);
            for (Cell cell : t) {
                if (cell != null && cell.getType() != null) {
                    a.getBoard().removeCell(cell.getX(), cell.getY());
                }
            }
        }
    },

    WALL {
        @Override
        public void action(Cell a) {}
    },

    DIRECTIONAL {
        @Override
        public void action(Cell a) {
            a.move(1, 0);
        }
    },

    SLIDE {
        @Override
        public void action(Cell a) {
            a.move(1, 0);
            a.move(-1, 0);
        }
    },

    PUSH {
        @Override
        public void action(Cell a) {
        }
    },

    PUSH_LEFT {
        @Override
        public void action(Cell a) {
            a.move(-1, 0); // Se déplace vers la gauche
        }
    },
    
    PUSH_RIGHT {
        @Override
        public void action(Cell a) {
            // Obtenir toutes les cellules adjacentes
            Cell[] t = a.getBoard().getCellAdjacente(a);
    
            for (Cell cell : t) {
                if (cell != null && cell.getType() == CellType.MOVE) {
                    // Obtenir la direction du mouvement (dx, dy)
                    int dx = a.getX() - cell.getX();
                    int dy = a.getY() - cell.getY();
    
                    // Tenter de bouger dans la même direction que la cellule MOVE
                    a.move(dx, dy);
                    System.out.println(" PUSH déplacé par MOVE à (" + a.getX() + ", " + a.getY() + ")");
                    break; // Ne bouge qu'une seule fois par cycle
                }
            }
        }
    },

    MOVE {
        @Override
        public void action(Cell a) {
            a.move(1, 0);
        }
    },

    SPINNER_DIRECT {
        @Override
        public void action(Cell a) {
            // Obtenir toutes les cellules adjacentes
            Cell[] t = a.getBoard().getCellAdjacente(a);
            for (Cell cell : t) {
                if (cell != null) {
                    // Faire pivoter la cellule voisine de 90 degrés dans le sens des aiguilles d'une montre
                    cell.rotate(90);
                    System.out.println("Rotation de la cellule voisine à (" + cell.getX() + ", " + cell.getY() + ") de 90°");
                }
            }
        }
    },
    
    SPINNER_INDIRECT {
        @Override
        public void action(Cell a) {
            // Obtenir toutes les cellules adjacentes
            Cell[] t = a.getBoard().getCellAdjacente(a);
            for (Cell cell : t) {
                if (cell != null) {
                    // Faire pivoter la cellule voisine de 90 degrés dans le sens inverse des aiguilles d'une montre
                    cell.rotate(-90);
                    System.out.println("Rotation indirecte de la cellule voisine à (" + cell.getX() + ", " + cell.getY() + ") de -90°");
                }
            }
        }
    },
    

    GENERATOR {
        @Override
        public void action(Cell a) {
            a.getBoard().generationCell(a);
        }
    };

    public abstract void action(Cell a);
}
