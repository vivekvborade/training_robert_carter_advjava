// Store country → capital in a TreeMap and print it in sorted order.
import java.util.Map;
import java.util.TreeMap;

public class PracticeProblem10 {
    public static void main(String[] args) {
        Map<String, String> countryCapitals = new TreeMap<>();
        countryCapitals.put("India", "New Delhi");
        countryCapitals.put("Japan", "Tokyo");
        countryCapitals.put("Canada", "Ottawa");
        countryCapitals.put("Brazil", "Brasilia");

        for (Map.Entry<String, String> entry : countryCapitals.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}
