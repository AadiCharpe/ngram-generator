import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;

import java.util.StringTokenizer;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

public class NGramGenerator {
    public static void main(String[] args) {
        try {
            BufferedReader in = new BufferedReader(new FileReader("combined_articles.txt"));

            String line;
            StringBuffer sb = new StringBuffer();
            while((line = in.readLine()) != null)
                sb.append(line);

            in.close();

            List<String> tokenized = tokenize(sb.toString());

            HashMap<String, Integer> ngrams = ngrammarize(tokenized, 2);
            List<Map.Entry<String, Integer>> entryList = new ArrayList<>(ngrams.entrySet());

            // Sort the list by values in ascending order
            entryList.sort(Map.Entry.comparingByValue());

            // Print the sorted key-value pairs
            for (Map.Entry<String, Integer> entry : entryList) {
                System.out.println(entry.getKey() + ": " + entry.getValue());
            }
        } catch(IOException e) {
            System.err.println(e);
        }
    }

    public static List<String> tokenize(String text) {
        StringTokenizer st = new StringTokenizer(text);
        ArrayList<String> sequence = new ArrayList<>();

        while(st.hasMoreTokens())
            sequence.add(st.nextToken().replaceAll("[\"\'(),.:;']+", "").toLowerCase());

        return sequence;
    }

    public static HashMap<String, Integer> ngrammarize(List<String> tokens) {
        return ngrammarize(tokens, 1);
    }

    public static HashMap<String, Integer> ngrammarize(List<String> tokens, int n) {
        HashMap<String, Integer> map = new HashMap<>();

        for(int i = 0; i < tokens.size() - n; i++) {
            String ngram = String.join(" ", tokens.subList(i, i + n));
            int curCount = map.getOrDefault(ngram, 0) + 1;
            map.put(ngram, curCount);
        }

        return map;
    }
}