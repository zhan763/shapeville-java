package shapeville;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InitialInterface extends JFrame {
    // 全局常量
    private static final int TOTAL_TASKS = 8; // KS1(2) + KS2(3) + Bonus(2)
    private int completedTasks = 0; // 完成任务数（需根据实际任务完成情况更新）
    private int totalScore = 0; // 总分数
    private boolean modifiedShapevilleCompleted = false; // 记录 ModifiedShapeville 关卡是否完成

    // 界面组件
    private JLabel titleLabel;
    private JPanel levelPanel;
    private JButton ks1Button, ks2Button;
    private JProgressBar progressBar;
    private JButton endSessionButton;
    private JLabel scoreLabel; // 显示总分数的标签

    // 存储主界面实例
    public static InitialInterface mainInterface;

    public InitialInterface() {
        mainInterface = this;
        // 初始化界面
        setTitle("Shapeville");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.WHITE);

        // 顶部标题
        titleLabel = new JLabel("Shapeville", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(33, 150, 243));
        add(titleLabel, BorderLayout.NORTH);

        // 中部关卡选择面板
        levelPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        levelPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        // KS1 关卡按钮
        ks1Button = createLevelButton("KS1", "Basic shape and angle",
                new String[]{"Task 1: Identification of Shapes", "Task 2: Identification of Angle Types"}, Color.decode("#4CAF50")); // 绿色代表基础关卡

        // KS2 关卡按钮
        ks2Button = createLevelButton("KS2", "Advanced Area and Perimeter",
                new String[]{"Task3: Area Calculation of shapes", "Task 4: Area and Circumference Calculation of Circle", "Bonus1: Compound Shape Area Calculation", "Bonus2: Sector Calculation"},
                Color.decode("#2196F3")); // 蓝色代表进阶关卡

        levelPanel.add(ks1Button);
        levelPanel.add(ks2Button);
        add(levelPanel, BorderLayout.CENTER);

        // 底部进度条与结束按钮
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 50, 50, 50));

        // 进度条
        progressBar = new JProgressBar(0, TOTAL_TASKS);
        progressBar.setValue(completedTasks);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(600, 30));
        progressBar.setBorder(BorderFactory.createTitledBorder("learning progress"));
        bottomPanel.add(progressBar);

        // 显示总分数的标签
        scoreLabel = new JLabel("TotalScore: " + totalScore);
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(scoreLabel);

        // 结束会话按钮
        endSessionButton = new JButton("End session");
        endSessionButton.setFont(new Font("Arial", Font.BOLD, 16));
        endSessionButton.setBackground(Color.RED);
        endSessionButton.setForeground(Color.WHITE);
        endSessionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showEndSessionDialog();
            }
        });
        // 为按钮添加一些间距
        endSessionButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(Box.createVerticalStrut(10));
        bottomPanel.add(endSessionButton);

        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    /**
     * 创建关卡按钮（带任务列表提示）
     */
    private JButton createLevelButton(String levelName, String description, String[] tasks, Color bgColor) {
        JButton btn = new JButton(
                "<html><center>" + levelName + "<br><small>" + description + "</small></center></html>"
        );
        btn.setPreferredSize(new Dimension(300, 120));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));

        // 点击事件：跳转到对应关卡（示例逻辑，需替换为实际任务界面）
        btn.addActionListener(e -> {
            if (levelName.equals("KS2")) {
                showKS2TaskSelection(tasks);
            } else if (levelName.equals("KS1")) {
                showKS1TaskSelection(tasks);
            }
        });

        return btn;
    }

    /**
     * 显示 KS1 任务选择面板
     */
    private void showKS1TaskSelection(String[] tasks) {
        JFrame selectionFrame = new JFrame("KS1 任务选择");
        selectionFrame.setSize(400, 300);
        selectionFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        selectionFrame.setLocationRelativeTo(this);
        selectionFrame.setLayout(new GridLayout(tasks.length, 1));

        for (String task : tasks) {
            JButton taskButton = new JButton(task);
            taskButton.addActionListener(e -> {
                selectionFrame.dispose();
                startTask(task);
            });
            selectionFrame.add(taskButton);
        }

        selectionFrame.setVisible(true);
    }

    /**
     * 显示 KS2 任务选择面板
     */
    private void showKS2TaskSelection(String[] tasks) {
        JFrame selectionFrame = new JFrame("KS2 任务选择");
        selectionFrame.setSize(400, 300);
        selectionFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        selectionFrame.setLocationRelativeTo(this);
        selectionFrame.setLayout(new GridLayout(tasks.length, 1));

        for (String task : tasks) {
            JButton taskButton = new JButton(task);
            taskButton.addActionListener(e -> {
                selectionFrame.dispose();
                startTask(task);
            });
            selectionFrame.add(taskButton);
        }

        selectionFrame.setVisible(true);
    }

    /**
     * 启动指定任务
     */
    private void startTask(String task) {
        if (task.startsWith("Task3")) {
            // 启动 Task3AreaCalculation 任务
            SwingUtilities.invokeLater(() -> {
                Task3AreaCalculation task3 = new Task3AreaCalculation();
                task3.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                        // 任务完成后更新进度
                        // 这里的更新逻辑已移到 Task3AreaCalculation 中
                    }
                });
            });
        } else if (task.startsWith("Task 4")) {
            // 启动 CircleCalculation 任务
            SwingUtilities.invokeLater(() -> {
                CircleCalculation circleCalculation = new CircleCalculation(this);
                circleCalculation.setVisible(true); // 确保窗口可见
                circleCalculation.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                        // 任务完成后更新进度，这里不再更新，由 CircleCalculation 内部判断完成后更新
                    }
                });
            });
        } else if (task.startsWith("Bonus1")) {
            // 启动新的 Bonus1 关卡（ShapevilleApp）
            SwingUtilities.invokeLater(() -> {
                ShapevilleApp.main(null);
            });
        } else if (task.startsWith("Task 1")) {
            // 启动 ShapeIdentification 任务
            SwingUtilities.invokeLater(() -> {
                ShapeIdentification shapeIdentification = new ShapeIdentification();
                shapeIdentification.setInitialInterface(this);
                shapeIdentification.getMainFrame().addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                        // 任务完成后更新进度
                        completedTasks++;
                        progressBar.setValue(completedTasks);
                    }
                });
            });
        } else if (task.startsWith("Task 2")) {
            // 启动 ModifiedShapeville 任务
            SwingUtilities.invokeLater(() -> {
                ModifiedShapeville modifiedShapeville = new ModifiedShapeville();
                modifiedShapeville.setInitialInterface(this);
                modifiedShapeville.getMainFrame().addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                        // 任务完成后更新进度，这里不再更新，由 ModifiedShapeville 内部判断完成后更新
                    }
                });
            });
        } else if (task.startsWith("Bonus2")) {
            // 启动 SectorCalculation 任务
            SwingUtilities.invokeLater(() -> {
                JFrame sectorFrame = new JFrame("Sector Calculator");
                sectorFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                sectorFrame.setSize(500, 600);
                sectorFrame.add(new SectorCalculation(sectorFrame, this));
                sectorFrame.setVisible(true);
                sectorFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                        // 任务完成后更新进度
                        // 进度更新逻辑在 SectorCalculation 中判断
                    }
                });
            });
        }
    }

    /**
     * 结束会话对话框
     */
    private void showEndSessionDialog() {
        double progressPercentage = (double) completedTasks / TOTAL_TASKS * 100;
        String message = String.format(
                "你已获得 %d 分，完成 %.1f%% 任务\n\n感谢使用 Shapeville！",
                totalScore, progressPercentage
        );

        int choice = JOptionPane.showConfirmDialog(
                this,
                message,
                "结束会话",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );

        if (choice == JOptionPane.OK_OPTION) {
            System.exit(0);
        }
    }

    /**
     * 计算总得分（示例逻辑，需根据实际得分系统修改）
     */
    private int calculateTotalScore() {
        // 假设每个任务满分3分，完成多少任务得多少分
        return completedTasks * 3;
    }

    /**
     * 更新任务完成情况
     */
    public void updateCompletedTasks() {
        if (completedTasks < TOTAL_TASKS) {
            completedTasks++;
            progressBar.setValue(completedTasks);
        }
    }

    /**
     * 更新总分数
     */
    public void updateTotalScore(int score) {
        totalScore += score;
        scoreLabel.setText("TotalScore: " + totalScore);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InitialInterface());
    }
}