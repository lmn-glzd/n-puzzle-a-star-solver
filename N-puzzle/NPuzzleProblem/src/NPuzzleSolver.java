import java.util.*;

public class NPuzzleSolver {

    // A* Search Algorithm to solve the N-Puzzle problem
    public static void aStarSearch(PuzzleState initialState) {
        PriorityQueue<PuzzleState> openSet = new PriorityQueue<>(); // Min-Heap for f-cost priority
        Set<PuzzleState> visited = new HashSet<>(); // Tracks explored states
        Map<PuzzleState, Integer> gScoreMap = new HashMap<>(); // Stores lowest known cost to reach each state

        // Initialize search with the starting state
        openSet.add(initialState);
        gScoreMap.put(initialState, 0);

        while (!openSet.isEmpty()) {
            // Retrieve the state with the lowest f-cost (g + h)
            PuzzleState current = openSet.poll();
            visited.add(current);

            // Check if we reached the goal state
            if (current.isGoalState()) {
                List<PuzzleState> path = current.getPath();
                System.out.println("Solved in " + (path.size() - 1) + " moves!");
                for (PuzzleState state : path) {
                    state.printBoard(); // Print each step leading to the solution
                }
                return;
            }

            // Expand current node by generating all possible moves
            for (PuzzleState neighbor : current.generateSuccessors()) {
                if (visited.contains(neighbor)) continue; // Skip already explored states

                int tentativeGScore = current.gCost + 1; // Cost to move to neighbor

                // Fetch the previously known cost for this neighbor, or set to a high value if it is unseen
                int knownGScore = gScoreMap.getOrDefault(neighbor, Integer.MAX_VALUE);

                // If the new path is better, update costs and continue exploration
                if (tentativeGScore < knownGScore) {
                    gScoreMap.put(neighbor, tentativeGScore); // Update best known g-cost

                    // Remove and reinsert in priority queue to update priority
                    openSet.remove(neighbor);
                    openSet.add(neighbor);

                    // Track parent to reconstruct the solution path
                    neighbor.parent = current;
                }
            }
        }

        // If no solution is found, print appropriate message
        System.out.println("No solution found!");
    }
}
