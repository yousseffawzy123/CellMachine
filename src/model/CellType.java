package model;

public enum CellType {
    ENEMY {
        @Override
        public void action(Cell a) {
            // Vérifie les cellules adjacentes
            Cell[] t = a.getBoard().getCellAdjacente(a);
            for (Cell cell : t) {
                if (cell != null && (cell.getType() == CellType.PUSH_RIGHT || cell.getType() == CellType.PUSH_LEFT || cell.getType() == CellType.MOVE)) {
                    // Supprime l'ennemi s'il est touché par PUSH_RIGHT, PUSH_LEFT ou MOVE
                    a.getBoard().removeCell(a.getI(), a.getJ());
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
            // Calculer la nouvelle position
            int newI = a.getI() + 1; // Déplacement vers le bas
            int newJ = a.getJ(); // Même colonne
    
            // Vérifier si la position cible est valide
            if (a.getBoard().isValidPosition(newI, newJ)) {
                Cell targetCell = a.getBoard().getCell(newI, newJ);
    
                // Log pour vérifier la cellule cible
                System.out.println("MOVE agit à (" + a.getI() + ", " + a.getJ() + ")");
                System.out.println("Cible à (" + newI + ", " + newJ + ") : " + (targetCell != null ? targetCell.getType() : "vide"));
    
                // Si la cellule cible est une cellule ennemie, la supprimer
                if (targetCell != null && targetCell.getType() == CellType.ENEMY) {
                    a.getBoard().removeCell(newI, newJ);
                    System.out.println("Cellule ennemie supprimée par MOVE à (" + newI + ", " + newJ + ")");
                }
    
                // Si la cellule cible est vide, déplacer la cellule MOVE
                if (targetCell == null) {
                    a.move(1, 0);
                    System.out.println("MOVE déplacé à (" + a.getI() + ", " + a.getJ() + ")");
                }
            }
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
