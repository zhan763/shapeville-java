package shapeville;

//         ___________________        ________________            _____________            ____         ____        ______________
//        |                   |      |                \         /              \          |    |       |    |      |               \
//        |    ___________    |      |     ________    |       /    _______     \         |    |       |    |      |     ______     |
//        |   |           |___|      |    |        |   |      |    /       \     |        |    |       |    |      |    |      \    |
//        |   |                      |    |________/   |      |    |        |    |        |    |       |    |      |    |______/    |
//        |   |                      |                /       |    |        |    |        |    |       |    |      |                |
//        |   |          _____       |     ____      |        |    |        |    |        |    |       |    |      |     __________/
//        |   |         |     |      |    |    \     \        |    |        |    |        |    |       |    |      |    |
//        |   |         |__   |      |    |     \     \       |    |        |    |        |    |       |    |      |    |
//        |   |___________|   |      |    |      \     \      |     \______/     |        |     \_____/     |      |    |
//        |                   |      |    |       \     \      \                /          \               /       |    |
//        |___________________|      |____|        \_____\      \______________/            \_____________/        |____|
import java.awt.*;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;

/**
 * Modified version of Shapeville focusing on angle identification.
 * Program ends when all four angle types (acute, right, obtuse, reflex) have been correctly identified.
 */
public class ModifiedShapeville {
    // Main frame and components
    private JFrame mainFrame;
    private JPanel mainPanel;
    private JProgressBar progressBar;
    private JButton endSessionButton;
    private JButton homeButton; // 添加 Home 按钮
    private InitialInterface initialInterface; // 引用主界面

    // Current score tracking
    private int totalPoints = 0;
    private int currentAttempt = 0;

    // Constants for scoring
    private static final int[] BASIC_SCORES = {3, 2, 1}; // Points for 1st, 2nd, 3rd attempts

    // Set to track identified angle types
    private Set<String> identifiedAngleTypes = new HashSet<>();
    private static final String[] ALL_ANGLE_TYPES = {"Acute", "Right", "Obtuse", "Reflex"};

    // 用于显示当前得分的标签
    private JLabel scoreLabel;

    /**
     * Constructor that initializes the application.
     */
    public ModifiedShapeville() {
        initializeUI();
    }

    /**
     * Initializes the main UI components.
     */
    private void initializeUI() {
        // Set up the main frame
        mainFrame = new JFrame("Angle Identification");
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

        // Create end session button
        endSessionButton = new JButton("End Session");
        endSessionButton.addActionListener(e -> endSession());

        // Create home button
        homeButton = new JButton("Home");
        homeButton.addActionListener(e -> {
            mainFrame.dispose(); // 关闭当前窗口
            if (initialInterface != null) {
                initialInterface.setVisible(true); // 显示主界面
            }
        });

        // 创建用于显示当前得分的标签
        scoreLabel = new JLabel("Current Score: " + totalPoints);
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Set up button panel
        JPanel buttonPanel = new JPanel();
        // 修改布局为 FlowLayout
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(homeButton); // 添加 Home 按钮
        buttonPanel.add(endSessionButton);
        buttonPanel.add(scoreLabel);

        // Add components to the main frame
        mainFrame.add(progressBar, BorderLayout.NORTH);
        mainFrame.add(mainPanel, BorderLayout.CENTER);
        mainFrame.add(buttonPanel, BorderLayout.SOUTH);

        // Start the angle identification task
        showAngleIdentificationTask();

        // Display the frame
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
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
            initialInterface.updateTotalScore(totalPoints); // 更新主界面总分
            initialInterface.updateCompletedTasks(); // 更新任务完成进度
        }
        mainFrame.dispose(); // 关闭当前窗口
        if (initialInterface != null) {
            initialInterface.setVisible(true); // 显示主界面
        }
    }

    /**
     * Shows the angle identification task.
     */
    private void showAngleIdentificationTask() {
        mainPanel.removeAll();

        JPanel taskPanel = new JPanel();
        taskPanel.setLayout(new BorderLayout(10, 10));

        // Title
        JLabel titleLabel = new JLabel("Identify Angle Types");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Instructions
        JLabel instructionsLabel = new JLabel("<html>Your task is to identify all four types of angles:<br>" +
                "Acute (< 90°), Right (= 90°), Obtuse (> 90° and < 180°), and Reflex (≥ 180°)<br>" +
                "The program will end when you've correctly identified all four types.</html>");
        instructionsLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Progress panel for identified angle types
        JPanel progressPanel = new JPanel();
        progressPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        progressPanel.setBorder(BorderFactory.createTitledBorder("Angle Types Identified"));

        // Labels for each angle type
        JLabel acuteLabel = new JLabel("Acute: Not Found");
        acuteLabel.setForeground(Color.RED);
        JLabel rightLabel = new JLabel("Right: Not Found");
        rightLabel.setForeground(Color.RED);
        JLabel obtuseLabel = new JLabel("Obtuse: Not Found");
        obtuseLabel.setForeground(Color.RED);
        JLabel reflexLabel = new JLabel("Reflex: Not Found");
        reflexLabel.setForeground(Color.RED);

        progressPanel.add(acuteLabel);
        progressPanel.add(rightLabel);
        progressPanel.add(obtuseLabel);
        progressPanel.add(reflexLabel);

        // Angle input panel
        JPanel inputAnglePanel = new JPanel();
        inputAnglePanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JLabel promptAngleLabel = new JLabel("Enter an angle (0-360, multiple of 10):");
        JSpinner angleSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 360, 10));
        JButton drawButton = new JButton("Draw Angle");

        inputAnglePanel.add(promptAngleLabel);
        inputAnglePanel.add(angleSpinner);
        inputAnglePanel.add(drawButton);

        // Angle display panel
        final int[] currentAngle = {0};
        JPanel anglePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                int radius = Math.min(getWidth(), getHeight()) / 3;

                // Draw angle
                drawAngle(g2d, centerX, centerY, radius, currentAngle[0]);
            }
        };
        anglePanel.setPreferredSize(new Dimension(300, 300));
        anglePanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        // Angle type input panel
        JPanel inputTypePanel = new JPanel();
        inputTypePanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JLabel promptTypeLabel = new JLabel("What type of angle is this?");
        JTextField answerField = new JTextField(15);
        JButton submitButton = new JButton("Submit");

        inputTypePanel.add(promptTypeLabel);
        inputTypePanel.add(answerField);
        inputTypePanel.add(submitButton);

        // Initially disable angle type input until an angle is drawn
        promptTypeLabel.setEnabled(false);
        answerField.setEnabled(false);
        submitButton.setEnabled(false);

        // Update progress display
        updateProgressDisplay(acuteLabel, rightLabel, obtuseLabel, reflexLabel);

        // Add action for draw button
        drawButton.addActionListener(e -> {
            currentAngle[0] = (Integer) angleSpinner.getValue();
            anglePanel.repaint();

            // Enable angle type input
            promptTypeLabel.setEnabled(true);
            answerField.setEnabled(true);
            submitButton.setEnabled(true);
            answerField.requestFocus();

            // Reset attempts
            currentAttempt = 0;
        });

        // Add action for submit button
        submitButton.addActionListener(e -> {
            String userAnswer = answerField.getText().trim().toLowerCase();
            String correctAnswer = getAngleType(currentAngle[0]).toLowerCase();

            if (userAnswer.equals(correctAnswer)) {
                // 检查该类型的角度是否已经被识别过
                if (!identifiedAngleTypes.contains(getAngleType(currentAngle[0]))) {
                    // Correct answer
                    int points = BASIC_SCORES[currentAttempt];
                    totalPoints += points;

                    // 更新当前得分标签
                    scoreLabel.setText("Current Score: " + totalPoints);

                    // Add the angle type to identified set
                    identifiedAngleTypes.add(getAngleType(currentAngle[0]));
                }

                // Update progress display
                updateProgressDisplay(acuteLabel, rightLabel, obtuseLabel, reflexLabel);

                // Update progress bar
                updateProgressBar();

                JOptionPane.showMessageDialog(mainFrame,
                        "Great job! You earned points for this angle type.\n" +
                                "The angle " + currentAngle[0] + "° is indeed a " + getAngleType(currentAngle[0]) + " angle.",
                        "Correct Answer",
                        JOptionPane.INFORMATION_MESSAGE);

                // Check if all angle types have been found
                if (identifiedAngleTypes.size() == ALL_ANGLE_TYPES.length) {
                    JOptionPane.showMessageDialog(mainFrame,
                            "Congratulations! You've successfully identified all four angle types!\n" +
                                    "Your final score is: " + totalPoints,
                            "Task Complete",
                            JOptionPane.INFORMATION_MESSAGE);

                    // End the session
                    endSession();
                }

                // Reset for next angle
                angleSpinner.setValue(0);
                answerField.setText("");

                // Disable angle type input until a new angle is drawn
                promptTypeLabel.setEnabled(false);
                answerField.setEnabled(false);
                submitButton.setEnabled(false);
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
                            "The correct answer is: " + getAngleType(currentAngle[0]) + "\n" +
                                    "An angle of " + currentAngle[0] + "° is a " + getAngleType(currentAngle[0]) + " angle.",
                            "All Attempts Used",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Reset for next angle
                    angleSpinner.setValue(0);
                    answerField.setText("");

                    // Disable angle type input until a new angle is drawn
                    promptTypeLabel.setEnabled(false);
                    answerField.setEnabled(false);
                    submitButton.setEnabled(false);
                }
            }
        });

        // Add components to task panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.add(titleLabel);
        headerPanel.add(instructionsLabel);

        taskPanel.add(headerPanel, BorderLayout.NORTH);
        taskPanel.add(progressPanel, BorderLayout.NORTH, 1);
        taskPanel.add(inputAnglePanel, BorderLayout.NORTH, 2);
        taskPanel.add(anglePanel, BorderLayout.CENTER);
        taskPanel.add(inputTypePanel, BorderLayout.SOUTH);

        // Add task panel to main panel
        mainPanel.add(taskPanel, BorderLayout.CENTER);

        // Update UI
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * Updates the progress display for identified angle types.
     */
    private void updateProgressDisplay(JLabel acuteLabel, JLabel rightLabel, JLabel obtuseLabel, JLabel reflexLabel) {
        if (identifiedAngleTypes.contains("Acute")) {
            acuteLabel.setText("Acute: Found ✓");
            acuteLabel.setForeground(new Color(46, 204, 113)); // Green
        }

        if (identifiedAngleTypes.contains("Right")) {
            rightLabel.setText("Right: Found ✓");
            rightLabel.setForeground(new Color(46, 204, 113)); // Green
        }

        if (identifiedAngleTypes.contains("Obtuse")) {
            obtuseLabel.setText("Obtuse: Found ✓");
            obtuseLabel.setForeground(new Color(46, 204, 113)); // Green
        }

        if (identifiedAngleTypes.contains("Reflex")) {
            reflexLabel.setText("Reflex: Found ✓");
            reflexLabel.setForeground(new Color(46, 204, 113)); // Green
        }
    }

    /**
     * Updates the progress bar based on identified angle types.
     */
    private void updateProgressBar() {
        int progress = (identifiedAngleTypes.size() * 100) / ALL_ANGLE_TYPES.length;
        progressBar.setValue(progress);
    }

    /**
     * Determines the type of an angle.
     *
     * @param angle the angle in degrees
     * @return the angle type (acute, right, obtuse, or reflex)
     */
    private String getAngleType(int angle) {
        if (angle < 90) {
            return "Acute";
        } else if (angle == 90) {
            return "Right";
        } else if (angle < 180) {
            return "Obtuse";
        } else {
            return "Reflex";
        }
    }

    /**
     * Draws an angle on the given graphics context.
     *
     * @param g2d the graphics context
     * @param centerX the x-coordinate of the center
     * @param centerY the y-coordinate of the center
     * @param radius the radius of the angle arc
     * @param angle the angle in degrees
     */
    private void drawAngle(Graphics2D g2d, int centerX, int centerY, int radius, int angle) {
        g2d.setColor(Color.BLACK);

        // Draw coordinate axes for reference
        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
        g2d.drawLine(centerX - radius, centerY, centerX + radius, centerY); // X-axis
        g2d.drawLine(centerX, centerY - radius, centerX, centerY + radius); // Y-axis

        // Draw the reference line (0 degrees, pointing right)
        g2d.setStroke(new BasicStroke(2));
        g2d.setColor(Color.BLUE);
        g2d.drawLine(centerX, centerY, centerX + radius, centerY);

        // Draw the angle line
        double angleRad = Math.toRadians(angle);
        int endX = centerX + (int)(radius * Math.cos(angleRad));
        int endY = centerY - (int)(radius * Math.sin(angleRad)); // Subtract because Y-coordinates are flipped in Swing
        g2d.setColor(Color.RED);
        g2d.drawLine(centerX, centerY, endX, endY);

        // Draw the arc representing the angle
        g2d.setColor(new Color(52, 152, 219, 100)); // Semi-transparent blue
        g2d.fillArc(centerX - radius/4, centerY - radius/4, radius/2, radius/2, 0, -angle); // Negative angle because Y-coordinates are flipped

        // Draw angle text
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString(angle + "°", centerX + radius/4, centerY - radius/4);

        // Draw angle type for reference (visible only on explicit request or after all attempts)
        if (currentAttempt >= 3) {
            g2d.setFont(new Font("Arial", Font.ITALIC, 14));
            g2d.drawString(getAngleType(angle) + " Angle", centerX - radius/2, centerY + radius + 20);
        }
    }

    /**
     * Shows recommended angles to try if the user wants a hint.
     */
    private void showRecommendedAngles() {
        StringBuilder message = new StringBuilder("Try these angles to find different types:\n\n");

        if (!identifiedAngleTypes.contains("Acute")) {
            message.append("For Acute angle: 45° or 30°\n");
        }

        if (!identifiedAngleTypes.contains("Right")) {
            message.append("For Right angle: 90°\n");
        }

        if (!identifiedAngleTypes.contains("Obtuse")) {
            message.append("For Obtuse angle: 120° or 150°\n");
        }

        if (!identifiedAngleTypes.contains("Reflex")) {
            message.append("For Reflex angle: 270° or 200°\n");
        }

        JOptionPane.showMessageDialog(mainFrame, message.toString(), "Angle Suggestions", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * 获取主窗口
     * @return 主窗口对象
     */
    public JFrame getMainFrame() {
        return mainFrame;
    }

    /**
     * 设置主界面引用
     * @param initialInterface 主界面实例
     */
    public void setInitialInterface(InitialInterface initialInterface) {
        this.initialInterface = initialInterface;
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
        SwingUtilities.invokeLater(() -> new ModifiedShapeville());
    }
}