package shapeville;

// ShapevilleApp.java
import javax.swing.*;
import java.util.Arrays;
import java.util.List;

public class ShapevilleApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Shapeville - Compound Shape Area");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            List<CompoundShape> shapes = Arrays.asList(
                    new CompoundShape("Shape 1", "Area = 14×14 + 0.5×5×13.07", 228.7, "images/shape1.png"),
                    new CompoundShape("Shape 2", "Area = 11×11 + 10×21", 331.0, "images/shape2.png"),
                    new CompoundShape("Shape 3", "Area = 18×19 + 16×16", 598.0, "images/shape3.png"),
                    new CompoundShape("Shape 4", "Area = 12×12 + 24×6", 288.0, "images/shape4.png"),
                    new CompoundShape("Shape 5", "Area = (4+2)/2 × 4", 12.0, "images/shape5.png"),
                    new CompoundShape("Shape 6", "Area = (9+14)/2 × 11", 126.5, "images/shape6.png"),
                    new CompoundShape("Shape 7", "Area = 14×12 + 0.5×16×12", 264.0, "images/shape7.png"),
                    new CompoundShape("Shape 8", "Area = 60×36 + 36×36", 3456.0, "images/shape8.png"),
                    new CompoundShape("Shape 9", "Area = 10×11 + 8×8", 174.0, "images/shape9.png")
            );

            CompoundShapeQuizPanel panel = new CompoundShapeQuizPanel(shapes);
            frame.add(panel);
            frame.setSize(1000, 800);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}