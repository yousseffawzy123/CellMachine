package model;

import javax.swing.SwingUtilities;

public class LevelLoader {
    public static void loadLevel(int levelNumber) {  // Changed from main to loadLevel(int)
        System.out.println("Chargement du Niveau " + levelNumber + "...");
        
        SwingUtilities.invokeLater(() -> {
            try {
                CellMachineUI ui = new CellMachineUI();
                Grid grid = ui.getGrid();
                if (levelNumber == 1 || levelNumber == 2) {
                    grid.addCell(new Cell(CellType.PUSH_RIGHT, 5, 5, 0, grid), 2, 5);
                    grid.addCell(new Cell(CellType.SPINNER_DIRECT, 7, 2, 0, grid), 7, 2);
                    grid.addCell(new Cell(CellType.MOVE, 2, 4, 0, grid), 2, 4);
                } else if(levelNumber == 3 || levelNumber == 4 || levelNumber == 5) {
                    grid.addCell(new Cell(CellType.PUSH_RIGHT, 3, 5, 0, grid), 3, 5);
                    grid.addCell(new Cell(CellType.SPINNER_DIRECT, 9, 2, 0, grid), 8, 2);
                    grid.addCell(new Cell(CellType.MOVE, 1, 4, 0, grid), 1, 4);
                }

                ui.repaint();
                ui.setVisible(true);
                ui.startGame();
                
                System.out.println("Niveau " + levelNumber + " chargé avec succès !");
            } catch (Exception e) {
                System.err.println("Erreur lors du chargement du niveau : " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
