// Override equals and hashCode so two Employee objects with the same id are equal
package Object_Methods_Records_and_Enums.PracticeProblem11;

public class PracticeProblem11 {
    public static void main(String[] args) {
        Employee employee1 = new Employee(101);
        Employee employee2 = new Employee(101);

        System.out.println("Are the employees equal? " + employee1.equals(employee2));
        System.out.println("First employee hash code: " + employee1.hashCode());
        System.out.println("Second employee hash code: " + employee2.hashCode());
    }

    static class Employee {
        private int id;

        public Employee(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            Employee employee = (Employee) object;
            return id == employee.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }
}
