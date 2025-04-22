package model;

import javax.swing.SwingUtilities;

public class LevelLoader {

    public static void loadLevel(int levelNumber) {  
        System.out.println("Chargement du Niveau: " + levelNumber);

        SwingUtilities.invokeLater(() -> {
            try {
                CellMachineUI ui = new CellMachineUI();

                switch (levelNumber) {
                    case 1 -> chargerNiveau1(ui);
                    case 2 -> chargerNiveau2(ui);
                    case 3 -> chargerNiveau3(ui);
                    case 4 -> chargerNiveau4(ui);
                    case 5 -> chargerNiveau5(ui);
                    default -> throw new IllegalArgumentException("Niveau inconnu: " + levelNumber);
                }
                ui.addPlayButton();
                ui.repaint();
                ui.setVisible(true);

                System.out.println("Niveau " + levelNumber + " chargé avec succès");
            } catch (Exception e) {
                System.err.println("Erreur lors du chargement du niveau: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // Méthode pour charger le Niveau 1
    private static void chargerNiveau1(CellMachineUI ui) {
        Grid grid = new Grid(10, 10);
        ui.setGrid(grid);
        grid.definirZoneJoueur(0, 4, 0, 9);
        
        grid.addCell(new Cell(CellType.PUSH_RIGHT, 2, 5, 0, grid), 2, 5);
        grid.addCell(new Cell(CellType.SPINNER_DIRECT, 4, 2, 0, grid), 4, 2);
        grid.addCell(new Cell(CellType.MOVE, 2, 2, 0, grid), 2, 2);
        grid.addCell(new Cell(CellType.ENEMY, 7, 4, 0, grid), 7, 4);
    
        // Vérification des cellules ennemies après le chargement
        System.out.println("Vérification des cellules ennemies après le chargement du niveau 1 :");
        for (int i = 0; i < grid.getHeight(); i++) {
            for (int j = 0; j < grid.getWidth(); j++) {
                Cell cell = grid.getCell(i, j);
                if (cell != null && cell.getType() == CellType.ENEMY) {
                    System.out.println("Cellule ennemie détectée à (" + i + ", " + j + ")");
                }
            }
        }
    }

    // Méthode pour charger le Niveau 2
    private static void chargerNiveau2(CellMachineUI ui) {
        Grid grid = new Grid(9, 9);
        ui.setGrid(grid);
        grid.definirZoneJoueur(0, 4, 1, 5);

        grid.addCell(new Cell(CellType.PUSH_RIGHT, 3, 5, 0, grid), 3, 5);
        grid.addCell(new Cell(CellType.SPINNER_DIRECT, 2, 2, 0, grid), 2, 2);
        grid.addCell(new Cell(CellType.MOVE, 1, 5, 0, grid), 1, 5);
        grid.addCell(new Cell(CellType.ENEMY, 7, 7, 0, grid), 7, 7);
    }

    // Méthode pour charger le Niveau 3
    private static void chargerNiveau3(CellMachineUI ui) {
        Grid grid = new Grid(11, 11);
        ui.setGrid(grid);
        grid.definirZoneJoueur(5, 9, 0, 4);

        grid.addCell(new Cell(CellType.PUSH_RIGHT, 7, 4, 0, grid), 7, 4);
        grid.addCell(new Cell(CellType.SPINNER_DIRECT, 7, 3, 0, grid), 7, 3);
        grid.addCell(new Cell(CellType.MOVE, 9, 3, 0, grid), 9, 3);
        grid.addCell(new Cell(CellType.ENEMY, 7, 9, 0, grid), 7, 9);
    }

    // Méthode pour charger le Niveau 4
    private static void chargerNiveau4(CellMachineUI ui) {
        Grid grid = new Grid(8, 8);
        ui.setGrid(grid);
        grid.definirZoneJoueur(1, 4, 1, 5);

        grid.addCell(new Cell(CellType.PUSH_RIGHT, 2, 2, 0, grid), 2, 2);
        grid.addCell(new Cell(CellType.SPINNER_DIRECT, 5, 5, 0, grid), 5, 5);
        grid.addCell(new Cell(CellType.MOVE, 3, 5, 0, grid), 3, 5);
        grid.addCell(new Cell(CellType.ENEMY, 7, 7, 0, grid), 7, 7);
    }

    // Méthode pour charger le Niveau 5
    private static void chargerNiveau5(CellMachineUI ui) {
        Grid grid = new Grid(8, 10);
        ui.setGrid(grid);
        grid.definirZoneJoueur(0, 4, 0, 5);

        grid.addCell(new Cell(CellType.PUSH_RIGHT, 3, 5, 0, grid), 3, 5);
        grid.addCell(new Cell(CellType.SPINNER_DIRECT, 3, 6, 0, grid), 3, 6);
        grid.addCell(new Cell(CellType.MOVE, 3, 4, 0, grid), 3, 4);
        grid.addCell(new Cell(CellType.ENEMY, 7, 7, 0, grid), 7, 7);
    }
    
}


