Rapport 20/02/2025 : 
Léo : commence la méthode CellAdjacente() et il a fait les comportements des cellules Spinner Direct ,Indirect et les ennemis 
Said : fait les comportements des cellules Generator et  Slide
Youssef : fait les comportements des cellules Trash et amélioration de la méthode CellAdjacente() et RemoveCell().
Sofiene : fait les comportements des cellules Move et Directionel 
Mohamed : fait les comportements de cellule Push.
 


Rapport 06/03/2025 : 

Améliorer la gestion des déplacements des cellules Pushers (<, >) : 

1) Ajout de nouvelles Cellules dans CellType.java : 
Création des types PUSH_LEFT (<) et PUSH_RIGHT (>) pour représenter les pushers directionnels.
2) Implémentation de l’algorithme de déplacement des pushers :
- Analyse des segments de cellules horizontales et verticales (groupes de cellules pouvant se déplacer ensemble).
- Calcul des poids des segments (différence entre le nombre de pushers < et >).
- Détermination des déplacements en fonction des règles suivantes :
    Un préfixe négatif se déplace vers la gauche.
    Un segment avec un poids total nul reste immobile.
    Un suffixe après un préfixe de poids nul se déplace vers la droite.
3) Mise en place des fonctions dans Grid.java

    - computeWeights() : Calcule les poids d’un segment de cellules.
    - processHorizontalMovements() : Applique l’algorithme de déplacement horizontal.
    - moveHorizontalSegment() : Déplace les cellules selon les règles définies.
    - processVerticalMovements() : Applique l’algorithme pour le déplacement vertical.
    - moveVerticalSegment() : Déplace les cellules verticalement.


Rapport 13/03/2025 : 

1) Said : - Ajout de l'enum Axes + mise à jour Grid 
        - Implémentation de l'algorithme Spinner
2) Youssef + Sofienne + Mohamed : - On a commencé l'implémentation graphique
                                  - Déplacement des cellules sur le Grid 
        
Rapport 05/05/2025
1 Youssef :fixer le boutton go et le bien placer;
2 Said :editteur des niveaux et faire apparaitre un message gagne
3 Sofiane: fixer les bug des ennemy 
4 Mohamad : fixer les spinner et les pushers
5 Leo : les cellules generateur 