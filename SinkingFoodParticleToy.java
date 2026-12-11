
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class SinkingFoodParticleToy extends JFrame {

    private AquariumPanel aquarium;
    private JSlider currentSlider;
    private JLabel particleLabel;

    public SinkingFoodParticleToy() {

        setTitle("Sinking Food Particle Toy");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Heading
        JLabel title = new JLabel(
            "SINKING FOOD PARTICLE TOY",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(15, 65, 100));
        title.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 15, 5)
        );

        add(title, BorderLayout.NORTH);

        // Aquarium panel
        aquarium = new AquariumPanel();
        add(aquarium, BorderLayout.CENTER);

        // Control panel
        JPanel controls = new JPanel();
        controls.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));
        controls.setBackground(new Color(220, 240, 250));

        JButton dropButton = new JButton("Drop Food");
        JButton resetButton = new JButton("Reset Aquarium");

        dropButton.setFont(new Font("Arial", Font.BOLD, 15));
        resetButton.setFont(new Font("Arial", Font.BOLD, 15));

        dropButton.setBackground(new Color(45, 150, 85));
        dropButton.setForeground(Color.WHITE);

        resetButton.setBackground(new Color(190, 65, 65));
        resetButton.setForeground(Color.WHITE);

        JLabel currentText = new JLabel("Water Current:");
        currentText.setFont(new Font("Arial", Font.BOLD, 14));

        currentSlider = new JSlider(-5, 5, 0);
        currentSlider.setMajorTickSpacing(1);
        currentSlider.setPaintTicks(true);
        currentSlider.setPaintLabels(true);
        currentSlider.setPreferredSize(new Dimension(200, 55));

        particleLabel = new JLabel("Food Particles: 0");
        particleLabel.setFont(new Font("Arial", Font.BOLD, 15));

        dropButton.addActionListener(e -> {
            aquarium.addFood();
            updateCounter();
        });

        resetButton.addActionListener(e -> {
            aquarium.reset();
            updateCounter();
        });

        currentSlider.addChangeListener(e -> {
            aquarium.setCurrent(currentSlider.getValue());
        });

        controls.add(dropButton);
        controls.add(currentText);
        controls.add(currentSlider);
        controls.add(resetButton);
        controls.add(particleLabel);

        add(controls, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void updateCounter() {
        particleLabel.setText(
            "Food Particles: " + aquarium.getParticleCount()
        );
    }

    // Aquarium visualization panel
    class AquariumPanel extends JPanel {

        private ArrayList<FoodParticle> particles;
        private Random random;
        private Timer timer;
        private int waterCurrent = 0;

        AquariumPanel() {

            particles = new ArrayList<>();
            random = new Random();

            setBackground(new Color(75, 175, 210));

            // Initial food particles
            particles.add(new FoodParticle(250, 130));
            particles.add(new FoodParticle(500, 180));
            particles.add(new FoodParticle(700, 100));

            timer = new Timer(30, e -> {

                for (FoodParticle particle : particles) {

                    particle.update(waterCurrent, getWidth());
                }

                // Remove particles that reach the bottom
                particles.removeIf(
                    p -> p.y > getHeight() - 35
                );

                repaint();
                updateCounter();
            });

            timer.start();
        }

        void addFood() {

            int x = 100 + random.nextInt(
                Math.max(1, getWidth() - 200)
            );

            particles.add(new FoodParticle(x, 15));

            repaint();
        }

        void setCurrent(int value) {
            waterCurrent = value;
        }

        int getParticleCount() {
            return particles.size();
        }

        void reset() {
            particles.clear();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int w = getWidth();
            int h = getHeight();

            // Water background
            GradientPaint water = new GradientPaint(
                0, 0,
                new Color(80, 190, 225),
                0, h,
                new Color(10, 75, 130)
            );

            g2.setPaint(water);
            g2.fillRect(0, 0, w, h);

            // Water current arrows
            g2.setColor(new Color(210, 245, 255, 150));
            g2.setStroke(new BasicStroke(2));

            for (int i = 0; i < 5; i++) {

                int y = 100 + i * 95;
                int x = 50 + i * 145;

                g2.drawLine(
                    x, y,
                    x + waterCurrent * 10 + 45, y
                );

                g2.drawLine(
                    x + waterCurrent * 10 + 45, y,
                    x + waterCurrent * 10 + 35, y - 8
                );

                g2.drawLine(
                    x + waterCurrent * 10 + 45, y,
                    x + waterCurrent * 10 + 35, y + 8
                );
            }

            // Aquarium floor
            g2.setColor(new Color(185, 145, 85));
            g2.fillRect(0, h - 30, w, 30);

            // Decorative stones
            g2.setColor(new Color(110, 90, 75));

            for (int i = 0; i < w; i += 65) {
                g2.fillOval(i, h - 38, 35, 18);
            }

            // Draw food particles
            for (FoodParticle particle : particles) {
                particle.draw(g2);
            }

            // Status information
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 16));

            g2.drawString(
                "Water Current: " + waterCurrent,
                20, 30
            );

            g2.drawString(
                "Particles: " + particles.size(),
                20, 55
            );

            // Aquarium plants
            g2.setColor(new Color(30, 130, 65));
            g2.setStroke(new BasicStroke(5));

            for (int i = 0; i < 4; i++) {

                int x = 100 + i * 250;

                g2.drawLine(
                    x, h - 30,
                    x - 15, h - 110
                );

                g2.drawLine(
                    x, h - 30,
                    x + 20, h - 95
                );
            }
        }
    }

    // Food particle class
    class FoodParticle {

        double x;
        double y;
        double speed;

        Color color;

        FoodParticle(double x, double y) {

            this.x = x;
            this.y = y;
            this.speed = 1.2 + randomSpeed();

            Color[] colors = {
                new Color(245, 165, 45),
                new Color(235, 105, 55),
                new Color(240, 205, 65)
            };

            color = colors[
                new Random().nextInt(colors.length)
            ];
        }

        double randomSpeed() {
            return Math.random() * 0.8;
        }

        void update(int current, int width) {

            // Sink downward
            y += speed;

            // Drift horizontally
            x += current * 0.12;

            // Keep particle inside aquarium
            x = Math.max(12, Math.min(width - 12, x));
        }

        void draw(Graphics2D g2) {

            g2.setColor(color);

            g2.fillOval(
                (int) x - 10,
                (int) y - 10,
                20,
                20
            );

            g2.setColor(new Color(120, 70, 30));

            g2.drawOval(
                (int) x - 10,
                (int) y - 10,
                20,
                20
            );

            // Small food highlight
            g2.setColor(Color.WHITE);

            g2.fillOval(
                (int) x - 5,
                (int) y - 6,
                5,
                5
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
            () -> new SinkingFoodParticleToy()
        );
    }
}
