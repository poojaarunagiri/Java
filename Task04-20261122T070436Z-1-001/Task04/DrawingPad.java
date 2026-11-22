import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class DrawingPad extends JFrame {
    private final List<Point> points = new ArrayList<>();
    private final JLabel counter = new JLabel("Clicks: 0");
    private final JPanel canvas = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(new Color(30, 110, 190));
            for (Point point : points) {
                g.fillOval(point.x - 5, point.y - 5, 10, 10);
            }
        }
    };

    public DrawingPad() {
        super("Mouse Drawing Pad");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        canvas.setBackground(Color.WHITE);
        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                points.add(event.getPoint());
                counter.setText("Clicks: " + points.size());
                canvas.repaint();
            }
        });
        add(canvas, BorderLayout.CENTER);
        add(counter, BorderLayout.SOUTH);
        setSize(600, 400);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DrawingPad().setVisible(true));
    }
}
