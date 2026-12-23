package shapeville;

public class CompoundShape {
    private String name;
    private String formula;
    private double correctArea;
    private String imagePath;

    public CompoundShape(String name, String formula, double correctArea, String imagePath) {
        this.name = name;
        this.formula = formula;
        this.correctArea = correctArea;
        this.imagePath = imagePath;
    }

    public String getName() {
        return name;
    }

    public String getFormula() {
        return formula;
    }

    public double getCorrectArea() {
        return correctArea;
    }

    public String getImagePath() {
        return imagePath;
    }
}