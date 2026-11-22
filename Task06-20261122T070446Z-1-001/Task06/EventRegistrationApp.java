import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.sql.*;
import java.util.concurrent.ExecutionException;

public class EventRegistrationApp extends JFrame {
    private final JTextField studentId = new JTextField(12);
    private final JTextField studentName = new JTextField(12);
    private final JComboBox<String> eventBox =
            new JComboBox<>(new String[]{"Tech Fest", "Code Challenge", "Project Expo"});
    private final JComboBox<String> filterBox =
            new JComboBox<>(new String[]{"All", "Tech Fest", "Code Challenge", "Project Expo"});
    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"ID", "Student ID", "Student Name", "Event"}, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
    private final JTable table = new JTable(model);
    private final JLabel status = new JLabel("Ready");

    public EventRegistrationApp() {
        super("Campus Event Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JMenuBar menuBar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem export = new JMenuItem("Export CSV");
        JMenuItem exit = new JMenuItem("Exit");
        file.add(export);
        file.add(exit);
        menuBar.add(file);
        setJMenuBar(menuBar);

        JPanel registration = new JPanel(new FlowLayout(FlowLayout.LEFT));
        registration.setBorder(BorderFactory.createTitledBorder("Student registration"));
        registration.add(new JLabel("Student ID:"));
        registration.add(studentId);
        registration.add(new JLabel("Name:"));
        registration.add(studentName);
        registration.add(new JLabel("Event:"));
        registration.add(eventBox);
        JButton register = new JButton("Register");
        registration.add(register);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Filter event:"));
        filter.add(filterBox);
        JButton applyFilter = new JButton("Apply Filter");
        filter.add(applyFilter);

        JPanel north = new JPanel(new BorderLayout());
        north.add(registration, BorderLayout.NORTH);
        north.add(filter, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        register.addActionListener(e -> registerStudent());
        applyFilter.addActionListener(e -> loadRegistrations());
        export.addActionListener(e -> exportCsv());
        exit.addActionListener(e -> dispose());

        setSize(900, 500);
        setLocationRelativeTo(null);
        loadRegistrations();
    }

    private void registerStudent() {
        String sid = studentId.getText().trim();
        String name = studentName.getText().trim();
        String event = (String) eventBox.getSelectedItem();
        if (sid.isBlank() || name.isBlank()) {
            showError("Student ID and name are required.");
            return;
        }

        setBusy(true);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                String sql = "INSERT INTO registrations(student_id, student_name, event_name) VALUES (?, ?, ?)";
                try (Connection con = Database.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, sid);
                    ps.setString(2, name);
                    ps.setString(3, event);
                    ps.executeUpdate();
                }
                return null;
            }
            @Override protected void done() {
                setBusy(false);
                try {
                    get();
                    status.setText("Registration successful.");
                    studentId.setText("");
                    studentName.setText("");
                    loadRegistrations();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Registration was interrupted.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    if (cause instanceof SQLException
                            && ((SQLException) cause).getErrorCode() == 1062) {
                        showError("This student is already registered for that event.");
                    } else {
                        showError("Database error: " + cause.getMessage());
                    }
                }
            }
        }.execute();
    }

    private void loadRegistrations() {
        String selected = (String) filterBox.getSelectedItem();
        setBusy(true);
        new SwingWorker<java.util.List<Object[]>, Void>() {
            @Override protected java.util.List<Object[]> doInBackground() throws Exception {
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                String sql = "SELECT id, student_id, student_name, event_name FROM registrations "
                        + ("All".equals(selected) ? "" : "WHERE event_name = ? ")
                        + "ORDER BY id DESC LIMIT 100 OFFSET 0";
                try (Connection con = Database.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {
                    if (!"All".equals(selected)) ps.setString(1, selected);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            rows.add(new Object[]{rs.getInt(1), rs.getString(2),
                                    rs.getString(3), rs.getString(4)});
                        }
                    }
                }
                return rows;
            }
            @Override protected void done() {
                setBusy(false);
                try {
                    model.setRowCount(0);
                    for (Object[] row : get()) model.addRow(row);
                    status.setText(model.getRowCount() + " registration(s) loaded.");
                } catch (Exception ex) {
                    showError("Could not load registrations: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("registrations.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println("ID,Student ID,Student Name,Event");
            for (int r = 0; r < model.getRowCount(); r++) {
                out.printf("%s,%s,%s,%s%n",
                        csv(model.getValueAt(r, 0)), csv(model.getValueAt(r, 1)),
                        csv(model.getValueAt(r, 2)), csv(model.getValueAt(r, 3)));
            }
            status.setText("Exported to " + file.getAbsolutePath());
        } catch (IOException ex) {
            showError("Export failed: " + ex.getMessage());
        }
    }

    private String csv(Object value) {
        return "\"" + String.valueOf(value).replace("\"", "\"\"") + "\"";
    }

    private void setBusy(boolean busy) {
        setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        status.setText(busy ? "Please wait..." : "Ready");
    }

    private void showError(String message) {
        status.setText(message);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EventRegistrationApp().setVisible(true));
    }
}
