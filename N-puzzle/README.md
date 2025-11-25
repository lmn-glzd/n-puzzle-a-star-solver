# N-puzzle Solver


## Table of Contents
1. [Introduction](#introduction)
* Features 
2. [Compilation and Execution](#compilation-and-execution) 
* Input format
* Example input - expected output
* Output demonstration
3. [Program Code Structure](#program-code-structure)  
5. [Notes](#notes)  
6. [Classes in Detail](#classes-in-detail) 
* PuzzleState class
* NPuzzlesSolver class
* Main class 


## Introduction
This Java program implements an N-Puzzle Solver using the A* search algorithm. The program reads an input file containing an n x n puzzle board configuration and attempts to find the optimal solution.

**Features** 
* Reads the puzzle configuration from a file.
* Supports board sizes between 3x3 and 6x6.
* Uses the A algorithm* with the Manhattan distance heuristic.
* Displays step-by-step moves leading to the solution.


## Compilation and Execution
Compilation
```sh
javac Main.java NPuzzleSolver.java PuzzleState.java
```
Execution
```sh
java Main <input_file.txt>
```

Example: 
```sh
java Main puzzle.txt
```

### Input Format
* The input file should contain an n x n grid of numbers separated by spaces or tabs.
* The numbers represent the tiles, where 0 represents the blank space.
* The board size n must be between 3 and 6.

#### Example Input (4x4 Board)
```c
1  2  3  4
5  6  7  8
9  10 11 12
13 14 15  0
```

## Output
* If a solution exists, the program will display:

* The number of moves required to solve the puzzle.

#### Expected Output

```c
Solved in 10 moves!
Step 1:
1  2  3  4
5  6  7  8
9  10 11  0
13 14 15 12
...
1  2  3  4
5  6  7  8
9 10 11 12
13 14 15  0

```
If no solution is found:

 ```c
No solution found!
```

### Example Output 
![alt text](<images/Screen Shot 2025-02-18 at 18.09.13.png>)
![alt text](<images/Screen Shot 2025-02-18 at 18.10.28.png>)
![alt text](<images/Screen Shot 2025-02-18 at 18.11.13.png>)

### Program Code Structure

* Main.java: Reads input, initializes the puzzle, and calls the solver.

* NPuzzleSolver.java: Implements the A* search algorithm.

* PuzzleState.java: Defines the puzzle state, heuristic function, and successor generation.


### Notes
* The heuristic function used is Manhattan Distance, which ensures an optimal solution.

* If the input board is invalid, an error message is displayed.

* Final state is the board with all elements in their correct positions, arranged in ascending order from left to right and top to bottom, with the blank tile (0) in the bottom-right corner.


# Classes in detail

## PuzzleState Class 

## Overview
The `PuzzleState` class represents a single state in an `n`-puzzle game. Each state consists of:
- The board configuration.
- The board size (`n × n`).
- The position of the blank tile (0).
- The cost to reach the current state from the initial state (`gCost`).
- The estimated cost to the goal state (`hCost`), calculated using the Manhattan distance heuristic.
- A reference to the parent state, which allows path reconstruction.

This class also implements `Comparable<PuzzleState>` to facilitate state comparison and priority queue management.

---

## **Constructor: `PuzzleState(int[][] board, int gCost, PuzzleState parent)`**
Initializes a new puzzle state by:
1. Storing the board configuration.
2. Determining the blank tile’s position.
3. Computing the Manhattan distance heuristic (`hCost`).
4. Storing the parent state for path reconstruction.

---

## **Methods**

### **1. `computeManhattanDistance()`**
Calculates the Manhattan distance heuristic, which estimates the number of moves required to reach the goal state. This is done by summing the absolute differences between the current and target positions of each tile:

- The expected position of a tile with value `v` is:
  
  ```java
  targetRow = (v - 1) / n;
  targetCol = (v - 1) % n;
  ```
* The Manhattan distance for each tile is computed as:
  ```java
  abs(currentRow - targetRow) + abs(currentCol - targetCol);

### **2. `generateSuccessors()`**
Generates possible successor states by moving the blank tile in valid directions (up, down, left, right). For each move:

1. The new row and column positions are calculated.

2. The validity of the move is checked using isValidMove().

3. If valid, a new PuzzleState is created with the updated board and added to the list of successors.

### **3. `isValidMove(int row, int col)`**
Checks whether a given row and column position are within board boundaries.
### **4. `swap(int[][] board, int r1, int c1, int r2, int c2)`**
Swaps two positions in the board, moving the blank tile to a new position.

### **5. `isGoalState()`**
Checks if the current board configuration matches the goal state by comparing it with **getGoalState(n)** using **Arrays.deepEquals()**.

### **6. `getGoalState(int n)`**
Constructs the goal state for an **`n × n`** board, where tiles are arranged in ascending order with the blank tile in the bottom-right corner.

### **7. `copyBoard(int[][] original)`**
Creates a deep copy of the board to prevent unintentional modifications.

### **8. `getFCost()`**
Computes the total estimated cost *`(fCost)`*:
  ```java
  fCost = gCost + hCost;
  ```
### **9. `compareTo(PuzzleState other)`**
Compares two states based on their fCost values. This enables priority queue ordering, ensuring that the state with the lowest estimated cost is processed first.

### **10. `printBoard()`**
Prints the current board configuration, useful for debugging and visualization.

## **11. `getPath()`**
Retraces the path from the goal state back to the initial state by following parent references, reconstructing the sequence of moves taken.



## NPuzzleSolver Class 

## Overview
The `NPuzzleSolver` class implements the A* search algorithm to solve the `n`-puzzle problem efficiently. It maintains a priority queue to explore the most promising states first, ensuring optimal path discovery.

This class:
- Uses a **priority queue** (`openSet`) to manage states by `fCost` (`gCost + hCost`).
- Keeps track of **visited states** to prevent redundant processing.
- Stores **g-cost values** in a hash map (`gScoreMap`) to optimize pathfinding.
- Ensures **parent tracking** for reconstructing the solution path once the goal state is reached.

---

## **Method: `aStarSearch(PuzzleState initialState)`**
### **Description**
Executes the A* search algorithm to find the optimal solution for the given puzzle state.

### **Process**
1. **Initialize Search:**
   - Adds `initialState` to the priority queue (`openSet`).
   - Stores its `gCost` as `0` in `gScoreMap`.

2. **Exploration Loop:**
   - Extracts the state with the lowest `fCost`.
   - Checks if the **goal state** is reached. If yes, prints the solution path.
   - Expands the current state to generate **successor states**.
   - Updates `gCost` and **parent tracking** for better paths.

3. **Handling Successor States:**
   - **Ignore visited states** to avoid redundant exploration.
   - Compute `tentativeGScore = current.gCost + 1`.
   - **Update gCost** if a better path is found.
   - **Reinsert state** in the priority queue to maintain correct priority.

4. **Solution Handling:**
   - If the goal is reached, **print the solution path**.
   - If no solution exists, print `"No solution found!"`.

---

## **Data Structures Used**
### **Priority Queue (`openSet`)**
- Maintains states sorted by their `fCost`.
- Ensures that the **most promising state** is processed first.

### **Visited Set (`visited`)**
- Stores already explored states to avoid revisiting them.

### **gCost Map (`gScoreMap`)**
- Maps each state to the **lowest cost** required to reach it.
- Helps in optimizing path selection.

---

## **Implemented AStarSearch algorithm complexity**
- **Best Case:** `O(n log n)` (Quick solution if initial state is close to goal)
- **Worst Case:** `O(b^d)` (Exponential growth in branching factor `b` and depth `d`)
- **Priority Queue Operations:** `O(log n)` for insertions and deletions


## Main Class 

## Overview
The `Main` class is responsible for handling input, parsing the puzzle configuration, and initiating the `N-Puzzle` solver. It reads the puzzle board from a file, validates the input, and passes the initial puzzle state to the solver.

---

### **Functionality:**
- Ensures that exactly one command-line argument (input file) is provided.
- Reads the puzzle configuration from the specified file.
- Parses the input to construct the initial board.
- Initializes a `PuzzleState` object with the parsed board.
- Calls `NPuzzleSolver.aStarSearch(initialState)` to solve the puzzle using the A* algorithm.

### **Steps:**
1. **Argument Validation:**
   - If no file is provided, prints an error message and terminates execution.

2. **File Handling:**
   - Opens the input file using `Scanner`.
   - Calls `parseInputFile()` to extract the puzzle board.

3. **Puzzle Initialization & Solving:**
   - Creates a `PuzzleState` object with the parsed board.
   - Calls `NPuzzleSolver.aStarSearch(initialState)` to find a solution.

4. **Error Handling:**
   - Catches and reports `FileNotFoundException` if the file is missing.
   - Catches and prints stack traces for unexpected runtime errors.

---

## **Method: `parseInputFile(Scanner sc)`**
### **Functionality:**
Reads and processes the puzzle board from the input file.

### **Input Format:**
- The file must contain an `n × n` grid of integers.
- Numbers must be separated by **tabs (`\t`) or spaces**.
- The blank tile should be represented as `0`.
- The first non-empty row determines the board size `n` (must be between `3` and `6`).

### **Steps:**
1. **Determine Puzzle Size (`n`)**:
   - Reads the first non-empty row to establish `n`.
   - Validates that `3 ≤ n ≤ 6`.

2. **Read & Parse Board Data:**
   - Iterates through the file, processing up to `n` rows.
   - Ensures each row contains exactly `n` elements.
   - Converts numbers to integers, replacing blank spaces with `0`.

3. **Validation Checks:**
   - Ensures consistency in row length.
   - Confirms the correct number of rows were read.

4. **Returns:**
   - The parsed `n × n` integer board if successful.
   - `null` if the input is invalid.





