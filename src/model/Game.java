package model;

public class Game {
    private Grid grid;
    private boolean gameOver; 
    private Runnable onUpdateCallback;

public void setOnUpdateCallback(Runnable callback) {
    this.onUpdateCallback = callback;
}
 // Indicateur de fin de jeu

    // Constructeur du jeu qui prend la largeur et la hauteur de la grille
    public Game(int width, int height) {
        grid = new Grid(width, height);
        this.gameOver = false;  // Le jeu commence avec l'état non terminé
    }
    public Grid getGrid() {
        return this.grid;
    }
    

    // Méthode pour commencer la phase d'exécution du jeu
    public void startExecutionPhase() {
        //boucle principale du jeu
        while (!isGameOver()) {
            executeCycle();
        }
    }

    private void executeCycle() {
        grid.processSpinners();
        grid.processMovements(Axes.HORIZONTAL);
        grid.processMovements(Axes.VERTICAL);
    
        // Notifier l'interface pour qu’elle se mette à jour
        if (onUpdateCallback != null) {
            onUpdateCallback.run();
        }
    
        if (isGameOver()) {
            System.out.println("🎉 Le jeu est terminé !");
            gameOver = true;
        }
    }
    

    // Méthode pour vérifier si le jeu est terminé
    private boolean isGameOver() {
        for (int i = 0; i < grid.getWidth(); i++) {
            for (int j = 0; j < grid.getHeight(); j++) {
                Cell c = grid.getCell(i, j);
                if (c != null && c.getType() == CellType.ENEMY) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void main(String[] args) {
        Game game = new Game(10, 10);  // Créer un jeu avec une grille de 10x10
        game.startExecutionPhase();  // Démarrer l'exécution du jeu
        System.out.println("Simulation Phase Started");
    }
}
