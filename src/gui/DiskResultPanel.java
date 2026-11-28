package gui;

import disk.DiskResult;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

/**
 * Output side of a disk screen: head-path graph on top, step table in the
 * middle, summary at the bottom.
 */
public class DiskResultPanel extends JPanel {

    private final JTextArea summaryArea = new JTextArea(4, 40);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[] {"Step", "From", "To", "Head Movement", "Stop Type"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final PathGraph graph = new PathGraph();

    public DiskResultPanel() {
        setLayout(new BorderLayout());
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBackground(getBackground());
        summaryArea.setBorder(BorderFactory.createTitledBorder("Results"));

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        JScrollPane stepsScroll = new JScrollPane(table);

        JPanel graphPanel = new JPanel(new BorderLayout());
        graphPanel.setBorder(BorderFactory.createTitledBorder("Head path (cylinder position vs. step)"));
        graphPanel.add(graph, BorderLayout.CENTER);

        // Inner split: steps in the middle, summary at the bottom.
        // Weight 1.0 gives all extra space to the steps table.
        JSplitPane lower = new JSplitPane(JSplitPane.VERTICAL_SPLIT, stepsScroll, summaryArea);
        lower.setResizeWeight(0.7);

        // Outer split: graph on top, everything else below.
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, graphPanel, lower);
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);
    }

    public void showResult(DiskResult result, int diskSize, double seekRate) {
        List<Integer> path = result.getPath();
        List<Integer> steps = result.getStepMovement();
        List<Integer> order = result.getServiceOrder();

        tableModel.setRowCount(0);
        int served = 0;
        for (int i = 1; i < path.size(); i++) {
            int to = path.get(i);
            String type;
            if (served < order.size() && order.get(served) == to) {
                type = "Request";
                served++;
            } else {
                type = "Disk end";
            }
            tableModel.addRow(new Object[] {i, path.get(i - 1), to, steps.get(i - 1), type});
        }

        double seekTime = result.getTotalMovement() * seekRate;
        StringBuilder sequence = new StringBuilder();
        for (int i = 0; i < order.size(); i++) {
            if (i > 0) {
                sequence.append(", ");
            }
            sequence.append(order.get(i));
        }
        summaryArea.setText(
                "Seek sequence: " + sequence + "\n"
                + "Total head movement: " + result.getTotalMovement() + " cylinders\n"
                + String.format(Locale.US, "Average seek distance: %.2f cylinders%n", result.getAverageSeek())
                + String.format(Locale.US, "Total seek time: %.2f ms", seekTime));

        graph.setData(path, diskSize);
    }

    public void clear() {
        summaryArea.setText("");
        tableModel.setRowCount(0);
        graph.clear();
    }

    /** Draws the head path: cylinder on the horizontal axis, time (step) going downward. */
    private static class PathGraph extends JPanel {
        private static final int MARGIN_X = 30;
        private static final int MARGIN_TOP = 40;
        private static final int MARGIN_BOTTOM = 20;

        private List<Integer> path = new ArrayList<>();
        private int diskSize;

        PathGraph() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(600, 260));
        }

        void setData(List<Integer> newPath, int newDiskSize) {
            path = new ArrayList<>(newPath);
            diskSize = newDiskSize;
            repaint();
        }

        void clear() {
            path = new ArrayList<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (path.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("Run the simulation to see the head path.", MARGIN_X, getHeight() / 2);
                return;
            }

            int width = getWidth() - 2 * MARGIN_X;
            int height = getHeight() - MARGIN_TOP - MARGIN_BOTTOM;
            int axisY = MARGIN_TOP - 12;

            g2.setColor(Color.DARK_GRAY);
            g2.drawLine(MARGIN_X, axisY, MARGIN_X + width, axisY);
            g2.drawString("0", MARGIN_X - 3, axisY - 4);
            String last = String.valueOf(diskSize - 1);
            g2.drawString(last, MARGIN_X + width - g2.getFontMetrics().stringWidth(last) + 3, axisY - 4);

            int[] xs = new int[path.size()];
            int[] ys = new int[path.size()];
            for (int i = 0; i < path.size(); i++) {
                xs[i] = MARGIN_X + (int) Math.round((double) path.get(i) * width / Math.max(1, diskSize - 1));
                ys[i] = MARGIN_TOP + (path.size() == 1 ? 0
                        : (int) Math.round((double) i * height / (path.size() - 1)));
            }

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(30, 100, 200));
            for (int i = 1; i < path.size(); i++) {
                g2.drawLine(xs[i - 1], ys[i - 1], xs[i], ys[i]);
            }

            g2.setStroke(new BasicStroke(1f));
            for (int i = 0; i < path.size(); i++) {
                g2.setColor(i == 0 ? new Color(0, 150, 0) : new Color(200, 40, 40));
                g2.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
                g2.setColor(Color.BLACK);
                g2.drawString(String.valueOf(path.get(i)), xs[i] + 7, ys[i] - 4);
            }
        }
    }
}