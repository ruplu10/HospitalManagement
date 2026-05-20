import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.LinkedList;

// Simple Background Panel
class BGPanel extends JPanel {
    private Image bg;
    public BGPanel(LayoutManager layout, String imagePath) {
        super(layout);
        try {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) bg = ImageIO.read(imgFile);
        } catch (Exception e) { setBackground(new Color(240, 248, 255)); }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bg != null) g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
    }
}

public class HospitalGUI {
    private Management manager;
    private JFrame frame;
    private JTable patientTable;
    private DefaultTableModel tableModel;
    private JTextArea displayArea;
    private JTextArea rewardsArea;   // <-- NEW: class variable for rewards text area
    private JLabel statusBar;

    public HospitalGUI(Management manager) {
        this.manager = manager;
        initializeGUI();
    }

    private void initializeGUI() {
        frame = new JFrame("Hospital Management System");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(1300, 750);

        BGPanel mainPanel = new BGPanel(new BorderLayout(), "hospital_bg.png");
        frame.setContentPane(mainPanel);

        createMenuBar();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setOpaque(false);
        tabbedPane.addTab("Patient Management", createPatientManagementPanel());
        tabbedPane.addTab("Patient List", createPatientListPanel());
        tabbedPane.addTab("Critical Queue", createCriticalQueuePanel());
        tabbedPane.addTab("Rewards", createRewardsPanel());
        tabbedPane.addTab("Statistics", createStatisticsPanel());

        // Add a change listener to update rewards when the Rewards tab is selected
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 3) { // index of Rewards tab
                updateRewardsDisplay();
            }
        });

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        statusBar = new JLabel(" Ready - Total Patients: " + manager.getTotalPatients());
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setPreferredSize(new Dimension(frame.getWidth(), 25));
        statusBar.setBackground(new Color(240, 240, 240));
        statusBar.setOpaque(true);
        frame.add(statusBar, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        refreshAll();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("💾 Save to File");
        saveItem.addActionListener(e -> saveData());
        JMenuItem exitItem = new JMenuItem("🚪 Exit");
        exitItem.addActionListener(e -> frame.dispose());
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu sortMenu = new JMenu("Sort");
        JMenuItem sortByNameItem = new JMenuItem("🔤 Sort by Name");
        sortByNameItem.addActionListener(e -> sortByName());
        JMenuItem sortByHealthItem = new JMenuItem("📊 Sort by Health Score");
        sortByHealthItem.addActionListener(e -> sortByHealth());
        sortMenu.add(sortByNameItem);
        sortMenu.add(sortByHealthItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("ℹ️ About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(sortMenu);
        menuBar.add(helpMenu);
        frame.setJMenuBar(menuBar);
    }

    private JPanel createPatientManagementPanel() {
        // ... (unchanged from your original, keep as is) ...
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel titleLabel = new JLabel("Patient Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(0, 102, 204));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        String[] labels = {"Patient ID:", "Name:", "Age:", "Disease:", "Health Score (0-100):", "Assigned Doctor:", "Registered By:"};
        JTextField[] fields = new JTextField[labels.length];

        for (int i = 0; i < labels.length; i++) {
            gbc.gridwidth = 1;
            gbc.gridx = 0; gbc.gridy = i + 1;
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Arial", Font.BOLD, 12));
            panel.add(label, gbc);
            gbc.gridx = 1;
            fields[i] = new JTextField(20);
            panel.add(fields[i], gbc);
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setOpaque(false);

        JButton addButton = createStyledButton("➕ Add Patient", new Color(76, 175, 80));
        addButton.addActionListener(e -> { addPatientFromFields(fields); clearFields(fields); });

        JButton searchByIdButton = createStyledButton("🔍 Search by ID", new Color(33, 150, 243));
        searchByIdButton.addActionListener(e -> searchByIdDialog());

        JButton searchByNameButton = createStyledButton("🔍 Search by Name", new Color(33, 150, 243));
        searchByNameButton.addActionListener(e -> searchByNameDialog());

        JButton updateButton = createStyledButton("✏️ Update Health", new Color(255, 152, 0));
        updateButton.addActionListener(e -> updateHealthDialog());

        JButton deleteButton = createStyledButton("🗑️ Delete Patient", new Color(244, 67, 54));
        deleteButton.addActionListener(e -> deletePatientDialog());

        buttonPanel.add(addButton);
        buttonPanel.add(searchByIdButton);
        buttonPanel.add(searchByNameButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        gbc.gridx = 0; gbc.gridy = labels.length + 1; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        JButton evaluateButton = createStyledButton("⏰ Run Periodic Evaluation", new Color(156, 39, 176));
        evaluateButton.addActionListener(e -> runEvaluation());
        gbc.gridy = labels.length + 2;
        panel.add(evaluateButton, gbc);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return button;
    }

    private JPanel createPatientListPanel() {
        // ... (unchanged) ...
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Name", "Age", "Disease", "Health", "Status", "Doctor", "Points", "Registered By"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        patientTable = new JTable(tableModel);
        patientTable.setFont(new Font("Arial", Font.PLAIN, 12));
        patientTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        patientTable.setRowHeight(25);
        patientTable.setOpaque(false);
        patientTable.setBackground(new Color(255, 255, 255, 200));

        patientTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    String status = (String) tableModel.getValueAt(row, 5);
                    if ("Critical".equals(status)) c.setBackground(new Color(255, 200, 200, 200));
                    else if ("Observation".equals(status)) c.setBackground(new Color(255, 240, 200, 200));
                    else c.setBackground(new Color(200, 255, 200, 200));
                }
                return c;
            }
        });

        patientTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = patientTable.getSelectedRow();
                    if (row != -1) showPatientDetails((int) tableModel.getValueAt(row, 0));
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(patientTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);
        JButton refreshButton = new JButton("🔄 Refresh List");
        refreshButton.addActionListener(e -> refreshPatientTable());
        JButton viewDetailsButton = new JButton("📄 View Details");
        viewDetailsButton.addActionListener(e -> {
            int row = patientTable.getSelectedRow();
            if (row != -1) showPatientDetails((int) tableModel.getValueAt(row, 0));
            else JOptionPane.showMessageDialog(frame, "Please select a patient first!");
        });
        buttonPanel.add(refreshButton);
        buttonPanel.add(viewDetailsButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCriticalQueuePanel() {
        // ... (unchanged) ...
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        displayArea = new JTextArea();
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        displayArea.setEditable(false);
        displayArea.setOpaque(false);
        displayArea.setBackground(new Color(255, 255, 255, 220));

        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);
        JButton viewQueueButton = new JButton("👀 View Critical Queue");
        viewQueueButton.addActionListener(e -> viewCriticalQueue());
        JButton processButton = createStyledButton("🏥 Process Next Critical Patient", new Color(244, 67, 54));
        processButton.addActionListener(e -> processNextCritical());
        JButton refreshButton = new JButton("🔄 Refresh");
        refreshButton.addActionListener(e -> viewCriticalQueue());
        buttonPanel.add(viewQueueButton);
        buttonPanel.add(processButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ================== MODIFIED REWARDS PANEL ==================
    private JPanel createRewardsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        rewardsArea = new JTextArea();
        rewardsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        rewardsArea.setEditable(false);
        rewardsArea.setOpaque(false);
        rewardsArea.setBackground(new Color(255, 255, 255, 220));

        JScrollPane scrollPane = new JScrollPane(rewardsArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Optional manual refresh button (still useful)
        JButton refreshRewardsButton = new JButton("🔄 Refresh Rewards");
        refreshRewardsButton.addActionListener(e -> updateRewardsDisplay());
        panel.add(refreshRewardsButton, BorderLayout.SOUTH);

        // Initial load
        updateRewardsDisplay();

        return panel;
    }

    // NEW: Method to update the rewards display
    private void updateRewardsDisplay() {
        if (rewardsArea == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════\n");
        sb.append("                  REWARD POINTS                      \n");
        sb.append("═══════════════════════════════════════════════════\n\n");

        if (manager.getTotalPatients() == 0) {
            sb.append("   No patients in the system.\n");
            sb.append("   Please add patients using the Patient Management tab.\n");
        } else {
            for (Patient p : manager.getPatients()) {
                String name = p.getName();
                int id = p.getId();
                int points = p.getRewardPoints();
                sb.append(String.format("   %-20s (ID: %-5d)  %5d points\n", name, id, points));
            }
            sb.append("\n───────────────────────────────────────────────\n");
            sb.append(String.format("   Total Reward Points Distributed: %d\n", manager.getTotalRewardPoints()));
        }
        sb.append("\n═══════════════════════════════════════════════════");
        rewardsArea.setText(sb.toString());
    }

    private JPanel createStatisticsPanel() {
        // ... (unchanged) ...
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel statsLabel = new JLabel("📊 Hospital Statistics Dashboard");
        statsLabel.setFont(new Font("Arial", Font.BOLD, 20));
        statsLabel.setForeground(new Color(0, 102, 204));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(statsLabel, gbc);

        JTextArea statsArea = new JTextArea(15, 45);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statsArea.setEditable(false);
        statsArea.setOpaque(false);
        statsArea.setBackground(new Color(255, 255, 255, 220));

        JButton refreshStatsButton = createStyledButton("🔄 Refresh Statistics", new Color(33, 150, 243));
        refreshStatsButton.addActionListener(e -> { updateStatisticsArea(statsArea); updateStatusBar(); });

        JScrollPane scrollPane = new JScrollPane(statsArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(scrollPane, gbc);
        gbc.gridy = 2;
        panel.add(refreshStatsButton, gbc);

        updateStatisticsArea(statsArea);
        return panel;
    }

    // Helper methods (most are unchanged except refreshAll now calls updateRewardsDisplay)
    private void updateStatisticsArea(JTextArea statsArea) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n┌─────────────────────────────────────────────────────────────┐\n");
        sb.append("│                    PATIENT STATISTICS                       │\n");
        sb.append("├─────────────────────────────────────────────────────────────┤\n");
        int total = manager.getTotalPatients();
        int stable = manager.getStableCount();
        int obs = manager.getObservationCount();
        int crit = manager.getCriticalCount();
        sb.append(String.format("│  Total Patients:              %-35d │\n", total));
        sb.append(String.format("│  Stable (Health > 80):        %-35d │\n", stable));
        sb.append(String.format("│  Observation (50-80):         %-35d │\n", obs));
        sb.append(String.format("│  Critical (< 50):             %-35d │\n", crit));
        sb.append("├─────────────────────────────────────────────────────────────┤\n");
        sb.append(String.format("│  Average Health Score:        %-35.1f │\n", manager.getAverageHealthScore()));
        sb.append(String.format("│  Critical Queue Size:         %-35d │\n", manager.getCriticalQueueSize()));
        sb.append(String.format("│  Total Reward Points:         %-35d │\n", manager.getTotalRewardPoints()));
        sb.append("└─────────────────────────────────────────────────────────────┘\n");
        statsArea.setText(sb.toString());
    }

    private void addPatientFromFields(JTextField[] fields) {
        try {
            int id = Integer.parseInt(fields[0].getText().trim());
            String name = fields[1].getText().trim();
            int age = Integer.parseInt(fields[2].getText().trim());
            String disease = fields[3].getText().trim();
            int score = Integer.parseInt(fields[4].getText().trim());
            String doctor = fields[5].getText().trim();
            String regBy = fields[6].getText().trim();
            if (name.isEmpty() || disease.isEmpty() || doctor.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill all required fields!"); return;
            }
            if (age < 0 || age > 100) { JOptionPane.showMessageDialog(frame, "Age 0-100!"); return; }
            if (score < 0 || score > 100) { JOptionPane.showMessageDialog(frame, "Health score 0-100!"); return; }
            if (manager.searchPatient(id) != null) { JOptionPane.showMessageDialog(frame, "ID exists!"); return; }
            if (regBy.isEmpty()) regBy = "GUI User";
            Patient p = new Patient(id, name, age, disease, score, doctor, regBy);
            manager.addPatient(p, true);
            JOptionPane.showMessageDialog(frame, "✅ Patient added!");
            refreshAll();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Please enter valid numbers!");
        }
    }

    private void searchByIdDialog() {
        String idStr = JOptionPane.showInputDialog(frame, "Enter Patient ID:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr.trim());
                Patient p = manager.searchPatient(id);
                if (p != null) showPatientDetails(id);
                else JOptionPane.showMessageDialog(frame, "❌ Patient not found!");
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(frame, "Invalid ID!"); }
        }
    }

    private void searchByNameDialog() {
        String name = JOptionPane.showInputDialog(frame, "Enter Patient Name:");
        if (name != null && !name.trim().isEmpty()) {
            Patient p = manager.searchPatientByName(name.trim());
            if (p != null) showPatientDetails(p.getId());
            else JOptionPane.showMessageDialog(frame, "❌ Patient not found with name: " + name);
        }
    }

    private void updateHealthDialog() {
        String idStr = JOptionPane.showInputDialog(frame, "Enter Patient ID:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr.trim());
                Patient p = manager.searchPatient(id);
                if (p != null) {
                    String newScoreStr = JOptionPane.showInputDialog(frame,
                        "Current Health: " + p.getHealthScore() + "\nStatus: " + p.getStatus() +
                        "\n\nEnter New Health Score (0-100):");
                    if (newScoreStr != null) {
                        int newScore = Integer.parseInt(newScoreStr.trim());
                        if (newScore >= 0 && newScore <= 100) {
                            manager.updateHealth(id, newScore);
                            JOptionPane.showMessageDialog(frame, "✅ Health updated!\nNew Status: " + p.getStatus());
                            refreshAll();
                        } else JOptionPane.showMessageDialog(frame, "Score must be 0-100!");
                    }
                } else JOptionPane.showMessageDialog(frame, "Patient not found!");
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(frame, "Invalid input!"); }
        }
    }

    private void deletePatientDialog() {
        String idStr = JOptionPane.showInputDialog(frame, "Enter Patient ID to delete:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr.trim());
                Patient p = manager.searchPatient(id);
                if (p != null) {
                    int confirm = JOptionPane.showConfirmDialog(frame,
                        "Delete " + p.getName() + " (ID: " + id + ")?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        manager.deletePatient(id);
                        JOptionPane.showMessageDialog(frame, "✅ Patient deleted!");
                        refreshAll();
                    }
                } else JOptionPane.showMessageDialog(frame, "Patient not found!");
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(frame, "Invalid ID!"); }
        }
    }

    private void showPatientDetails(int id) {
        Patient p = manager.searchPatient(id);
        if (p == null) return;
        JDialog dialog = new JDialog(frame, "Patient Details", true);
        dialog.setSize(400, 450);
        dialog.setLayout(new BorderLayout());
        JTextArea details = new JTextArea();
        details.setEditable(false);
        details.setFont(new Font("Monospaced", Font.PLAIN, 12));
        StringBuilder sb = new StringBuilder();
        sb.append("PATIENT INFORMATION\n==================\n\n");
        sb.append("ID: ").append(p.getId()).append("\nName: ").append(p.getName()).append("\nAge: ").append(p.getAge());
        sb.append("\nDisease: ").append(p.getDisease()).append("\nHealth Score: ").append(p.getHealthScore());
        sb.append("\nStatus: ").append(p.getStatus()).append("\nDoctor: ").append(p.getAssignedDoctor());
        sb.append("\nReward Points: ").append(p.getRewardPoints()).append("\nRegistered By: ").append(p.getRegisteredBy());
        details.setText(sb.toString());
        dialog.add(new JScrollPane(details), BorderLayout.CENTER);
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        dialog.add(closeButton, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    private void refreshPatientTable() {
        tableModel.setRowCount(0);
        for (Patient p : manager.getPatients()) {
            tableModel.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getDisease(),
                    p.getHealthScore(), p.getStatus(), p.getAssignedDoctor(),
                    p.getRewardPoints(), p.getRegisteredBy()});
        }
    }

    private void viewCriticalQueue() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== CRITICAL PATIENT QUEUE (FIFO) ===\n\n");
        LinkedList<Patient> queue = manager.getCriticalQueue();
        if (queue.isEmpty()) sb.append("No critical patients in queue.\n");
        else { int pos = 1; for (Patient p : queue) sb.append(String.format("%d. %s (ID: %d) - Health: %d\n", pos++, p.getName(), p.getId(), p.getHealthScore())); }
        displayArea.setText(sb.toString());
    }

    private void processNextCritical() {
        if (manager.getCriticalQueue().isEmpty()) { JOptionPane.showMessageDialog(frame, "No critical patients in queue!"); return; }
        manager.processNextCritical();
        refreshAll();
        JOptionPane.showMessageDialog(frame, "✅ Treatment completed!\nCheck console for details.");
    }

    private void runEvaluation() { manager.runEvaluations(); refreshAll(); JOptionPane.showMessageDialog(frame, "Periodic evaluation completed!\nCheck console."); }
    private void sortByName() { manager.sortByName(); refreshPatientTable(); JOptionPane.showMessageDialog(frame, "Sorted by name!"); }
    private void sortByHealth() { manager.sortByHealthScore(); refreshPatientTable(); JOptionPane.showMessageDialog(frame, "Sorted by health score!"); }
    private void saveData() { FileHandler.savePatients("patients.csv", manager); JOptionPane.showMessageDialog(frame, "Data saved!"); }
    private void showAboutDialog() { JOptionPane.showMessageDialog(frame, "Hospital Management System v3.0\nICT711 Programming"); }
    private void clearFields(JTextField[] fields) { for (JTextField f : fields) f.setText(""); }
    
    // MODIFIED: refreshAll now also updates the rewards display
    private void refreshAll() { 
        refreshPatientTable(); 
        viewCriticalQueue(); 
        updateRewardsDisplay();   // <-- ADDED
        updateStatusBar(); 
    }
    
    private void updateStatusBar() { statusBar.setText(" Ready - Total: " + manager.getTotalPatients() + " | Critical: " + manager.getCriticalCount() + " | Observation: " + manager.getObservationCount() + " | Stable: " + manager.getStableCount()); }
}