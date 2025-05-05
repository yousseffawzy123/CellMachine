package controller;

import model.Grid;

public class ExecutionManager {
    private final Grid grid;
    public ExecutionManager(Grid grid) {
        this.grid = grid;
    }

    public void stepAll() {
        // Appel unique à votre méthode qui fait déjà les 4 phases
        grid.executerToutesLesActions();
    }
}