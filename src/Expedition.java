import java.util.Random;

public class Expedition {
    private char[][] map;
    private int row;
    private int col;
    private int energy;
    private int maxEnergy;
    private int collectedRelics;
    private int requiredRelics;
    private int moves;
    private String status;

    public Expedition() {
        this.map = new char[0][0];
        this.row = -1;
        this.col = -1;
        this.energy = 0;
        this.maxEnergy = 0;
        this.collectedRelics = 0;
        this.requiredRelics = 0;
        this.moves = 0;
        this.status = "NOT_STARTED";
    }

    public boolean startNewGame(int rows, int cols) {
        if (rows < 5 || rows > 12 || cols < 5 || cols > 12) {
            return false;
        }

        char[][] nextMap = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                nextMap[r][c] = '.';
            }
        }

        nextMap[0][0] = 'S';

        Random rnd = new Random(System.nanoTime());

        int exitR;
        int exitC;
        do {
            exitR = rnd.nextInt(rows);
            exitC = rnd.nextInt(cols);
        } while (exitR == 0 && exitC == 0);
        nextMap[exitR][exitC] = 'X';

        placeTiles(rnd, nextMap, 'R', 3);
        placeTiles(rnd, nextMap, 'H', 3);
        placeTiles(rnd, nextMap, 'C', 1);

        int totalEnergy = 4 * rows * cols;

        this.map = nextMap;
        this.row = 0;
        this.col = 0;
        this.maxEnergy = totalEnergy;
        this.energy = totalEnergy;
        this.collectedRelics = 0;
        this.requiredRelics = 3;
        this.moves = 0;
        this.status = "ACTIVE";

        return true;
    }

    private void placeTiles(Random rnd, char[][] grid, char tile, int count) {
        int placed = 0;
        while (placed < count) {
            int r = rnd.nextInt(grid.length);
            int c = rnd.nextInt(grid[0].length);
            if (grid[r][c] == '.') {
                grid[r][c] = tile;
                placed++;
            }
        }
    }

    public char[][] getMap() {
        if (this.map == null || this.map.length == 0) {
            return new char[0][0];
        }
        char[][] copy = new char[this.map.length][this.map[0].length];
        for (int r = 0; r < this.map.length; r++) {
            for (int c = 0; c < this.map[0].length; c++) {
                copy[r][c] = this.map[r][c];
            }
        }
        return copy;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return col;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getCollectedRelics() {
        return collectedRelics;
    }

    public int getRequiredRelics() {
        return requiredRelics;
    }

    public int getMoves() {
        return moves;
    }

    public String getStatus() {
        return status;
    }

    public int getScore() {
        if ("NOT_STARTED".equals(status)) {
            return 0;
        }
        return (100 * collectedRelics) + (5 * energy);
    }

    public String move(String direction) {
        if (!"ACTIVE".equals(status)) {
            return "NOT_ACTIVE";
        }

        if (direction == null) {
            return "INVALID_COMMAND";
        }

        int dr = 0;
        int dc = 0;
        if ("U".equals(direction)) {
            dr = -1;
        } else if ("D".equals(direction)) {
            dr = 1;
        } else if ("L".equals(direction)) {
            dc = -1;
        } else if ("R".equals(direction)) {
            dc = 1;
        } else {
            return "INVALID_COMMAND";
        }

        int nr = row + dr;
        int nc = col + dc;

        if (nr < 0 || nr >= map.length || nc < 0 || nc >= map[0].length) {
            return "BLOCKED";
        }

        row = nr;
        col = nc;
        moves++;
        energy--;

        if (energy <= 0) {
            energy = 0;
            status = "DEFEAT";
            return "DEFEAT";
        }

        char cell = map[row][col];
        if (cell == 'R') {
            collectedRelics++;
            map[row][col] = '.';
        } else if (cell == 'H') {
            energy -= 2;
            if (energy <= 0) {
                energy = 0;
                status = "DEFEAT";
                return "DEFEAT";
            }
        } else if (cell == 'C') {
            energy += 5;
            if (energy > maxEnergy) {
                energy = maxEnergy;
            }
            map[row][col] = '.';
        }

        if (cell == 'X') {
            if (collectedRelics >= requiredRelics) {
                status = "VICTORY";
                return "VICTORY";
            }
            status = "ABANDONED";
            return "ABANDONED";
        }

        return "MOVED";
    }

    public String execute(String command) {
        return "INVALID_COMMAND";
    }

    public String renderMap() {
        if (map.length == 0 || map[0].length == 0) {
            return "";
        }

        StringBuilder out = new StringBuilder();
        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[0].length; c++) {
                if (c > 0) {
                    out.append(' ');
                }
                if (r == row && c == col) {
                    out.append('@');
                } else {
                    out.append(map[r][c]);
                }
            }
            if (r < map.length - 1) {
                out.append('\n');
            }
        }

        return out.toString();
    }
}
