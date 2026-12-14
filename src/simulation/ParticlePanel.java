package simulation;

import javax.swing.*;
import java.awt.*;

public class ParticlePanel extends JPanel {

    private static final double WORLD_SIZE = 100.0;
    private static final int MARGIN = 22;

    private double[] xs;
    private double[] ys;

    private int count;

    private String hud = "";

    public ParticlePanel() {

        setBackground(new Color(10, 17, 30));

        setPreferredSize(new Dimension(800, 500));
    }

    public void clear() {

        xs = null;
        ys = null;

        count = 0;

        hud = "";

        repaint();
    }

    public void setFrame(double[] xs,
                         double[] ys,
                         int step,
                         int totalSteps,
                         String mode) {

        this.xs = xs;
        this.ys = ys;

        this.count = Math.min(xs.length, ys.length);

        this.hud = String.format(
                "%s   •   pas %d / %d",
                mode,
                step + 1,
                totalSteps
        );

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int width = getWidth();
        int height = getHeight();

        g2.setColor(new Color(26, 40, 58));

        for (int x = 0; x < width; x += 40) {
            g2.drawLine(x, 0, x, height);
        }

        for (int y = 0; y < height; y += 40) {
            g2.drawLine(0, y, width, y);
        }

        if (xs != null && count > 0) {

            double scale = Math.min(
                    (width - 2.0 * MARGIN) / WORLD_SIZE,
                    (height - 2.0 * MARGIN) / WORLD_SIZE
            );

            double offsetX = (width - WORLD_SIZE * scale) / 2.0;
            double offsetY = (height - WORLD_SIZE * scale) / 2.0;

            g2.setColor(new Color(56, 189, 248, 205));

            for (int i = 0; i < count; i++) {

                int px = (int) Math.round(offsetX + xs[i] * scale);
                int py = (int) Math.round(offsetY + ys[i] * scale);

                g2.fillOval(px - 2, py - 2, 4, 4);
            }

        } else {

            g2.setColor(new Color(148, 163, 184));

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            String message =
                    "Lancez une simulation pour animer les particules";

            FontMetrics metrics = g2.getFontMetrics();

            int textWidth = metrics.stringWidth(message);

            g2.drawString(
                    message,
                    (width - textWidth) / 2,
                    height / 2
            );
        }

        if (!hud.isEmpty()) {

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            FontMetrics metrics = g2.getFontMetrics();

            int textWidth = metrics.stringWidth(hud);

            int boxX = 14;
            int boxY = height - 36;

            g2.setColor(new Color(15, 23, 42, 200));

            g2.fillRoundRect(
                    boxX,
                    boxY,
                    textWidth + 20,
                    24,
                    12,
                    12
            );

            g2.setColor(new Color(203, 213, 225));

            g2.drawString(hud, boxX + 10, boxY + 16);
        }

        g2.dispose();
    }
}
