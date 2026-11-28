package gui;

import cpu.CPUResult.Block;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

/** Draws a Gantt chart on a time scale (block width proportional to duration), idle time included. */
public class GanttChartPanel extends JPanel {

    private static final int UNIT_WIDTH = 28;   // pixels per time unit
    private static final int MIN_BLOCK = 22;
    private static final int LEFT = 20;
    private static final int TOP = 20;
    private static final int BAR_HEIGHT = 46;

    private static final Color[] PALETTE = {
        new Color(0x4E79A7), new Color(0xF28E2B), new Color(0x59A14F), new Color(0xE15759),
        new Color(0xB07AA1), new Color(0x76B7B2), new Color(0xEDC948), new Color(0x9C755F),
        new Color(0xFF9DA7), new Color(0x86BCB6)
    };

    private List<Block> blocks = new ArrayList<>();

    public GanttChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(400, 100));
    }

    public void setBlocks(List<Block> newBlocks) {
        this.blocks = new ArrayList<>(newBlocks);
        int width = LEFT * 2;
        for (Block b : blocks) {
            width += blockWidth(b);
        }
        setPreferredSize(new Dimension(Math.max(width, 400), 100));
        revalidate();
        repaint();
    }

    public void clear() {
        setBlocks(new ArrayList<Block>());
    }

    private int blockWidth(Block b) {
        return Math.max(MIN_BLOCK, b.getLength() * UNIT_WIDTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        FontMetrics fm = g2.getFontMetrics();

        int x = LEFT;
        for (Block b : blocks) {
            int w = blockWidth(b);
            g2.setColor(b.isIdle() ? new Color(0xD0D0D0) : colorFor(b.getLabel()));
            g2.fillRect(x, TOP, w, BAR_HEIGHT);
            g2.setColor(Color.DARK_GRAY);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRect(x, TOP, w, BAR_HEIGHT);

            g2.setColor(b.isIdle() ? Color.DARK_GRAY : Color.WHITE);
            String text = b.getLabel();
            if (fm.stringWidth(text) > w - 4) {
                text = "";
            }
            g2.drawString(text, x + (w - fm.stringWidth(text)) / 2, TOP + (BAR_HEIGHT + fm.getAscent()) / 2 - 2);

            g2.setColor(Color.BLACK);
            String start = String.valueOf(b.getStartTime());
            g2.drawString(start, x - fm.stringWidth(start) / 2, TOP + BAR_HEIGHT + 18);
            x += w;
        }
        if (!blocks.isEmpty()) {
            String end = String.valueOf(blocks.get(blocks.size() - 1).getEndTime());
            g2.setColor(Color.BLACK);
            g2.drawString(end, x - fm.stringWidth(end) / 2, TOP + BAR_HEIGHT + 18);
        }
        g2.dispose();
    }

    private Color colorFor(String label) {
        int n = 0;
        for (char c : label.toCharArray()) {
            if (Character.isDigit(c)) {
                n = n * 10 + (c - '0');
            }
        }
        return PALETTE[Math.abs(n - 1) % PALETTE.length];
    }
}
