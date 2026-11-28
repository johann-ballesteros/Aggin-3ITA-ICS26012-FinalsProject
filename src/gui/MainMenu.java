package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Main menu screen: the four assigned-algorithm groups plus About and Exit.
 * It only reports which screen was chosen; MainFrame decides what to show.
 */
public class MainMenu extends JPanel {

    public static final String SJF = "sjf";
    public static final String PRIORITY = "priority";
    public static final String MLQ = "mlq";
    public static final String LOOK = "look";
    public static final String SCAN = "scan";
    public static final String ABOUT = "about";

    public MainMenu(Consumer<String> onNavigate) {
        setLayout(new BorderLayout(10, 25));
        setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        JLabel title = new JLabel("CPU and Disk Scheduling Simulator", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        JLabel subtitle = new JLabel("ICS26012 - Operating Systems", SwingConstants.CENTER);
        subtitle.setFont(subtitle.getFont().deriveFont(14f));
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.add(title);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        JPanel groups = new JPanel(new GridLayout(1, 2, 30, 0));
        groups.add(buildSection("CPU Scheduling", onNavigate, new String[][] {
                {"Shortest Job First (SJF)", SJF},
                {"Priority (Preemptive)", PRIORITY},
                {"Multilevel Queue (MLQ)", MLQ}}));
        groups.add(buildSection("Disk Scheduling", onNavigate, new String[][] {
                {"LOOK", LOOK},
                {"SCAN", SCAN}}));
        add(groups, BorderLayout.CENTER);

        JButton about = new JButton("About");
        about.addActionListener(e -> onNavigate.accept(ABOUT));
        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> System.exit(0));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottom.add(about);
        bottom.add(exit);
        add(bottom, BorderLayout.SOUTH);
    }

    /** One titled group of menu buttons. Each item is {label, screen key}. */
    private JPanel buildSection(String title, Consumer<String> onNavigate, String[][] items) {
        JPanel section = new JPanel(new GridLayout(0, 1, 0, 12));
        section.setBorder(BorderFactory.createTitledBorder(title));
        for (String[] item : items) {
            JButton button = new JButton(item[0]);
            button.setFont(button.getFont().deriveFont(16f));
            button.setPreferredSize(new Dimension(260, 50));
            String key = item[1];
            button.addActionListener(e -> onNavigate.accept(key));
            section.add(button);
        }
        return section;
    }
}
