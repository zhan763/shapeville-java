package shapeville;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.DecimalFormat;
import java.util.Random;

/**
 * CircleCalculation class implements Task 4 of the Shapeville project.
 * This class allows users to calculate the area or circumference of a circle
 * based on either radius or diameter values.
 */
public class CircleCalculation extends JFrame {
    // Constants
    private static final double PI = 3.14159;
    private static final int TIMER_DURATION = 180; // 3 minutes in seconds
    private static final int MAX_ATTEMPTS = 3;
    private static final int MIN_VALUE = 1;
    private static final int MAX_VALUE = 20;
    private static final int QUESTIONS_PER_SECTION = 4;
    private static final int MAX_SCORE_PER_SECTION = 12;

    // GUI Components
    private JPanel mainPanel;
    private JPanel contentPanel;
    private JPanel controlPanel;
    private JPanel circlePanel;
    private JPanel timerPanel;
    private JPanel feedbackPanel;

    private JLabel instructionLabel;
    private JLabel valueLabel;
    private JLabel timerLabel;
    private JLabel attemptsLabel;
    private JLabel feedbackLabel;
    private JLabel formulaLabel;
    private JLabel progressLabel;
    private JLabel areaScoreLabel;
    private JLabel circumferenceScoreLabel;

    private JTextField answerField;
    private JButton calculateButton;
    private JButton homeButton;
    private JButton areaButton;
    private JButton circumferenceButton;

    // Timer components
    private Timer timer;
    private int timeRemaining;

    // Game state
    private String currentCalculation; // "area" or "circumference"
    private boolean usingRadius; // true if using radius, false if using diameter
    private int circleValue; // the radius or diameter value
    private int attemptsRemaining;
    private int areaQuestionsDone;
    private int circumferenceQuestionsDone;
    private int areaTotalScore;
    private int circumferenceTotalScore;
    private double correctAnswer;
    private boolean firstAttempt;
    private boolean secondAttempt;
    private boolean thirdAttempt;
    private boolean answerCorrect;
    private boolean showingSolution;
    private boolean[] areaTaskCompleted;
    private boolean[] circumferenceTaskCompleted;

    // Random generator
    private Random random;

    // 保存 InitialInterface 实例
    private InitialInterface initialInterface;

    // 标记面积和周长模块是否已经完成
    private boolean areaModuleCompleted = false;
    private boolean circumferenceModuleCompleted = false;

    /**
     * Constructor for CircleCalculation class.
     */
    public CircleCalculation(InitialInterface initialInterface) {
        this.initialInterface = initialInterface;
        // Initialize components
        initializeVariables();
        setupGUI();

        // Set up the JFrame
        setTitle("Shapeville - Circle Calculations");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Add welcome message and start screen
        showStartScreen();
    }

    /**
     * Initialize variables for the application.
     */
    private void initializeVariables() {
        random = new Random();
        currentCalculation = "";
        usingRadius = true;
        circleValue = 0;
        attemptsRemaining = MAX_ATTEMPTS;
        areaQuestionsDone = 0;
        circumferenceQuestionsDone = 0;
        areaTotalScore = 0;
        circumferenceTotalScore = 0;
        timeRemaining = TIMER_DURATION;
        correctAnswer = 0.0;
        firstAttempt = true;
        secondAttempt = false;
        thirdAttempt = false;
        answerCorrect = false;
        showingSolution = false;
        areaTaskCompleted = new boolean[QUESTIONS_PER_SECTION];
        circumferenceTaskCompleted = new boolean[QUESTIONS_PER_SECTION];
    }

    /**
     * Set up the graphical user interface.
     */
    private void setupGUI() {
        // Initialize panels
        mainPanel = new JPanel(new BorderLayout());
        contentPanel = new JPanel(new BorderLayout());
        controlPanel = new JPanel(new FlowLayout());
        circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawCircle((Graphics2D) g);
            }
        };
        timerPanel = new JPanel(new FlowLayout());
        feedbackPanel = new JPanel(new GridLayout(3, 1));

        // Initialize labels
        instructionLabel = new JLabel("Select a calculation to begin");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 18));
        instructionLabel.setHorizontalAlignment(JLabel.CENTER);

        valueLabel = new JLabel("");
        valueLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        valueLabel.setHorizontalAlignment(JLabel.CENTER);

        timerLabel = new JLabel("Time: " + timeRemaining + " seconds");
        timerLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        attemptsLabel = new JLabel("Attempts: " + attemptsRemaining);
        attemptsLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        feedbackLabel = new JLabel("");
        feedbackLabel.setFont(new Font("Arial", Font.BOLD, 16));
        feedbackLabel.setForeground(Color.BLUE);
        feedbackLabel.setHorizontalAlignment(JLabel.CENTER);

        formulaLabel = new JLabel("");
        formulaLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formulaLabel.setHorizontalAlignment(JLabel.CENTER);

        progressLabel = new JLabel("");
        progressLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        areaScoreLabel = new JLabel("Area Score: " + areaTotalScore);
        areaScoreLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        circumferenceScoreLabel = new JLabel("Circumference Score: " + circumferenceTotalScore);
        circumferenceScoreLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        // Initialize text field and buttons
        answerField = new JTextField(10);
        answerField.setFont(new Font("Arial", Font.PLAIN, 14));
        answerField.setEnabled(false);

        calculateButton = new JButton("Calculate");
        calculateButton.setFont(new Font("Arial", Font.PLAIN, 14));
        calculateButton.setEnabled(false);
        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                checkAnswer();
            }
        });

        homeButton = new JButton("Home");
        homeButton.setFont(new Font("Arial", Font.PLAIN, 14));
        homeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopTimer();
                // 修改为返回主界面而非退出
                if (initialInterface != null) {
                    initialInterface.setVisible(true); // 显示主界面
                    initialInterface.updateTotalScore(areaTotalScore + circumferenceTotalScore);
                }
                dispose(); // 关闭当前窗口
            }
        });

        areaButton = new JButton("Area");
        areaButton.setFont(new Font("Arial", Font.PLAIN, 14));
        areaButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (areaQuestionsDone < QUESTIONS_PER_SECTION) {
                    startTask("area");
                } else {
                    JOptionPane.showMessageDialog(CircleCalculation.this,
                            "You've completed all area calculations. Your area score is " + areaTotalScore + " points.",
                            "Task Complete", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        circumferenceButton = new JButton("Circumference");
        circumferenceButton.setFont(new Font("Arial", Font.PLAIN, 14));
        circumferenceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (circumferenceQuestionsDone < QUESTIONS_PER_SECTION) {
                    startTask("circumference");
                } else {
                    JOptionPane.showMessageDialog(CircleCalculation.this,
                            "You've completed all circumference calculations. Your circumference score is " + circumferenceTotalScore + " points.",
                            "Task Complete", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        // Add components to panels
        controlPanel.add(areaButton);
        controlPanel.add(circumferenceButton);
        controlPanel.add(homeButton);

        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Answer:"));
        inputPanel.add(answerField);
        inputPanel.add(calculateButton);

        timerPanel.add(timerLabel);
        timerPanel.add(attemptsLabel);
        timerPanel.add(progressLabel);
        timerPanel.add(areaScoreLabel);
        timerPanel.add(circumferenceScoreLabel);

        feedbackPanel.add(feedbackLabel);
        feedbackPanel.add(formulaLabel);
        feedbackPanel.add(inputPanel);

        contentPanel.add(instructionLabel, BorderLayout.NORTH);
        contentPanel.add(circlePanel, BorderLayout.CENTER);
        contentPanel.add(valueLabel, BorderLayout.SOUTH);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        mainPanel.add(timerPanel, BorderLayout.EAST);
        mainPanel.add(feedbackPanel, BorderLayout.SOUTH);

        // Set up the timer
        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateTimer();
            }
        });

        // Add the main panel to the frame
        add(mainPanel);

        // Set up keyboard action for Enter key
        InputMap inputMap = answerField.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap actionMap = answerField.getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "enterAction");
        actionMap.put("enterAction", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                checkAnswer();
            }
        });

        // 处理 ESC 键返回主界面
        InputMap rootInputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        rootInputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "homeAction");
        getRootPane().getActionMap().put("homeAction", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopTimer();
                if (initialInterface != null) {
                    initialInterface.setVisible(true);
                    initialInterface.updateTotalScore(areaTotalScore + circumferenceTotalScore);
                }
                dispose();
            }
        });
    }

    /**
     * Show the start screen with instructions.
     */
    private void showStartScreen() {
        // Reset UI elements
        instructionLabel.setText("Welcome to Circle Calculations!");
        valueLabel.setText("Select 'Area' or 'Circumference' to begin");
        feedbackLabel.setText("");
        formulaLabel.setText("");
        answerField.setText("");
        answerField.setEnabled(false);
        calculateButton.setEnabled(false);

        // Update progress
        areaScoreLabel.setText("Area Score: " + areaTotalScore);
        circumferenceScoreLabel.setText("Circumference Score: " + circumferenceTotalScore);

        // Reset circle panel
        circlePanel.repaint();
    }

    /**
     * Start a calculation task.
     * @param calculation The type of calculation ("area" or "circumference")
     */
    private void startTask(String calculation) {
        currentCalculation = calculation;

        // Determine if we're using radius or diameter
        if (currentCalculation.equals("area") && areaQuestionsDone % 2 == 0 ||
                currentCalculation.equals("circumference") && circumferenceQuestionsDone % 2 == 0) {
            usingRadius = true;
        } else {
            usingRadius = false;
        }

        // Generate a random value between MIN_VALUE and MAX_VALUE
        circleValue = MIN_VALUE + random.nextInt(MAX_VALUE);

        // Update the instruction label
        instructionLabel.setText("Calculate the " + currentCalculation + " of a circle");

        // Update the value label
        if (usingRadius) {
            valueLabel.setText("Radius = " + circleValue + " units");
        } else {
            valueLabel.setText("Diameter = " + circleValue + " units");
        }

        // Calculate the correct answer
        if (currentCalculation.equals("area")) {
            if (usingRadius) {
                correctAnswer = PI * circleValue * circleValue;
            } else {
                correctAnswer = PI * (circleValue / 2.0) * (circleValue / 2.0);
            }
        } else { // circumference
            if (usingRadius) {
                correctAnswer = 2 * PI * circleValue;
            } else {
                correctAnswer = PI * circleValue;
            }
        }

        // Reset attempts
        attemptsRemaining = MAX_ATTEMPTS;
        firstAttempt = true;
        secondAttempt = false;
        thirdAttempt = false;
        answerCorrect = false;
        showingSolution = false;

        // Update UI
        attemptsLabel.setText("Attempts: " + attemptsRemaining);
        feedbackLabel.setText("");
        formulaLabel.setText("");
        answerField.setText("");
        answerField.setEnabled(true);
        calculateButton.setEnabled(true);

        // Reset timer
        timeRemaining = TIMER_DURATION;
        timerLabel.setText("Time: " + timeRemaining + " seconds");
        startTimer();

        // Redraw circle panel
        circlePanel.repaint();

        // Update progress label
        if (currentCalculation.equals("area")) {
            progressLabel.setText("Area Progress: " + (areaQuestionsDone + 1) + "/" + QUESTIONS_PER_SECTION);
        } else {
            progressLabel.setText("Circumference Progress: " + (circumferenceQuestionsDone + 1) + "/" + QUESTIONS_PER_SECTION);
        }
    }

    /**
     * Start the timer.
     */
    private void startTimer() {
        timer.start();
    }

    /**
     * Stop the timer.
     */
    private void stopTimer() {
        timer.stop();
    }

    /**
     * Update the timer display and check if time is up.
     */
    private void updateTimer() {
        timeRemaining--;
        timerLabel.setText("Time: " + timeRemaining + " seconds");

        if (timeRemaining <= 0) {
            stopTimer();
            JOptionPane.showMessageDialog(this,
                    "Time's up! You've run out of time.",
                    "Time's Up", JOptionPane.INFORMATION_MESSAGE);
            showSolution();
        }
    }

    /**
     * Check the user's answer.
     */
    private void checkAnswer() {
        // Get the user's answer
        String answer = answerField.getText().trim();

        // Check if the answer is empty
        if (answer.isEmpty()) {
            feedbackLabel.setText("Please enter an answer.");
            return;
        }

        // Try to parse the answer as a double
        try {
            double userAnswer = Double.parseDouble(answer);

            // Check if the answer is correct (within a small tolerance)
            if (Math.abs(userAnswer - correctAnswer) < 0.1) {
                answerCorrect = true;
                stopTimer();

                // Award points based on attempt
                int points = 0;
                if (firstAttempt) {
                    points = 3;
                    feedbackLabel.setText("Great job! You got it right on your first attempt! +3 points");
                } else if (secondAttempt) {
                    points = 2;
                    feedbackLabel.setText("Good work! You got it right on your second attempt! +2 points");
                } else if (thirdAttempt) {
                    points = 1;
                    feedbackLabel.setText("Nice try! You got it right on your third attempt! +1 point");
                }

                if (currentCalculation.equals("area")) {
                    if (areaTotalScore + points <= MAX_SCORE_PER_SECTION) {
                        areaTotalScore += points;
                    }
                    areaQuestionsDone++;
                    areaTaskCompleted[areaQuestionsDone - 1] = true;
                    areaScoreLabel.setText("Area Score: " + areaTotalScore);
                } else {
                    if (circumferenceTotalScore + points <= MAX_SCORE_PER_SECTION) {
                        circumferenceTotalScore += points;
                    }
                    circumferenceQuestionsDone++;
                    circumferenceTaskCompleted[circumferenceQuestionsDone - 1] = true;
                    circumferenceScoreLabel.setText("Circumference Score: " + circumferenceTotalScore);
                }

                // Update progress label
                if (currentCalculation.equals("area")) {
                    progressLabel.setText("Area Progress: " + areaQuestionsDone + "/" + QUESTIONS_PER_SECTION);
                } else {
                    progressLabel.setText("Circumference Progress: " + circumferenceQuestionsDone + "/" + QUESTIONS_PER_SECTION);
                }

                // Show solution and formula
                showSolution();

                // Disable input
                answerField.setEnabled(false);
                calculateButton.setEnabled(false);

                // Check if the module is completed
                if (currentCalculation.equals("area") && areaQuestionsDone == QUESTIONS_PER_SECTION && !areaModuleCompleted) {
                    areaModuleCompleted = true;
                    if (initialInterface != null) {
                        initialInterface.updateCompletedTasks();
                    }
                } else if (currentCalculation.equals("circumference") && circumferenceQuestionsDone == QUESTIONS_PER_SECTION && !circumferenceModuleCompleted) {
                    circumferenceModuleCompleted = true;
                    if (initialInterface != null) {
                        initialInterface.updateCompletedTasks();
                    }
                }

                // Setup for next task after a delay
                Timer nextTaskTimer = new Timer(3000, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if ((currentCalculation.equals("area") && areaQuestionsDone < QUESTIONS_PER_SECTION) ||
                                (currentCalculation.equals("circumference") && circumferenceQuestionsDone < QUESTIONS_PER_SECTION)) {
                            startTask(currentCalculation);
                        } else {
                            if (currentCalculation.equals("area")) {
                                JOptionPane.showMessageDialog(CircleCalculation.this,
                                        "Congratulations! You've completed all area calculations.\n" +
                                                "Your area score is " + areaTotalScore + " points.",
                                        "Task Complete", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(CircleCalculation.this,
                                        "Congratulations! You've completed all circumference calculations.\n" +
                                                "Your circumference score is " + circumferenceTotalScore + " points.",
                                        "Task Complete", JOptionPane.INFORMATION_MESSAGE);
                            }
                            showStartScreen();
                        }
                    }
                });
                nextTaskTimer.setRepeats(false);
                nextTaskTimer.start();
            } else {
                // Wrong answer
                attemptsRemaining--;
                attemptsLabel.setText("Attempts: " + attemptsRemaining);

                if (attemptsRemaining > 0) {
                    feedbackLabel.setText("Not quite. Try again!");

                    if (firstAttempt) {
                        firstAttempt = false;
                        secondAttempt = true;
                    } else if (secondAttempt) {
                        secondAttempt = false;
                        thirdAttempt = true;
                    }
                } else {
                    stopTimer();
                    feedbackLabel.setText("Sorry, that's not correct. Let's see the solution.");
                    showSolution();

                    if (currentCalculation.equals("area")) {
                        areaQuestionsDone++;
                        areaTaskCompleted[areaQuestionsDone - 1] = true;
                    } else {
                        circumferenceQuestionsDone++;
                        circumferenceTaskCompleted[circumferenceQuestionsDone - 1] = true;
                    }

                    // Update progress label
                    if (currentCalculation.equals("area")) {
                        progressLabel.setText("Area Progress: " + areaQuestionsDone + "/" + QUESTIONS_PER_SECTION);
                    } else {
                        progressLabel.setText("Circumference Progress: " + circumferenceQuestionsDone + "/" + QUESTIONS_PER_SECTION);
                    }

                    // Disable input
                    answerField.setEnabled(false);
                    calculateButton.setEnabled(false);

                    // Check if the module is completed
                    if (currentCalculation.equals("area") && areaQuestionsDone == QUESTIONS_PER_SECTION && !areaModuleCompleted) {
                        areaModuleCompleted = true;
                        if (initialInterface != null) {
                            initialInterface.updateCompletedTasks();
                        }
                    } else if (currentCalculation.equals("circumference") && circumferenceQuestionsDone == QUESTIONS_PER_SECTION && !circumferenceModuleCompleted) {
                        circumferenceModuleCompleted = true;
                        if (initialInterface != null) {
                            initialInterface.updateCompletedTasks();
                        }
                    }

                    // Move to next task after a delay
                    Timer nextTaskTimer = new Timer(5000, new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            if ((currentCalculation.equals("area") && areaQuestionsDone < QUESTIONS_PER_SECTION) ||
                                    (currentCalculation.equals("circumference") && circumferenceQuestionsDone < QUESTIONS_PER_SECTION)) {
                                startTask(currentCalculation);
                            } else {
                                if (currentCalculation.equals("area")) {
                                    JOptionPane.showMessageDialog(CircleCalculation.this,
                                            "You've completed all area calculations.\n" +
                                                    "Your area score is " + areaTotalScore + " points.",
                                            "Task Complete", JOptionPane.INFORMATION_MESSAGE);
                                } else {
                                    JOptionPane.showMessageDialog(CircleCalculation.this,
                                            "You've completed all circumference calculations.\n" +
                                                    "Your circumference score is " + circumferenceTotalScore + " points.",
                                            "Task Complete", JOptionPane.INFORMATION_MESSAGE);
                                }
                                showStartScreen();
                            }
                        }
                    });
                    nextTaskTimer.setRepeats(false);
                    nextTaskTimer.start();
                }
            }
        } catch (NumberFormatException e) {
            feedbackLabel.setText("Please enter a valid number.");
        }
    }

    /**
     * Show the solution with formula and correct answer.
     */
    private void showSolution() {
        showingSolution = true;

        // Format the correct answer to 2 decimal places
        DecimalFormat df = new DecimalFormat("#.##");
        String formattedAnswer = df.format(correctAnswer);

        // Show the formula and solution
        if (currentCalculation.equals("area")) {
            if (usingRadius) {
                formulaLabel.setText("Area = π × r² = " + PI + " × " + circleValue + "² = " + formattedAnswer + " square units");
            } else {
                double radius = circleValue / 2.0;
                formulaLabel.setText("Area = π × (d/2)² = " + PI + " × (" + circleValue + "/2)² = " +
                        PI + " × " + radius + "² = " + formattedAnswer + " square units");
            }
        } else { // circumference
            if (usingRadius) {
                formulaLabel.setText("Circumference = 2 × π × r = 2 × " + PI + " × " + circleValue + " = " + formattedAnswer + " units");
            } else {
                formulaLabel.setText("Circumference = π × d = " + PI + " × " + circleValue + " = " + formattedAnswer + " units");
            }
        }

        // Redraw circle panel to show solution
        circlePanel.repaint();
    }

    /**
     * Draw the circle on the panel.
     * @param g2d The Graphics2D object to draw with
     */
    private void drawCircle(Graphics2D g2d) {
        // Get the dimensions of the panel
        int width = circlePanel.getWidth();
        int height = circlePanel.getHeight();

        // Set up anti-aliasing for smoother graphics
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // If no task is in progress, just show an empty panel
        if (currentCalculation.isEmpty()) {
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.drawString("Select a calculation to begin", width / 2 - 100, height / 2);
            return;
        }

        // Calculate the center of the panel
        int centerX = width / 2;
        int centerY = height / 2;

        // Calculate the radius for display (scale down for large values)
        int displayRadius = Math.min(width, height) / 4;

        // Determine circle color based on task completion
        Color circleColor;
        if (currentCalculation.equals("area")) {
            if (areaQuestionsDone > 0 && areaQuestionsDone <= QUESTIONS_PER_SECTION) {
                int index = areaQuestionsDone - 1;
                circleColor = areaTaskCompleted[index] ? new Color(0, 150, 0) : new Color(0, 120, 215);
            } else {
                circleColor = new Color(0, 120, 215);
            }
        } else {
            if (circumferenceQuestionsDone > 0 && circumferenceQuestionsDone <= QUESTIONS_PER_SECTION) {
                int index = circumferenceQuestionsDone - 1;
                circleColor = circumferenceTaskCompleted[index] ? new Color(0, 150, 0) : new Color(0, 120, 215);
            } else {
                circleColor = new Color(0, 120, 215);
            }
        }

        // Draw the circle with the appropriate color
        g2d.setColor(circleColor);
        g2d.draw(new Ellipse2D.Double(centerX - displayRadius, centerY - displayRadius,
                2 * displayRadius, 2 * displayRadius));

        // Draw the radius or diameter line
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(2));

        if (usingRadius) {
            // Draw radius
            g2d.drawLine(centerX, centerY, centerX + displayRadius, centerY);

            // Label the radius
            g2d.setColor(Color.BLACK);
            g2d.drawString("r = " + circleValue, centerX + displayRadius / 2 - 20, centerY - 10);
        } else {
            // Draw diameter
            g2d.drawLine(centerX - displayRadius, centerY, centerX + displayRadius, centerY);

            // Label the diameter
            g2d.setColor(Color.BLACK);
            g2d.drawString("d = " + circleValue, centerX - 20, centerY - 10);
        }

        // Draw the center point
        g2d.setColor(Color.BLACK);
        g2d.fillOval(centerX - 3, centerY - 3, 6, 6);

        // Add more details if showing solution
        if (showingSolution) {
            // Draw the area or circumference
            g2d.setColor(new Color(0, 150, 0)); // Green for solution

            if (currentCalculation.equals("area")) {
                // Shade the area
                g2d.setColor(new Color(200, 230, 255, 100)); // Light blue with transparency
                g2d.fill(new Ellipse2D.Double(centerX - displayRadius, centerY - displayRadius,
                        2 * displayRadius, 2 * displayRadius));

                // Label the area
                g2d.setColor(new Color(0, 100, 0));
                g2d.drawString("Area = " + new DecimalFormat("#.##").format(correctAnswer) + " square units",
                        centerX - 100, centerY + displayRadius + 20);
            } else { // circumference
                // Highlight the circumference
                g2d.setColor(new Color(0, 150, 0));
                g2d.setStroke(new BasicStroke(3));
                g2d.draw(new Ellipse2D.Double(centerX - displayRadius, centerY - displayRadius,
                        2 * displayRadius, 2 * displayRadius));

                // Label the circumference
                g2d.drawString("Circumference = " + new DecimalFormat("#.##").format(correctAnswer) + " units",
                        centerX - 130, centerY + displayRadius + 20);
            }
        }
    }

    /**
     * Main method to run the application.
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // Use Swing event queue to create and show the GUI
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 注意：直接运行时 initialInterface 为 null，Home 键功能会受限
                // 实际使用时应通过 InitialInterface 启动此窗口
                new CircleCalculation(null).setVisible(true);
            }
        });
    }
}