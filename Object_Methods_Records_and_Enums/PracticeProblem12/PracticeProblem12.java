// Create an immutable Point class with x and y
package Object_Methods_Records_and_Enums.PracticeProblem12;

public class PracticeProblem12 {
    
    // Immutable Point class - once created, its values cannot be changed
    static class Point {
        private final double x;  // final means the value cannot be changed after initialization
        private final double y;
        
        // Constructor to create a new Point with x and y coordinates
        public Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
        
        // Getter for x coordinate (read-only)
        public double getX() {
            return x;
        }
        
        // Getter for y coordinate (read-only)
        public double getY() {
            return y;
        }
        
        // Calculate distance from this point to another point
        public double distanceTo(Point other) {
            double dx = this.x - other.x;
            double dy = this.y - other.y;
            return Math.sqrt(dx * dx + dy * dy);
        }
        
        // String representation of the Point
        @Override
        public String toString() {
            return "Point(" + x + ", " + y + ")";
        }
    }
    
    // Main method to demonstrate the immutable Point class
    public static void main(String[] args) {
        // Create two points
        Point p1 = new Point(0, 0);
        Point p2 = new Point(3, 4);
        
        // Print the points
        System.out.println("Point 1: " + p1);
        System.out.println("Point 2: " + p2);
        
        // Get coordinates
        System.out.println("P1 coordinates: (" + p1.getX() + ", " + p1.getY() + ")");
        
        // Calculate distance
        double distance = p1.distanceTo(p2);
        System.out.println("Distance between P1 and P2: " + distance);
    }
}
