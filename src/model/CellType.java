package model;

/**
 * Chaque enum définit l'action exécutée par la cellule au cycle.
 */
public enum CellType {

    ENEMY {
        @Override
        public void action(Cell a) {
            // Si un MOVE ou un PUSH est arrivé sur la même case, l'ennemi meurt
            Cell cell = a.getBoard().getCell(a.getI(), a.getJ());
            if (cell != null &&
               (cell.getType() == CellType.PUSH || cell.getType() == CellType.MOVE)) {
                a.getBoard().removeCell(a.getI(), a.getJ());
                System.out.println("❌ Ennemi éliminé par " 
                    + cell.getType() 
                    + " à (" + a.getI() + ", " + a.getJ() + ")");
            }
        }
    },

    TRASH {
        @Override
        public void action(Cell a) {
            // Supprime toutes les cellules adjacentes
            Cell[] voisins = a.getBoard().getCellAdjacente(a);
            for (Cell c : voisins) {
                if (c != null) {
                    a.getBoard().removeCell(c.getI(), c.getJ());
                }
            }
        }
    },

    WALL {
        @Override
        public void action(Cell a) {
            // Ne fait rien (bloc immobile)
        }
    },

    DIRECTIONAL {
        @Override
        public void action(Cell a) {
            // Pousse vers la droite
            a.move(1, 0);
        }
    },

    SLIDE {
        @Override
        public void action(Cell a) {
            // Pousse horizontalement (droite puis gauche)
            a.move(1, 0);
            a.move(-1, 0);
        }
    },

    PUSH {
        @Override
        public void action(Cell a) {
            // Ne fait rien de lui-même : c'est MOVE qui le poussera
        }
    },

    MOVE {
        @Override
        public void action(Cell a) {
            int dx = 0, dy = 0;
            switch (a.getOrientation()) {
                case   0 -> dx =  1;  // droite
                case  90 -> dy =  1;  // bas
                case 180 -> dx = -1;  // gauche
                case 270 -> dy = -1;  // haut
            }
            Grid grid = a.getBoard();
            int tx = a.getI() + dx, ty = a.getJ() + dy;

            // Si on pousse un PUSH devant, on le décale aussi
            if (grid.isValidPosition(tx, ty)) {
                Cell devant = grid.getCell(tx, ty);
                if (devant != null && devant.getType() == CellType.PUSH) {
                    devant.move(dx, dy);
                }
            }
            // Puis on déplace la MOVE
            a.move(dx, dy);
        }
    },

    SPINNER_DIRECT {
        @Override
        public void action(Cell a) {
            // Tourne chaque cellule adjacente de +90°
            for (Cell c : a.getBoard().getCellAdjacente(a)) {
                if (c != null && c.isMovable()) {
                    c.rotate(90);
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
            // Délègue au générateur de la grille
            a.getBoard().generationCell(a);
        }
    };

    /**
     * Action à exécuter pour cette cellule lors d'un cycle.
     */
    public abstract void action(Cell a);
}

