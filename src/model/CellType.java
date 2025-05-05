package model;

public enum CellType {
    ENEMY {
        @Override
        public void action(Cell a) {
            // Vérifie les cellules adjacentes
            Cell[] t = a.getBoard().getCellAdjacente(a);
            for (Cell cell : t) {
<<<<<<<<< Temporary merge branch 1
                if (cell != null && (cell.getType() == CellType.PUSH || cell.getType() == CellType.MOVE)) {  
                    a.getBoard().removeCell(a.getI(), a.getJ()); // Ennemi ne meurt que s'il est touché
=========
                if (cell != null && (cell.getType() == CellType.PUSH_RIGHT || cell.getType() == CellType.PUSH_LEFT || cell.getType() == CellType.MOVE)) {
                    // Supprime l'ennemi s'il est touché par PUSH_RIGHT, PUSH_LEFT ou MOVE
                    a.getBoard().removeCell(a.getI(), a.getJ());
>>>>>>>>> Temporary merge branch 2
                    System.out.println("❌ Ennemi éliminé à (" + a.getI() + ", " + a.getJ() + ")");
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
                    a.getBoard().removeCell(cell.getI(), cell.getJ());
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
                    int dx = a.getI() - cell.getI();
                    int dy = a.getJ() - cell.getJ();
    
                    // Tenter de bouger dans la même direction que la cellule MOVE
                    a.move(dx, dy);
                    System.out.println(" PUSH déplacé par MOVE à (" + a.getI() + ", " + a.getJ() + ")");
                    break; // Ne bouge qu'une seule fois par cycle
                }
            }
        }
    },

    MOVE {
        @Override
        public void action(Cell a) {
            int dx = 0;
            int dy = 0;
            switch (a.getOrientation()) {
                case 0 -> dx = 1; //vers la droite
                case 90 -> dy = 1; //vers le bas
                case 180 -> dx = -1; //vers la gauche
                case 270 -> dy = -1; //vers le haut
            }
            int targetX = a.getI() + dx;
            int targetY = a.getJ() + dy;

            Grid grid = a.getBoard();
            if (grid.isValidPosition(targetX, targetY)) {
                Cell devant = grid.getCell(targetX, targetY);
                if (devant != null && devant.getType() == CellType.PUSH_RIGHT) {
                    devant.move(dx, dy); //pour pousser le push_right si il est devant
                }
            }
            a.move(dx, dy);
        }
    },


    SPINNER_DIRECT {
        @Override
        public void action(Cell a) {
            // Obtenir toutes les cellules adjacentes
            Cell[] adjacent = a.getBoard().getCellAdjacente(a);
            for (Cell cell : adjacent) {
                if (cell != null && cell.isMovable()) {
                    // Faire pivoter la cellule voisine de 90 degrés
                    cell.rotate(90);
                    System.out.println("Rotation de la cellule voisine à (" + cell.getI() + ", " + cell.getJ() + ") de 90°");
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
                    System.out.println("Rotation indirecte de la cellule voisine à (" + cell.getI() + ", " + cell.getJ() + ") de -90°");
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

