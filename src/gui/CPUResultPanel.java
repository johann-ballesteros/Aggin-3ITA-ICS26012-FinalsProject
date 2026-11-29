package gui;

import cpu.CPUResult;
import cpu.CPUScheduler;
import cpu.CPUScheduler.CPUProcess;

import java.awt.BorderLayout;
import java.awt.Dimension;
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
 * Output side of a CPU screen: Gantt chart on top, per-process table in the
 * middle, summary metrics at the bottom.
 * Only displays a CPUResult; it does no scheduling.
 */
public class CPUResultPanel extends JPanel {

    private final CPUScheduler scheduler;
    private final JTextArea summaryArea = new JTextArea(6, 40);
    private final DefaultTableModel tableModel;
    private final GanttChartPanel gantt = new GanttChartPanel();

    public CPUResultPanel(CPUScheduler scheduler) {
        this.scheduler = scheduler;

        List<String> cols = new ArrayList<>();
        cols.add("Process ID");
        cols.add("Arrival Time");
        cols.add("Burst Time");
        if (scheduler.usesPriority()) {
            cols.add("Priority");
        }
        if (scheduler.usesQueueLevel()) {
            cols.add("Queue");
        }
        cols.add("Completion Time");
        cols.add("Turnaround Time");
        cols.add("Waiting Time");
        cols.add("Response Time");
        tableModel = new DefaultTableModel(cols.toArray(new Object[0]), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        setLayout(new BorderLayout());

        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBackground(getBackground());
        summaryArea.setBorder(BorderFactory.createTitledBorder("Results"));

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        JScrollPane tableScroll = new JScrollPane(table);

        JScrollPane ganttScroll = new JScrollPane(gantt);
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt chart (time scale, idle shown)"));
        ganttScroll.setPreferredSize(new Dimension(400, 160));

        // Inner split: table in the middle, summary at the bottom.
        // Weight 0.7 gives all extra space to the table; the summary keeps its size.
        JSplitPane lower = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, summaryArea);
        lower.setResizeWeight(0.7);

        // Outer split: chart on top, everything else below.
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, ganttScroll, lower);
        split.setResizeWeight(0.3);
        add(split, BorderLayout.CENTER);
    }

    public void showResult(CPUResult result) {
        tableModel.setRowCount(0);
        for (CPUResult.Row r : result.getRows()) {
            CPUProcess p = r.getProcess();
            List<Object> row = new ArrayList<>();
            row.add(p.getLabel());
            row.add(p.getArrivalTime());
            row.add(p.getBurstTime());
            if (scheduler.usesPriority()) {
                row.add(p.getPriority());
            }
            if (scheduler.usesQueueLevel()) {
                row.add(p.getQueueLevel());
            }
            row.add(r.getCompletionTime());
            row.add(r.getTurnaroundTime());
            row.add(r.getWaitingTime());
            row.add(r.getResponseTime());
            tableModel.addRow(row.toArray());
        }

        summaryArea.setText(
                String.format(Locale.US, "Avg. Completion Time: %.2f ms%n", result.getAverageCompletionTime())
                + String.format(Locale.US, "Avg. Turnaround Time: %.2f ms%n", result.getAverageTurnaroundTime())
                + String.format(Locale.US, "Avg. Waiting Time: %.2f ms%n", result.getAverageWaitingTime())
                + String.format(Locale.US, "Avg. Response Time: %.2f ms%n", result.getAverageResponseTime())
                + String.format(Locale.US, "CPU Utilization: %.2f%%%n", result.getCpuUtilization())
                + String.format(Locale.US, "Throughput: %.4f processes/ms (total time %d ms)",
                        result.getThroughput(), result.getTotalTime()));

        gantt.setBlocks(result.getGantt());
    }

    public void clear() {
        summaryArea.setText("");
        tableModel.setRowCount(0);
        gantt.clear();
    }
}