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
import java.util.Random;
import javax.swing.*;

/**
 * Task3AreaCalculation class for the Key Stage 2 area calculation task.
 * Standalone application that allows users to select shapes and calculate their areas.
 */
public class Task3AreaCalculation extends JFrame {
    private JPanel mainPanel;
    private JPanel shapeSelectionPanel;
    private JPanel calculationPanel;
    private JLabel instructionLabel;
    private JButton rectangleBtn, parallelogramBtn, triangleBtn, trapeziumBtn, homeBtn, nextBtn, submitBtn;
    private JLabel timerLabel;
    private JTextField answerField;
    private JLabel feedbackLabel;
    private JLabel formulaLabel;
    private JLabel levelScoreLabel; // 用于显示关卡得分

    private Timer timer;
    private int secondsLeft;
    private int attempts;
    private String currentShape;
    private int value1, value2, value3; // For dimensions
    private int correctAnswer;
    private int shapesDone;
    private int totalPoints;
    private int[] shapeScores = new int[4]; // 记录每道题目的得分
    private Random random;

    private Color bgColor = new Color(240, 255, 255); // Light cyan background
    private Color buttonColor = new Color(100, 149, 237); // Cornflower blue
    private Color accentColor = new Color(70, 130, 180); // Steel blue

    private boolean taskCompleted = false; // 标记任务是否已完成

    /**
     * Constructor for Task3AreaCalculation
     */
    public Task3AreaCalculation() {
        super("Shapeville - Area Calculation");
        random = new Random();
        shapesDone = 0;
        totalPoints = 0;

        // Create main panel
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(bgColor);

        // Setup shape selection panel
        setupShapeSelectionPanel();

        // Setup calculation panel
        setupCalculationPanel();

        // Add panels to main layout
        mainPanel.add(shapeSelectionPanel, BorderLayout.CENTER);

        // Create and add the home button
        homeBtn = new JButton("Home");
        homeBtn.setBackground(buttonColor);
        homeBtn.setForeground(Color.WHITE);
        homeBtn.setFont(new Font("Arial", Font.BOLD, 16));
        homeBtn.setFocusPainted(false);
        homeBtn.addActionListener(e -> {
            dispose(); // 关闭当前窗口
            InitialInterface.mainInterface.setVisible(true); // 显示主界面
        });

        // 新增：Level score label
        levelScoreLabel = new JLabel("Level Score: 0");
        levelScoreLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(bgColor);
        topPanel.add(levelScoreLabel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(bgColor);
        bottomPanel.add(homeBtn);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Configure the frame
        setContentPane(mainPanel);
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Sets up the shape selection panel with buttons for each shape
     */
    private void setupShapeSelectionPanel() {
        shapeSelectionPanel = new JPanel();
        shapeSelectionPanel.setLayout(new BoxLayout(shapeSelectionPanel, BoxLayout.Y_AXIS));
        shapeSelectionPanel.setBackground(bgColor);

        JLabel titleLabel = new JLabel("Area Calculation of Shapes");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Select a shape to calculate its area:");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel shapesPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        shapesPanel.setBackground(bgColor);

        rectangleBtn = createShapeButton("Rectangle");
        parallelogramBtn = createShapeButton("Parallelogram");
        triangleBtn = createShapeButton("Triangle");
        trapeziumBtn = createShapeButton("Trapezium");

        shapesPanel.add(rectangleBtn);
        shapesPanel.add(parallelogramBtn);
        shapesPanel.add(triangleBtn);
        shapesPanel.add(trapeziumBtn);

        // Add components to panel with spacing
        shapeSelectionPanel.add(Box.createVerticalStrut(30));
        shapeSelectionPanel.add(titleLabel);
        shapeSelectionPanel.add(Box.createVerticalStrut(20));
        shapeSelectionPanel.add(subtitleLabel);
        shapeSelectionPanel.add(Box.createVerticalStrut(30));

        JPanel shapesContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        shapesContainer.setBackground(bgColor);
        shapesContainer.add(shapesPanel);
        shapeSelectionPanel.add(shapesContainer);
    }

    /**
     * Creates a button for shape selection
     * @param text Button text
     * @return Configured JButton
     */
    private JButton createShapeButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(buttonColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(200, 120));
        button.addActionListener(e -> startCalculationTask(text));

        return button;
    }

    /**
     * Sets up the calculation panel with timer, input field, and feedback
     */
    private void setupCalculationPanel() {
        calculationPanel = new JPanel();
        calculationPanel.setLayout(new BoxLayout(calculationPanel, BoxLayout.Y_AXIS));
        calculationPanel.setBackground(bgColor);

        // Instruction label
        instructionLabel = new JLabel();
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 18));
        instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Timer label
        timerLabel = new JLabel("Time left: 3:00");
        timerLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Answer input panel
        JPanel answerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        answerPanel.setBackground(bgColor);

        JLabel answerLabel = new JLabel("Your answer:");
        answerLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        answerField = new JTextField(10);
        answerField.setFont(new Font("Arial", Font.PLAIN, 16));

        submitBtn = new JButton("Submit");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        submitBtn.setBackground(buttonColor);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.addActionListener(e -> checkAnswer());

        answerPanel.add(answerLabel);
        answerPanel.add(answerField);
        answerPanel.add(submitBtn);

        // Feedback label
        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Formula label
        formulaLabel = new JLabel(" ");
        formulaLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        formulaLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Next button
        nextBtn = new JButton("Next Shape");
        nextBtn.setFont(new Font("Arial", Font.BOLD, 16));
        nextBtn.setBackground(buttonColor);
        nextBtn.setForeground(Color.WHITE);
        nextBtn.setFocusPainted(false);
        nextBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextBtn.addActionListener(e -> {
            showShapeSelection();
        });
        nextBtn.setVisible(false);

        // Add components to panel with spacing
        calculationPanel.add(Box.createVerticalStrut(20));
        calculationPanel.add(instructionLabel);
        calculationPanel.add(Box.createVerticalStrut(10));
        calculationPanel.add(timerLabel);
        calculationPanel.add(Box.createVerticalStrut(30));
        // Shape display will be added here dynamically
        calculationPanel.add(Box.createVerticalStrut(30));
        calculationPanel.add(answerPanel);
        calculationPanel.add(Box.createVerticalStrut(10));
        calculationPanel.add(feedbackLabel);
        calculationPanel.add(Box.createVerticalStrut(10));
        calculationPanel.add(formulaLabel);
        calculationPanel.add(Box.createVerticalStrut(20));
        calculationPanel.add(nextBtn);
    }

    /**
     * Starts a calculation task for the selected shape
     * @param shape The name of the selected shape
     */
    private void startCalculationTask(String shape) {
        currentShape = shape;
        attempts = 0;
        secondsLeft = 180; // 3 minutes

        // Generate random dimensions and calculate correct answer
        generateProblem();

        // Update UI
        updateShapeDisplay();

        // Set up timer
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }

        timer = new Timer(1000, e -> {
            secondsLeft--;
            int minutes = secondsLeft / 60;
            int seconds = secondsLeft % 60;
            timerLabel.setText(String.format("Time left: %d:%02d", minutes, seconds));

            if (secondsLeft <= 0) {
                timer.stop();
                handleTimeUp();
            }
        });

        // Reset UI elements
        feedbackLabel.setText(" ");
        formulaLabel.setText(" ");
        answerField.setText("");
        nextBtn.setVisible(false);

        // Show calculation panel
        shapeSelectionPanel.setVisible(false);
        mainPanel.remove(shapeSelectionPanel);
        mainPanel.add(calculationPanel, BorderLayout.CENTER);
        calculationPanel.setVisible(true);
        mainPanel.revalidate();
        mainPanel.repaint();

        // Start timer
        timer.start();
    }

    /**
     * Generates dimensions and calculates the correct answer based on the shape
     */
    private void generateProblem() {
        // Generate random values between 1 and 20
        value1 = random.nextInt(20) + 1;
        value2 = random.nextInt(20) + 1;
        value3 = random.nextInt(20) + 1; // Only used for trapezium

        // Calculate correct answer based on shape
        switch (currentShape) {
            case "Rectangle":
                correctAnswer = value1 * value2; // length * width
                break;
            case "Parallelogram":
                correctAnswer = value1 * value2; // base * height
                break;
            case "Triangle":
                correctAnswer = (value1 * value2) / 2; // (base * height) / 2
                break;
            case "Trapezium":
                correctAnswer = ((value1 + value2) * value3) / 2; // ((a + b) * h) / 2
                break;
        }
    }

    /**
     * Updates the shape display panel with the current shape and dimensions
     */
    private void updateShapeDisplay() {
        // Check if there's already a shape display panel
        Component[] components = calculationPanel.getComponents();
        JPanel shapeDisplayPanel = null;
        int insertIndex = 4; // After the vertical strut that follows the timer

        for (Component comp : components) {
            if (comp instanceof JPanel && ((JPanel) comp).getName() != null &&
                    ((JPanel) comp).getName().equals("shapeDisplay")) {
                shapeDisplayPanel = (JPanel) comp;
                break;
            }
        }

        if (shapeDisplayPanel != null) {
            calculationPanel.remove(shapeDisplayPanel);
        }

        // Create a new shape display panel
        shapeDisplayPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                // Draw shape based on currentShape
                g2d.setColor(accentColor);

                switch (currentShape) {
                    case "Rectangle":
                        // Scale factors to make the shape fit nicely
                        int rectWidth = value1 * 10;
                        int rectHeight = value2 * 10;

                        // Draw rectangle centered
                        int x = centerX - rectWidth / 2;
                        int y = centerY - rectHeight / 2;
                        g2d.drawRect(x, y, rectWidth, rectHeight);

                        // Label dimensions
                        g2d.setColor(Color.BLACK);
                        g2d.drawString("Length = " + value1, centerX - 40, y - 10);
                        g2d.drawString("Width = " + value2, x - 70, centerY);
                        break;

                    case "Parallelogram":
                        // Scale factors
                        int base = value1 * 10;
                        int height = value2 * 10;
                        int offset = 30; // Slant offset

                        // Draw parallelogram
                        int[] xPoints = {
                                centerX - base/2 + offset,
                                centerX + base/2 + offset,
                                centerX + base/2 - offset,
                                centerX - base/2 - offset
                        };
                        int[] yPoints = {
                                centerY - height/2,
                                centerY - height/2,
                                centerY + height/2,
                                centerY + height/2
                        };
                        g2d.drawPolygon(xPoints, yPoints, 4);

                        // Draw height line (dashed)
                        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
                        g2d.drawLine(xPoints[3], yPoints[3], xPoints[3] + offset*2, yPoints[3]);
                        g2d.setStroke(new BasicStroke(1));

                        // Label dimensions
                        g2d.setColor(Color.BLACK);
                        g2d.drawString("Base = " + value1, centerX - 40, centerY + height/2 + 20);
                        g2d.drawString("Height = " + value2, xPoints[3] - 70, centerY);
                        break;

                    case "Triangle":
                        // Scale factors
                        int triBase = value1 * 10;
                        int triHeight = value2 * 10;

                        // Draw triangle
                        int[] triXPoints = {
                                centerX - triBase/2,
                                centerX + triBase/2,
                                centerX
                        };
                        int[] triYPoints = {
                                centerY + triHeight/2,
                                centerY + triHeight/2,
                                centerY - triHeight/2
                        };
                        g2d.drawPolygon(triXPoints, triYPoints, 3);

                        // Draw height line (dashed)
                        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
                        g2d.drawLine(centerX, triYPoints[0], centerX, triYPoints[2]);
                        g2d.setStroke(new BasicStroke(1));

                        // Label dimensions
                        g2d.setColor(Color.BLACK);
                        g2d.drawString("Base = " + value1, centerX - 40, centerY + triHeight/2 + 20);
                        g2d.drawString("Height = " + value2, centerX + 10, centerY);
                        break;

                    case "Trapezium":
                        // Scale factors
                        int a = value1 * 8;
                        int b = value2 * 8;
                        int h = value3 * 8;

                        // Calculate offsets to center the trapezium
                        int topWidth = Math.min(a, b);
                        int bottomWidth = Math.max(a, b);
                        int widthDiff = bottomWidth - topWidth;

                        // Draw trapezium
                        int[] trapXPoints = {
                                centerX - bottomWidth/2,
                                centerX + bottomWidth/2,
                                centerX + topWidth/2,
                                centerX - topWidth/2
                        };
                        int[] trapYPoints = {
                                centerY + h/2,
                                centerY + h/2,
                                centerY - h/2,
                                centerY - h/2
                        };
                        g2d.drawPolygon(trapXPoints, trapYPoints, 4);

                        // Draw height line (dashed)
                        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
                        g2d.drawLine(trapXPoints[0], trapYPoints[0] - h, trapXPoints[0], trapYPoints[0]);
                        g2d.setStroke(new BasicStroke(1));

                        // Label dimensions
                        g2d.setColor(Color.BLACK);
                        g2d.drawString("a = " + value1, centerX - bottomWidth/2 - 40, centerY + h/2);
                        g2d.drawString("b = " + value2, centerX + bottomWidth/2 - 20, centerY + h/2);
                        g2d.drawString("h = " + value3, trapXPoints[0] - 40, centerY);
                        break;
                }
            }
        };

        shapeDisplayPanel.setName("shapeDisplay");
        shapeDisplayPanel.setPreferredSize(new Dimension(400, 300));
        shapeDisplayPanel.setBackground(Color.WHITE);
        shapeDisplayPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        // Update instruction label based on shape
        switch (currentShape) {
            case "Rectangle":
                instructionLabel.setText("Calculate the area of this rectangle");
                break;
            case "Parallelogram":
                instructionLabel.setText("Calculate the area of this parallelogram");
                break;
            case "Triangle":
                instructionLabel.setText("Calculate the area of this triangle");
                break;
            case "Trapezium":
                instructionLabel.setText("Calculate the area of this trapezium");
                break;
        }

        // Add the shape display panel at the right index
        calculationPanel.add(shapeDisplayPanel, insertIndex);
        calculationPanel.revalidate();
        calculationPanel.repaint();
    }

    /**
     * Checks the user's answer and provides feedback
     */
    private void checkAnswer() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }

        int userAnswer;
        try {
            userAnswer = Integer.parseInt(answerField.getText().trim());
        } catch (NumberFormatException e) {
            feedbackLabel.setText("Please enter a valid number.");
            timer.start();
            return;
        }

        attempts++;

        if (userAnswer == correctAnswer) {
            // Correct answer
            timer.stop();

            // Award points based on attempts
            int points;
            switch (attempts) {
                case 1:
                    points = 3;
                    break;
                case 2:
                    points = 2;
                    break;
                default:
                    points = 1;
                    break;
            }

            // 确保每道题目只记录一次得分
            int shapeIndex = getShapeIndex(currentShape);
            if (shapeScores[shapeIndex] == 0) {
                shapeScores[shapeIndex] = points;
                addPoints(points);
                updateLevelScore();
            }

            feedbackLabel.setText("Great job! You got " + points + " points.");
            showFormulaAndSolution();
            shapesDone++;
            nextBtn.setVisible(true);

            // Check if all shapes are done
            if (shapesDone == 4) {
                // All shapes completed
                nextBtn.setText("Finish");
                nextBtn.removeActionListener(nextBtn.getActionListeners()[0]);
                nextBtn.addActionListener(e -> {
                    if (!taskCompleted) {
                        // 将关卡得分汇报给主页面
                        InitialInterface.mainInterface.updateTotalScore(totalPoints);
                        InitialInterface.mainInterface.updateCompletedTasks();
                        taskCompleted = true;
                    }
                    showHome();
                });
            }
        } else {
            // Wrong answer
            if (attempts >= 3) {
                // Used all attempts
                timer.stop();
                feedbackLabel.setText("No more attempts. The correct answer is " + correctAnswer + ".");
                showFormulaAndSolution();
                shapesDone++;
                nextBtn.setVisible(true);

                // Check if all shapes are done
                if (shapesDone == 4) {
                    // All shapes completed
                    nextBtn.setText("Finish");
                    nextBtn.removeActionListener(nextBtn.getActionListeners()[0]);
                    nextBtn.addActionListener(e -> {
                        if (!taskCompleted) {
                            // 将关卡得分汇报给主页面
                            InitialInterface.mainInterface.updateTotalScore(totalPoints);
                            InitialInterface.mainInterface.updateCompletedTasks();
                            taskCompleted = true;
                        }
                        showHome();
                    });
                }
            } else {
                // Still has attempts left
                feedbackLabel.setText("Try again. Attempts left: " + (3 - attempts));
                timer.start();
            }
        }
    }

    /**
     * Handles when time runs out
     */
    private void handleTimeUp() {
        feedbackLabel.setText("Time's up! The correct answer is " + correctAnswer + ".");
        showFormulaAndSolution();
        shapesDone++;
        nextBtn.setVisible(true);

        // Check if all shapes are done
        if (shapesDone == 4) {
            // All shapes completed
            nextBtn.setText("Finish");
            nextBtn.removeActionListener(nextBtn.getActionListeners()[0]);
            nextBtn.addActionListener(e -> {
                if (!taskCompleted) {
                    // 将关卡得分汇报给主页面
                    InitialInterface.mainInterface.updateTotalScore(totalPoints);
                    InitialInterface.mainInterface.updateCompletedTasks();
                    taskCompleted = true;
                }
                showHome();
            });
        }
    }

    /**
     * Shows the formula and solution for the current shape
     */
    private void showFormulaAndSolution() {
        String formula = "";
        String solution = "";

        switch (currentShape) {
            case "Rectangle":
                formula = "Area = length × width";
                solution = correctAnswer + " = " + value1 + " × " + value2;
                break;
            case "Parallelogram":
                formula = "Area = base × height";
                solution = correctAnswer + " = " + value1 + " × " + value2;
                break;
            case "Triangle":
                formula = "Area = (base × height) ÷ 2";
                solution = correctAnswer + " = (" + value1 + " × " + value2 + ") ÷ 2";
                break;
            case "Trapezium":
                formula = "Area = ((a + b) × h) ÷ 2";
                solution = correctAnswer + " = ((" + value1 + " + " + value2 + ") × " + value3 + ") ÷ 2";
                break;
        }

        formulaLabel.setText("<html><div style='text-align: center;'>" + formula + "<br>" + solution + "</div></html>");
    }

    /**
     * Adds points to the total score
     * @param points Points to add
     */
    private void addPoints(int points) {
        totalPoints += points;
        updateLevelScore();
    }

    /**
     * 更新关卡得分显示
     */
    private void updateLevelScore() {
        int levelScore = 0;
        for (int score : shapeScores) {
            levelScore += score;
        }
        levelScoreLabel.setText("Level Score: " + levelScore);
    }

    /**
     * 获取形状对应的索引
     */
    private int getShapeIndex(String shape) {
        switch (shape) {
            case "Rectangle":
                return 0;
            case "Parallelogram":
                return 1;
            case "Triangle":
                return 2;
            case "Trapezium":
                return 3;
            default:
                return -1;
        }
    }

    /**
     * Shows the shape selection panel
     */
    private void showShapeSelection() {
        calculationPanel.setVisible(false);
        mainPanel.remove(calculationPanel);
        mainPanel.add(shapeSelectionPanel, BorderLayout.CENTER);
        shapeSelectionPanel.setVisible(true);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * Shows the home screen with a summary
     */
    private void showHome() {
        // Stop timer if running
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }

        // Remove all panels
        mainPanel.removeAll();

        // Create summary panel
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBackground(bgColor);

        JLabel thankYouLabel = new JLabel("Thank you for using Shapeville!");
        thankYouLabel.setFont(new Font("Arial", Font.BOLD, 24));
        thankYouLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel scoreLabel = new JLabel("You have achieved " + totalPoints + " points in this session.");
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton restartBtn = new JButton("New Session");
        restartBtn.setFont(new Font("Arial", Font.BOLD, 16));
        restartBtn.setBackground(buttonColor);
        restartBtn.setForeground(Color.WHITE);
        restartBtn.setFocusPainted(false);
        restartBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        restartBtn.addActionListener(e -> restart());

        JButton exitBtn = new JButton("Exit");
        exitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        exitBtn.setBackground(buttonColor);
        exitBtn.setForeground(Color.WHITE);
        exitBtn.setFocusPainted(false);
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.addActionListener(e -> System.exit(0));

        // Add components to summary panel
        summaryPanel.add(Box.createVerticalGlue());
        summaryPanel.add(thankYouLabel);
        summaryPanel.add(Box.createVerticalStrut(20));
        summaryPanel.add(scoreLabel);
        summaryPanel.add(Box.createVerticalStrut(40));
        summaryPanel.add(restartBtn);
        summaryPanel.add(Box.createVerticalStrut(20));
        summaryPanel.add(exitBtn);
        summaryPanel.add(Box.createVerticalGlue());

        // Add summary panel to main panel
        mainPanel.add(summaryPanel, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();

        // 关闭当前窗口，显示主界面
        dispose();
        InitialInterface.mainInterface.setVisible(true);
    }

    /**
     * Restarts the application
     */
    private void restart() {
        // Reset variables
        shapesDone = 0;
        totalPoints = 0;
        taskCompleted = false;
        for (int i = 0; i < shapeScores.length; i++) {
            shapeScores[i] = 0;
        }

        // Update score label
        updateLevelScore();

        // Show shape selection panel
        mainPanel.removeAll();
        mainPanel.add(levelScoreLabel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(bgColor);
        bottomPanel.add(homeBtn);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(shapeSelectionPanel, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * Main method to run the application
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Create and show application
        SwingUtilities.invokeLater(() -> {
            new Task3AreaCalculation();
        });
    }
}