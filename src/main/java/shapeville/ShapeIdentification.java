package shapeville;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;

/**
 * Main class for the Shape Identification application.
 * This class provides a standalone shape identification game for 2D and 3D shapes.
 */
public class ShapeIdentification {
    // Main frame and components
    private JFrame mainFrame;
    private JPanel mainPanel;
    private JProgressBar progressBar;
    private JButton endSessionButton;
    private JButton homeButton;

    // Current score tracking
    private int totalPoints = 0;
    private int currentTask = 0; // 0: Home, 1: 2D Shapes, 2: 3D Shapes
    private int score2D = 0; // 2D板块得分
    private int score3D = 0; // 3D板块得分
    private static final int MAX_SCORE_2D = 12; // 2D板块满分
    private static final int MAX_SCORE_3D = 24; // 3D板块满分

    // Constants for scoring
    private static final int[] BASIC_SCORES = {3, 2, 1}; // Points for 1st, 2nd, 3rd attempts
    private static final int[] ADVANCED_SCORES = {6, 4, 2}; // Points for 1st, 2nd, 3rd attempts

    // Task-specific variables
    private String[] shapes2D = {"Square", "Triangle", "Circle", "Rectangle"};
    private String[] shapes3D = {"Cube", "Sphere", "Cylinder", "Cone"};
    private int currentShapeIndex = 0;
    private int currentAttempt = 0;

    // 存储 InitialInterface 实例
    private InitialInterface initialInterface;

    /**
     * Constructor that initializes the application.
     */
    public ShapeIdentification() {
        initializeUI();
    }

    /**
     * 设置 InitialInterface 实例
     */
    public void setInitialInterface(InitialInterface initialInterface) {
        this.initialInterface = initialInterface;
    }

    /**
     * 获取主窗口
     */
    public JFrame getMainFrame() {
        return mainFrame;
    }

    /**
     * Initializes the main UI components.
     */
    private void initializeUI() {
        // Set up the main frame
        mainFrame = new JFrame("Shape Identification");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(800, 600);
        mainFrame.setLayout(new BorderLayout());

        // Set up the main panel
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());

        // Create progress bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(46, 204, 113)); // Green color for progress

        // Create buttons
        endSessionButton = new JButton("End Session");
        homeButton = new JButton("Home");

        // Add action listeners
        endSessionButton.addActionListener(e -> endSession());
        homeButton.addActionListener(e -> {
            if (initialInterface != null) {
                mainFrame.setVisible(false);
                initialInterface.setVisible(true);
            }
        });

        // Set up button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(homeButton);
        buttonPanel.add(endSessionButton);

        // Add components to the main frame
        mainFrame.add(progressBar, BorderLayout.NORTH);
        mainFrame.add(mainPanel, BorderLayout.CENTER);
        mainFrame.add(buttonPanel, BorderLayout.SOUTH);

        // Initial screen display
        showHomeScreen();

        // Display the frame
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    /**
     * Shows the home screen with available game options.
     */
    private void showHomeScreen() {
        currentTask = 0;
        mainPanel.removeAll();

        JPanel homePanel = new JPanel();
        homePanel.setLayout(new BoxLayout(homePanel, BoxLayout.Y_AXIS));

        // Title
        JLabel titleLabel = new JLabel("Shape Identification");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Description
        JLabel descriptionLabel = new JLabel("Learn to identify 2D and 3D shapes!");
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Game levels information
        JPanel levelsPanel = new JPanel();
        levelsPanel.setLayout(new GridLayout(1, 1, 10, 10));
        levelsPanel.setBorder(BorderFactory.createTitledBorder("Available Games"));

        // Shape tasks panel
        JPanel shapesPanel = new JPanel();
        shapesPanel.setLayout(new BorderLayout());
        shapesPanel.setBorder(BorderFactory.createTitledBorder("Shape Identification"));

        JLabel shapesLabel = new JLabel("<html>Identify different shapes:<br>- 2D shapes: square, triangle, circle, etc.<br>- 3D shapes: cube, sphere, cylinder, etc.</html>");
        shapesPanel.add(shapesLabel, BorderLayout.CENTER);

        JPanel shapesButtonPanel = new JPanel();
        shapesButtonPanel.setLayout(new GridLayout(1, 2, 5, 5));

        JButton shapes2DButton = new JButton("2D Shapes");
        JButton shapes3DButton = new JButton("3D Shapes");

        shapes2DButton.addActionListener(e -> startTask_2DShapes());
        shapes3DButton.addActionListener(e -> startTask_3DShapes());

        shapesButtonPanel.add(shapes2DButton);
        shapesButtonPanel.add(shapes3DButton);

        shapesPanel.add(shapesButtonPanel, BorderLayout.SOUTH);

        // Add to levels panel
        levelsPanel.add(shapesPanel);

        // Current score
        JLabel scoreLabel = new JLabel("Current Score: " + totalPoints);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add components to home panel
        homePanel.add(Box.createVerticalStrut(20));
        homePanel.add(titleLabel);
        homePanel.add(Box.createVerticalStrut(10));
        homePanel.add(descriptionLabel);
        homePanel.add(Box.createVerticalStrut(20));
        homePanel.add(levelsPanel);
        homePanel.add(Box.createVerticalStrut(20));
        homePanel.add(scoreLabel);

        // Add home panel to main panel
        mainPanel.add(homePanel, BorderLayout.CENTER);

        // Reset progress bar
        progressBar.setValue(0);

        // Refresh UI
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * Ends the current session and displays the final score.
     */
    private void endSession() {
        JOptionPane.showMessageDialog(mainFrame,
                "You have achieved " + totalPoints + " points in this session. Goodbye!",
                "Session Ended",
                JOptionPane.INFORMATION_MESSAGE);
        if (initialInterface != null) {
            initialInterface.updateCompletedTasks();
        }
        System.exit(0);
    }

    /**
     * Starts the 2D shape identification task.
     */
    private void startTask_2DShapes() {
        currentTask = 1;
        currentShapeIndex = 0;
        startShapeIdentification(true);
    }

    /**
     * Starts the 3D shape identification task.
     */
    private void startTask_3DShapes() {
        currentTask = 2;
        currentShapeIndex = 0;
        startShapeIdentification(false);
    }

    /**
     * Starts the shape identification task (2D or 3D).
     *
     * @param is2D true for 2D shapes, false for 3D shapes
     */
    private void startShapeIdentification(boolean is2D) {
        if ((is2D && currentShapeIndex >= shapes2D.length) ||
                (!is2D && currentShapeIndex >= shapes3D.length)) {
            // All shapes completed
            JOptionPane.showMessageDialog(mainFrame,
                    "Great job! You've completed all the shapes!",
                    "Task Completed",
                    JOptionPane.INFORMATION_MESSAGE);
            if (is2D) {
                if (initialInterface != null) {
                    initialInterface.updateTotalScore(score2D);
                    initialInterface.updateCompletedTasks();
                }
            } else {
                if (initialInterface != null) {
                    initialInterface.updateTotalScore(score3D);
                    initialInterface.updateCompletedTasks();
                }
            }
            showHomeScreen();
            return;
        }

        mainPanel.removeAll();

        JPanel taskPanel = new JPanel();
        taskPanel.setLayout(new BorderLayout(10, 10));

        // Title
        String title = is2D ? "Identify 2D Shapes" : "Identify 3D Shapes";
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Shape display
        JPanel shapePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                int size = Math.min(getWidth(), getHeight()) / 2;

                if (is2D) {
                    draw2DShape(g2d, shapes2D[currentShapeIndex], centerX, centerY, size);
                } else {
                    draw3DShape(g2d, shapes3D[currentShapeIndex], centerX, centerY, size);
                }
            }
        };
        shapePanel.setPreferredSize(new Dimension(300, 300));
        shapePanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        // Input panel
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout());

        JLabel promptLabel = new JLabel("What shape is this?");
        JTextField answerField = new JTextField(15);
        JButton submitButton = new JButton("Submit");

        currentAttempt = 0;

        submitButton.addActionListener(e -> {
            String userAnswer = answerField.getText().trim().toLowerCase();
            String correctAnswer = is2D ?
                    shapes2D[currentShapeIndex].toLowerCase() :
                    shapes3D[currentShapeIndex].toLowerCase();

            if (userAnswer.equals(correctAnswer)) {
                // Correct answer
                int points = is2D ? BASIC_SCORES[currentAttempt] : ADVANCED_SCORES[currentAttempt];
                if (is2D) {
                    if (score2D + points <= MAX_SCORE_2D) {
                        score2D += points;
                        totalPoints += points;
                    }
                } else {
                    if (score3D + points <= MAX_SCORE_3D) {
                        score3D += points;
                        totalPoints += points;
                    }
                }

                JOptionPane.showMessageDialog(mainFrame,
                        "Great job! You earned " + points + " points.",
                        "Correct Answer",
                        JOptionPane.INFORMATION_MESSAGE);

                // Move to next shape
                currentShapeIndex++;
                startShapeIdentification(is2D);
            } else {
                // Incorrect answer
                currentAttempt++;

                if (currentAttempt < 3) {
                    JOptionPane.showMessageDialog(mainFrame,
                            "Not quite right. Try again! Attempt " + (currentAttempt + 1) + " of 3.",
                            "Incorrect Answer",
                            JOptionPane.INFORMATION_MESSAGE);
                    answerField.setText("");
                    answerField.requestFocus();
                } else {
                    // All attempts used
                    JOptionPane.showMessageDialog(mainFrame,
                            "The correct answer is: " + (is2D ? shapes2D[currentShapeIndex] : shapes3D[currentShapeIndex]),
                            "All Attempts Used",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Move to next shape
                    currentShapeIndex++;
                    startShapeIdentification(is2D);
                }
            }
        });

        // Adding components to input panel
        inputPanel.add(promptLabel);
        inputPanel.add(answerField);
        inputPanel.add(submitButton);

        // Add components to task panel
        taskPanel.add(titleLabel, BorderLayout.NORTH);
        taskPanel.add(shapePanel, BorderLayout.CENTER);
        taskPanel.add(inputPanel, BorderLayout.SOUTH);

        // Update progress bar
        int progress;
        if (is2D) {
            progress = (currentShapeIndex * 100) / shapes2D.length;
        } else {
            progress = (currentShapeIndex * 100) / shapes3D.length;
        }
        progressBar.setValue(progress);

        // Add task panel to main panel
        mainPanel.add(taskPanel, BorderLayout.CENTER);

        // Update UI
        mainPanel.revalidate();
        mainPanel.repaint();

        // Set focus to the answer field
        answerField.requestFocus();
    }

    /**
     * Draws a 2D shape on the given graphics context.
     *
     * @param g2d the graphics context
     * @param shapeName the name of the shape to draw
     * @param centerX the x-coordinate of the center
     * @param centerY the y-coordinate of the center
     * @param size the size of the shape
     */
    private void draw2DShape(Graphics2D g2d, String shapeName, int centerX, int centerY, int size) {
        g2d.setColor(new Color(52, 152, 219)); // Blue color for 2D shapes
        g2d.setStroke(new BasicStroke(3));

        switch (shapeName.toLowerCase()) {
            case "square":
                g2d.draw(new Rectangle2D.Double(centerX - size/2, centerY - size/2, size, size));
                break;
            case "triangle":
                int[] xPoints = {centerX, centerX - size/2, centerX + size/2};
                int[] yPoints = {centerY - size/2, centerY + size/2, centerY + size/2};
                g2d.draw(new Polygon(xPoints, yPoints, 3));
                break;
            case "circle":
                g2d.draw(new Ellipse2D.Double(centerX - size/2, centerY - size/2, size, size));
                break;
            case "rectangle":
                g2d.draw(new Rectangle2D.Double(centerX - size/2, centerY - size/3, size, 2*size/3));
                break;
            default:
                // Default shape (question mark)
                g2d.setFont(new Font("Arial", Font.BOLD, size/2));
                g2d.drawString("?", centerX - size/6, centerY + size/6);
                break;
        }
    }

    /**
     * Draws a 3D shape on the given graphics context.
     *
     * @param g2d the graphics context
     * @param shapeName the name of the shape to draw
     * @param centerX the x-coordinate of the center
     * @param centerY the y-coordinate of the center
     * @param size the size of the shape
     */
    private void draw3DShape(Graphics2D g2d, String shapeName, int centerX, int centerY, int size) {
        g2d.setColor(new Color(155, 89, 182)); // Purple color for 3D shapes
        g2d.setStroke(new BasicStroke(2));

        switch (shapeName.toLowerCase()) {
            case "cube":
                // Front face
                g2d.draw(new Rectangle2D.Double(centerX - size/3, centerY - size/3, 2*size/3, 2*size/3));
                // Back face
                g2d.draw(new Rectangle2D.Double(centerX - size/6, centerY - size/2, 2*size/3, 2*size/3));
                // Connecting lines
                g2d.drawLine(centerX - size/3, centerY - size/3, centerX - size/6, centerY - size/2);
                g2d.drawLine(centerX + size/3, centerY - size/3, centerX + size/2, centerY - size/2);
                g2d.drawLine(centerX - size/3, centerY + size/3, centerX - size/6, centerY + size/6);
                g2d.drawLine(centerX + size/3, centerY + size/3, centerX + size/2, centerY + size/6);
                break;
            case "sphere":
                // Circle outline
                g2d.draw(new Ellipse2D.Double(centerX - size/2, centerY - size/2, size, size));
                // Horizontal ellipse
                g2d.draw(new Ellipse2D.Double(centerX - size/2, centerY - size/4, size, size/2));
                // Vertical ellipse
                g2d.draw(new Ellipse2D.Double(centerX - size/4, centerY - size/2, size/2, size));
                break;
            case "cylinder":
                // Top ellipse
                g2d.draw(new Ellipse2D.Double(centerX - size/3, centerY - size/2, 2*size/3, size/4));
                // Bottom ellipse
                g2d.draw(new Ellipse2D.Double(centerX - size/3, centerY + size/4, 2*size/3, size/4));
                // Side lines
                g2d.drawLine(centerX - size/3, centerY - 3*size/8, centerX - size/3, centerY + 3*size/8);
                g2d.drawLine(centerX + size/3, centerY - 3*size/8, centerX + size/3, centerY + 3*size/8);
                break;
            case "cone":
                // Bottom ellipse
                g2d.draw(new Ellipse2D.Double(centerX - size/2, centerY + size/4, size, size/4));
                // Side lines to top point
                g2d.drawLine(centerX - size/2, centerY + 3*size/8, centerX, centerY - size/2);
                g2d.drawLine(centerX + size/2, centerY + 3*size/8, centerX, centerY - size/2);
                // Partial ellipse in the middle for perspective
                Arc2D.Double arc = new Arc2D.Double(centerX - size/3, centerY - size/6, 2*size/3, size/6, 0, 180, Arc2D.OPEN);
                g2d.draw(arc);
                break;
            default:
                // Default shape (question mark)
                g2d.setFont(new Font("Arial", Font.BOLD, size/2));
                g2d.drawString("?", centerX - size/6, centerY + size/6);
                break;
        }
    }

    /**
     * Main method to start the application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Start the application on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new ShapeIdentification());
    }
}