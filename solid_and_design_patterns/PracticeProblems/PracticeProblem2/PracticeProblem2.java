// Create a ShapeFactory that returns a Circle or Square from a string
public class PracticeProblem2 {
    interface Shape {
        void draw();
    }

    static class Circle implements Shape {
        @Override
        public void draw() {
            System.out.println("Drawing a circle");
        }
    }

    static class Square implements Shape {
        @Override
        public void draw() {
            System.out.println("Drawing a square");
        }
    }

    static class ShapeFactory {
        public Shape createShape(String shapeName) {
            if (shapeName == null) {
                throw new IllegalArgumentException("Shape name cannot be null");
            }

            switch (shapeName.trim().toLowerCase()) {
                case "circle":
                    return new Circle();
                case "square":
                    return new Square();
                default:
                    throw new IllegalArgumentException("Unknown shape: " + shapeName);
            }
        }
    }

    public static void main(String[] args) {
        ShapeFactory factory = new ShapeFactory();
        factory.createShape("circle").draw();
        factory.createShape("square").draw();
    }
}