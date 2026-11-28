package gui;

import cpu.MultiLevelQueue;
import cpu.PriorityPreemptive;
import cpu.SJF;
import disk.LOOK;
import disk.SCAN;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Application window and integration point of all modules.
 * Each screen is a JPanel registered under a key in a CardLayout.
 * To add an algorithm: create its scheduler class, then add one line in the constructor.
 */
public class MainFrame extends JFrame {

    private static final String KEY_MENU = "menu";

    private static final String GROUP_NAME = "Aggin";
    private static final String[] MEMBERS = {
        "Johann Sebastian Ballesteros - Leader - SCAN",
        "Eyric Jan Bandong - Documentation Lead - Shortest Job First",
        "Sam Aeron Certeza - Video Lead - LOOK",
        "Dominic Cyrus Lu - Testing Lead - Multilevel Queue",
        "Matthew Velasco - Testing Lead - Priority Preemptive"
    };

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    public MainFrame() {
        super("Aggin CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Runnable back = this::showMenu;

        root.add(new MainMenu(this::show), KEY_MENU);
        root.add(buildAbout(back), MainMenu.ABOUT);

        // CPU scheduling modules
        root.add(new CPUPanel(new SJF(), back), MainMenu.SJF);
        root.add(new CPUPanel(new PriorityPreemptive(), back), MainMenu.PRIORITY);
        root.add(new CPUPanel(new MultiLevelQueue(), back), MainMenu.MLQ);

        // Disk scheduling modules
        root.add(new DiskPanel(new LOOK(), back), MainMenu.LOOK);
        root.add(new DiskPanel(new SCAN(), back), MainMenu.SCAN);

        add(root);
        setMinimumSize(new Dimension(900, 620));
        setSize(1100, 720);
        setLocationRelativeTo(null);
    }

    private void show(String key) {
        cards.show(root, key);
    }

    private void showMenu() {
        show(KEY_MENU);
    }

    /** About screen: group name and members. */
    private JPanel buildAbout(Runnable onBack) {
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 30, 60));

        JLabel title = new JLabel("About", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        panel.add(title, BorderLayout.NORTH);

        JPanel info = new JPanel(new GridLayout(0, 1, 0, 8));
        info.add(centered("ICS26012 - Operating Systems"));
        info.add(centered("CPU and Disk Scheduling Simulator"));
        info.add(centered("Group Name: " + GROUP_NAME));
        info.add(centered(" "));
        info.add(centered("Members:"));
        for (String member : MEMBERS) {
            info.add(centered(member));
        }
        panel.add(info, BorderLayout.CENTER);

        JButton back = new JButton("Back to Menu");
        back.addActionListener(e -> onBack.run());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.add(back);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel centered(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(15f));
        return label;
    }
}
