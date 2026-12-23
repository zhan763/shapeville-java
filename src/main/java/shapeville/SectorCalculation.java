package shapeville;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class SectorCalculation extends JPanel {
    private JLabel titleLabel, questionLabel, resultLabel, timerLabel, levelScoreLabel;
    private JTextField answerField;
    private JButton submitButton, homeButton;
    private JComboBox<String> exampleSelector, calculationType;
    private int currentExample = 0;
    private int attempts = 0;
    private int score = 0; // 关卡总成绩
    private double correctAnswer;
    private boolean isAreaCalculation = true;
    private DecimalFormat df = new DecimalFormat("#.##");
    private javax.swing.Timer timer;
    private int remainingSeconds = 300; // 5 minutes in seconds
    private boolean[] questionAnswered = new boolean[16]; // 记录每道题是否回答完毕

    // Example data: {radius, angle, unit}
    private Object[][] examples = {
            {8.0, 90.0, "cm"},
            {18.0, 130.0, "ft"},
            {19.0, 120.0, "cm"},
            {22.0, 110.0, "ft"},
            {3.5, 100.0, "m"},
            {8.0, 270.0, "in"},
            {12.0, 280.0, "yd"},
            {15.0, 250.0, "mm"}
    };

    private InitialInterface mainInterface;
    private int previousScore = 0;
    private int answeredQuestions = 0; // 已回答的题目数量

    public SectorCalculation(JFrame frame, InitialInterface mainInterface) {
        this.mainInterface = mainInterface;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Title
        JPanel titlePanel = new JPanel();
        titleLabel = new JLabel("Sector of a Circle Calculations", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Controls
        JPanel controlPanel = new JPanel();
        exampleSelector = new JComboBox<>();
        for (int i = 0; i < examples.length; i++) {
            exampleSelector.addItem("Example " + (i + 1));
        }
        exampleSelector.addActionListener(e -> {
            int selectedIndex = exampleSelector.getSelectedIndex();
            if (selectedIndex != currentExample) {
                currentExample = selectedIndex;
                startTimer();
                loadExample(selectedIndex);
            }
        });
        controlPanel.add(new JLabel("Select:"));
        controlPanel.add(exampleSelector);

        calculationType = new JComboBox<>(new String[]{"Area", "Arc Length"});
        calculationType.addActionListener(e -> {
            isAreaCalculation = calculationType.getSelectedIndex() == 0;
            startTimer();
            loadExample(currentExample);
        });
        controlPanel.add(new JLabel("Calculate:"));
        controlPanel.add(calculationType);

        timerLabel = new JLabel("Time remaining: 5:00");
        controlPanel.add(timerLabel);

        add(controlPanel, BorderLayout.NORTH);

        // Question and Visual
        JPanel centerPanel = new JPanel(new BorderLayout());
        questionLabel = new JLabel("", JLabel.CENTER);
        questionLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        centerPanel.add(questionLabel, BorderLayout.NORTH);

        JPanel visualPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawSector(g);
            }
        };
        visualPanel.setPreferredSize(new Dimension(350, 350));
        centerPanel.add(visualPanel, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel();
        answerField = new JTextField(8);
        submitButton = new JButton("Submit");
        submitButton.addActionListener(e -> checkAnswer());
        inputPanel.add(new JLabel("Your answer:"));
        inputPanel.add(answerField);
        inputPanel.add(submitButton);
        centerPanel.add(inputPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Result + Home
        JPanel bottomPanel = new JPanel(new BorderLayout());
        resultLabel = new JLabel(" ", JLabel.CENTER);
        resultLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        bottomPanel.add(resultLabel, BorderLayout.CENTER);

        // 添加显示关卡总成绩的标签
        levelScoreLabel = new JLabel("Level Score: " + score);
        levelScoreLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        bottomPanel.add(levelScoreLabel, BorderLayout.NORTH);

        homeButton = new JButton("Home");
        homeButton.addActionListener(e -> {
            stopTimer();
            if (isAllQuestionsAnswered()) {
                mainInterface.updateTotalScore(score - previousScore);
                mainInterface.updateCompletedTasks();
                previousScore = score;
            }
            frame.dispose();
            mainInterface.setVisible(true);
        });
        bottomPanel.add(homeButton, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        startTimer();
        loadExample(0);
    }

    private void startTimer() {
        if (timer != null) {
            timer.stop();
        }
        remainingSeconds = 300;
        timer = new javax.swing.Timer(1000, e -> {
            if (remainingSeconds > 0) {
                remainingSeconds--;
                int minutes = remainingSeconds / 60;
                int seconds = remainingSeconds % 60;
                timerLabel.setText(String.format("Time remaining: %d:%02d", minutes, seconds));
            } else {
                stopTimer();
                showCorrectAnswer();
            }
        });
        timer.start();
    }

    private void stopTimer() {
        if (timer != null) {
            timer.stop();
        }
    }

    private void loadExample(int idx) {
        currentExample = idx;
        attempts = 0;
        double radius = (double) examples[idx][0];
        double angle = (double) examples[idx][1];
        String unit = (String) examples[idx][2];

        if (isAreaCalculation) {
            correctAnswer = (angle / 360.0) * 3.14159 * radius * radius;
            questionLabel.setText(String.format(
                    "<html>Calculate the <b>area</b> of a sector with:<br>Radius = %.2f %s, Angle = %.2f° (Use π = 3.14159)</html>",
                    radius, unit, angle));
        } else {
            correctAnswer = (angle / 360.0) * 2 * 3.14159 * radius;
            questionLabel.setText(String.format(
                    "<html>Calculate the <b>arc length</b> of a sector with:<br>Radius = %.2f %s, Angle = %.2f° (Use π = 3.14159)</html>",
                    radius, unit, angle));
        }

        answerField.setText("");
        resultLabel.setText("");
        repaint();
    }

    private void drawSector(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int size = 220;
        int x = 60, y = 40;
        double angle = (double) examples[currentExample][1];
        double radius = (double) examples[currentExample][0];
        String unit = (String) examples[currentExample][2];

        // Use colorblind-safe palette (e.g., Okabe-Ito)
        Color circleColor = new Color(0, 119, 187);    // Blue
        Color sectorColor = new Color(51, 187, 238);   // Sky blue
        Color lineColor = new Color(0, 0, 0);          // Black

        g2.setColor(circleColor);
        g2.fillOval(x, y, size, size);

        g2.setColor(sectorColor);
        g2.fillArc(x, y, size, size, 90, (int) -angle);

        int cx = x + size / 2;
        int cy = y + size / 2;
        int r = size / 2;

        g2.setColor(lineColor);
        g2.setStroke(new BasicStroke(2));

        // First radius (0° line)
        int x1 = cx;
        int y1 = cy - r;
        g2.drawLine(cx, cy, x1, y1);

        // Second radius
        double rad = Math.toRadians(angle);
        int x2 = cx + (int)(r * Math.sin(rad));
        int y2 = cy - (int)(r * Math.cos(rad));
        g2.drawLine(cx, cy, x2, y2);

        // Arc for angle marker
        g2.drawArc(cx - 30, cy - 30, 60, 60, 90, (int) -angle);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString(angle + "°", cx + 35, cy - 5);
        g2.drawString("r = " + radius + " " + unit, cx + 20, cy + 20);
    }

    private void checkAnswer() {
        if (remainingSeconds <= 0) {
            resultLabel.setText("<html><font color='red'>Time's up! Please select another example.</font></html>");
            return;
        }
        int questionIndex = currentExample * 2 + (isAreaCalculation ? 0 : 1);
        if (questionAnswered[questionIndex]) {
            resultLabel.setText("<html><font color='red'>This question has already been answered.</font></html>");
            return;
        }
        try {
            double userAnswer = Double.parseDouble(answerField.getText());
            double roundedCorrect = Double.parseDouble(df.format(correctAnswer));
            double roundedUser = Double.parseDouble(df.format(userAnswer));

            if (Math.abs(roundedUser - roundedCorrect) < 0.01) {
                int points = 6 - (2 * attempts);
                if (!questionAnswered[questionIndex]) { // 确保只记录一次得分
                    score += points;
                    levelScoreLabel.setText("Level Score: " + score); // 更新关卡总成绩标签
                }
                answeredQuestions++; // 增加已回答的题目数量
                questionAnswered[questionIndex] = true;

                resultLabel.setText(String.format(
                        "<html><font color='green'>Correct! +%d points</font><br>Level score: %d</html>",
                        points, score));

                stopTimer();
                if (isAllQuestionsAnswered()) {
                    showCompletionMessage();
                }
            } else {
                attempts++;
                if (attempts >= 3) {
                    stopTimer();
                    showCorrectAnswer();
                    answeredQuestions++; // 增加已回答的题目数量
                    questionAnswered[questionIndex] = true;
                    if (isAllQuestionsAnswered()) {
                        showCompletionMessage();
                    }
                } else {
                    resultLabel.setText("<html><font color='red'>Incorrect! Attempts left: " + (3 - attempts) + "</font></html>");
                }
            }
        } catch (NumberFormatException e) {
            resultLabel.setText("<html><font color='red'>Please enter a valid number</font></html>");
        }
    }

    private void showCorrectAnswer() {
        String formula, unit = (String) examples[currentExample][2];
        double r = (double) examples[currentExample][0];
        double a = (double) examples[currentExample][1];

        if (isAreaCalculation) {
            formula = String.format(
                    "<b>Area = (%.0f/360) × π × %.2f² = %.2f %s²</b>",
                    a, r, correctAnswer, unit);
        } else {
            formula = String.format(
                    "<b>Arc Length = (%.0f/360) × 2 × π × %.2f = %.2f %s</b>",
                    a, r, correctAnswer, unit);
        }

        resultLabel.setText(String.format(
                "<html><font color='red'>Incorrect. The correct answer is: %.2f</font><br>%s</html>",
                correctAnswer, formula));
    }

    private boolean isAllQuestionsAnswered() {
        return answeredQuestions == 16;
    }

    private void showCompletionMessage() {
        resultLabel.setText(String.format("<html><font color='green'>Good job, you have finished this task and get %d score.</font></html>", score));
        javax.swing.Timer exitTimer = new javax.swing.Timer(3000, e -> {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
            stopTimer();
            mainInterface.updateTotalScore(score - previousScore);
            mainInterface.updateCompletedTasks();
            previousScore = score;
            frame.dispose();
            mainInterface.setVisible(true);
        });
        exitTimer.setRepeats(false);
        exitTimer.start();
    }

    // For standalone testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Sector Calculator");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(500, 600);
            frame.add(new SectorCalculation(frame, null));
            frame.setVisible(true);
        });
    }
}