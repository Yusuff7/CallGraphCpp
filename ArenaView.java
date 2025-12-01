package ui.components;

import domain.controllers.GameController;
import domain.model.Tower;
import domain.model.Bridge;
import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * RESPONSIBILITY: Renders the actual game field.
 * Displays: Grass, River, Bridges, Towers, and (in Phase 2) Units.
 */
public class ArenaView extends JPanel {

    private final GameController gameController;
    private static final int LOGICAL_DIMENSION = 100; // 100x100 logical grid

    public ArenaView(GameController gameController) {
        this.gameController = gameController;
        setBackground(new Color(39, 174, 96)); // Grass Green
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
    }

    /**
     * Helper to map logical Game coordinates (0-100) to actual Screen Pixels.
     */
    private Point logicalToPixel(int logicalX, int logicalY) {
        int w = getWidth();
        int h = getHeight();
        int pixelX = (int) (logicalX * w / LOGICAL_DIMENSION);
        int pixelY = (int) (logicalY * h / LOGICAL_DIMENSION);
        return new Point(pixelX, pixelY);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // 1. Draw River
        g2d.setColor(new Color(52, 152, 219)); // River Blue
        g2d.fillRect(0, h / 2 - 5, w, 10);

        // 2. Fetch Data from Model (via Controller)
        // We use the ArenaLayout loaded into the MatchController
        List<Bridge> bridges = gameController.getMatchController().getCurrentArenaLayout().getBridges();
        List<Tower> playerTowers = gameController.getMatchController().getCurrentArenaLayout().getPlayerTowers();

        // 3. Draw Bridges
        g2d.setColor(new Color(102, 51, 0)); // Wood Brown
        for (Bridge bridge : bridges) {
            Point p = logicalToPixel(bridge.getX(), bridge.getY());
            int bridgeWidth = (int) (w * 0.1);
            g2d.fillRect(p.x - bridgeWidth / 2, p.y - 15, bridgeWidth, 30);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(p.x - bridgeWidth / 2, p.y - 15, bridgeWidth, 30);
        }
        
        // 4. Draw Player Towers
        for (Tower tower : playerTowers) {
            Point p = logicalToPixel(tower.getX(), tower.getY());
            int size = (tower.getType() == Tower.TowerType.KING) ? 45 : 30;
            
            // Draw Tower Base
            g2d.setColor(Color.BLUE.darker());
            g2d.fillOval(p.x - size/2, p.y - size/2, size, size);
            
            // Draw HP Label
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 10));
            String hp = String.valueOf(tower.getHealth());
            g2d.drawString(hp, p.x - 10, p.y + size/2 + 12);
        }

        // 5. Draw Enemy Towers (Static for now)
        drawEnemyTowers(g2d, w, h);

        g2d.dispose();
    }
    
    private void drawEnemyTowers(Graphics2D g2d, int w, int h) {
        // Simple visualization for opponent
        g2d.setColor(Color.RED.darker());
        int kingY = (int)(h * 0.1);
        int princeY = (int)(h * 0.25);
        
        // Enemy King
        g2d.fillOval(w/2 - 20, kingY - 20, 40, 40);
        // Enemy Princesses
        g2d.fillOval(w/4 - 15, princeY - 15, 30, 30);
        g2d.fillOval(w*3/4 - 15, princeY - 15, 30, 30);
    }

    public void redrawGameElements() {
        repaint();
    }
  }
