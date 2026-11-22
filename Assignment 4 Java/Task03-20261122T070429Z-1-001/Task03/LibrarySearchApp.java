import javax.swing.*;
import java.awt.*;

public class LibrarySearchApp extends JFrame {
    private final JTextField searchField = new JTextField(22);
    private final JComboBox<String> category =
            new JComboBox<>(new String[]{"All", "Programming", "Mathematics", "Science"});
    private final DefaultListModel<String> resultsModel = new DefaultListModel<>();
    private final JList<String> results = new JList<>(resultsModel);
    private final JLabel status = new JLabel("Ready");

    public LibrarySearchApp() {
        super("Campus Library Search");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("CAMPUS LIBRARY", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(title, BorderLayout.NORTH);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Search:"));
        searchRow.add(searchField);
        searchRow.add(category);
        JButton searchButton = new JButton("Search");
        searchRow.add(searchButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);
        remove(title);
        add(top, BorderLayout.NORTH);

        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(results), BorderLayout.CENTER);

        JButton previous = new JButton("Prev");
        JButton next = new JButton("Next");
        JButton reserve = new JButton("Reserve");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(previous);
        buttons.add(next);
        buttons.add(reserve);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(status, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> search());
        searchField.addActionListener(e -> search());
        reserve.addActionListener(e -> {
            String selected = results.getSelectedValue();
            if (selected == null) {
                status.setText("Select a book to reserve.");
            } else {
                status.setText("Reservation request recorded for: " + selected);
            }
        });
        previous.addActionListener(e -> status.setText("Previous page (demo)."));
        next.addActionListener(e -> status.setText("Next page (demo)."));

        setMinimumSize(new Dimension(430, 300));
        setSize(650, 430);
        setLocationRelativeTo(null);
        search();
    }

    private void search() {
        String query = searchField.getText().trim().toLowerCase();
        String selectedCategory = (String) category.getSelectedItem();
        String[][] books = {
                {"Java: The Complete Reference", "Programming"},
                {"Data Structures and Algorithms", "Programming"},
                {"Discrete Mathematics", "Mathematics"},
                {"Engineering Physics", "Science"},
                {"Database System Concepts", "Programming"}
        };

        resultsModel.clear();
        for (String[] book : books) {
            boolean categoryMatches = "All".equals(selectedCategory)
                    || book[1].equals(selectedCategory);
            boolean textMatches = query.isEmpty()
                    || book[0].toLowerCase().contains(query);
            if (categoryMatches && textMatches) {
                resultsModel.addElement(book[0] + "  [" + book[1] + "]");
            }
        }
        status.setText(resultsModel.size() + " result(s) found.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibrarySearchApp().setVisible(true));
    }
}
