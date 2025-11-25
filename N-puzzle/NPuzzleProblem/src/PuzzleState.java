import java.util.*;

public class PuzzleState implements Comparable<PuzzleState> {
    private final int[][] board;  // Stores current board state
    private final int n;          // Grid size (n x n)
    private final int blankRow, blankCol;  // Position of the blank tile (0)
    final int gCost;  // Cost to reach this state
    final int hCost;  // Estimated cost (heuristic: Manhattan distance)
    PuzzleState parent; // Tracks the previous state (for solution path)

    // Constructor: Initializes state, finds blank position, and computes heuristic
    public PuzzleState(int[][] board, int gCost, PuzzleState parent) {
        this.n = board.length;  // Set grid size
        this.board = copyBoard(board);  // Store a copy of the board
        this.gCost = gCost;  // Set path cost
        this.parent = parent;  // Set parent state for path reconstruction

        // Find blank tile (0) position
        int blankRowTemp = -1, blankColTemp = -1;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (board[i][j] == 0) {
                    blankRowTemp = i;
                    blankColTemp = j;
                }
            }
        }
        this.blankRow = blankRowTemp;
        this.blankCol = blankColTemp;
        this.hCost = computeManhattanDistance();  // Calculate heuristic cost
    }

    // Checks if the current board matches the goal state
    public boolean isGoalState() {
        return Arrays.deepEquals(board, getGoalState(n));
    }

    // Computes Manhattan distance heuristic
    private int computeManhattanDistance() {
        int distance = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int value = board[i][j];
                if (value != 0) { // Ignore blank tile
                    int targetRow = (value - 1) / n;  // Expected row
                    int targetCol = (value - 1) % n;  // Expected column
                    distance += Math.abs(i - targetRow) + Math.abs(j - targetCol);
                }
            }
        }
        return distance;
    }

    // Generates all possible successor states (valid moves)
    public List<PuzzleState> generateSuccessors() {
        List<PuzzleState> successors = new ArrayList<>();
        int[] rowMoves = {-1, 1, 0, 0}; // Up, Down
        int[] colMoves = {0, 0, -1, 1}; // Left, Right

        for (int move = 0; move < 4; move++) {
            int newRow = blankRow + rowMoves[move];
            int newCol = blankCol + colMoves[move];

            if (isValidMove(newRow, newCol)) {  // Ensuring move is within grid
                int[][] newBoard = copyBoard(board);
                swap(newBoard, blankRow, blankCol, newRow, newCol);
                successors.add(new PuzzleState(newBoard, gCost + 1, this));
            }
        }
        return successors;
    }

    // Checking if a move is within the board boundaries
    private boolean isValidMove(int row, int col) {
        return row >= 0 && row < n && col >= 0 && col < n;
    }

    // Swaps two positions in the board
    private static void swap(int[][] board, int r1, int c1, int r2, int c2) {
        int temp = board[r1][c1];
        board[r1][c1] = board[r2][c2];
        board[r2][c2] = temp;
    }

    // Returns a deep copy of the board to avoid modification issues
    private static int[][] copyBoard(int[][] original) {
        int[][] newBoard = new int[original.length][original.length];
        for (int i = 0; i < original.length; i++) {
            newBoard[i] = original[i].clone();
        }
        return newBoard;
    }

    // Returns the f-cost for A* (gCost + heuristic hCost)
    public int getFCost() {
        return this.gCost + this.hCost;
    }

    // Compares two puzzle states based on f-cost (A* priority queue)
    @Override
    public int compareTo(PuzzleState other) {
        return Integer.compare(this.getFCost(), other.getFCost());
    }

    // Checks if two states are the same (based on board configuration)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PuzzleState)) return false;
        return Arrays.deepEquals(this.board, ((PuzzleState) obj).board);
    }

    // Hash function for storing states in hash-based structures (e.g., HashSet)
    @Override
    public int hashCode() {
        return Arrays.deepHashCode(board);
    }

    // Prints the board (for debugging)
    public void printBoard() {
        for (int[] row : board) {
            System.out.println(Arrays.toString(row));
        }
        System.out.println();
    }

    // Traces back from goal to start to reconstruct the solution path
    public List<PuzzleState> getPath() {
        List<PuzzleState> path = new ArrayList<>();
        for (PuzzleState state = this; state != null; state = state.parent) {
            path.add(state);
        }
        Collections.reverse(path);
        return path;
    }

    // Returns the solved goal state for an n x n board
    public static int[][] getGoalState(int n) {
        int[][] goal = new int[n][n];
        int value = 1;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == n - 1 && j == n - 1) {
                    goal[i][j] = 0;  // Blank space at the end
                } else {
                    goal[i][j] = value++;
                }
            }
        }
        return goal;
    }
}
