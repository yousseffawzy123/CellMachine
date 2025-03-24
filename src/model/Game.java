package model;

public class Game {
    private Grid grid;

    public Game(int width, int height) {
        grid = new Grid(width, height);
    }

    public void startExecutionPhase() {
        //boucle principale du jeu
        while (!isGameOver()) {
            executeCycle();
        }
    }

    private void executeCycle() {
        grid.processSpinners(); //appliquer les rotations des spinners
        grid.processMovements(Axes.HORIZONTAL);  //gestion des déplacements horizontaux
        grid.processMovements(Axes.VERTICAL);  //gestion des déplacements verticaux
    }

    private boolean isGameOver() {
        //check si toutes les cellules ENEMY sont détruites
        return false;  //À implémenter
    }

    public static void main(String[] args) {
        Game game = new Game(10, 10);  // Create a 10x10 grid
        game.startExecutionPhase();     // Start the game logic simulation phase
        System.out.println("Simulation Phase Started");
    }
    
}
