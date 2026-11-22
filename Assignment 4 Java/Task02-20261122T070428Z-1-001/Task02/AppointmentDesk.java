import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class AppointmentDesk extends JFrame {
    private final JTextField patientField = new JTextField(16);
    private final JComboBox<String> departmentBox =
            new JComboBox<>(new String[]{"Cardiology", "Dermatology", "Neurology"});
    private final JComboBox<String> doctorBox = new JComboBox<>();
    private final JLabel status = new JLabel("Select a department and doctor.");
    private final Map<String, List<String>> doctors = Map.of(
            "Cardiology", List.of("Dr. Arun", "Dr. Meera"),
            "Dermatology", List.of("Dr. Kavya", "Dr. Nikhil"),
            "Neurology", List.of("Dr. Ravi", "Dr. Divya")
    );

    public AppointmentDesk() {
        super("Hospital Appointment Desk");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("OUTPATIENT APPOINTMENT BOOKING", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        form.add(new JLabel("Patient name:"));
        form.add(patientField);
        form.add(new JLabel("Department:"));
        form.add(departmentBox);
        form.add(new JLabel("Doctor:"));
        form.add(doctorBox);
        add(form, BorderLayout.CENTER);

        JButton book = new JButton("Book Appointment");
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(book, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        departmentBox.addActionListener(e -> refreshDoctors());
        book.addActionListener(e -> bookAppointment());
        refreshDoctors();

        setSize(480, 280);
        setLocationRelativeTo(null);
    }

    private void refreshDoctors() {
        String department = (String) departmentBox.getSelectedItem();
        doctorBox.removeAllItems();
        for (String doctor : doctors.getOrDefault(department, List.of())) {
            doctorBox.addItem(doctor);
        }
        status.setText("Doctors refreshed for " + department + ".");
    }

    private void bookAppointment() {
        String patient = patientField.getText().trim();
        String doctor = (String) doctorBox.getSelectedItem();
        String department = (String) departmentBox.getSelectedItem();

        if (patient.isBlank()) {
            JOptionPane.showMessageDialog(this, "Enter the patient name.");
            return;
        }
        if (doctor == null) {
            JOptionPane.showMessageDialog(this, "Select a doctor.");
            return;
        }
        status.setText("Appointment booked for " + patient + " with " + doctor + ".");
        JOptionPane.showMessageDialog(this, status.getText(),
                "Booking confirmed", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppointmentDesk().setVisible(true));
    }
}
