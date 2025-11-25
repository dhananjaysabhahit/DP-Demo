# Introduction

# Problem 2: largest zero sub-matrix (50 points)

Given an m×n boolean matrix B, find its largest square sub matrix (k×k matrix) whose elements are all zeros. Notice that the matrix is boolean (the non zero value does not matter so you can set to 1). Hint: use at most a byte to store a value to avoid excessive memory usage.

For the running time experiments, simulate 5 increasingly larger datasets by creating the following number of points selected at random: 10 × 10 matrix, 10 × 100 matrix, 10 × 1000 matrix, 100 × 1000 matrix, and 1000 × 1000 matrix. Run your algorithm on each matrix, and graph the running time and memory usage.

## DP design: optimization function, Bellman–Ford equations, correctness, and optimal extraction

- Optimization function: Let f(B) return the size k of the largest k×k sub-matrix of zeros in B. Equivalently, maximize k subject to the constraint “there exists a k×k all zero square”.
- State and recurrence (Bellman optimality / Bellman Ford style equation):
  - For each cell (i, j), define DP[i][j] = the size of the largest all zero square whose bottom right corner is at (i, j).
  - Base: if B[i][j] ≠ 0 then DP[i][j] = 0. If B[i][j] = 0 and at least one of i = 0 or j = 0 then DP[i][j] = 1.
  - Recurrence for interior cells:
    DP[i][j] = 0, if B[i][j] = 1
    DP[i][j] = 1 + min(DP[i−1][j], DP[i][j−1], DP[i−1][j−1]), if B[i][j] = 0
  - This recurrence enforces that a larger square at (i, j) can be formed only if all three adjacent squares (up, left, and up left) support it.
- Correctness justification:
  - Monotonic substructure: Any k×k all‑zero square ending at (i, j) contains three overlapping (k−1)×(k−1) all‑zero squares ending at (i−1, j), (i, j−1), (i−1, j−1). Thus the maximum feasible k equals 1 plus the minimum of those three sizes when B[i][j] = 0.
  - Induction on scan order: Scanning row by row, column by column ensures that the needed DP values are already computed when computing DP[i][j]. Base cases are correct by definition; the inductive step follows directly from the recurrence and the requirement that all k×k cells be zero.
- Optimal solution extraction:
  - Keep track of the maximal value k* observed in DP and the coordinates (i*, j*) where it occurs.
  - The top left corner of the optimal square is (i* − k* + 1, j* − k* + 1), and the bottom-right is (i*, j*).

  ### Edge cases handled
- All ones matrix → max_square_size = 0 (no zero square).
- All zeros matrix → max_square_size = min(m, n) (entire matrix or largest possible square).
- Single row or column (m=1 or n=1) handled by base cases.
- 1×1 matrix returns 1 if zero, else 0.
- Boundary cells (i=0 or j=0) correctly yield DP[i][j]=1 when B[i][j]=0.

## Time and space requirements (with justification)

- Let m = number of rows, n = number of columns.
- Time: O(mn). Each DP cell is computed in constant time (three min operations and a few assignments), and we scan all m×n cells once.
- Space:
  - Input matrix B as bytes: m×n bytes by design (≤1 byte per element).
  - DP can be stored with two 1D arrays of length n using shorts (2 bytes each) for rolling rows: 2n×2 bytes = 4n bytes.
  - Total working space ≈ mn bytes (input) + 4n bytes (DP) + O(1) scalars.
  - If full 2D DP were used, space would be 2mn bytes, but the rolling array approach reduces it to O(n).

## Implementation (Java, non-recursive, arrays) and optimal extraction

- Implementation choices:
  - B stored as byte[][], values 0 (zero) or 1 (non zero).
  - DP stored as short[] prev and short[] curr with row swapping.
  - Random synthetic data generation with specified dimensions and zero probability.
  - Runtime measurement: System.nanoTime() (converted to ms).
  - Memory measurement:
    - Theoretical memory = mn + 4n bytes (input bytes + two short[n] rolling arrays).
    - DP memory = 4n bytes.
    - JVM memory (optional) = Runtime.totalMemory() − Runtime.freeMemory() (includes JVM overhead; reported only for reference).
- Outputs:
  - Largest square size and coordinates.
  - CSV with rows, cols, zero probability, seed, runtime, theoretical memory, DP memory, coordinates.
  - The report and graphs per instructions.

## Experiments and graphs

- Datasets: 10×10, 10×100, 10×1000, 100×1000, 1000×1000.
- Generation: independent Bernoulli(0.5) zeros (i.e., each entry 0 with probability 0.5, else 1). Seeded PRNG for reproducibility.
- Metrics: runtime in milliseconds, theoretical memory in bytes (mn + 4n), DP memory (4n), largest square size, coordinates.

### Reproducibility
- Seeds: 42 (10×10), 43 (10×100), 44 (10×1000), 45 (100×1000), 46 (1000×1000).
- Zero probability: 0.5 for all datasets.
- To reproduce: compile and run LargestZeroSubMatrix.java with the above sizes and seeds; the CSV columns are:
  rows, cols, zero_prob, seed, runtime_ms, approx_memory_bytes, dp_memory_bytes,
  max_square_size, top_left_row, top_left_col, bottom_right_row, bottom_right_col, elements.
- Graphs are generated from the CSV and saved as runtime_vs_size.png and memory_vs_size.png.

### Runtime graph
![Runtime vs Matrix Size](/src/results/runtime_vs_size.png)

### Memory graph
![Memory vs Matrix Size](/src/results/memory_vs_size.png)

### Discussion of observed behavior
- Runtime scales linearly with the number of elements (O(mn)). Example: 10×10 (100 elems) → 0.040 ms, 1000×1000 (1M elems) → 12.649 ms. On log–log axes, runtime vs elements is approximately a straight line with slope ≈1.
- Theoretical memory grows as mn + 4n bytes. For large matrices, mn dominates; the rolling DP term 4n is <1% at n=1000 (4,000 bytes vs 1,000,000 input bytes).
- DP space is O(n) due to rolling rows; a full 2D DP would be 2mn bytes, so the rolling approach saves ~99.6% of DP memory at n=1000.
- With Bernoulli(0.5) zeros, the largest zero square is typically small (here 2–4). Probability of a k×k all-zero block is ≈(0.5)^{k^2}, so large clean squares are rare at p=0.
- Efficiency: processes 1M elements in ~12.6 ms; per-element time ≈12.6 ns on a modern CPU.
