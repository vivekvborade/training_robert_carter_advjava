// Group a list of words by their length using groupingBy.
package stream_API_and_date_time.PracticeProblems.PracticeProblem4;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PracticeProblem4 {
    public static void main(String[] args) {
        List<String> words = Arrays.asList("cat", "dog", "bird", "fish", "ant");

        Map<Integer, List<String>> wordsByLength = words.stream()
                .collect(Collectors.groupingBy(word -> word.length()));

        System.out.println(wordsByLength);
    }
}
