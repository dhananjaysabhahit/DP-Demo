# Introduction

## Problem 1: Weighted approximate common substring

### Design the DP algorithm: optimization function, Bellman Ford equations, correctness justification, and optimal solution extraction

Problem statement:
Given two input strings S and T, not necessarily the same length, over A–Z, determine the best (largest score) common sub string. A sub string is a contiguous sequence of characters within a string, and the score that determines the best sub string is defined as:
- add w_l for each matched character l in the sequence (e.g., w_A for matching letter A),
- subtract δ for each mismatch (no gaps allowed; both substrings must have the same length).

Optimization objective:
Maximize
Score(i, j, L) = Σ_{k=0}^{L-1} [ S[i+k] == T[j+k] ? w_{S[i+k]} : (−δ) ],
over all starts i in S, j in T, and lengths L ≥ 1.

Indexing convention:
We use 0-based indexing internally (first character index 0).
The assignment example uses 1-based indexing. Positions 3 in S and 4 in T correspond to 0-based positions 2 in S and 3 in T.

Dynamic Programming formulation (Kadane on diagonals):
Let v(i, j) = (S[i] == T[j]) ? w_{S[i]} : (−δ).
Define F(i, j) = maximum score of any aligned common substring that ends at (i, j).
Bellman equation along the diagonal (i−1, j−1) → (i, j):
F(i, j) = max{ v(i, j), v(i, j) + F(i−1, j−1) }.

Intuition:
- If extending the best segment ending at (i−1, j−1) increases the score (i.e., F(i−1, j−1) > 0), we extend.
- Otherwise we restart a new segment at (i, j) with score v(i, j).

Because no gaps are allowed, dependencies are restricted to diagonally previous cells. The global optimum is the maximum F(i, j) over all i and j.

Correctness justification:
- Optimal substructure: Any optimal segment ending at (i, j) is either (i, j) alone or an extension of the optimal segment ending at (i−1, j−1). This follows from contiguity and equal length alignment (no gaps).
- Greedy choice embedded in DP: The restart condition (only extend if F(i−1, j−1) > 0) is exactly the maximal subarray theorem (Kadane), ensuring each diagonal’s best contiguous segment is found.
- Over all diagonals, taking the maximum of F(i, j) yields the globally best aligned substrings because each diagonal corresponds to a fixed offset alignment (i − j = constant), and any valid contiguous alignment resides entirely on one diagonal.

Optimal solution extraction:
Track, for each diagonal scan:
- current running sum currSum,
- current segment’s start positions (currStartI, currStartJ),
- matches and mismatches within the current segment.
On each position (i, j):
- compute v(i, j),
- if currSum ≤ 0, restart: currSum = v(i, j) and set currStartI = i, currStartJ = j,
- else currSum += v(i, j).
Maintain global best:
- if currSum > bestScore, store bestStartI = currStartI, bestStartJ = currStartJ, bestEndI = i, bestEndJ = j, and counts.
At the end:
- length = bestEndI − bestStartI + 1,
- subS = S[bestStartI .. bestEndI], subT = T[bestStartJ .. bestEndJ].

This extraction is O(1) additional memory per diagonal and runs in lockstep with DP.

Note on the example in the prompt:
Inputs "ABCAABCAA" and "ABBCAACCBBBBBB".
Using 0-based indexing, the S substring "CAABC" (S[2:7]) aligns with the T substring "CAACC" (T[3:8]).
Alignment: C–C (match), A–A (match), A–A (match), B–C (mismatch), C–C (match).
Score = 2w_C + 2w_A − δ.
Using 1-based indexing (as in the assignment), these starts are positions 3 in S and 4 in T.

### Space and time requirements + O() justification

Let n = |S| and m = |T|:

- Time: O(n·m). We scan each diagonal once; the total number of cells is n·m, and each cell requires O(1) work to compute v(i, j), update the running sum, and possibly update the global best.
- Space:
  - DP working memory: O(1) beyond input arrays (we implement Kadane per diagonal and do not store a full DP matrix).
  - Inputs and weights: O(n + m + 26).
Justification: Each diagonal is processed in a single pass with constant auxiliary state; we never materialize F(i, j) for all cells.

### Implementation (Java, no recursion, arrays): DP solution and optimal extraction

We implemented:
- Weight construction:
  - Scenario 1: w_l = 1 for all letters.
  - Scenario 2: w_l proportional to English letter frequency, linearly scaled to [1, 10].
- DP core (bestApproximateCommonSubstring): diagonal iteration; values v(i, j) as above; Kadane restart; track global best.
- Optimal extraction: start/end indices, length, score, and counts of matches/mismatches; substrings returned.
- Sanitization: uppercase filtering to A–Z, arrays only, no recursion.

Usage:
- Compile: javac WeightedACS.java
- Run both scenarios and write problem1-experiments_output.md: java WeightedACS
- Run Scenario 1 to stdout: java WeightedACS --scenario1
- Run Scenario 2 to stdout: java WeightedACS --scenario2
- Custom strings: java WeightedACS --custom "STRING_S" "STRING_T" 10 uniform
  - weightsMode: uniform | english

### Experiments on synthetic data (generation included)

Synthetic data generation:
We generate two uppercase strings S and T of requested lengths. We then plant an aligned substring of a chosen length:
- Draw a random base substring of length L from a given letter distribution (uniform or English).
- Choose random insertion positions sPos in S and tPos in T.
- Copy into S at sPos and into T at tPos, but in T flip each character independently with probability p to force mismatches (ensuring alignment without gaps).

This ensures a meaningful signal (a planted region) plus background noise.

Scenario 1 experiments:
- Weights: w_l = 1 for all letters; δ = 10.
- Sizes: example runs at len(S), len(T) ∈ {100, 200}.
- Planted length: 30; mismatch rate: 0.15; seed: 42.
- Metrics: bestScore, length, matches, mismatches, start indices, runtime.

Scenario 2 experiments:
- Weights: proportional to English letter frequency scaled to [1,10].
- δ values: 10 evenly spaced in [1,10] (inclusive).
- Sizes: len(S), len(T) ∈ {100, 200}.
- Planted length: 30; mismatch rate: 0.15; seed: 42.
- Metrics: same as Scenario 1.

How to produce and view results locally:
- Run: java WeightedACS
- This writes problem1-experiments_output.md in the current directory containing both scenarios in Markdown tables, with per case runtimes.
- To adjust sizes, planted length, mismatch rate, or seed, edit the arrays and parameters in writeExperimentsMarkdown(...) or call the scenario specific methods with custom values.

Expected qualitative behavior:
- Scenario 1 (uniform weights, large δ): The algorithm strongly favors contiguous segments with many matches and will avoid long runs with mismatches because each mismatch costs 10, far outweighing a match worth 1.
- Scenario 2 (frequency based weights): Matches on more frequent letters (e.g., E, T, A, O) contribute up to 10, while rare letters contribute near 1. For small δ near 1, segments with occasional mismatches can still be optimal if there are many high weight matches. As δ approaches 10, the penalty rivals the largest match weight, shrinking optimal segments toward cleaner runs.

Reproducibility note:
All experiments in the code use fixed seeds (default 42) for deterministic generation. We can change the seed for variability.

Observations from the planted-substring design:
- The planted region is typically recovered as the optimal (or near optimal) segment when δ is not too large relative to average match weight and mismatch rate is moderate (e.g., 15%).
- As δ increases, optimal segments shorten and concentrate on the cleanest sub portion within the planted region; with very large δ, short, highly matched fragments dominate.
- When weighting by English frequencies, segments enriched in high frequency letters (E, T, A, O, N, I, S, H, R) score substantially higher than equal length segments of rare letters, modulating the sensitivity to δ.

Validation on the prompt’s example:
S = "ABCAABCAA", T = "ABBCAACCBBBBBB".
0-based: S[2:7] = "CAABC", T[3:8] = "CAACC".
Alignment contributions: +w_C, +w_A, +w_A, −δ, +w_C ⇒ 2w_C + 2w_A − δ.
1-based: starts at S position 3 and T position 4.

Edge cases handled:
- Empty strings → empty result with score 0.
- All negative per position values → algorithm correctly returns the single position with least negative v (non empty segment).
- Non A–Z characters are filtered out by sanitization.

Limitations and extensions:
- Current code treats only A–Z. Extending to digits or other alphanumeric characters requires expanding weight arrays and index mapping.
- Time complexity is O(n·m); for very long strings, consider pruning diagonals or multi-threading across diagonals.
