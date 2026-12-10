import java.util.Iterator;

public class Board {
 
    private int board[][];

    public Board(int[][] blocks) {
        // construct a board from an n-by-n array of blocks
        // (where blocks[i][j] = block in row i, column j)
        
        if (blocks == null) {
            throw new IllegalArgumentException("Null argument");
        }

        if (blocks.length != blocks[0].length) {
            throw new IllegalArgumentException("Invalid grid");
        }
        
        board = blocks;
    }
    
    public String toString() {
        // string representation of this board (in the output format specified below)

        Integer size = board.length;
        String rep = size.toString() + "\n";

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                Integer num = board[i][j];
                rep += " " + num.toString();
            }
            rep += "\n";
        }
        return rep;
    }

    public int dimension() {
        // board dimension n
        return board.length;
    }

    public int hamming() {
        // number of blocks out of place
        int wrong = 0;
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board.length; j++) {
                if (board[i][j] != board.length * i + j + 1) wrong++;
            }
        }

        wrong -= 1;

        return wrong;
    }

    public int manhattan() {
        //sum of Manhattan distances between blocks and goal
        int distanceSum = 0;
        int n = board.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int val = board[i][j];
                if (val != 0){
                    int goalRow = (val - 1) / n;
                    int goalCol = (val - 1) % n;
                    distanceSum += Math.abs(i - goalRow) + Math.abs(j - goalCol);
                }
            }
        }
        return distanceSum;
    }

    public boolean isGoal() {
        // is this board the goal board?
        return this.hamming() == 0;
    }

    //recheck
    @Override 
    public boolean equals(Object y) {
        // does this board equal y?
        if (this == y) return true;
        if (y == null || y.getClass() != this.getClass()) return false;

        Board that = (Board)y;

        if (this.dimension() != that.dimension()) return false;

        for (int i = 0; i < this.dimension(); i++) {
            for (int j = 0; j < this.dimension(); j++) {
                if (this.board[i][j] != that.board[i][j]) return false;
            }
        }
        return true;
    }

    public Iterable<Board> neighbors() {
        // all neighboring boards
        int row = 0;
        int col = 0;
        int size = 0;
        Board[] neighborBoards = new Board[4];

        for (int i = 0; i < this.dimension(); i++) {
            for (int j = 0; j < this.dimension(); j++) {
                if (board[i][j] == 0) {
                    row = i; 
                    col = j;
                }
            }
        }

        //up
        if (row!=0) {
            int[][] newBoard = new int[this.dimension()][this.dimension()];
            for (int i = 0; i < this.dimension(); i++) {
                for (int j = 0; j < this.dimension(); j++) {
                    newBoard[i][j] = board[i][j];
                }
            }
            newBoard[row][col] = newBoard[row-1][col];
            newBoard[row-1][col] = 0;
            neighborBoards[size] = new Board(newBoard);
            size++;
        }

        //down
        if (row!=this.dimension()-1) {
            int[][] newBoard = new int[this.dimension()][this.dimension()];
            for (int i = 0; i < this.dimension(); i++) {
                for (int j = 0; j < this.dimension(); j++) {
                    newBoard[i][j] = board[i][j];
                }
            }
            newBoard[row][col] = newBoard[row+1][col];
            newBoard[row+1][col] = 0;
            neighborBoards[size] = new Board(newBoard);
            size++;
        }

        //left
        if(col!=0){
            int[][] newBoard = new int[this.dimension()][this.dimension()];
            for (int i = 0; i < this.dimension(); i++) {
                for (int j = 0; j < this.dimension(); j++) {
                    newBoard[i][j] = board[i][j];
                }
            }
            newBoard[row][col] = newBoard[row][col-1];
            newBoard[row][col-1] = 0;
            neighborBoards[size] = new Board(newBoard);
            size++;
        }

        //right
        if (col!=this.dimension()-1) {
            int[][] newBoard = new int[this.dimension()][this.dimension()];
            for (int i = 0; i < this.dimension(); i++) {
                for (int j = 0; j < this.dimension(); j++) {
                    newBoard[i][j] = board[i][j];
                }
            }
            newBoard[row][col] = newBoard[row][col+1];
            newBoard[row][col+1] = 0;
            neighborBoards[size] = new Board(newBoard);
            size++;
        }

        return new Iterable<Board>() {
            @Override
            public Iterator<Board> iterator() {
                return new Iterator<Board>() {
                private int current = 0;

                @Override
                public boolean hasNext() {
                    return current < neighborBoards.length && neighborBoards[current] != null;
                }

                @Override
                public Board next() {
                    if (!hasNext()) {
                        throw new java.util.NoSuchElementException();
                    }
                    return neighborBoards[current++];
                }
            };
        }
    };

}

    public Board twin() {
        // a board that is obtained by exchanging any pair of blocks
        int[][] twinBoard = new int[this.dimension()][this.dimension()];
        for (int i = 0; i < this.dimension(); i++) {
            for (int j = 0; j < this.dimension(); j++) {
                twinBoard[i][j] = board[i][j];
            }
        }

        int i = 0;
        int j = 0;
        while(true){
            if ((twinBoard[i][j] != 0) && (twinBoard[i][j+1] != 0)) {
                int temp = twinBoard[i][j];
                twinBoard[i][j] = twinBoard[i][j+1];
                twinBoard[i][j+1] = temp;
                break;
            }
            i++;
        }
        
        Board twin = new Board(twinBoard);
        return twin;
    }

    public static void main(String[] args) {
        int[][] matrix = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 0}
        };

        Board twin = new Board(matrix);
        Iterable<Board> neighbors = twin.neighbors();
        Iterator<Board> neighborIterator = neighbors.iterator();

        System.out.println(twin.toString());
        System.out.println(neighborIterator.next().toString());
        System.out.println(neighborIterator.next().toString());

        // unit tests (not graded)
    }
}
