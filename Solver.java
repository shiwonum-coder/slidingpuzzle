import java.util.Comparator;
import java.util.Iterator;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Stack;

public class Solver {

    //node on the 
    private class Node{
        Board board;
        int moves;
        int priority;
        Node previous;
    }

    private MinPQ<Node> nodePQ = new MinPQ<>(Comparator.comparingInt((Node n) -> n.priority).thenComparingInt(n -> n.moves));
    private MinPQ<Node> antiPQ = new MinPQ<>(Comparator.comparingInt((Node n) -> n.priority).thenComparingInt(n -> n.moves));

    private boolean solvable;
    private int steps;
    private Stack<Board> path;

    public Solver(Board initial) {
        if (initial == null) {
            throw new IllegalArgumentException("Initial board cannot be null");
        }

        path = new Stack<Board>();

        Node first = new Node();
        first.board = initial;
        first.priority = initial.manhattan();
        first.moves = 0;
        first.previous = null;
        nodePQ.insert(first);
        Node current = first;

        Node antiFirst = new Node();
        antiFirst.board = initial.twin();
        antiFirst.priority = initial.manhattan();
        antiFirst.moves = 0;
        antiFirst.previous = null;
        antiPQ.insert(antiFirst);
        Node antiCurrent = antiFirst;

        while(true){

            if (current.board.isGoal()) {
                solvable = true;
                steps = current.moves;

                while (current != null) {
                    path.push(current.board);
                    current = current.previous;
                }
                break;
            }

            if (antiCurrent.board.isGoal()) {
                solvable = false;
                break;
            }

            Iterable<Board> neighbors = current.board.neighbors();
            Iterator<Board> neighborIterator = neighbors.iterator();

            while (neighborIterator.hasNext()) {
                Board neighborBoard = neighborIterator.next();
                if(neighborBoard != null){
                    if(current.previous != null){
                        if(neighborBoard.equals(current.previous.board)) continue;
                    }
                    Node neighborNode = new Node();
                    neighborNode.board = neighborBoard;
                    neighborNode.previous = current;
                    neighborNode.moves = current.moves + 1;
                    neighborNode.priority = neighborBoard.manhattan() + neighborNode.moves;
                    nodePQ.insert(neighborNode);
                }
            }
            nodePQ.delMin();
            current = nodePQ.min();

            Iterable<Board> antiNeighbors = antiCurrent.board.neighbors();
            Iterator<Board> antiNeighborIterator = antiNeighbors.iterator();

            while(antiNeighborIterator.hasNext()){
                Board antiNeighborBoard = antiNeighborIterator.next();
                if (antiNeighborBoard != null) {
                    if (antiCurrent.previous != null) {
                        if (antiNeighborBoard.equals(antiCurrent.previous.board)) continue;
                    }
                    Node antiNeighborNode = new Node();
                    antiNeighborNode.board = antiNeighborBoard;
                    antiNeighborNode.previous = antiCurrent;
                    antiNeighborNode.moves = antiCurrent.moves + 1;
                    antiNeighborNode.priority = antiNeighborBoard.manhattan() + antiNeighborNode.moves;
                    antiPQ.insert(antiNeighborNode);
                }
            }
            antiCurrent = antiPQ.delMin();
            antiCurrent = antiPQ.min();
        }

        // Implementation of the A* algorithm to solve the puzzle
    }

    public boolean isSolvable() {
        // Return true if the puzzle is solvable, false otherwise
        return solvable;
    }

    public int moves() {
        // Return the minimum number of moves to solve the puzzle
        return steps;
    }

    public Iterable<Board> solution() {
        // Return an iterable of boards representing the solution sequence

        if (!isSolvable()) throw new IllegalArgumentException("Board is not solvable!");

        return new Iterable<Board>(){
            @Override 
            public Iterator<Board> iterator(){

                if (!isSolvable()) throw new IllegalArgumentException("Board is not solvable!");

                return new Iterator<Board>() {

                    Board current = path.peek();

                    @Override 
                    public boolean hasNext(){
                        return path.size() > 0 && current != null;
                    }

                    @Override
                    public Board next(){
                        if (hasNext()) {
                            current = path.pop();
                            return current;
                        }
                        throw new java.util.NoSuchElementException();
                    }
                };
            }
        };
    }

    public static void main(String[] args) {

        int[][] matrix = {
            {1, 3, 2, 4},
            {6, 9, 8, 10},
            {5, 0, 7, 11},
            {13, 12, 15, 14}
        };

        Board board = new Board(matrix);
        Solver test = new Solver(board);

        Iterable<Board> answers = test.solution();
        Iterator<Board> answer = answers.iterator();

        if (test.isSolvable()) {
            while (answer.hasNext()) {
                System.out.println(answer.next());
            }
        }

    }
}
