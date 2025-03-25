package model;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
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
        loadCellImages();

        Image testImage = loadImage("Images/mover.png");
        if (testImage == null) {
            System.out.println("Failed to load test image: mover.png");
        } else {
            System.out.println("Test image loaded successfully: mover.png");
        }

        grid.addCell(new Cell(CellType.MOVE, 2, 2, 0, grid), 2, 2);
        grid.addCell(new Cell(CellType.SPINNER_DIRECT, 4, 4, 0, grid), 4, 4);
        grid.addCell(new Cell(CellType.PUSH_RIGHT, 6, 6, 0, grid), 6, 6);
        


        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Charger les images des différentes cellules
        loadCellImages();

        // Menu principal
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        JButton playButton = new JButton("Play");
        JButton quitButton = new JButton("Quit");

        playButton.addActionListener(e -> afficherSelectionNiveau());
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
                int cellX = e.getX() / 50; 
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
                        originalX = newX;
                        originalY = newY;
                        repaint();
                    }
                }
            }
        });
        
        gamePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                selectedCell = null;
            }
        });

        
        
    }
    public Grid getGrid() {
    return grid;
    }

    // Methode qui affiche les bouttons pour selectioner les niveaux
    private void afficherSelectionNiveau() {
        mainPanel.removeAll(); 
        JPanel levelPanel = new JPanel(null);
        levelPanel.setPreferredSize(new Dimension(800, 600));
    
        // Creer 5 bouttons pour 5 niveaux
        for (int i = 1; i <= 5; i++) {
            JButton boutonNiveau = new JButton("Niveau " + i);
            boutonNiveau.setBounds(100 + (i - 1) * 120, 250, 80, 30);
            int numeroNiveau = i;
            boutonNiveau.addActionListener(e -> chargerNiveau(numeroNiveau));
            levelPanel.add(boutonNiveau);
        }
    
        mainPanel.add(levelPanel, "Levels");
        cardLayout.show(mainPanel, "Levels");
        mainPanel.revalidate();
        mainPanel.repaint();
    }
    
    // Methode pour charger les niveaux apres avoir appuyer sur un boutton
    private void chargerNiveau(int numeroNiveau) {
        mainPanel.removeAll();
        JPanel gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGrid(g); 
            }
        };
        gamePanel.setPreferredSize(new Dimension(800, 600));
    
        mainPanel.add(gamePanel, "Game");
        cardLayout.show(mainPanel, "Game");
        mainPanel.revalidate();
        mainPanel.repaint();
    }
    
    
    
    
    
    



    // Charger les images des cellules
    private void loadCellImages() {
        cellImages = new HashMap<>();
    
        cellImages.put(CellType.MOVE, loadImage("Images/mover.png"));
        cellImages.put(CellType.SPINNER_DIRECT, loadImage("Images/spinner.png"));
        cellImages.put(CellType.PUSH_RIGHT, loadImage("Images/push.png"));
    }
    
    
    private Image loadImage(String path) {
        try {
            File imageFile = new File("src/" + path);
            
            System.out.println("Trying to load image from: " + imageFile.getAbsolutePath());
    
            if (!imageFile.exists()) {
                System.out.println("Image not found at: " + imageFile.getAbsolutePath());
                return null;
            }
    
            return ImageIO.read(imageFile);
        } catch (IOException e) {
            System.out.println("Error loading image: " + path);
            e.printStackTrace();
            return null;
        }
    }
    

    // Méthode pour dessiner la grille avec les images
    private void drawGrid(Graphics g) {
    final int CELL_SIZE = 50;
    for (int x = 0; x < 10; x++) {
        for (int y = 0; y < 10; y++) {
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            g.setColor(Color.BLACK);
            g.drawRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);

            Cell cell = grid.getCell(x, y);
            if (cell != null) {
                Image image = cellImages.get(cell.getType());
                if (image != null) {
                    g.drawImage(image, x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE, null);
                } else {
                    g.setColor(Color.RED);
                    g.fillRect(x * CELL_SIZE + 5, y * CELL_SIZE + 5, CELL_SIZE - 10, CELL_SIZE - 10);
                }
            }
        }
    }
}


    
    

    public void startGame() {
        cardLayout.show(mainPanel, "Game");
        mainPanel.revalidate();
        mainPanel.repaint();
        repaint();
    }
    
    


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CellMachineUI ui = new CellMachineUI();
            ui.setVisible(true);
            System.out.println("UI Launched Successfully");
        });
    }


    
}
