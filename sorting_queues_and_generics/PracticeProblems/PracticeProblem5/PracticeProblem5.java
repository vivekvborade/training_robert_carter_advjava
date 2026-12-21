// Create a generic class Pair<K, V> and use it with two different types.
public class PracticeProblem5 {
    public static class Pair<K, V> {
        private K key;
        private V value;

        public Pair(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public K getKey() {
            return key;
        }

        public void setKey(K key) {
            this.key = key;
        }

        public V getValue() {
            return value;
        }

        public void setValue(V value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "(" + key + ", " + value + ")";
        }
    }

    public static void main(String[] args) {
        Pair<String, Integer> nameAndAge = new Pair<>("Asha", 24);
        Pair<Integer, String> idAndName = new Pair<>(101, "Ravi");

        System.out.println(nameAndAge);
        System.out.println(idAndName);
    }
}
