import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class CameraBlockingBoard extends JFrame {
    private final List<Point> pathPoints = new ArrayList<>();
    private int replayIndex = -1;
    private Timer replayTimer;
    private BoardPanel board;
    private JLabel infoLabel;

    public CameraBlockingBoard() {
        setTitle("10. Camera Blocking Path Board");
        setSize(740, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(24, 26, 32));

        JLabel title = new JLabel("Camera Blocking Path Board — Click Grid to Plot Dolly/Steadicam Route", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 8, 0));
        add(title, BorderLayout.NORTH);

        board = new BoardPanel();
        add(board, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        controls.setBackground(new Color(24, 26, 32));

        JButton replayBtn = new JButton("▶ Replay Camera Move");
        replayBtn.addActionListener(e -> startReplay());

        JButton clearBtn = new JButton("Clear Path");
        clearBtn.addActionListener(e -> {
            if (replayTimer != null) replayTimer.stop();
            pathPoints.clear();
            replayIndex = -1;
            updateInfo();
            board.repaint();
        });

        infoLabel = new JLabel("Waypoints: 0 (Click on the stage floor to add camera path points)");
        infoLabel.setForeground(new Color(255, 209, 102));
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        controls.add(replayBtn);
        controls.add(clearBtn);
        controls.add(infoLabel);
        add(controls, BorderLayout.SOUTH);
    }

    private void updateInfo() {
        infoLabel.setText("Waypoints: " + pathPoints.size() + " | Click floor to add waypoints");
    }

    private void startReplay() {
        if (pathPoints.size() < 2) return;
        if (replayTimer != null) replayTimer.stop();
        replayIndex = 0;
        replayTimer = new Timer(450, e -> {
            replayIndex++;
            if (replayIndex >= pathPoints.size()) {
                replayIndex = pathPoints.size() - 1;
                ((Timer) e.getSource()).stop();
            }
            board.repaint();
        });
        replayTimer.start();
        board.repaint();
    }

    private class BoardPanel extends JPanel {
        BoardPanel() {
            setBackground(new Color(34, 38, 46));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    pathPoints.add(e.getPoint());
                    replayIndex = pathPoints.size() - 1;
                    updateInfo();
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Stage Floor Grid
            g2.setColor(new Color(52, 58, 70));
            for (int x = 0; x < getWidth(); x += 40) g2.drawLine(x, 0, x, getHeight());
            for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);

            // Stationary Actors & Set Table
            g2.setColor(new Color(120, 85, 58));
            g2.fillRoundRect(300, 165, 130, 70, 12, 12);
            g2.setColor(Color.WHITE);
            g2.drawString("PROP TABLE", 330, 205);

            drawActor(g2, 260, 200, "Actor 1", new Color(66, 165, 245));
            drawActor(g2, 470, 200, "Actor 2", new Color(239, 83, 80));

            // Camera Route Polyline
            if (pathPoints.size() > 1) {
                g2.setColor(new Color(6, 214, 160));
                g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < pathPoints.size() - 1; i++) {
                    Point p1 = pathPoints.get(i);
                    Point p2 = pathPoints.get(i + 1);
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            }

            // Waypoint Nodes
            for (int i = 0; i < pathPoints.size(); i++) {
                Point p = pathPoints.get(i);
                g2.setColor(new Color(255, 209, 102));
                g2.fillOval(p.x - 6, p.y - 6, 12, 12);
                g2.setColor(Color.WHITE);
                g2.drawString("P" + (i + 1), p.x + 8, p.y - 6);
            }

            // Active Camera Marker
            if (!pathPoints.isEmpty() && replayIndex >= 0 && replayIndex < pathPoints.size()) {
                Point cam = pathPoints.get(replayIndex);
                g2.setColor(new Color(181, 131, 255));
                g2.fillRect(cam.x - 14, cam.y - 10, 28, 20);
                g2.setColor(Color.WHITE);
                g2.drawString("CAM", cam.x - 12, cam.y + 4);
            }
        }

        private void drawActor(Graphics2D g2, int x, int y, String name, Color color) {
            g2.setColor(color);
            g2.fillOval(x - 18, y - 18, 36, 36);
            g2.setColor(Color.WHITE);
            g2.drawString(name, x - 20, y - 24);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CameraBlockingBoard().setVisible(true));
    }
}
