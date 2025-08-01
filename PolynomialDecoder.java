import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.math.BigInteger;

public class PolynomialDecoder {

    // Convert a base-N string to decimal integer
    public static long convertToDecimal(String value, int base) {
        return new BigInteger(value, base).longValue();
    }

    public static void main(String[] args) throws IOException {
        // Step 1: Read JSON file into a String
        BufferedReader br = new BufferedReader(new FileReader("input.json"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line.trim());
        }
        br.close();
        String json = sb.toString();

        // Step 2: Extract n and k
        Pattern nkPattern = Pattern.compile("\"n\"\\s*:\\s*(\\d+),\\s*\"k\"\\s*:\\s*(\\d+)");
        Matcher nkMatcher = nkPattern.matcher(json);
        int n = 0, k = 0;
        if (nkMatcher.find()) {
            n = Integer.parseInt(nkMatcher.group(1));
            k = Integer.parseInt(nkMatcher.group(2));
        }

        // Step 3: Extract all (x, y) pairs
        Pattern pointPattern = Pattern.compile("\"(\\d+)\"\\s*:\\s*\\{\\s*\"base\"\\s*:\\s*\"(\\d+)\",\\s*\"value\"\\s*:\\s*\"([0-9a-zA-Z]+)\"");
        Matcher pointMatcher = pointPattern.matcher(json);
        TreeMap<Integer, Long> points = new TreeMap<>();

        while (pointMatcher.find()) {
            int x = Integer.parseInt(pointMatcher.group(1));
            int base = Integer.parseInt(pointMatcher.group(2));
            String value = pointMatcher.group(3);
            long y = convertToDecimal(value, base);
            points.put(x, y);
        }

        // Step 4: Pick first k points
        int[] xs = new int[k];
        long[] ys = new long[k];
        int idx = 0;
        for (Map.Entry<Integer, Long> entry : points.entrySet()) {
            if (idx >= k) break;
            xs[idx] = entry.getKey();
            ys[idx] = entry.getValue();
            idx++;
        }

        // Step 5: Apply Lagrange interpolation to find P(0)
        double secret = 0;
        for (int i = 0; i < k; i++) {
            double term = ys[i];
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    term *= (0.0 - xs[j]) / (xs[i] - xs[j]);
                }
            }
            secret += term;
        }

        // Step 6: Print the result
        System.out.printf("Secret (P(0)) = %.0f\n", secret);
    }
}
