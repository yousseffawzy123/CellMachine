package model;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class CellMachineUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private Grid grid;
    private Cell selectedCell = null;
    private int originalX, originalY;

    // Map pour stocker les images des cellules
    private Map<CellType, Image> cellImages;

    public CellMachineUI() {
        setTitle("Cell Machine");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        grid = new Grid(10, 10); // Créer la grille

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Charger les images des différentes cellules
        loadCellImages();

        // Menu principal
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        JButton playButton = new JButton("Play");
        JButton quitButton = new JButton("Quit");

        playButton.addActionListener(e -> startGame());
        quitButton.addActionListener(e -> System.exit(0));

        menuPanel.add(playButton);
        menuPanel.add(quitButton);

        // Ajouter le menu au mainPanel
        mainPanel.add(menuPanel, "Menu");

        // Ajouter le panneau de jeu
        JPanel gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGrid(g);  // Dessiner la grille sur ce panneau
            }
        };
        gamePanel.setPreferredSize(new Dimension(800, 600));
        mainPanel.add(gamePanel, "Game");

        // Ajouter le mainPanel à la fenêtre
        add(mainPanel);
        cardLayout.show(mainPanel, "Menu"); // Afficher l'écran du menu au début

        gamePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                int cellX = e.getX() / 50;  // Convert pixel to grid coordinates
                int cellY = e.getY() / 50;
        
                selectedCell = grid.getCell(cellX, cellY);
                if (selectedCell != null) {
                    originalX = cellX;
                    originalY = cellY;
                }
            }
        });

        gamePanel.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (selectedCell != null) {
                    int newX = e.getX() / 50;
                    int newY = e.getY() / 50;
        
                    if (grid.isValidPosition(newX, newY) && grid.getCell(newX, newY) == null) {
                        grid.moveCell(originalX, originalY, newX, newY);
                        originalX = newX; // Update original position for smooth dragging
                        originalY = newY;
                        repaint();
                    }
                }
            }
        });
        
        gamePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                selectedCell = null;  // Clear selection
            }
        });
        
        
    }
    public Grid getGrid() {
    return grid;
}


    // Charger les images des cellules
    private void loadCellImages() {
        cellImages = new HashMap<>();
    
        cellImages.put(CellType.MOVE, loadImage("/Images/mover.png"));
        cellImages.put(CellType.SPINNER_DIRECT, loadImage("/Images/spinner.png"));
        cellImages.put(CellType.PUSH_RIGHT, loadImage("/Images/push.png"));
    }
    
    private Image loadImage(String filePath) {
        java.net.URL imgURL = getClass().getResource(filePath);
        if (imgURL != null) {
            return new ImageIcon(imgURL).getImage();
        } else {
            System.err.println("Image not found: " + filePath);
            return null;
        }
    }

    // Méthode pour dessiner la grille avec les images
    private void drawGrid(Graphics g) {
        final int CELL_SIZE = 50;
        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 10; y++) {
                Cell cell = grid.getCell(x, y);
                if (cell != null) {
                    if (cell.getType() == CellType.PUSH_RIGHT || cell.getType() == CellType.MOVE || cell.getType() == CellType.SPINNER_DIRECT) {

                        Image cellImage = cellImages.get(cell.getType());
                        if (cellImage != null) {
                            // Dessiner l'image de la cellule
                            g.drawImage(cellImage, x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE, this);
                        }
                    }
                }
                g.setColor(Color.BLACK);
                g.drawRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE); // Bordure des cellules
            }
        }
    }

    public void startGame() {
        cardLayout.show(mainPanel, "Game");  // Afficher l'écran du jeu
        repaint();  // Redessiner la fenêtre
    }
}
