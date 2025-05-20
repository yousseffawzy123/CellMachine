package view;

import controller.LevelLoader;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;
import model.Cell;
import model.CellType;
import model.Grid;

public class CellMachineUI extends JFrame {
    public static final int CELL_SIZE = 50;

    private CardLayout cardLayout;
    private JPanel mainPanel, gamePanel;
    private Grid grid;
    private Map<CellType, Image> cellImages;
    private Cell selectedCell;
    private int originalX, originalY;
    private JButton goButton;
    private Timer gameTimer;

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
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        menuPanel.add(titleLabel, BorderLayout.NORTH);
    
        // === PANNEAU CENTRAL POUR LES BOUTONS ===
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
    
        // === BOUTON PLAY ===
        JButton playButton = createStyledMenuButton("Play", e -> afficherSelectionNiveau());
    
        // === BOUTON ÉDITEUR ===
        JButton editorButton = createStyledMenuButton("Éditeur", e -> cardLayout.show(mainPanel, "Editor"));
    
        // === BOUTON QUIT ===
        JButton quitButton = createStyledMenuButton("Quit", e -> System.exit(0));
    
        // Ajout des boutons avec espace
        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(playButton);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(editorButton);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(quitButton);
        centerPanel.add(Box.createVerticalGlue());
    
        menuPanel.add(centerPanel, BorderLayout.CENTER);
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
    
        // === PANEL ÉDITEUR ===
        mainPanel.add(new EditorPanel(this, grid.getWidth(), grid.getHeight()), "Editor");
    
        setContentPane(mainPanel);
        cardLayout.show(mainPanel, "Menu");
    }
    private JButton createStyledMenuButton(String text, ActionListener action) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(Color.DARK_GRAY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setPreferredSize(new Dimension(200, 50));
        button.setMaximumSize(new Dimension(200, 50));
        button.setMargin(new Insets(10, 20, 10, 20));
        button.addActionListener(action);
        return button;
    }
    

    // Revient à l’écran principal (Menu) depuis l’éditeur 
    public void showMenu() {
        cardLayout.show(mainPanel, "Menu");
    }
    // permet à LevelLoader de remplacer la grille
    public void setGrid(Grid newGrid) {
        this.grid = newGrid;
            // STOP le timer si un ancien niveau tournait encore
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }
        gameTimer = null;  // remettre à zéro pour éviter une reprise automatique
    }

    // utilisé par l’éditeur pour dessiner n’importe quelle Grid
    public void drawGridOn(Graphics g, Grid gr) {
        Graphics2D g2 = (Graphics2D) g;
        for (int i = 0; i < gr.getWidth(); i++) {
            for (int j = 0; j < gr.getHeight(); j++) {
                int x = i * CELL_SIZE, y = j * CELL_SIZE;
                // zone joueur ou non
                if ( gr.isInZone(i, j) ) {
                    g2.setColor(Color.LIGHT_GRAY);
                } else {
                    g2.setColor(Color.DARK_GRAY);
                } 
                g2.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                g2.setColor(Color.BLACK);
                g2.drawRect(x, y, CELL_SIZE, CELL_SIZE);

                // sprite
                
                Cell c = gr.getCell(i, j);
                if (c != null) {
                    Image img = cellImages.get(c.getType());
                    if (img != null) {
                        AffineTransform old = g2.getTransform();
                        g2.rotate(Math.toRadians(c.getOrientation()),
                                  x + CELL_SIZE/2.0, y + CELL_SIZE/2.0);
                        g2.drawImage(img, x, y, CELL_SIZE, CELL_SIZE, null);
                        g2.setTransform(old);
                    }
                }
            }
        }
    }

    // dessine la grille « active »
    private void drawGrid(Graphics g) {
        drawGridOn(g, grid);
    }

    // accès direct aux sprites pour l’éditeur
    public Image getCellImage(CellType type) {
        return cellImages.get(type);
    }


    /** utilitaire privé pour charger et redimensionner vos sprites */
    private Image loadSprite(String fileName) {
        try {
            File f = new File("src/Images/" + fileName);
            if (!f.exists()) throw new IOException("Fichier introuvable");
            return ImageIO.read(f)
                        .getScaledInstance(CELL_SIZE, CELL_SIZE, Image.SCALE_SMOOTH);
        } catch (IOException e) {
            // fallback : placeholder gris
            BufferedImage buf = new BufferedImage(
                CELL_SIZE, CELL_SIZE, BufferedImage.TYPE_INT_ARGB
            );
            Graphics2D g2 = buf.createGraphics();
            g2.setColor(Color.DARK_GRAY);
            g2.fillRect(0, 0, CELL_SIZE, CELL_SIZE);
            g2.dispose();
            return buf;
        }
    }


    // chargement des images une seule fois
    private void loadCellImages() {
        cellImages = new EnumMap<>(CellType.class);
    
        // Pour chaque type, on fournit explicitement son fichier
        cellImages.put(CellType.MOVE,            loadSprite("move.png"));
        cellImages.put(CellType.PUSH,            loadSprite("push.png"));
        cellImages.put(CellType.SLIDE,           loadSprite("slide.png"));
        cellImages.put(CellType.DIRECTIONAL,     loadSprite("directional.png"));
        cellImages.put(CellType.WALL,            loadSprite("wall.png"));
        cellImages.put(CellType.ENEMY,           loadSprite("enemy.png"));
        cellImages.put(CellType.TRASH,           loadSprite("trash.png"));
        cellImages.put(CellType.SPINNER_DIRECT,  loadSprite("spinner_direct.png"));
        cellImages.put(CellType.SPINNER_INDIRECT,loadSprite("spinner_indirect.png"));
        cellImages.put(CellType.GENERATOR,       loadSprite("generator.png"));
    }

    private void afficherSelectionNiveau() {
        // Chargement de l'image de fond déjà utilisée
        ImageIcon backgroundImage = new ImageIcon("src/Images/background.jpeg");
        
        // Panel avec image de fond
        JPanel levelPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage.getImage(), 0, 0, getWidth(), getHeight(), this);
            }
        };
        levelPanel.setLayout(null); // Positionnement absolu pour les boutons
        levelPanel.setPreferredSize(new Dimension(800, 600));
        JLabel titleLabel = new JLabel("Choisir un niveau", SwingConstants.CENTER); 
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBounds(0, 50, 800, 50);
        levelPanel.add(titleLabel);
        
        // Chargement et tri des fichiers de niveau
        File dir = new File("levels");
        File[] files = dir.listFiles((d, name) -> name.matches("level\\d+\\.txt"));
    
        if (files != null) {
            Arrays.sort(files, Comparator.comparingInt(f ->
                Integer.parseInt(f.getName().replaceAll("\\D", ""))
            ));
    
            // Configuration pour l'affichage des niveaux
            final int NIVEAUX_PAR_LIGNE = 5;
            final int MAX_NIVEAUX = 20; // Nombre maximum de niveaux à afficher
            final int BUTTON_WIDTH = 100;
            final int BUTTON_HEIGHT = 40;
            final int HORIZONTAL_GAP = 20;
            final int VERTICAL_GAP = 20;
            final int START_X = 100;
            final int START_Y = 150;
    
            // Création des boutons de niveau
            int displayedLevels = Math.min(files.length, MAX_NIVEAUX);
            for (int idx = 0; idx < displayedLevels; idx++) {
                String name = files[idx].getName();
                int lvl = Integer.parseInt(name.replaceAll("\\D", ""));
                JButton bouton = createStyledMenuButton("Niv " + lvl, e ->
                    LevelLoader.loadLevel(this, lvl)
                );
                
                // Calcul de la position du bouton (5 par ligne)
                int row = idx / NIVEAUX_PAR_LIGNE;
                int col = idx % NIVEAUX_PAR_LIGNE;
                int x = START_X + col * (BUTTON_WIDTH + HORIZONTAL_GAP);
                int y = START_Y + row * (BUTTON_HEIGHT + VERTICAL_GAP);
                
                bouton.setBounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
                bouton.setFont(new Font("Arial", Font.BOLD, 16));
                levelPanel.add(bouton);
            }
        }
    
        // Bouton retour au menu
        JButton retour = createStyledMenuButton("Retour", e -> cardLayout.show(mainPanel, "Menu"));
        retour.setBounds(20, 20, 120, 40);
        levelPanel.add(retour);
    
        mainPanel.add(levelPanel, "Levels");
        cardLayout.show(mainPanel, "Levels");
        mainPanel.revalidate();
        mainPanel.repaint();
    }
    

    // ajout du bouton Go, du bouton Retour et passage à la carte "Game"
    public void addPlayButton() {
        // Nettoyage des boutons existants pour éviter les doublons
        gamePanel.removeAll();
        
        // Ajout du bouton Go
        goButton = new JButton("Go");
        goButton.setBounds(350,
            grid.getHeight()*CELL_SIZE + 10,
            100, 40
        );
        goButton.addActionListener(e -> playGame());
        gamePanel.add(goButton);
        
        // Ajout du bouton Retour (à droite de l'écran)
        JButton backButton = createStyledMenuButton("Retour", e -> afficherSelectionNiveau());
        backButton.setBounds(660, 20, 120, 40);
        gamePanel.add(backButton);
        
        cardLayout.show(mainPanel, "Game");
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // exécution en boucle
    private void playGame() {
        if (gameTimer == null) {
            gameTimer = new Timer(500, e -> {
                grid.executerToutesLesActions();
                gamePanel.repaint();
                if (isGameOver()) {
                    gameTimer.stop();
                    JOptionPane.showMessageDialog(
                        this,
                        "🎉 Victoire !",
                        "Félicitations",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }
            });
        }
        gameTimer.start();
    }

    private boolean isGameOver() {
        for (int i = 0; i < grid.getWidth(); i++)
            for (int j = 0; j < grid.getHeight(); j++)
                if (grid.getCell(i, j) != null
                 && grid.getCell(i, j).getType() == CellType.ENEMY)
                    return false;
        return true;
    }

    // déplacer les cellules déjà posées
    private void addMouseListeners() {
        gamePanel.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                int x = e.getX() / CELL_SIZE, y = e.getY() / CELL_SIZE;
                selectedCell = grid.getCell(x, y);
                if (selectedCell != null) {
                    originalX = x;
                    originalY = y;
                }
            }
        });
        gamePanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (selectedCell != null) {
                    int x = e.getX()/CELL_SIZE, y = e.getY()/CELL_SIZE;
                    if (grid.isValidPosition(x,y)
                     && grid.getCell(x,y)==null
                     && grid.ZoneJoueur(selectedCell)) {
                        grid.moveCell(
                            originalX, originalY,
                            x, y
                        );
                        originalX = x;
                        originalY = y;
                        gamePanel.repaint();
                    }
                }
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CellMachineUI().setVisible(true);
        });
    }
}
