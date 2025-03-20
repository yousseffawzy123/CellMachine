package model;

public enum CellType {
    ENEMY,        //cellule ennemie (doit être détruite)
    TRASH,        //cellule qui supprime d'autres cellules
    WALL,         //mur, immobile
    DIRECTIONAL,  //déplaçable vers la droite uniquement
    SLIDE,        //déplaçable horizontalement uniquement
    PUSH,         //déplaçable dans toutes les directions
    MOVE,         //cellule mobile (se déplace seule)
    SPINNER_DIRECT,  //fait tourner d'autres cellules dans un sens
    SPINNER_INDIRECT, //fait tourner dans l'autre sens
    GENERATOR     //génère une nouvelle cellule à côté d'elle
}
