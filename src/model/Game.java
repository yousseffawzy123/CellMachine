package model;

public class Game {
    private Grid grid;

    public Game(int width, int height) {
        grid = new Grid(width, height);
    }

    public void startExecutionPhase() {
        while (!isGameOver()) {
            executeCycle();
            try {
                Thread.sleep(1000); // Pour ralentir un peu la boucle
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("🎉 Victoire ! Tous les ennemis ont été détruits.");
        javax.swing.SwingUtilities.invokeLater(() ->
            javax.swing.JOptionPane.showMessageDialog(null, "🎉 Victoire ! Tous les ennemis ont été détruits !")
        );
    }

    private void executeCycle() {
        grid.processSpinners(); //appliquer les rotations des spinners
        grid.processMovements(Axes.HORIZONTAL);  //gestion des déplacements horizontaux
        grid.processMovements(Axes.VERTICAL);  //gestion des déplacements verticaux
    }

    private boolean isGameOver() {
        for (int i = 0; i < grid.getWidth(); i++) {
            for (int j = 0; j < grid.getHeight(); j++) {
                Cell cell = grid.getCell(i, j);
                if (cell != null && cell.getType() == CellType.ENEMY) {
                    return false;  // Un ennemi est encore présent
                }
            }
        }
        return true;  // Plus aucun ennemi → partie terminée
    }

    public static void main(String[] args) {
        Game game = new Game(10, 10);  
        game.startExecutionPhase();
        System.out.println("Simulation Phase Started");
    }
    
}

