package ecosystem.gui;

import ecosystem.core.Living;
import ecosystem.core.WorldObserver;
import ecosystem.model.Carnivore;
import ecosystem.model.Herbivore;
import ecosystem.model.Plant;
import ecosystem.tracker.PopSnapshot;
import ecosystem.tracker.PopulationTracker;
import ecosystem.world.World;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class SimulationPanel extends JPanel implements WorldObserver {
    private World world;
    private int tick;
    private AnimationTimer timer;
    private Runnable onBack;
    private PopulationTracker populationTracker;

    private final JLabel tickLabel = new JLabel("Tick: 0");
    private final JLabel popLabel = new JLabel("P=0 H=0 C=0");
    private final GridCanvas canvas = new GridCanvas();

    public SimulationPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        JPanel left = new JPanel();
        JButton pauseResume = new JButton("Pause");
        JButton back = new JButton("Back");

        pauseResume.addActionListener(e -> {
            if (timer == null) {
                return;
            }
            if (timer.isRunning()) {
                timer.stop();
                pauseResume.setText("Resume");
            } else {
                timer.start();
                pauseResume.setText("Pause");
            }
        });

        back.addActionListener(e -> {
            if (timer != null) {
                timer.stop();
            }
            if (onBack != null) {
                onBack.run();
            }
        });

        left.add(back);
        left.add(pauseResume);
        top.add(left, BorderLayout.WEST);

        JPanel right = new JPanel();
        right.add(tickLabel);
        right.add(popLabel);
        top.add(right, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
    }

    public void setWorld(World world) {
        this.world = world;
        this.tick = 0;
        canvas.repaint();
    }

    public void setAnimationTimer(AnimationTimer timer) {
        this.timer = timer;
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    public void setPopulationTracker(PopulationTracker populationTracker) {
        this.populationTracker = populationTracker;
    }

    @Override
    public void onWorldUpdated(World world) {
        if (this.world != world) {
            this.world = world;
        }
        tick++;
        tickLabel.setText("Tick: " + tick);

        if (populationTracker != null) {
            PopSnapshot snap = populationTracker.getLatest();
            popLabel.setText("P=" + snap.plants() + " H=" + snap.herbivores() + " C=" + snap.carnivores());
        }
        canvas.repaint();
    }

    private final class GridCanvas extends JPanel {
        private GridCanvas() {
            setPreferredSize(new Dimension(800, 520));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (world == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int cols = world.getWidth();
            int rows = world.getHeight();
            if (cols <= 0 || rows <= 0) {
                return;
            }

            int cellSize = Math.max(4, Math.min(w / cols, h / rows));
            int offsetX = (w - cellSize * cols) / 2;
            int offsetY = (h - cellSize * rows) / 2;

            g2.setColor(new Color(230, 230, 230));
            for (int x = 0; x <= cols; x++) {
                int px = offsetX + x * cellSize;
                g2.drawLine(px, offsetY, px, offsetY + rows * cellSize);
            }
            for (int y = 0; y <= rows; y++) {
                int py = offsetY + y * cellSize;
                g2.drawLine(offsetX, py, offsetX + cols * cellSize, py);
            }

            for (Living living : world.getLivings()) {
                Color color = colorFor(living);
                int px = offsetX + living.getPosition().getX() * cellSize;
                int py = offsetY + living.getPosition().getY() * cellSize;
                g2.setColor(color);
                g2.fillRect(px + 1, py + 1, cellSize - 1, cellSize - 1);
            }
        }

        private Color colorFor(Living living) {
            if (living instanceof Plant) {
                return new Color(34, 139, 34);
            }
            if (living instanceof Herbivore) {
                return new Color(30, 144, 255);
            }
            if (living instanceof Carnivore) {
                return new Color(220, 20, 60);
            }
            return Color.GRAY;
        }
    }
}
