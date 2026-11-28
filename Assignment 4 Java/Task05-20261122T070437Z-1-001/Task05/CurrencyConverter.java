import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class CurrencyConverter extends JFrame {
    private final JTextField amountField = new JTextField(12);
    private final JComboBox<String> fromBox =
            new JComboBox<>(new String[]{"INR", "USD", "EUR"});
    private final JComboBox<String> toBox =
            new JComboBox<>(new String[]{"USD", "INR", "EUR"});
    private final JLabel resultLabel = new JLabel("Converted amount appears here.");

    public CurrencyConverter() {
        super("Currency Converter – Lambda Version");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setLayout(new BorderLayout(8, 8));
        JLabel heading = new JLabel("CURRENCY CONVERTER", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        form.add(new JLabel("Amount:"));
        form.add(amountField);
        form.add(new JLabel("From:"));
        form.add(fromBox);
        form.add(new JLabel("To:"));
        form.add(toBox);
        add(form, BorderLayout.CENTER);

        JButton convert = new JButton("Convert");
        JPanel bottom = new JPanel(new GridLayout(2, 1, 5, 5));
        bottom.add(convert);
        bottom.add(resultLabel);
        add(bottom, BorderLayout.SOUTH);

        convert.addActionListener(e -> convertAmount());
        amountField.addActionListener(e -> convertAmount());
        setSize(430, 280);
        setLocationRelativeTo(null);
    }

    private void convertAmount() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (!Double.isFinite(amount) || amount < 0) {
                throw new NumberFormatException();
            }
            String from = (String) fromBox.getSelectedItem();
            String to = (String) toBox.getSelectedItem();
            double inr = switch (from) {
                case "USD" -> amount * 83.0;
                case "EUR" -> amount * 90.0;
                default -> amount;
            };
            double converted = switch (to) {
                case "USD" -> inr / 83.0;
                case "EUR" -> inr / 90.0;
                default -> inr;
            };
            String message = String.format("%.2f %s = %.2f %s",
                    amount, from, converted, to);
            resultLabel.setText(message);
            JOptionPane.showMessageDialog(this, message,
                    "Conversion result", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            resultLabel.setText("Enter a valid non-negative amount.");
            JOptionPane.showMessageDialog(this,
                    "Amount must be a valid non-negative number.",
                    "Invalid amount", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Alternative event-handler styles for comparison in the report.
    private class NamedInnerHandler implements ActionListener {
        @Override public void actionPerformed(ActionEvent e) { convertAmount(); }
    }

    private void registerNamedInnerStyle(JButton button) {
        button.addActionListener(new NamedInnerHandler());
    }

    private void registerAnonymousStyle(JButton button) {
        button.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { convertAmount(); }
        });
    }

    private void registerFrameImplementsStyle(JButton button) {
        button.addActionListener(this::convertAmountFromEvent);
    }

    private void convertAmountFromEvent(ActionEvent e) {
        convertAmount();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CurrencyConverter().setVisible(true));
    }
}
