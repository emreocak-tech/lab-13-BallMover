import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Move a Ball to the Clicked Point");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 500);
            frame.setLocationRelativeTo(null);

            BallPanel panel = new BallPanel();
            frame.add(panel);

            frame.setVisible(true);
        });
    }
}

class BallPanel extends JPanel {

    // Mavi hareket eden topun merkez koordinatları
    private double ballX;
    private double ballY;
    private final int ballRadius = 12; // Mavi topun yarıçapı

    // Kırmızı hedef noktanın koordinatları
    private double targetX;
    private double targetY;
    private final int targetRadius = 4; // Kırmızı minik topun yarıçapı
    private boolean hasTarget = false;   // Kırmızı nokta görünür mü?

    // Hareket durumu
    private boolean isMoving = false;

    // Her tick'te atılacak maksimum piksel miktarı
    private static final double STEP_SIZE = 3.0;

    private Timer timer;

    public BallPanel() {
        setBackground(Color.WHITE);

        // Başlangıç koordinatları (ilk çizimde merkeze ayarlanacak)
        ballX = 300;
        ballY = 250;
        targetX = ballX;
        targetY = ballY;

        // Mouse listener
        MouseListener mouseListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Tıklanan yeri kırmızı hedef nokta olarak kaydet
                targetX = e.getX();
                targetY = e.getY();
                hasTarget = true; // Kırmızı noktayı görünür yap
                isMoving = true;

                if (!timer.isRunning()) {
                    timer.start();
                }
                repaint();
            }
        };
        this.addMouseListener(mouseListener);

        // Timer
        timer = new Timer(16, e -> {
            if (!isMoving) {
                timer.stop();
                return;
            }

            double dx = targetX - ballX;
            double dy = targetY - ballY;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= STEP_SIZE) {
                // Hedefe ulaştı
                ballX = targetX;
                ballY = targetY;
                isMoving = false;
                hasTarget = false; // Hedefe varınca kırmızı noktayı kaldır (isterseniz true bırakabilirsiniz)
                timer.stop();
            } else {
                double stepX = dx / distance * STEP_SIZE;
                double stepY = dy / distance * STEP_SIZE;

                if (Math.abs(dx) < Math.abs(stepX)) stepX = dx;
                if (Math.abs(dy) < Math.abs(stepY)) stepY = dy;

                ballX += stepX;
                ballY += stepY;
            }

            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // İlk açılışta mavi topu panelin tam merkezine yerleştir
        if (!isMoving && !hasTarget && ballX == 300 && ballY == 250) {
            ballX = getWidth() / 2.0;
            ballY = getHeight() / 2.0;
            targetX = ballX;
            targetY = ballY;
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Kırmızı minik hedef topunu çiz (eğer hedef varsa)
        if (hasTarget) {
            int tx = (int) Math.round(targetX - targetRadius);
            int ty = (int) Math.round(targetY - targetRadius);
            g2d.setColor(Color.RED);
            g2d.fillOval(tx, ty, targetRadius * 2, targetRadius * 2);
        }

        // 2. Mavi hareket eden topu çiz
        int drawX = (int) Math.round(ballX - ballRadius);
        int drawY = (int) Math.round(ballY - ballRadius);
        g2d.setColor(Color.BLUE);
        g2d.fillOval(drawX, drawY, ballRadius * 2, ballRadius * 2);
    }
}