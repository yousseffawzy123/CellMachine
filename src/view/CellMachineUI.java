package view;

import model.Game;
import model.Grid;
import model.Cell;
import model.CellType;

import controller.LevelLoader;


import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.geom.AffineTransform;
import java.awt.Graphics2D;

import java.awt.event.ActionEvent;


public class CellMachineUI extends JFrame {
    private Game game;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel gamePanel;
    private Grid grid;
    private Cell selectedCell = null;
    private int originalX, originalY;
    private JButton goButton;
    private Timer gameTimer;

    // Map pour stocker les images des cellules
    private Map<CellType, Image> cellImages;

    
    public CellMachineUI() {
        setTitle("Cell Machine");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        grid = new Grid(10, 10);
        loadCellImages();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // === IMAGE DE FOND POUR LE MENU ===
        ImageIcon backgroundImage = new ImageIcon("src/Images/background.jpeg");

        JPanel menuPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage.getImage(), 0, 0, getWidth(), getHeight(), this);
            }
        };
        menuPanel.setLayout(new BorderLayout());
        menuPanel.setOpaque(false);

        // === TITRE EN HAUT ===
        JLabel titleLabel = new JLabel("Cell Machine", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.DARK_GRAY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        menuPanel.add(titleLabel, BorderLayout.NORTH);

        // === PANNEAU CENTRAL POUR LES BOUTONS ===
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JButton playButton = new JButton("Play");
        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        playButton.setBackground(Color.DARK_GRAY);
        playButton.setForeground(Color.WHITE);
        playButton.setFocusPainted(false);
        playButton.setFont(new Font("Arial", Font.BOLD, 20));
        playButton.setPreferredSize(new Dimension(200, 50));  // largeur x hauteur
        playButton.setMaximumSize(new Dimension(200, 50));    // limite la taille à 200x50
        playButton.setMargin(new Insets(10, 20, 10, 20));      // marges internes
        playButton.addActionListener(e -> afficherSelectionNiveau());

        JButton quitButton = new JButton("Quit");
        quitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        quitButton.setBackground(Color.DARK_GRAY);
        quitButton.setForeground(Color.WHITE);
        quitButton.setFocusPainted(false);
        quitButton.setFont(new Font("Arial", Font.BOLD, 20));
        quitButton.setPreferredSize(new Dimension(200, 50));
        quitButton.setMaximumSize(new Dimension(200, 50));
        quitButton.setMargin(new Insets(10, 20, 10, 20));
        quitButton.addActionListener(e -> System.exit(0));

        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(playButton);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(quitButton);
        centerPanel.add(Box.createVerticalGlue());

        menuPanel.add(centerPanel, BorderLayout.CENTER);

        // === AJOUT AU PANEL PRINCIPAL ===
        mainPanel.add(menuPanel, "Menu");

        // === PANEL DE JEU ===
        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGrid(g);
            }
        };
        gamePanel.setPreferredSize(new Dimension(800, 600));
        gamePanel.setLayout(null);

        addMouseListeners();
        mainPanel.add(gamePanel, "Game");

        add(mainPanel);
        cardLayout.show(mainPanel, "Menu");
    }
    public Grid getGrid() {
        return grid;
    }

    public void setGrid(Grid newGrid) {
        this.grid = newGrid;
    }

    // Méthode pour afficher les boutons de sélection de niveau
    private void afficherSelectionNiveau() {

        JPanel levelPanel = new JPanel(null);
        levelPanel.setPreferredSize(new Dimension(800, 600));

        for (int i = 1; i <= 5; i++) {
            int numeroNiveau = i;
            JButton boutonNiveau = new JButton("Niv " + i);
            boutonNiveau.setBounds(100 + (i - 1) * 120, 250, 80, 30);
            boutonNiveau.addActionListener(e -> {
                    int lvl = Integer.parseInt(((JButton)e.getSource()).getText().split(" ")[1]);
                    LevelLoader.loadLevel(this, lvl);
                });
            levelPanel.add(boutonNiveau);
        }

        mainPanel.add(levelPanel, "Levels");
        cardLayout.show(mainPanel, "Levels");
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public void addPlayButton() {
        if (goButton == null) {
            goButton = new JButton("Go");
            goButton.setBounds(350, 500, 100, 40);
            goButton.addActionListener(e -> playGame());
            gamePanel.add(goButton);
        }

        cardLayout.show(mainPanel, "Game");
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // Exécute les actions du jeu
    public void playGame() {
        System.out.println("Démarrage du jeu !");

        // Si le timer n'a pas été créé ou a été stoppé, on le recrée
        if (gameTimer == null) {
            gameTimer = new Timer(1000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    grid.executerToutesLesActions();
                    gamePanel.repaint();
                    System.out.println("Cycle exécuté !");
            
                    // Vérifier la fin du jeu
                    if (isGameOver()) {
                        gameTimer.stop();
                        JOptionPane.showMessageDialog(CellMachineUI.this, "🎉 Victoire ! Tous les ennemis ont été détruits !");
                    }
                }
            });
        }
        
        // Démarrer le timer
        gameTimer.start();
    }
    private boolean isGameOver() {
        for (int i = 0; i < grid.getWidth(); i++) {
            for (int j = 0; j < grid.getHeight(); j++) {
                Cell cell = grid.getCell(i, j);
                if (cell != null && cell.getType() == CellType.ENEMY) {
                    return false;
                }
            }
        }
        return true;
    }

    private void addMouseListeners() {
        gamePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                int cellX = e.getX() / 50;
                int cellY = e.getY() / 50;

                selectedCell = grid.getCell(cellX, cellY);
                if (selectedCell != null) {
                    originalX = cellX;
                    originalY = cellY;
                    System.out.println("Cellule sélectionnée en (" + cellX + "," + cellY + ")");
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
                        if (newX >= grid.getZoneJoueurXdebut() && newX <= grid.getZoneJoueurXfin() &&
                            newY >= grid.getZoneJoueurYdebut() && newY <= grid.getZoneJoueurYfin() &&
                            grid.ZoneJoueur(selectedCell)) {
                            
                            grid.moveCell(originalX, originalY, newX, newY);
                            originalX = newX;
                            originalY = newY;
                            gamePanel.repaint();
                        }
                    }
                }
            }
        });
    }

    private void loadCellImages() {
        cellImages = new HashMap<>();
        cellImages.put(CellType.MOVE, loadImage("src/Images/mover.png"));
        cellImages.put(CellType.SPINNER_DIRECT, loadImage("src/Images/spinner.png"));
        cellImages.put(CellType.PUSH_RIGHT, loadImage("src/Images/push.png"));
        cellImages.put(CellType.ENEMY, loadImage("src/Images/enemy.png"));
        cellImages.put(CellType.GENERATOR, loadImage("src/Images/generator.png"));
    }

    private Image loadImage(String path) {
        try {
            File imageFile = new File(path);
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

    private void drawGrid(Graphics g) {
        final int CELL_SIZE = 50;
        Graphics2D g2d = (Graphics2D) g;
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                // Fond de la cellule : zone du joueur en clair, le reste en foncé
                if (x >= grid.getZoneJoueurXdebut() && x <= grid.getZoneJoueurXfin() &&
                    y >= grid.getZoneJoueurYdebut() && y <= grid.getZoneJoueurYfin()) {
                    g2d.setColor(Color.LIGHT_GRAY);
                } else {
                    g2d.setColor(Color.DARK_GRAY);
                }
                g2d.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                g2d.setColor(Color.white);
                g2d.drawRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    
                Cell cell = grid.getCell(x, y);
                if (cell != null) {
                    Image image = cellImages.get(cell.getType());
                    if (image != null) {
                        // Appliquer une transformation pour la rotation autour du centre de la cellule
                        int centerX = x * CELL_SIZE + CELL_SIZE / 2;
                        int centerY = y * CELL_SIZE + CELL_SIZE / 2;
                        AffineTransform old = g2d.getTransform();
                        g2d.rotate(Math.toRadians(cell.getOrientation()), centerX, centerY);
                        g2d.drawImage(image, x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE, null);
                        g2d.setTransform(old);
                    } else {
                        g2d.setColor(Color.RED);
                        g2d.fillRect(x * CELL_SIZE + 5, y * CELL_SIZE + 5, CELL_SIZE - 10, CELL_SIZE - 10);
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CellMachineUI ui = new CellMachineUI();
            ui.setVisible(true);
            System.out.println("UI Launched Successfully");
        });
    }
}
