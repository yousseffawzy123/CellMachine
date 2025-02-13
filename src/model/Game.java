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
        //À implémentater (des règles : déplacement, rotation, destruction, ect..)
    }

    private boolean isGameOver() {
        //check si toutes les cellules ENEMY sont détruites
        return false;  //À implémenter
    }
}
