# Canoe Rental Optimizer
A dynamic programming solution that finds the minimum-cost sequence of canoe rentals across n river posts, with full cost matrix output and optimal path reconstruction.

---

## Overview
Given a sequence of n river posts and a triangular matrix of rental costs between every pair of posts, this program computes the minimum cost to travel from post 0 to post n−1. It uses bottom-up dynamic programming to fill an optimal cost matrix for all pairs (i, j) where i < j, then reconstructs and prints the exact sequence of rentals that achieves that minimum cost. Input is read from a file containing the cost matrix; output includes the full optimal cost matrix and the rental plan for the full route.

---

## Motivation
The canoe rental problem is a clean framing of a question that shows up constantly in software engineering: given a set of choices with associated costs, what sequence of decisions minimizes the total? Route optimization, resource scheduling, network packet routing — these are all variations of the same idea. Dynamic programming solves it by breaking the problem into overlapping subproblems and building the solution from the bottom up, avoiding the exponential cost of brute-force search. This problem is a good vehicle for understanding why that approach works and when to reach for it.

---

## How It Works

### Recursive Formula
The optimal cost to travel from post i to post j is:

```
M[i][j] = min over all k where i < k <= j of ( C[i][k] + M[k][j] )
```

Where `C[i][k]` is the direct rental cost from post i to post k, and `M[k][j]` is the already-computed optimal cost from post k to post j. Base case: `M[i][i] = 0`.

### Path Reconstruction
A `firstHop` table records the first stop k on the optimal path from i to j. After the DP table is filled, the full rental plan is reconstructed by following firstHop pointers from post 0 to post n−1.

### Complexity
Filling the DP table requires O(n³) time — for each of the O(n²) pairs (i, j), the inner loop considers O(n) candidate intermediate posts. Space is O(n²) for the cost and firstHop tables.

---

## Input Format

The input file contains an integer n on the first line, followed by the upper-triangular cost matrix (omitting diagonal and lower entries), delimited by whitespace:

```
4
10 15 50
40 20
35
```

This represents a 4-post river where renting from post 0 to post 1 costs 10, post 0 to post 2 costs 15, and so on.

---

## How to Run

**Requirements:** Java (any modern version)

```bash
# Compile
javac CanoeRental.java

# Run
java CanoeRental <inputFile>
```

**Example:**
```bash
java CanoeRental inputA
```

**Sample output:**
```
=== Minimal cost matrix (rows = start i, cols = end j) ===
       0       1       2       3
   --------------------------------
  0|       -      10      25      30
  1|       -       -      40      20
  2|       -       -       -      35

Best total cost from 0 to 3 = 30
Rental plan (rent -> drop : direct cost):
  0 -> 1 : cost 10
  1 -> 3 : cost 20
```

---

## Implementation Details
- **Language:** Java
- **Algorithm:** Bottom-up dynamic programming
- **Input:** Triangular cost matrix read from a plain text file
- **Output:** Full optimal cost matrix + rental sequence for route 0 → n−1
- **Edge cases:** Skips unavailable routes, handles non-numeric tokens in input gracefully
