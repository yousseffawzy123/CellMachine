package view;

import controller.LevelLoader;
import model.Cell;
import model.CellType;
import model.Grid;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


import java.io.File;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;

import java.util.Arrays;
import java.util.Comparator;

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
        super("Cell Machine");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        loadCellImages();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // === MENU PRINCIPAL ===
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        JButton playBtn   = new JButton("Play");
        JButton editorBtn = new JButton("Éditeur");
        JButton quitBtn   = new JButton("Quit");
        playBtn.addActionListener(e -> afficherSelectionNiveau());
        editorBtn.addActionListener(e -> cardLayout.show(mainPanel, "Editor"));
        quitBtn.addActionListener(e -> System.exit(0));
        menuPanel.add(playBtn);
        menuPanel.add(editorBtn);
        menuPanel.add(quitBtn);
        mainPanel.add(menuPanel, "Menu");

        // === PANNEAU DE JEU ===
        grid = new Grid(10, 10);
        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGrid(g);
            }
        };
        gamePanel.setPreferredSize(new Dimension(grid.getWidth()*CELL_SIZE,
                                                 grid.getHeight()*CELL_SIZE));
        gamePanel.setLayout(null);
        addMouseListeners();
        mainPanel.add(gamePanel, "Game");

        // === PANNEAU ÉDITEUR (carte "Editor") ===
        mainPanel.add(new EditorPanel(this,
                                      grid.getWidth(),
                                      grid.getHeight()),
                      "Editor");

        setContentPane(mainPanel);
        cardLayout.show(mainPanel, "Menu");
    }
    // Revient à l’écran principal (Menu) depuis l’éditeur 
    public void showMenu() {
        cardLayout.show(mainPanel, "Menu");
    }
    // permet à LevelLoader de remplacer la grille
    public void setGrid(Grid newGrid) {
        this.grid = newGrid;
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

    // écran de sélection de niveau
    private void afficherSelectionNiveau() {
        JPanel levelPanel = new JPanel(null);
        levelPanel.setPreferredSize(new Dimension(800, 600));
    
        File dir = new File("levels");
        File[] files = dir.listFiles((d, name) -> name.matches("level\\d+\\.txt"));
    
        // on trie par numéro de niveau
        Arrays.sort(files, Comparator.comparingInt(f ->
            Integer.parseInt(f.getName().replaceAll("\\D", ""))
        ));
    
        for (int idx = 0; idx < files.length; idx++) {
            String name = files[idx].getName();             // ex "level6.txt"
            int lvl = Integer.parseInt(name.replaceAll("\\D", ""));
            JButton bouton = new JButton("Niv " + lvl);
            bouton.setBounds(100 + idx * 120, 250, 80, 30);
            bouton.addActionListener(e ->
                LevelLoader.loadLevel(this, lvl)
            );
            levelPanel.add(bouton);
        }
    
        mainPanel.add(levelPanel, "Levels");
        cardLayout.show(mainPanel, "Levels");
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // ajout du bouton Go et passage à la carte "Game"
    public void addPlayButton() {
        if (goButton == null) {
            goButton = new JButton("Go");
            goButton.setBounds(350,
                grid.getHeight()*CELL_SIZE + 10,
                100, 40
            );
            goButton.addActionListener(e -> playGame());
            gamePanel.add(goButton);
        }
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
