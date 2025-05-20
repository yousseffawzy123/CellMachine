package model;

public enum Axes {
    HORIZONTAL(0, 1),
    VERTICAL(1, 0);

    private static final int[] di = {0, 1}; //variation de x (ligne) selon l'axe
    private static final int[] dj = {1, 0}; //variation de y (colonne) selon l'axe

    private final int index; //permet de récupérer les valeurs dans les tableaux

    Axes(int index, int dummy) {
        this.index = this.ordinal(); // `ordinal()` retourne 0 pour HORIZONTAL et 1 pour VERTICAL
    }

    public int di() {
        return di[this.index]; //retourne le déplacement en x selon l'axe
    }

    public int dj() {
        return dj[this.index]; //retourne le déplacement en y selon l'axe
    }
}

