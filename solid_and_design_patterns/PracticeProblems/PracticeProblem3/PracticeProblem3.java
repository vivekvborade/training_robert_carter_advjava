// Build a Pizza object with optional toppings using the Builder pattern
class PracticeProblem3 {
    static class Pizza {
        private final String size;
        private final boolean cheese;
        private final boolean pepperoni;
        private final boolean mushrooms;

        private Pizza(Builder builder) {
            size = builder.size;
            cheese = builder.cheese;
            pepperoni = builder.pepperoni;
            mushrooms = builder.mushrooms;
        }

        @Override
        public String toString() {
            return "Pizza{size='" + size + "', cheese=" + cheese
                    + ", pepperoni=" + pepperoni
                    + ", mushrooms=" + mushrooms + '}';
        }

        static class Builder {
            private final String size;
            private boolean cheese;
            private boolean pepperoni;
            private boolean mushrooms;

            Builder(String size) {
                if (size == null || size.trim().isEmpty()) {
                    throw new IllegalArgumentException("Pizza size cannot be blank");
                }
                this.size = size.trim();
            }

            Builder withCheese() {
                cheese = true;
                return this;
            }

            Builder withPepperoni() {
                pepperoni = true;
                return this;
            }

            Builder withMushrooms() {
                mushrooms = true;
                return this;
            }

            Pizza build() {
                return new Pizza(this);
            }
        }
    }

    public static void main(String[] args) {
        Pizza pizza = new Pizza.Builder("Medium")
                .withCheese()
                .withMushrooms()
                .build();

        System.out.println(pizza);
    }
}
