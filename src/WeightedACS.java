import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Weighted approximate common substring (Problem 1).
 * - No recursion
 * - Arrays only
 * - DP solution + optimal solution extraction
 * - Experiment harness for Scenario 1 and Scenario 2
 *
 * How scoring works:
 * For two strings S and T, we evaluate aligned, same length contiguous substrings.
 * For each aligned position k:
 *   + weight(letter) if S[i+k] == T[j+k]
 *   - delta          if S[i+k] != T[j+k]
 * We maximize total score over all i, j, and length L >= 1.
 *
 * DP approach:
 * On each diagonal (i - j is constant), compute the maximum subarray with per position value:
 *   v = weight(S[i]) if S[i] == T[j], else v = -delta.
 * This is Kadane on diagonals: dpEnd = v + max(0, dpPrev), tracking start/end to extract optimal segment.
 */
public class WeightedACS {

    // Result container for the best substring alignment
    public static final class Result {
        public final int startS;   // start index in S (0-based, inclusive)
        public final int startT;   // start index in T (0-based, inclusive)
        public final int length;   // length of the substring
        public final double score; // total score
        public final String subS;  // substring from S
        public final String subT;  // substring from T
        public final int matches;
        public final int mismatches;

        public Result(int startS, int startT, int length, double score, String subS, String subT, int matches, int mismatches) {
            this.startS = startS;
            this.startT = startT;
            this.length = length;
            this.score = score;
            this.subS = subS;
            this.subT = subT;
            this.matches = matches;
            this.mismatches = mismatches;
        }

        @Override
        public String toString() {
            return "Result{" +
                    "startS=" + startS +
                    ", startT=" + startT +
                    ", length=" + length +
                    ", score=" + score +
                    ", matches=" + matches +
                    ", mismatches=" + mismatches +
                    ", subS='" + subS + '\'' +
                    ", subT='" + subT + '\'' +
                    '}';
        }
    }

    // Map uppercase A-Z to 0..25; returns -1 if not A-Z
    private static int idx(char c) {
        if (c >= 'A' && c <= 'Z') return c - 'A';
        return -1;
    }

    // Sanitize to uppercase and keep only A-Z; replace non A-Z with 'A' (weight will apply)
    private static char[] sanitizeToAZ(String s) {
        char[] out = new char[s.length()];
        int k = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = Character.toUpperCase(s.charAt(i));
            if (c >= 'A' && c <= 'Z') {
                out[k++] = c;
            }
        }
        return Arrays.copyOf(out, k);
    }

    // Uniform weight wl = 1 for A..Z
    public static double[] uniformWeights() {
        double[] w = new double[26];
        Arrays.fill(w, 1.0);
        return w;
    }

    // English letter frequency percentages for A..Z (classic estimates)
    private static final double[] EN_FREQ = {
            8.167, 1.492, 2.782, 4.253, 12.702, 2.228, 2.015,
            6.094, 6.966, 0.153, 0.772, 4.025, 2.406, 6.749,
            7.507, 1.929, 0.095, 5.987, 6.327, 9.056,
            2.758, 0.978, 2.360, 0.150, 1.974, 0.074
    };

    // Create weights proportional to English frequency, linearly scaled to [minW, maxW] (default [1,10])
    public static double[] englishWeights(double minW, double maxW) {
        double fmin = Double.POSITIVE_INFINITY, fmax = Double.NEGATIVE_INFINITY;
        for (double f : EN_FREQ) {
            fmin = Math.min(fmin, f);
            fmax = Math.max(fmax, f);
        }
        double[] w = new double[26];
        for (int i = 0; i < 26; i++) {
            double norm = (EN_FREQ[i] - fmin) / (fmax - fmin); // in [0,1]
            w[i] = minW + norm * (maxW - minW);
        }
        return w;
    }

    // Compute best weighted approximate common substring via DP on diagonals
    public static Result bestApproximateCommonSubstring(String Sraw, String Traw, double[] weights, double delta) {
        char[] S = sanitizeToAZ(Sraw);
        char[] T = sanitizeToAZ(Traw);
        int n = S.length, m = T.length;

        double bestScore = -Double.MAX_VALUE;
        int bestStartI = -1, bestStartJ = -1, bestEndI = -1, bestEndJ = -1;
        int bestMatches = 0, bestMismatches = 0;

        // Iterate over diagonals d = i - j
        for (int d = -(m - 1); d <= (n - 1); d++) {
            int iStart = Math.max(0, d);
            int jStart = iStart - d; // so that i - j = d
            int len = Math.min(n - iStart, m - jStart);

            double currSum = 0.0;
            int currStartI = -1, currStartJ = -1;
            int segMatches = 0, segMismatches = 0; // counts for current running segment

            for (int k = 0; k < len; k++) {
                int i = iStart + k;
                int j = jStart + k;

                double v;
                boolean match = (S[i] == T[j]);
                if (match) {
                    v = weights[idx(S[i])];
                } else {
                    v = -delta;
                }

                double nextSum = currSum + v;

                // Start new segment if adding v to previous doesn't help (Kadane restart)
                if (currSum <= 0) {
                    currSum = v;
                    currStartI = i;
                    currStartJ = j;
                    segMatches = match ? 1 : 0;
                    segMismatches = match ? 0 : 1;
                } else {
                    currSum = nextSum;
                    if (match) segMatches++; else segMismatches++;
                }

                // Update best if improved
                if (currSum > bestScore) {
                    bestScore = currSum;
                    bestStartI = currStartI;
                    bestStartJ = currStartJ;
                    bestEndI = i;
                    bestEndJ = j;
                    bestMatches = segMatches;
                    bestMismatches = segMismatches;
                }
            }
        }

        if (bestStartI < 0) {
            // No valid substring found (e.g., empty strings), return empty result
            return new Result(0, 0, 0, 0.0, "", "", 0, 0);
        }

        int length = bestEndI - bestStartI + 1;
        String subS = new String(Arrays.copyOfRange(sanitizeToAZ(Sraw), bestStartI, bestEndI + 1));
        String subT = new String(Arrays.copyOfRange(sanitizeToAZ(Traw), bestStartJ, bestEndJ + 1));

        return new Result(bestStartI, bestStartJ, length, bestScore, subS, subT, bestMatches, bestMismatches);
    }

    // Generate synthetic data with a planted substring and controlled mismatch rate
    public static String[] generateSyntheticPair(int lenS, int lenT, int plantedLen, double mismatchRate,
                                                 Random rnd, double[] letterDist) {
        // letterDist is a probability mass over A..Z (26 entries, sum ~ 1). If null, use uniform.
        double[] dist = (letterDist == null) ? uniformDist26() : letterDist;

        char[] S = new char[lenS];
        char[] T = new char[lenT];
        for (int i = 0; i < lenS; i++) S[i] = sampleAZ(rnd, dist);
        for (int j = 0; j < lenT; j++) T[j] = sampleAZ(rnd, dist);

        // Plant a common substring
        int sPos = rnd.nextInt(Math.max(1, lenS - plantedLen + 1));
        int tPos = rnd.nextInt(Math.max(1, lenT - plantedLen + 1));
        char[] planted = new char[plantedLen];
        for (int k = 0; k < plantedLen; k++) planted[k] = sampleAZ(rnd, dist);

        // Copy with mismatches
        for (int k = 0; k < plantedLen; k++) {
            S[sPos + k] = planted[k];
            char ch = planted[k];
            if (rnd.nextDouble() < mismatchRate) {
                // force mismatch: choose a different letter
                do {
                    ch = sampleAZ(rnd, dist);
                } while (ch == planted[k]);
            }
            T[tPos + k] = ch;
        }

        return new String[]{new String(S), new String(T)};
    }

    // Uniform distribution A..Z
    private static double[] uniformDist26() {
        double[] p = new double[26];
        Arrays.fill(p, 1.0 / 26.0);
        return p;
    }

    // Probability mass proportional to EN_FREQ, normalized
    public static double[] englishProbMass() {
        double sum = 0.0;
        for (double f : EN_FREQ) sum += f;
        double[] p = new double[26];
        for (int i = 0; i < 26; i++) p[i] = EN_FREQ[i] / sum;
        return p;
    }

    private static char sampleAZ(Random rnd, double[] p) {
        double u = rnd.nextDouble();
        double acc = 0.0;
        for (int i = 0; i < 26; i++) {
            acc += p[i];
            if (u <= acc) return (char) ('A' + i);
        }
        return 'Z'; // fallback
    }

    // Run Scenario 1 experiments: wl = 1, delta = 10
    public static void runScenario1Experiments(PrintStream out, int[] sizes, int plantedLen,
                                               double mismatchRate, long seed) {
        Random rnd = new Random(seed);
        double[] weights = uniformWeights();
        double delta = 10.0;

        out.println("# Scenario 1 (w_l = 1 for all letters, δ = 10)");
        out.println("| len(S) | len(T) | plantedLen | mismatchRate | bestScore | length | matches | mismatches | startS | startT |");
        out.println("|--------|--------|------------|--------------|-----------|--------|---------|------------|--------|--------|");

        for (int lenS : sizes) {
            for (int lenT : sizes) {
                String[] pair = generateSyntheticPair(lenS, lenT, plantedLen, mismatchRate, rnd, null);
                long t0 = System.nanoTime();
                Result r = bestApproximateCommonSubstring(pair[0], pair[1], weights, delta);
                long t1 = System.nanoTime();
                out.printf(Locale.US,
                        "| %d | %d | %d | %.3f | %.3f | %d | %d | %d | %d | %d |\n",
                        lenS, lenT, plantedLen, mismatchRate, r.score, r.length, r.matches, r.mismatches, r.startS, r.startT);
                out.printf("  Time: %.3f ms\n", (t1 - t0) / 1_000_000.0);
            }
        }
        out.println();
    }

    // Run Scenario 2 experiments:
    // weights proportional to English letter frequency, scaled to [1,10],
    // δ takes 10 values evenly spaced between min and max weights (inclusive)
    public static void runScenario2Experiments(PrintStream out, int[] sizes, int plantedLen,
                                               double mismatchRate, long seed) {
        Random rnd = new Random(seed);
        double[] weights = englishWeights(1.0, 10.0);
        double minW = 1.0, maxW = 10.0;

        // 10 evenly spaced deltas between 1 and 10 inclusive
        double[] deltas = new double[10];
        for (int i = 0; i < 10; i++) {
            deltas[i] = minW + i * (maxW - minW) / 9.0; // includes 1.0 and 10.0
        }

        out.println("# Scenario 2 (w_l ∝ English letter frequency, scaled to [1,10])");
        out.println("| len(S) | len(T) | plantedLen | mismatchRate | delta | bestScore | length | matches | mismatches | startS | startT |");
        out.println("|--------|--------|------------|--------------|-------|-----------|--------|---------|------------|--------|--------|");

        // Use English letter distribution to generate strings
        double[] englishP = englishProbMass();

        for (double delta : deltas) {
            for (int lenS : sizes) {
                for (int lenT : sizes) {
                    String[] pair = generateSyntheticPair(lenS, lenT, plantedLen, mismatchRate, rnd, englishP);
                    long t0 = System.nanoTime();
                    Result r = bestApproximateCommonSubstring(pair[0], pair[1], weights, delta);
                    long t1 = System.nanoTime();
                    out.printf(Locale.US,
                            "| %d | %d | %d | %.3f | %.3f | %.3f | %d | %d | %d | %d | %d |\n",
                            lenS, lenT, plantedLen, mismatchRate, delta, r.score, r.length, r.matches, r.mismatches, r.startS, r.startT);
                    out.printf("  Time: %.3f ms\n", (t1 - t0) / 1_000_000.0);
                }
            }
        }
        out.println();
    }

    // Example from prompt to verify calculation style
    public static void verifyPromptExample(PrintStream out, double[] weights, double delta) {
        String s1 = "ABCAABCAA";
        String s2 = "ABBCAAC CBBBBBB".replace(" ", ""); // remove accidental space in prompt
        Result r = bestApproximateCommonSubstring(s1, s2, weights, delta);
        out.println("# Example verification");
        out.println("S1: " + s1);
        out.println("S2: " + s2);
        out.println("Result: " + r);
        out.println();
    }

    // Write an experiments summary Markdown
    public static void writeExperimentsMarkdown(String filename) throws IOException {
        try (PrintStream out = new PrintStream(new FileOutputStream(filename), true, StandardCharsets.UTF_8)) {
            int[] sizes = {100, 200};  // small sizes for quick local runs; feel free to increase
            int plantedLen = 30;
            double mismatchRate = 0.15;
            long seed = 42L;

            runScenario1Experiments(out, sizes, plantedLen, mismatchRate, seed);
            runScenario2Experiments(out, sizes, plantedLen, mismatchRate, seed);
        }
    }

    public static void main(String[] args) throws Exception {
 
        // Default behavior: run both scenarios and write problem1-experiments_output.md
        // CLI options:
        //   --scenario1
        //   --scenario2
        //   --custom S T delta weightsMode
        // weightsMode: "uniform" or "english"
        if (args.length == 0) {
            writeExperimentsMarkdown("results/problem1-experiments_output.md");
            System.out.println("Wrote problem1-experiments_output.md with Scenario 1 and Scenario 2 runs.");
            return;
        }

        if (args[0].equalsIgnoreCase("--scenario1")) {
            try (PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8)) {
                runScenario1Experiments(out, new int[]{100, 200}, 30, 0.15, 42L);
            }
            return;
        }

        if (args[0].equalsIgnoreCase("--scenario2")) {
            try (PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8)) {
                runScenario2Experiments(out, new int[]{100, 200}, 30, 0.15, 42L);
            }
            return;
        }

        if (args[0].equalsIgnoreCase("--custom")) {
            if (args.length < 5) {
                System.out.println("Usage: --custom \"STRING_S\" \"STRING_T\" delta weightsMode");
                System.out.println("weightsMode: uniform | english");
                return;
            }
            String S = args[1];
            String T = args[2];
            double delta = Double.parseDouble(args[3]);
            String wm = args[4];
            double[] w = wm.equalsIgnoreCase("english") ? englishWeights(1.0, 10.0) : uniformWeights();

            Result r = bestApproximateCommonSubstring(S, T, w, delta);
            System.out.println(r);
            return;
        }

        System.out.println("Unknown option. Try no args, --scenario1, --scenario2, or --custom.");
    }
}
