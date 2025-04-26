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
        while (!gameOver) {
            executeCycle();  // Exécuter un cycle
            grid.display();  // Afficher la grille après chaque cycle (optionnel)
        }
        System.out.println("🎉 Tous les ennemis ont été éliminés ou le joueur a atteint la fin de la grille !");
    }

    // Méthode pour exécuter un cycle de jeu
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
        boolean enemiesRemaining = false;
        boolean playerReachedEnd = false;

        // Vérifier s'il reste des ennemis dans la grille
        for (int i = 0; i < grid.getWidth(); i++) {
            for (int j = 0; j < grid.getHeight(); j++) {
                Cell cell = grid.getCell(i, j);
                if (cell != null && cell.getType() == CellType.ENEMY) {
                    enemiesRemaining = true;  // Il reste des ennemis
                    break;
                }
            }
            if (enemiesRemaining) break;  // Sortir de la boucle si un ennemi est trouvé
        }

        // Vérifier si le joueur a atteint la fin de la grille
        for (int x = grid.ZoneJoueurXdebut; x <= grid.ZoneJoueurXfin; x++) {
            for (int y = grid.ZoneJoueurYdebut; y <= grid.ZoneJoueurYfin; y++) {
                if (grid.getCell(x, y) != null && grid.getCell(x, y).getType() == CellType.PUSH_RIGHT) {
                    playerReachedEnd = true;  // Le joueur a atteint la fin
                    break;
                }
            }
            if (playerReachedEnd) break;  // Sortir de la boucle si le joueur a atteint la fin
        }

        // Si tous les ennemis sont éliminés ou si le joueur a atteint la fin, le jeu est terminé
        if (!enemiesRemaining || playerReachedEnd) {
            return true;  // Le jeu est terminé
        }

        // Sinon, le jeu continue
        return false;
    }

    public static void main(String[] args) {
        Game game = new Game(10, 10);  // Créer un jeu avec une grille de 10x10
        game.startExecutionPhase();  // Démarrer l'exécution du jeu
        System.out.println("Simulation Phase Started");
    }
}
