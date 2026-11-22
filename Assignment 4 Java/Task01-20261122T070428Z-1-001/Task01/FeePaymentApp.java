import javax.swing.*;
import java.awt.*;

public class FeePaymentApp extends JFrame {
    private final JTextField studentIdField = new JTextField(15);
    private final JTextField amountField = new JTextField(15);
    private final JComboBox<String> paymentMode =
            new JComboBox<>(new String[]{"UPI", "Card", "Net Banking"});
    private final JLabel statusLabel = new JLabel("Enter details to make a payment.");
    private final FeeService feeService = new FeeService();

    public FeePaymentApp() {
        super("Student Fee Payment");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("STUDENT FEE PAYMENT", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        form.add(new JLabel("Student ID:"));
        form.add(studentIdField);
        form.add(new JLabel("Amount (₹):"));
        form.add(amountField);
        form.add(new JLabel("Payment mode:"));
        form.add(paymentMode);
        add(form, BorderLayout.CENTER);

        JButton payButton = new JButton("Pay Fee");
        JButton receiptButton = new JButton("View Receipt");
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(payButton);
        buttons.add(receiptButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(statusLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        payButton.addActionListener(e -> processPayment());
        receiptButton.addActionListener(e -> showReceipt());

        setSize(440, 300);
        setLocationRelativeTo(null);
    }

    private void processPayment() {
        String studentId = studentIdField.getText().trim();
        String amountText = amountField.getText().trim();
        String mode = (String) paymentMode.getSelectedItem();

        try {
            PaymentReceipt receipt = feeService.pay(studentId, amountText, mode);
            statusLabel.setText("Payment successful. Receipt: " + receipt.receiptId());
            JOptionPane.showMessageDialog(this,
                    "Payment successful!\nReceipt: " + receipt.receiptId()
                    + "\nAmount: ₹" + String.format("%.2f", receipt.amount()),
                    "Payment confirmation", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            statusLabel.setText("Payment not completed.");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validation error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showReceipt() {
        JOptionPane.showMessageDialog(this,
                statusLabel.getText(), "Receipt information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FeePaymentApp().setVisible(true));
    }
}

class FeeService {
    public PaymentReceipt pay(String studentId, String amountText, String mode) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (amountText == null || amountText.isBlank()) {
            throw new IllegalArgumentException("Enter the fee amount.");
        }

        final double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Amount must be a valid number.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (mode == null || mode.isBlank()) {
            throw new IllegalArgumentException("Choose a payment mode.");
        }

        // Demonstration service: replace this point with secure payment gateway/database logic.
        String receiptId = "FEE-" + System.currentTimeMillis();
        return new PaymentReceipt(receiptId, studentId, amount, mode);
    }
}

record PaymentReceipt(String receiptId, String studentId, double amount, String mode) {}
