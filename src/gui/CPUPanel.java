package gui;

import cpu.CPUResult;
import cpu.CPUScheduler;
import cpu.CPUScheduler.CPUProcess;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Input screen shared by every CPU scheduling algorithm (same layout as DiskPanel):
 * title on top, Input on the left, CPUResultPanel on the right.
 *
 * Processes are entered in a table: use Add Row / Remove Row, one row per process.
 * The Process ID is automatic (P1, P2, ...) and follows the row order.
 *
 * Only reads input, calls a CPUScheduler and hands the CPUResult to the result panel.
 * All scheduling logic lives in the algorithm classes in package cpu.
 */
public class CPUPanel extends JPanel {

    private static final int MAX_PROCESSES = 20;
    private static final int INITIAL_ROWS = 3;
    private static final int MAX_VALUE = 100000;
    private static final String DEFAULT_QUANTUM = "2";
    private static final int MAX_QUEUE_LEVEL = 2;

    private final CPUScheduler scheduler;
    private final CPUResultPanel resultPanel;

    private final DefaultTableModel inputModel;
    private final JTable inputTable;
    private final JTextField quantumField = new JTextField(DEFAULT_QUANTUM, 8);

    public CPUPanel(CPUScheduler scheduler, Runnable onBack) {
        this.scheduler = scheduler;
        this.resultPanel = new CPUResultPanel(scheduler);

        List<String> cols = new ArrayList<>();
        cols.add("Process ID");
        cols.add("Arrival Time");
        cols.add("Burst Time");
        if (scheduler.usesPriority()) {
            cols.add("Priority");
        }
        if (scheduler.usesQueueLevel()) {
            cols.add("Queue (1-" + MAX_QUEUE_LEVEL + ")");
        }
        inputModel = new DefaultTableModel(cols.toArray(new Object[0]), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column > 0; // the Process ID is automatic
            }
        };
        inputTable = new JTable(inputModel);
        inputTable.setRowHeight(24);
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        resetRows();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("CPU Scheduling - " + scheduler.getName() + " (" + scheduler.getType() + ")");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);
        add(buildInputPanel(onBack), BorderLayout.WEST);
        add(resultPanel, BorderLayout.CENTER);
    }

    // ---------- layout ----------

    private JPanel buildInputPanel(Runnable onBack) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createTitledBorder("Input"));

        JPanel topSection = new JPanel(new GridLayout(0, 1, 0, 6));
		
		//Description
        if (scheduler.usesQueueLevel()) {
            topSection.add(new JLabel(
                    "<html><b>Multi Level Queue:</b>"
					+"<br>Processes are assigned to separate queues."
					+"<br> Each queue follows its own scheduling algorithm.<br>"
					+"<br><b>Queues:</b>" 
					+"<br> Q1 = Round Robin (highest priority)"
					+"<br> Q2 = FCFS (lowest priority).</html>"
            ));
        }
		else if (scheduler.usesPriority()) {
            topSection.add(new JLabel(
            "<html><b>Priority Scheduling:</b> "
                    + "<br>Processes with lower priority numbers execute first. "
                    + "<br> Ties are resolved using earlier arrival time, then lower PID.</html>"
            ));
        }
		else if (scheduler.usesSJF()) {
			topSection.add(new JLabel(
					"<html><b>Shortest Job First (SJF):</b>"
							+ "<br> The process with the shortest burst time is executed first. "
							+ "<br> Longer processes wait until shorter processes are completed.</html>"
			));
		}

        // process table with Add Row / Remove Row
        JScrollPane tableScroll = new JScrollPane(inputTable);
        tableScroll.setPreferredSize(new Dimension(380, 220));

        JButton addBtn = new JButton("Add Row");
        addBtn.addActionListener(e -> addProcessRow());
        JButton removeBtn = new JButton("Remove Row");
        removeBtn.addActionListener(e -> removeProcessRow());
        JPanel rowButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        rowButtons.add(addBtn);
        rowButtons.add(removeBtn);

        JPanel tableBox = new JPanel(new BorderLayout(0, 6));
        tableBox.add(topSection, BorderLayout.NORTH);
        tableBox.add(tableScroll, BorderLayout.CENTER);
        tableBox.add(rowButtons, BorderLayout.SOUTH);

        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(6, 6, 6, 6);
        fields.add(tableBox, c);

        if (scheduler.usesTimeQuantum()) {
            c.gridy = 1;
            c.weightx = 0;
            c.fill = GridBagConstraints.HORIZONTAL;
            fields.add(labeled("Time quantum (Queue 1):", quantumField), c);
        }
        panel.add(fields, BorderLayout.CENTER);

        JButton run = new JButton("Run " + scheduler.getName());
        run.addActionListener(e -> runSimulation());
        JButton sample = new JButton("Load Sample Data");
        sample.addActionListener(e -> loadSample());
        JButton reset = new JButton("Reset / Clear");
        reset.addActionListener(e -> reset());
        JButton back = new JButton("Back to Menu");
        back.addActionListener(e -> onBack.run());

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
        buttons.add(run);
        buttons.add(sample);
        buttons.add(reset);
        buttons.add(back);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel labeled(String label, Component field) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    // ---------- table rows ----------

    private void addProcessRow() {
        stopEditing();
        if (inputModel.getRowCount() >= MAX_PROCESSES) {
            JOptionPane.showMessageDialog(this, "The maximum is " + MAX_PROCESSES + " processes.",
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object[] row = new Object[inputModel.getColumnCount()];
        row[0] = "P" + (inputModel.getRowCount() + 1);
        for (int col = 1; col < row.length; col++) {
            row[col] = "";
        }
        // Multilevel Queue: new processes default to queue 1
        if (scheduler.usesQueueLevel()) {
            row[row.length - 1] = "1";
        }
        inputModel.addRow(row);
    }

    private void removeProcessRow() {
        stopEditing();
        int selected = inputTable.getSelectedRow();
        int target = selected >= 0 ? selected : inputModel.getRowCount() - 1;
        if (target >= 0) {
            inputModel.removeRow(target);
        }
        // renumber P1, P2, ... so the PIDs follow the row order
        for (int r = 0; r < inputModel.getRowCount(); r++) {
            inputModel.setValueAt("P" + (r + 1), r, 0);
        }
    }

    private void resetRows() {
        inputModel.setRowCount(0);
        for (int i = 0; i < INITIAL_ROWS; i++) {
            addProcessRow();
        }
    }

    private void stopEditing() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
    }

    // ---------- actions ----------

    private void runSimulation() {
        try {
            List<CPUProcess> processes = parseProcesses();
            int quantum = scheduler.usesTimeQuantum() ? parseQuantum() : 0;
            CPUResult result = scheduler.schedule(processes, quantum);
            resultPanel.showResult(result);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSample() {
        // Practice data; row = {arrival, burst, priority, queue}.
        stopEditing();
        inputModel.setRowCount(0);
        for (int[] s : sampleData()) {
            addProcessRow();
            int r = inputModel.getRowCount() - 1;
            int col = 1;
            inputModel.setValueAt(String.valueOf(s[0]), r, col++);
            inputModel.setValueAt(String.valueOf(s[1]), r, col++);
            if (scheduler.usesPriority()) {
                inputModel.setValueAt(String.valueOf(s[2]), r, col++);
            }
            if (scheduler.usesQueueLevel()) {
                inputModel.setValueAt(String.valueOf(s[3]), r, col++);
            }
        }
        quantumField.setText(scheduler.usesQueueLevel() ? "3" : DEFAULT_QUANTUM);
        resultPanel.clear();
    }

	private int[][] sampleData() {
		if (scheduler.usesQueueLevel()) {
			// MLQ: {arrival, burst, priority (unused), queue}
			return new int[][] {{0, 5, 0, 1}, {0, 4, 0, 1}, {0, 9, 0, 2}, {10, 6, 0, 1}};
		}
		if (scheduler.usesPriority()) {
			// Priority (Preemptive): {arrival, burst, priority, queue (unused)}
			return new int[][] {{0, 8, 3, 1}, {1, 4, 1, 1}, {2, 3, 2, 1}, {4, 2, 0, 1}, {6, 3, 4, 1}};
		}
		// SJF: {arrival, burst, priority (unused), queue (unused)}
		return new int[][] {{0, 6, 0, 1}, {1, 3, 0, 1}, {2, 1, 0, 1}, {3, 2, 0, 1}};
	}

    private void reset() {
        stopEditing();
        resetRows();
        quantumField.setText(DEFAULT_QUANTUM);
        resultPanel.clear();
    }

    // ---------- input parsing ----------

    private List<CPUProcess> parseProcesses() {
        stopEditing();
        if (inputModel.getRowCount() == 0) {
            throw new IllegalArgumentException("Add at least one process.");
        }
        List<CPUProcess> list = new ArrayList<>();
        for (int r = 0; r < inputModel.getRowCount(); r++) {
            String label = "P" + (r + 1);
            int col = 1;
            int arrival = readCell(r, col++, label, "Arrival time", 0, MAX_VALUE);
            int burst = readCell(r, col++, label, "Burst time", 1, MAX_VALUE);
            int priority = scheduler.usesPriority()
                    ? readCell(r, col++, label, "Priority", 0, MAX_VALUE) : 0;
            int queue = scheduler.usesQueueLevel()
                    ? readCell(r, col++, label, "Queue", 1, MAX_QUEUE_LEVEL) : 1;
            list.add(new CPUProcess(r + 1, arrival, burst, priority, queue));
        }
        return list;
    }

    private int readCell(int row, int col, String label, String field, int min, int max) {
        Object raw = inputModel.getValueAt(row, col);
        String text = raw == null ? "" : raw.toString().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(label + ": " + field + " is empty. Please fill in every field.");
        }
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + ": " + field + " must be a whole number (no letters or decimals).");
        }
        if (value < min || value > max) {
            throw new IllegalArgumentException(label + ": " + field + " must be between " + min + " and " + max + ".");
        }
        return value;
    }

    private int parseQuantum() {
        String text = quantumField.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Time quantum cannot be empty.");
        }
        int q;
        try {
            q = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Time quantum must be a whole number.");
        }
        if (q < 1 || q > MAX_VALUE) {
            throw new IllegalArgumentException("Time quantum must be between 1 and " + MAX_VALUE + ".");
        }
        return q;
    }
}