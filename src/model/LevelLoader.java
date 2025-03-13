package model;

import javax.swing.SwingUtilities;

public class LevelLoader {
    public static void main(String[] args) {
        System.out.println("Démarrage de LevelLoader...");
        
        SwingUtilities.invokeLater(() -> {
            try {
                CellMachineUI ui = new CellMachineUI();

                // Ajout de cellules de test
                Grid grid = ui.getGrid(); // Assure-toi d'ajouter un getter pour la grille dans CellMachineUI
                grid.addCell(new Cell(CellType.PUSH_LEFT, 2, 3, 0, grid), 2, 3);
                grid.addCell(new Cell(CellType.PUSH_RIGHT, 5, 5, 0, grid), 5, 5);
                grid.addCell(new Cell(CellType.SPINNER_DIRECT, 7, 2, 0, grid), 7, 2);
                grid.addCell(new Cell(CellType.SPINNER_INDIRECT, 4, 6, 0, grid), 4, 6);

                ui.repaint(); // Redessiner la fenêtre après ajout des cellules
                ui.setVisible(true);
                
                System.out.println("UI lancée avec succès !");
            } catch (Exception e) {
                System.err.println("Erreur lors du chargement de l'UI : " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}
