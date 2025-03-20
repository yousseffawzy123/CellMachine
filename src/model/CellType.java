package model;

public enum CellType {
    ENEMY {
        @Override
        public void action(Cell a) {
            Cell[] t = a.getBoard().getCellAdjacente(a);
            for (Cell cell : t) {
                if (cell != null && cell.getType() != null) {
                    a.getBoard().removeCell(a.getX(), a.getY());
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
            a.move(1, 0); // Se déplace vers la droite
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
            Cell[] t = a.getBoard().getCellAdjacente(a);
            for (Cell cell : t) {
                if (cell != null) {
                    cell.rotate(90);
                }
            }
        }
    },

    SPINNER_INDIRECT {
        @Override
        public void action(Cell a) {
            Cell[] t = a.getBoard().getCellAdjacente(a);
            for (Cell cell : t) {
                if (cell != null) {
                    cell.rotate(-90);
                }
            }
        }
    },

    GENERATOR {
        @Override
        public void action(Cell a) {
            //récupère la cellule situé à gauche (x-1 )
            Cell leftCell = a.getBoard().getCell(a.getX() - 1, a.getY());
            // vérifie si une cellule est présente à gauche 
            if (leftCell != null) {
                int newX = a.getX() + 1; //position ou générer la nouvelle cellule 
                // vérifier que l'emplacement à droite est vide et dans les limites
                if (a.getBoard().isValidPosition(newX, a.getY()) && a.getBoard().getCell(newX, a.getY()) == null) {
                    // ajouter une copie de la cellule de gauche à droite
                    a.getBoard().addCell(new Cell(leftCell.getType(), newX, a.getY(), leftCell.getOrientation(), a.getBoard()), newX, a.getY());
                }
            }
        }
    };

    public abstract void action(Cell a);
}
