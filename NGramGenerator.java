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

            HashMap<String, HashMap<String, Integer>> prefixToNGram = new HashMap<>();
            for (Map.Entry<String, Integer> entry : entryList) {
                String[] ngram = entry.getKey().split(" ");

                if(ngram.length != 2) continue;

                int count = entry.getValue();
                String prefix = ngram[0];
                // only for bigrams
                String suffix = ngram[1];

                HashMap<String, Integer> existingMap = prefixToNGram.get(prefix);
                if(existingMap == null) existingMap = new HashMap<>();

                existingMap.put(suffix, count);

                prefixToNGram.put(prefix, existingMap);
            }

            String start = tokenized.get((int) (tokenized.size() * Math.random()));
            for(int i = 0; i < Math.random() * 100; i++) {
                System.out.print(start + " ");
                start = predictNextWord(start, prefixToNGram);
            }
        } catch(IOException e) {
            System.err.println(e);
        }

        // TODO: extend prediction to multiple words rather than just one
    }

    private static String predictNextWord(String prefix, HashMap<String, HashMap<String, Integer>> probs) {
        HashMap<String, Integer> nextCounts = probs.get(prefix);
        if (nextCounts == null) {
            return " ";
        }

        int totalCounts = 0;
        for (int v : nextCounts.values()) {
            totalCounts += v;
        }

        int roll = (int) (Math.random() * totalCounts);
        int cumulative = 0;
        for (Map.Entry<String, Integer> entry : nextCounts.entrySet()) {
            cumulative += entry.getValue();
            if (roll < cumulative) {
                return entry.getKey();
            }
        }

        return " ";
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

        for(int i = 0; i <= tokens.size() - n; i++) {
            String ngram = String.join(" ", tokens.subList(i, i + n));
            int curCount = map.getOrDefault(ngram, 0) + 1;
            map.put(ngram, curCount);
        }

        return map;
    }
}