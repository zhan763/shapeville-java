package shapeville;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import java.util.List;

public class CompoundShapeQuizPanel extends JPanel {
    private List<CompoundShape> shapeList;
    private JLabel imageLabel;
    private JTextField answerField;
    private JLabel resultLabel;
    private Timer countdownTimer;
    private int countdownSeconds = 300;
    private JComboBox<String> shapeSelector;
    private JButton submitButton;
    private JButton homeButton; // 添加“Home”按钮
    private int[] wrongAttempts; // 每个形状的错误尝试次数
    private int totalScore; // 记录总得分
    private JLabel scoreLabel; // 用于显示得分的标签
    private int completedShapes = 0; // 记录已完成的形状数量

    public CompoundShapeQuizPanel(List<CompoundShape> shapeList) {
        this.shapeList = shapeList;
        this.wrongAttempts = new int[shapeList.size()]; // 初始化错误计数器
        this.totalScore = 0; // 初始化总得分
        setLayout(new BorderLayout());

        // 图片显示区域，使用居中放大策略
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new GridBagLayout());
        imageLabel = new JLabel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        imagePanel.add(imageLabel, gbc);
        add(imagePanel, BorderLayout.CENTER);

        // 底部控制面板
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout());

        // 形状选择下拉框
        String[] shapeNames = new String[shapeList.size()];
        for (int i = 0; i < shapeList.size(); i++) {
            shapeNames[i] = shapeList.get(i).getName();
        }
        shapeSelector = new JComboBox<>(shapeNames);
        shapeSelector.addActionListener(e -> loadSelectedShape());
        controlPanel.add(shapeSelector);

        // 答案输入框
        answerField = new JTextField(10);
        controlPanel.add(answerField);

        // 提交按钮
        submitButton = new JButton("Submit");
        submitButton.addActionListener(e -> checkAnswer());
        controlPanel.add(submitButton);

        // 新增：添加显示得分的标签
        scoreLabel = new JLabel("Total Score: 0");
        controlPanel.add(scoreLabel);

        // 添加“Home”按钮
        homeButton = new JButton("Home");
        homeButton.addActionListener(e -> goBackToHome());
        controlPanel.add(homeButton);

        add(controlPanel, BorderLayout.SOUTH);

        // 结果显示区域
        resultLabel = new JLabel("");
        add(resultLabel, BorderLayout.NORTH);

        // 加载第一个形状
        loadSelectedShape();
    }

    private void loadSelectedShape() {
        int selectedIndex = shapeSelector.getSelectedIndex();
        CompoundShape shape = shapeList.get(selectedIndex);

        ImageIcon icon = loadImageFromClasspath(shape.getImagePath());
        if (icon != null) {
            // 放大图片
            Image image = icon.getImage();
            Image scaledImage = image.getScaledInstance(-1, 200, Image.SCALE_SMOOTH);
            icon = new ImageIcon(scaledImage);
            imageLabel.setIcon(icon);
        } else {
            JOptionPane.showMessageDialog(this, "Image file not found: " + shape.getImagePath());
            imageLabel.setIcon(null);
        }

        // 根据错误次数显示不同信息
        if (wrongAttempts[selectedIndex] >= 3) {
            resultLabel.setText("Shape: " + shape.getName() +
                    " | Formula: " + shape.getFormula() +
                    " | Correct Answer: " + shape.getCorrectArea());
            submitButton.setEnabled(false);
        } else {
            resultLabel.setText("Shape: " + shape.getName() +
                    " | Formula: ??? | Attempts left: " + (3 - wrongAttempts[selectedIndex]));
            submitButton.setEnabled(true);
        }

        startCountdownTimer();
    }

    private ImageIcon loadImageFromClasspath(String path) {
        ClassLoader classLoader = getClass().getClassLoader();
        URL imageUrl = classLoader.getResource(path);
        if (imageUrl != null) {
            return new ImageIcon(imageUrl);
        } else {
            System.err.println("Classpath resource not found: " + path);
            return null;
        }
    }

    private void startCountdownTimer() {
        countdownSeconds = 300;
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        countdownTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (countdownSeconds > 0) {
                    resultLabel.setText("Shape: " + getCurrentShapeName() + " | Formula: ??? | Attempts left: " + getRemainingAttempts() + " | Time remaining: " + countdownSeconds + "s");
                    countdownSeconds--;
                } else {
                    countdownTimer.stop();
                    handleTimeout();
                }
            }
        });
        countdownTimer.start();
    }

    private String getCurrentShapeName() {
        int selectedIndex = shapeSelector.getSelectedIndex();
        if (selectedIndex < shapeList.size()) {
            return shapeList.get(selectedIndex).getName();
        }
        return "";
    }

    private int getRemainingAttempts() {
        int selectedIndex = shapeSelector.getSelectedIndex();
        if (selectedIndex < shapeList.size()) {
            return 3 - wrongAttempts[selectedIndex];
        }
        return 0;
    }

    private void handleTimeout() {
        int selectedIndex = shapeSelector.getSelectedIndex();
        wrongAttempts[selectedIndex]++;
        if (wrongAttempts[selectedIndex] >= 3) {
            loadSelectedShape(); // 显示正确答案
            checkIfAllShapesCompleted(); // 检查是否所有形状都已完成
        } else {
            resultLabel.setText("Incorrect. Attempts left: " + (3 - wrongAttempts[selectedIndex]));
            startCountdownTimer(); // 继续倒计时
        }
    }

    private void checkAnswer() {
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        int selectedIndex = shapeSelector.getSelectedIndex();
        CompoundShape shape = shapeList.get(selectedIndex);
        try {
            double userAnswer = Double.parseDouble(answerField.getText());
            if (Math.abs(userAnswer - shape.getCorrectArea()) < 0.0001) {
                int attempts = wrongAttempts[selectedIndex] + 1; // 计算包括这次正确尝试的总尝试次数
                int points = getPointsForAttempt(attempts); // 根据尝试次数获取得分
                totalScore += points; // 更新总得分
                scoreLabel.setText("Total Score: " + totalScore); // 更新得分显示
                resultLabel.setText("Correct! " + getFeedbackMessage(attempts)); // 显示评语
                submitButton.setEnabled(false);
                completedShapes++; // 增加已完成的形状数量
                checkIfAllShapesCompleted(); // 检查是否所有形状都已完成
            } else {
                wrongAttempts[selectedIndex]++;
                if (wrongAttempts[selectedIndex] >= 3) {
                    resultLabel.setText("Incorrect. Correct formula: " + shape.getFormula() +
                            ", Answer: " + shape.getCorrectArea());
                    submitButton.setEnabled(false);
                    completedShapes++; // 增加已完成的形状数量
                    checkIfAllShapesCompleted(); // 检查是否所有形状都已完成
                } else {
                    resultLabel.setText("Incorrect. Attempts left: " + (3 - wrongAttempts[selectedIndex]));
                    startCountdownTimer(); // 继续倒计时
                }
            }
        } catch (NumberFormatException e) {
            resultLabel.setText("Please enter a valid number.");
        }
    }

    private int getPointsForAttempt(int attempts) {
        // 根据尝试次数按照高级关卡规则返回得分
        switch (attempts) {
            case 1:
                return 6;
            case 2:
                return 4;
            case 3:
                return 2;
            default:
                return 0;
        }
    }

    private String getFeedbackMessage(int attempts) {
        // 根据尝试次数返回相应评语
        switch (attempts) {
            case 1:
                return "Great job!";
            case 2:
                return "Good work!";
            case 3:
                return "Well done for getting it right!";
            default:
                return "";
        }
    }

    private void checkIfAllShapesCompleted() {
        if (completedShapes == shapeList.size()) {
            // 显示完成信息
            JOptionPane.showMessageDialog(this, "Well done! You have completed all the tasks and earned " + totalScore + " points.");
            // 更新主界面的总分数和任务进度
            if (InitialInterface.mainInterface != null) {
                InitialInterface.mainInterface.updateTotalScore(totalScore);
                InitialInterface.mainInterface.updateCompletedTasks();
            }
            goBackToHome();
        }
    }

    private void goBackToHome() {
        // 获取当前窗口并关闭
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
        // 回到主页面
        if (InitialInterface.mainInterface != null) {
            InitialInterface.mainInterface.setVisible(true);
        } else {
            SwingUtilities.invokeLater(() -> new InitialInterface());
        }
    }
}