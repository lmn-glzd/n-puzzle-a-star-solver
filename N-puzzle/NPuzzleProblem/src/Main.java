import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

public class Main {
    public static void main(String[] args) {
        // Ensuring the correct number of arguments is provided by user
        if (args.length != 1) {
            System.out.println("Usage: java Main <input file>");
            return;
        }

        try {
            File inputFile = new File(args[0]); // Load the input file
            Scanner sc = new Scanner(inputFile); // Scanner to read file content

            // Parse the input file to construct the puzzle board
            int[][] board = parseInputFile(sc);
            sc.close(); // Close the scanner after reading

            // Check if parsing was successful, otherwise terminate
            if (board == null) {
                System.out.println("Error: Invalid puzzle input.");
                return;
            }

            // Initialize the puzzle with the parsed board and solve using A* search
            PuzzleState initialState = new PuzzleState(board, 0, null);
            NPuzzleSolver.aStarSearch(initialState);

        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + args[0]); // Error if file is missing
        } catch (Exception e) {
            e.printStackTrace(); // Print stack trace for unexpected errors
        }
    }

    /**
     * Reads and parses the puzzle board from the input file.
     * Assumes the file contains an `n x n` grid where numbers are separated by **tabs (`\t`) or spaces**.
     * 
     * @param sc Scanner object to read from the file
     * @return 2D integer array representing the puzzle board, or `null` if input is invalid
     */
    private static int[][] parseInputFile(Scanner sc) {
        int[][] board = null;
        int rowCount = 0;
        int n = -1; // Board size (to be determined from first valid row)

        // Process file line by line
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim(); // Remove leading/trailing spaces
            if (line.isEmpty()) continue; // Skip empty lines if any

            // Split the row by whitespace (handles both spaces and tabs)
            String[] tokens = line.split("\\s+");

            // Determine the puzzle size `n` from the first valid row
            if (n == -1) {
                n = tokens.length; // First row determines board size
                System.out.println("Detected board size: " + n + "x" + n);

                // Validate `n` (must be within the allowed range: 3 ≤ n ≤ 6)
                if (n < 3 || n > 6) {
                    System.out.println("Error: Board size must be between 3 and 6.");
                    return null;
                }
                board = new int[n][n]; // Initialize board storage
            }

            // Validate row length to ensure consistency
            if (tokens.length != n) {
                System.out.println("Error: Row " + (rowCount + 1) + " has an incorrect number of elements.");
                return null;
            }

            // Convert row tokens to integers, replacing blank spaces with `0`
            for (int j = 0; j < n; j++) {
                board[rowCount][j] = tokens[j].trim().isEmpty() ? 0 : Integer.parseInt(tokens[j].trim());
            }

            rowCount++;
            if (rowCount >= n) break; // Stop reading once we reach `n` rows
        }

        // Final validation to check if `n` rows were read correctly
        if (rowCount != n) {
            System.out.println("Error: The number of rows in the input file is incorrect. Expected: " + n + ", but got: " + rowCount);
            return null;
        }

        return board; // Return the parsed board
    }
}
