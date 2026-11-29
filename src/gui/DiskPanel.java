package gui;

import disk.DiskResult;
import disk.DiskScheduler;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Shared input screen for disk scheduling algorithms. */
public class DiskPanel extends JPanel {

    private static final int MAX_REQUESTS = 50;
    private static final String DEFAULT_DISK_SIZE = "200";
    private static final String DEFAULT_SEEK_RATE = "1";

    private final DiskScheduler scheduler;
    private final DiskResultPanel resultPanel = new DiskResultPanel();
    private final JTextArea requestsArea = new JTextArea(5, 18);
    private final JTextField headField = new JTextField(8);
    private final JTextField diskSizeField = new JTextField(DEFAULT_DISK_SIZE, 8);
    private final JTextField seekRateField = new JTextField(DEFAULT_SEEK_RATE, 8);
    private final JComboBox<String> directionBox =
            new JComboBox<>(new String[] {"Left", "Right"});

    public DiskPanel(DiskScheduler scheduler, Runnable onBack) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Disk Scheduling - " + scheduler.getName());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);
        add(buildInputPanel(onBack), BorderLayout.WEST);
        add(resultPanel, BorderLayout.CENTER);
    }

    private JPanel buildInputPanel(Runnable onBack) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createTitledBorder("Input"));
        requestsArea.setLineWrap(true);
        requestsArea.setWrapStyleWord(true);

        JPanel fields = new JPanel(new GridBagLayout());
        addRow(fields, 0, "Request queue (cylinders, separated by spaces or commas):",
                new JScrollPane(requestsArea));
        addRow(fields, 1, "Initial head position:", headField);
        addRow(fields, 2, "Disk size (cylinders):", diskSizeField);
        addRow(fields, 3, "Seek rate (ms per cylinder):", seekRateField);
        addRow(fields, 4, "Initial direction:", directionBox);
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

    private void addRow(JPanel panel, int row, String label, Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row * 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 6, 0, 6);
        panel.add(new JLabel(label), c);

        c.gridy = row * 2 + 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.insets = new Insets(2, 6, 4, 6);
        panel.add(field, c);
    }

    private void runSimulation() {
        try {
            int diskSize = parseInt(diskSizeField, "Disk size");
            int head = parseInt(headField, "Initial head position");
            double seekRate = parsePositiveDouble(seekRateField, "Seek rate");
            List<Integer> requests = parseRequests();
            DiskScheduler.Direction direction = directionBox.getSelectedIndex() == 0
                    ? DiskScheduler.Direction.LEFT : DiskScheduler.Direction.RIGHT;

            DiskResult result = scheduler.schedule(requests, head, diskSize, direction);
            resultPanel.showResult(result, diskSize, seekRate);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSample() {
        requestsArea.setText("176 79 34 60 92 11 41 114");
        headField.setText("50");
        diskSizeField.setText("200");
        seekRateField.setText("1");
        directionBox.setSelectedIndex(0);
    }

    private void reset() {
        requestsArea.setText("");
        headField.setText("");
        diskSizeField.setText(DEFAULT_DISK_SIZE);
        seekRateField.setText(DEFAULT_SEEK_RATE);
        directionBox.setSelectedIndex(0);
        resultPanel.clear();
    }

    private int parseInt(JTextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(name + " cannot be empty.");
        }
        try {
            int value = Integer.parseInt(text);
            if (value < 0) {
                throw new IllegalArgumentException(name + " cannot be negative.");
            }
            return value;
		} catch (NumberFormatException e) {
			if (text.startsWith("-")) {
				throw new IllegalArgumentException(name + " cannot be negative.");
			}
			if (text.matches("\\d+")) {
				throw new IllegalArgumentException(name + " is too large.");
			}
			throw new IllegalArgumentException(name + " must be a whole number.");
		}
    }

    private double parsePositiveDouble(JTextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(name + " cannot be empty.");
        }
        try {
            double value = Double.parseDouble(text);
            if (!Double.isFinite(value) || value <= 0) {
                throw new IllegalArgumentException(name + " must be a positive number.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a valid number.");
        }
    }

    private List<Integer> parseRequests() {
        String text = requestsArea.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Request queue is empty. Enter at least one cylinder number.");
        }
        String[] tokens = text.split("[,\\s]+");
        if (tokens.length > MAX_REQUESTS) {
            throw new IllegalArgumentException("Too many requests. The maximum is " + MAX_REQUESTS + ".");
        }
        List<Integer> requests = new ArrayList<>();
        for (String token : tokens) {
            try {
                requests.add(Integer.parseInt(token));
			} catch (NumberFormatException e) {
				if (token.matches("-?\\d+")) {
					throw new IllegalArgumentException("Request " + token + " is out of range.");
				}
				throw new IllegalArgumentException("\"" + token + "\" is not a valid cylinder number.");
			}
        }
        return requests;
    }
}
