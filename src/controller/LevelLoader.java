package controller;

import view.CellMachineUI;
import model.Grid;
import model.Cell;
import model.CellType;

import javax.swing.JOptionPane;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Contrôleur de chargement de niveaux depuis des fichiers .txt
 */
public class LevelLoader {

    /**
     * Lit un fichier texte au format :
     *   GRID w h
     *   ZONE xMin xMax yMin yMax
     *   CELL TYPE i j orientation
     * et renvoie la Grid correspondante.
     */
    public static Grid loadGridFromFile(String filePath) throws IOException {
        Grid grid = null;
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] t = line.split("\\s+");
                switch (t[0]) {
                    case "GRID" -> {
                        int w = Integer.parseInt(t[1]);
                        int h = Integer.parseInt(t[2]);
                        grid = new Grid(w, h);
                    }
                    case "ZONE" -> {
                        if (grid == null) 
                            throw new IllegalStateException("ZONE avant GRID dans " + filePath);
                        int xMin = Integer.parseInt(t[1]);
                        int xMax = Integer.parseInt(t[2]);
                        int yMin = Integer.parseInt(t[3]);
                        int yMax = Integer.parseInt(t[4]);
                        grid.definirZoneJoueur(xMin, xMax, yMin, yMax);
                    }
                    case "CELL" -> {
                        if (grid == null) 
                            throw new IllegalStateException("CELL avant GRID dans " + filePath);
                        // CELL TYPE i j orientation
                        CellType type = CellType.valueOf(t[1]);
                        int i   = Integer.parseInt(t[2]);
                        int j   = Integer.parseInt(t[3]);
                        int ori = Integer.parseInt(t[4]);
                        Cell c = new Cell(type, i, j, ori, grid);
                        grid.addCell(c, i, j);
                    }
                    default -> throw new IllegalArgumentException("Ligne inconnue : " + line);
                }
            }
        }
        if (grid == null) {
            throw new IllegalStateException("Fichier sans déclaration GRID : " + filePath);
        }
        return grid;
    }

    /**
     * Charge et affiche dans l'UI un niveau préexistant .
     */
    public static void loadLevel(CellMachineUI ui, int levelNumber) {
        String path = "levels/level" + levelNumber + ".txt";
        try {
            Grid g = loadGridFromFile(path);
            ui.setGrid(g);
            ui.addPlayButton();
            ui.repaint();
        } catch (IOException | IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(ui,
                "Impossible de charger le niveau " + levelNumber + " :\n" + ex.getMessage(),
                "Erreur de chargement", JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
