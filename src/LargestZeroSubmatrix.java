
// File: LargestZeroSubmatrix.java
// Compile: javac LargestZeroSubmatrix.java
// Run: java LargestZeroSubmatrix
import java.io.*;
import java.util.*;

public class LargestZeroSubmatrix {

    public static final class Result {
        public final int size;
        public final int topRow;
        public final int leftCol;
        public final int bottomRow;
        public final int bottomCol;
        public Result(int size, int topRow, int leftCol, int bottomRow, int bottomCol) {
            this.size = size;
            this.topRow = topRow;
            this.leftCol = leftCol;
            this.bottomRow = bottomRow;
            this.bottomCol = bottomCol;
        }
    }

    // DP algorithm: O(mn) time, O(n) extra space (rolling rows), non-recursive, arrays only
    public static Result largestZeroSquare(byte[][] B) {
        int m = B.length;
        int n = (m == 0) ? 0 : B[0].length;
        if (m == 0 || n == 0) return new Result(0, -1, -1, -1, -1);

        short[] prev = new short[n];
        short[] curr = new short[n];

        int maxSize = 0;
        int maxI = -1, maxJ = -1;

        for (int i = 0; i < m; i++) {
            // zero current row
            Arrays.fill(curr, (short)0);
            for (int j = 0; j < n; j++) {
                if (B[i][j] == 0) {
                    if (i == 0 || j == 0) {
                        curr[j] = 1;
                    } else {
                        short a = prev[j];       // up
                        short b = curr[j - 1];   // left
                        short c = prev[j - 1];   // up-left
                        short min = (short)Math.min(a, Math.min(b, c));
                        curr[j] = (short)(min + 1);
                    }
                    if (curr[j] > maxSize) {
                        maxSize = curr[j];
                        maxI = i;
                        maxJ = j;
                    }
                } else {
                    curr[j] = 0;
                }
            }
            // swap rows
            short[] tmp = prev;
            prev = curr;
            curr = tmp;
        }

        int topI = (maxSize == 0) ? -1 : (maxI - maxSize + 1);
        int leftJ = (maxSize == 0) ? -1 : (maxJ - maxSize + 1);
        return new Result(maxSize, topI, leftJ, maxI, maxJ);
    }

    // Generate random boolean matrix with Bernoulli(pZero) zeros; store as bytes (0 or 1)
    public static byte[][] generateMatrix(int rows, int cols, double pZero, Random rng) {
        byte[][] B = new byte[rows][cols];
        for (int i = 0; i < rows; i++) {
            byte[] row = B[i];
            for (int j = 0; j < cols; j++) {
                row[j] = (rng.nextDouble() < pZero) ? (byte)0 : (byte)1;
            }
        }
        return B;
    }

    // Theoretical memory in bytes: input mn + DP 4n (two short rows)
    public static long theoreticalMemoryBytes(int rows, int cols) {
        return (long)rows * (long)cols + 4L * (long)cols;
    }

    // DP memory component only (rolling rows)
    public static long dpMemoryBytes(int cols) {
        return 4L * (long)cols;
    }

    public static final class RunRecord {
        int rows, cols;
        double pZero;
        long seed;
        double runtimeMs;
        long approxMemBytes;
        long dpMemBytes;
        int size, topRow, leftCol, bottomRow, bottomCol;
        long elements;
    }

    public static RunRecord runOnce(int rows, int cols, double pZero, long seed) {
        Random rng = new Random(seed);
        byte[][] B = generateMatrix(rows, cols, pZero, rng);

        long t0 = System.nanoTime();
        Result res = largestZeroSquare(B);
        long t1 = System.nanoTime();
        double runtimeMs = (t1 - t0) / 1_000_000.0;

        RunRecord rr = new RunRecord();
        rr.rows = rows;
        rr.cols = cols;
        rr.pZero = pZero;
        rr.seed = seed;
        rr.runtimeMs = runtimeMs;
        rr.approxMemBytes = theoreticalMemoryBytes(rows, cols);
        rr.dpMemBytes = dpMemoryBytes(cols);
        rr.size = res.size;
        rr.topRow = res.topRow;
        rr.leftCol = res.leftCol;
        rr.bottomRow = res.bottomRow;
        rr.bottomCol = res.bottomCol;
        rr.elements = (long)rows * (long)cols;
        return rr;
    }

    public static void writeCsv(String filename, List<RunRecord> runs) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("rows,cols,zero_prob,seed,runtime_ms,approx_memory_bytes,dp_memory_bytes,max_square_size,top_left_row,top_left_col,bottom_right_row,bottom_right_col,elements");
            for (RunRecord r : runs) {
                pw.printf(Locale.US,
                    "%d,%d,%.4f,%d,%.6f,%d,%d,%d,%d,%d,%d,%d,%d%n",
                    r.rows, r.cols, r.pZero, r.seed, r.runtimeMs, r.approxMemBytes, r.dpMemBytes,
                    r.size, r.topRow, r.leftCol, r.bottomRow, r.bottomCol, r.elements
                );
            }
        }
    }

    public static void main(String[] args) throws Exception {
        // Required dataset sizes
        int[][] sizes = new int[][] {
            {10, 10},
            {10, 100},
            {10, 1000},
            {100, 1000},
            {1000, 1000}
        };
        double pZero = 0.5;
        long baseSeed = 42L;

        List<RunRecord> runs = new ArrayList<>();
        for (int i = 0; i < sizes.length; i++) {
            int r = sizes[i][0], c = sizes[i][1];
            long seed = baseSeed + i;
            runs.add(runOnce(r, c, pZero, seed));
        }

        writeCsv("results/problem2-results.csv", runs);

        // Print a small summary to console
        for (RunRecord rr : runs) {
            System.out.printf(
                Locale.US,
                "Matrix %dx%d, pZero=%.2f: runtime=%.3f ms, approxMem=%d B, maxSquare=%d at (%d,%d)..(%d,%d)%n",
                rr.rows, rr.cols, rr.pZero, rr.runtimeMs, rr.approxMemBytes, rr.size,
                rr.topRow, rr.leftCol, rr.bottomRow, rr.bottomCol
            );
        }
    }
}