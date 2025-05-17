package view;

import controller.LevelLoader;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.*;
import model.Cell;
import model.CellType;
import model.Grid;

public class EditorPanel extends JPanel {
    private final CellMachineUI parent;
    private Grid grid;
    private CellType selectedType = CellType.MOVE;
    private int selectedOri = 0;
    private boolean zoneMode = false;
    private int zoneStartI, zoneStartJ;
    private int hoverI = -1, hoverJ = -1;

    // Palette : CellType → ImageIcon (sprite)
    private final Map<CellType, ImageIcon> palette = new EnumMap<>(CellType.class);

    public EditorPanel(CellMachineUI parent, int width, int height) {
        this.parent = parent;
        this.grid   = new Grid(width, height);
        grid.definirZoneJoueur(0, width - 1, 0, height - 1);

        setLayout(new BorderLayout());

        // ─── Palette à droite ────────────────────────────────
        JPanel palettePanel = new JPanel();
        palettePanel.setLayout(new BoxLayout(palettePanel, BoxLayout.Y_AXIS));
        palettePanel.setBorder(BorderFactory.createTitledBorder("Palette"));
        for (CellType type : CellType.values()) {
            // récupère le sprite (null si absent)
            Image img = parent.getCellImage(type);
            ImageIcon icon = img != null
                ? new ImageIcon(img)
                : createPlaceholder(type);

            palette.put(type, icon);
            JLabel lbl = new JLabel(icon);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            lbl.setToolTipText(type.name());
            lbl.addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        selectedType = type;
                        selectedOri  = 0;
                        lbl.setIcon(icon);
                    } else if (SwingUtilities.isRightMouseButton(e)) {
                        selectedOri = (selectedOri + 90) % 360;
                        lbl.setIcon(new ImageIcon(
                            rotateImage(icon.getImage(), selectedOri)
                        ));
                    }
                }
            });
            palettePanel.add(lbl);
        }
        add(palettePanel, BorderLayout.EAST);

        // ─── Barre d’outils ───────────────────────────────────
        JToolBar toolbar = new JToolBar();
        JButton saveBtn   = new JButton("Enregistrer (.txt)");
        JButton loadBtn   = new JButton("Charger   (.txt)");
        JToggleButton zoneBtn = new JToggleButton("Zone");
        JButton backBtn   = new JButton("Retour");

        saveBtn.addActionListener(e -> saveToFile());
        loadBtn.addActionListener(e -> loadFromFile());
        zoneBtn.addActionListener(e -> zoneMode = zoneBtn.isSelected());
        backBtn.addActionListener(e -> parent.showMenu());

        toolbar.add(saveBtn);
        toolbar.add(loadBtn);
        toolbar.add(zoneBtn);
        toolbar.add(backBtn);
        add(toolbar, BorderLayout.NORTH);

        // ─── Zone de dessin ───────────────────────────────────
        DrawingPanel draw = new DrawingPanel();
        draw.setPreferredSize(new Dimension(
            width * CellMachineUI.CELL_SIZE,
            height * CellMachineUI.CELL_SIZE
        ));
        add(draw, BorderLayout.CENTER);

        // ─── Souris pour poser / zone / preview ───────────────
        draw.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                int i = e.getX() / CellMachineUI.CELL_SIZE;
                int j = e.getY() / CellMachineUI.CELL_SIZE;
                if (!grid.isValidPosition(i, j)) return;

                if (zoneMode && SwingUtilities.isLeftMouseButton(e)) {
                    zoneStartI = i; zoneStartJ = j;
                } else if (!zoneMode) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        Cell c = new Cell(selectedType, i, j, selectedOri, grid);
                        grid.addCell(c, i, j);
                    } else if (SwingUtilities.isRightMouseButton(e)) {
                        Cell c = grid.getCell(i, j);
                        if (c != null) c.rotate(90);
                    }
                }
                draw.repaint();
            }

            @Override public void mouseReleased(MouseEvent e) {
                if (!zoneMode) return;
                int i = e.getX() / CellMachineUI.CELL_SIZE;
                int j = e.getY() / CellMachineUI.CELL_SIZE;
                if (!grid.isValidPosition(i, j)) return;
                int minI = Math.min(zoneStartI, i), maxI = Math.max(zoneStartI, i);
                int minJ = Math.min(zoneStartJ, j), maxJ = Math.max(zoneStartJ, j);
                grid.definirZoneJoueur(minI, maxI, minJ, maxJ);
                zoneMode = false;
                draw.repaint();
            }
        });
        draw.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int i = e.getX() / CellMachineUI.CELL_SIZE;
                int j = e.getY() / CellMachineUI.CELL_SIZE;
                hoverI = grid.isValidPosition(i, j) ? i : -1;
                hoverJ = grid.isValidPosition(i, j) ? j : -1;
                draw.repaint();
            }
            @Override public void mouseDragged(MouseEvent e) {
                mouseMoved(e);
                if (!zoneMode && hoverI>=0 && hoverJ>=0
                 && SwingUtilities.isLeftMouseButton(e)) {
                    Cell c = new Cell(selectedType, hoverI, hoverJ, selectedOri, grid);
                    grid.addCell(c, hoverI, hoverJ);
                    draw.repaint();
                }
            }
        });
    }

    // dessin de la grille + preview semi-transparente
    private class DrawingPanel extends JPanel {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            parent.drawGridOn(g, grid);
            if (!zoneMode && hoverI>=0 && hoverJ>=0) {
                Graphics2D g2 = (Graphics2D) g.create();
                Image img = parent.getCellImage(selectedType);
                if (img!=null) {
                    g2.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER, 0.4f));
                    int x = hoverI * CellMachineUI.CELL_SIZE;
                    int y = hoverJ * CellMachineUI.CELL_SIZE;
                    g2.rotate(Math.toRadians(selectedOri),
                              x + CellMachineUI.CELL_SIZE/2.0,
                              y + CellMachineUI.CELL_SIZE/2.0);
                    g2.drawImage(img, x, y,
                                 CellMachineUI.CELL_SIZE,
                                 CellMachineUI.CELL_SIZE, null);
                }
                g2.dispose();
            }
        }
    }

    // placeholder gris + deux lettres de CellType
    private ImageIcon createPlaceholder(CellType type) {
        BufferedImage buf = new BufferedImage(
            CellMachineUI.CELL_SIZE, CellMachineUI.CELL_SIZE,
            BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g2 = buf.createGraphics();
        g2.setColor(Color.LIGHT_GRAY);
        g2.fillRect(0,0,CellMachineUI.CELL_SIZE,CellMachineUI.CELL_SIZE);
        g2.setColor(Color.BLACK);
        String ab = type.name().substring(0, Math.min(2,type.name().length()));
        g2.drawString(ab, CellMachineUI.CELL_SIZE/4, CellMachineUI.CELL_SIZE/2+5);
        g2.dispose();
        return new ImageIcon(buf);
    }

    // sauvegarde en .txt
    private void saveToFile() {
        JFileChooser fc = new JFileChooser("levels");
        fc.setSelectedFile(new File("levels/niveau_personnalise.txt"));
        if (fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(f)) {
            pw.println("GRID " + grid.getWidth() + " " + grid.getHeight());
            pw.println("ZONE "
              + grid.getZoneJoueurXdebut()+" "
              + grid.getZoneJoueurXfin()+" "
              + grid.getZoneJoueurYdebut()+" "
              + grid.getZoneJoueurYfin());
            for (int i=0;i<grid.getWidth();i++){
                for(int j=0;j<grid.getHeight();j++){
                    Cell c = grid.getCell(i,j);
                    if(c!=null){
                        pw.printf("CELL %s %d %d %d%n",
                          c.getType(), i, j, c.getOrientation());
                    }
                }
            }
            JOptionPane.showMessageDialog(this,
              "Niveau enregistré : "+f.getName(),
              "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch(IOException ex){
            JOptionPane.showMessageDialog(this,
              "Erreur écriture : "+ex.getMessage(),
              "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // chargement depuis .txt
    private void loadFromFile() {
        JFileChooser fc = new JFileChooser("levels");
        if (fc.showOpenDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        try {
            this.grid = LevelLoader.loadGridFromFile(f.getPath());
            repaint();
        } catch(Exception ex){
            JOptionPane.showMessageDialog(this,
              "Erreur lecture : "+ex.getMessage(),
              "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // rotation d’image
    private static Image rotateImage(Image src, int deg) {
        int s = CellMachineUI.CELL_SIZE;
        BufferedImage buf = new BufferedImage(s,s,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = buf.createGraphics();
        g2.rotate(Math.toRadians(deg), s/2.0, s/2.0);
        g2.drawImage(src,0,0,s,s,null);
        g2.dispose();
        return buf;
    }
}

