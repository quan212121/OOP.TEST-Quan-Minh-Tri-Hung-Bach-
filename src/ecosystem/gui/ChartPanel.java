package ecosystem.gui;

import ecosystem.core.WorldObserver;
import ecosystem.tracker.PopSnapshot;
import ecosystem.tracker.PopulationTracker;
import ecosystem.world.World;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

public class ChartPanel extends JPanel implements WorldObserver {
    private PopulationTracker populationTracker;

    public ChartPanel() {
        setPreferredSize(new Dimension(360, 240));
    }

    public void setPopulationTracker(PopulationTracker populationTracker) {
        this.populationTracker = populationTracker;
        repaint();
    }

    @Override
    public void onWorldUpdated(World world) {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(new Color(245, 245, 245));
        g2.fillRect(0, 0, w, h);

        if (populationTracker == null) {
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("No data", 12, 18);
            return;
        }

        List<PopSnapshot> points = populationTracker.getSnapshots();
        if (points.isEmpty()) {
            g2.setColor(Color.DARK_GRAY);
            g2.drawString("No snapshots yet", 12, 18);
            return;
        }

        int padding = 24;
        int chartX = padding;
        int chartY = padding;
        int chartW = w - padding * 2;
        int chartH = h - padding * 2;
        if (chartW <= 0 || chartH <= 0) {
            return;
        }

        int max = 1;
        for (PopSnapshot s : points) {
            max = Math.max(max, Math.max(s.plants(), Math.max(s.herbivores(), s.carnivores())));
        }

        drawSeries(g2, points, chartX, chartY, chartW, chartH, max, new Color(34, 139, 34), Series.PLANTS);
        drawSeries(g2, points, chartX, chartY, chartW, chartH, max, new Color(30, 144, 255), Series.HERBIVORES);
        drawSeries(g2, points, chartX, chartY, chartW, chartH, max, new Color(220, 20, 60), Series.CARNIVORES);

        g2.setColor(Color.GRAY);
        g2.drawRect(chartX, chartY, chartW, chartH);

        PopSnapshot last = points.get(points.size() - 1);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("P=" + last.plants() + " H=" + last.herbivores() + " C=" + last.carnivores(), 12, 18);
    }

    private enum Series {
        PLANTS,
        HERBIVORES,
        CARNIVORES
    }

    private static void drawSeries(Graphics2D g2, List<PopSnapshot> points, int x, int y, int w, int h, int max, Color color, Series series) {
        int n = points.size();
        if (n < 2) {
            return;
        }
        g2.setColor(color);
        int prevX = x;
        int prevY = y + h - scale(value(points.get(0), series), max, h);
        for (int i = 1; i < n; i++) {
            int cx = x + (int) ((long) i * w / (n - 1));
            int cy = y + h - scale(value(points.get(i), series), max, h);
            g2.drawLine(prevX, prevY, cx, cy);
            prevX = cx;
            prevY = cy;
        }
    }

    private static int value(PopSnapshot snapshot, Series series) {
        return switch (series) {
            case PLANTS -> snapshot.plants();
            case HERBIVORES -> snapshot.herbivores();
            case CARNIVORES -> snapshot.carnivores();
        };
    }

    private static int scale(int value, int max, int height) {
        if (max <= 0) {
            return 0;
        }
        return (int) Math.round((value / (double) max) * height);
    }
}
