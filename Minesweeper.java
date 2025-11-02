import java.util.ArrayList;
import java.util.Random;
import tester.*;
import javalib.impworld.*;
import java.awt.Color;
import javalib.worldimages.*;

//the class of cell
class Cell {
  boolean hasMine;
  boolean isRevealed;
  boolean isFlagged;
  ArrayList<Cell> neighbors;

  // constructor
  Cell(boolean hasMine) {
    this.hasMine = hasMine;
    this.isRevealed = false;
    this.isFlagged = false;
    this.neighbors = new ArrayList<Cell>();
  }
  /* TEMPLATE
   * FIELD:
   * ...this.hasMine...                       - boolean
   * ...this.isRevealed...                    - boolean
   * ...this.isFlagged...  
   *                    - boolean
   * METHOD:
   * ...this.addNeighbor(Cell c)             - void
   * ...this.countNeighborMines()...          - int
   * ...this.draw(int cellSize)...            - WorldImage
   * 
   * METHOD ON FIELD:
   * ...none...
   */

  // add a neighbor
  void addNeighbor(Cell c) {
    this.neighbors.add(c);
  }

  // count how many neighboring cells have mines
  int countNeighborMines() {
    int count = 0;
    for (Cell neighbor : this.neighbors) {
      if (neighbor.hasMine) {
        count = count + 1;
      }
    }
    return count;
  }

  //the background of the game, originally dark_gray, changed while there is a click
  WorldImage draw(int cellSize) {
    WorldImage content;

    if (!this.isRevealed) {
      if (this.isFlagged) {
        WorldImage flag = new TextImage("F", cellSize / 1.5, Color.ORANGE);
        WorldImage bg = new RectangleImage(cellSize, cellSize, "solid", Color.DARK_GRAY);
        content = new OverlayImage(flag, bg);
      }
      else {
        content = new RectangleImage(cellSize, cellSize, "solid", Color.DARK_GRAY);
      }
    }
    else {
      if (this.hasMine) {
        WorldImage bomb = new TextImage("M", cellSize / 1.5, Color.BLACK);
        WorldImage bg = new RectangleImage(cellSize, cellSize, "solid", Color.PINK);
        content = new OverlayImage(bomb, bg);
      }
      else {
        int count = this.countNeighborMines();
        WorldImage text = new TextImage(count == 0 ? "" : Integer.toString(count),
            cellSize / 2.0, Color.BLACK);
        WorldImage bg = new RectangleImage(cellSize, cellSize, "solid", Color.LIGHT_GRAY);
        content = new OverlayImage(text, bg);
      }
    }

    WorldImage outline = new RectangleImage(cellSize, cellSize, "outline", Color.GRAY);
    return new OverlayImage(outline, content);
  }
}

//The World CLASS
class MinesweeperWorld extends World {
  int rows;
  int cols;
  int numMines;
  Random rand;
  ArrayList<ArrayList<Cell>> board;
  boolean gameOver;
  boolean won;
  int seed;
  int numClicks;
  int cellsRevealed;
  int tickCount;

  // Constructor with seeded Random for testing
  MinesweeperWorld(int rows, int cols, int numMines, Random rand) {
    this.rows = rows;
    this.cols = cols;
    this.numMines = numMines;
    this.rand = rand;
    this.seed = rand.nextInt();
    this.board = new ArrayList<ArrayList<Cell>>();
    this.gameOver = false;
    this.won = false;

    this.initBoard();
    this.placeMines();
    this.linkNeighbors();
  }
  /* TEMPLATE
   * FIELD:
   * ...this.rows...                           - int
   * ...this.cols...                           - int
   * ...this.numMines...                       - int
   * ...this.rand...                           - Random
   * ...this.board...                          - ArrayList<ArrayList<Cell>>
   * ...this.gameOver...                       - boolean
   * ...this.won...                            - boolean
   * ...this.seed...                           - int
   * ...this.numClicks...                      - int
   * ...this.cellsRevealed...                  - int
   * ...this.tickCount...                      - int
   * 
   * METHOD:
   * ...this.initBoard()...                    - void
   * ...this.placeMines()...                   - void
   * ...this.placeMines()...                   - void
   * ...this.linkNeighbors()...                - void
   * ...this.makesceen()...                    - WorldSceen
   * ...this.buildBoardImage(int cellSize)...  - WorldImage
   * ...this.combineRow(ArrayList<WorldImage> images)       - WorldImage
   * ...this.combineColumn(ArrayList<WorldImage> rows)      - WorldImage
   * ...this.onMouseClicked(Posn pos, String button)        - void
   * ...this.handleLeftClick(Cell target)                   - void
   * ...this.handleRightClick(Cell target)                  - void
   * ...this.revealFlood(Cell start)...        - void
   * ...this.hasWon()...                       - boolean
   * ...setDifficulty(int rows, int cols, int numMines)...  - void
   * ...this.resetGame()...                    - void
   * ...this.countRevealed()...                - int
   * ...this.onTick()...                       - void
   * 
   * METHOD ON FIELD:
   * ...this.rand.nextInt(int)...              - int
   * ...this.board.get(i)...                   - ArrayList<Cell>
   * ...this.board.add(i)...                   - void
   * ...this.board.draw(i)...                  - WorldImage
   * ...this.board.countNeighborMines()...     - int
   * ...this.board.addNeighbor(Cell)...        - void
   * 
   */

  // Default constructor with unseeded Random for actual play
  MinesweeperWorld(int rows, int cols, int numMines) {
    this(rows, cols, numMines, new Random());
  }

  //Initializes empty board with no mines
  void initBoard() {
    for (int r = 0; r < this.rows; r++) {
      ArrayList<Cell> row = new ArrayList<Cell>();
      for (int c = 0; c < this.cols; c++) {
        row.add(new Cell(false));
      }
      this.board.add(row);
    }
  }

  //Places numMines randomly without duplicates
  void placeMines() {
    int placed = 0;
    while (placed < this.numMines) {
      int r = this.rand.nextInt(this.rows);
      int c = this.rand.nextInt(this.cols);

      Cell cell = this.board.get(r).get(c);
      if (!cell.hasMine) {
        cell.hasMine = true;
        placed++;
      }
    }
  }

  //Connects each cell to its 8 neighbors
  void linkNeighbors() {
    for (int r = 0; r < this.rows; r++) {
      for (int c = 0; c < this.cols; c++) {
        Cell current = this.board.get(r).get(c);
        for (int dr = -1; dr <= 1; dr++) {
          for (int dc = -1; dc <= 1; dc++) {
            if (!(dr == 0 && dc == 0)) {
              int nr = r + dr;
              int nc = c + dc;
              if (nr >= 0 && nr < this.rows && nc >= 0 && nc < this.cols) {
                current.addNeighbor(this.board.get(nr).get(nc));
              }
            }
          }
        }
      }
    }    
  }

  //Draws the background and cells; displays the information panel at the top
  @Override
  public WorldScene makeScene() {
    int cellSize = 20;
    int w = this.cols * cellSize;
    int h = this.rows * cellSize;
    int topmenu = 2 * cellSize;

    WorldScene scene = new WorldScene(w, h + topmenu);

    WorldImage boardImage = this.buildBoardImage(cellSize);
    scene.placeImageXY(boardImage, w / 2, h / 2 + topmenu);

    int timeInSeconds = this.tickCount / 10;

    WorldImage info = new TextImage(
        "Mines: " + this.numMines +
        "   Clicks: " + this.numClicks +
        "   Revealed: " + this.cellsRevealed +
        "   Time: " + timeInSeconds + "s",
        14, Color.BLACK);

    scene.placeImageXY(info, w / 2, cellSize);

    if (this.gameOver) {
      String msg;
      Color msgColor;

      if (this.won) {
        msg = "You Win!";
        msgColor = Color.GREEN.darker();
      }
      else {
        msg = "You hit a mine!";
        msgColor = Color.RED.darker();
      }
      WorldImage resultText = new TextImage(msg, 30, msgColor);
      scene.placeImageXY(resultText, w / 2, 2 * cellSize);
    }

    return scene;
  }


  //Builds the board image by combining all cell images row by row
  WorldImage buildBoardImage(int cellSize) {
    ArrayList<WorldImage> rowImages = new ArrayList<WorldImage>();
    for (int r = 0; r < this.rows; r++) {
      ArrayList<WorldImage> cellImages = new ArrayList<WorldImage>();
      for (int c = 0; c < this.cols; c++) {
        cellImages.add(this.board.get(r).get(c).draw(cellSize));
      }
      WorldImage row = this.combineRow(cellImages);
      rowImages.add(row);
    }
    return this.combineColumn(rowImages);
  }

  //combine all the arrayList image in row
  WorldImage combineRow(ArrayList<WorldImage> images) {
    if (images.isEmpty()) {
      return new RectangleImage(0, 0, "solid", Color.WHITE);
    }
    WorldImage result = images.get(0);
    for (int i = 1; i < images.size(); i++) {
      result = new BesideImage(result, images.get(i));
    }
    return result;
  }

  //combine all the arraylist image in column
  WorldImage combineColumn(ArrayList<WorldImage> rows) {
    if (rows.isEmpty()) {
      return new RectangleImage(0, 0, "solid", Color.WHITE);
    }
    WorldImage result = rows.get(0);
    for (int i = 1; i < rows.size(); i++) {
      result = new AboveImage(result, rows.get(i));
    }
    return result;
  }

  //Handles mouse click events and determines which cell was clicked
  public void onMouseClicked(Posn pos, String button) {
    int cellSize = 20;
    int topmenu = 2 * cellSize;

    int col = pos.x / cellSize;
    int row = (pos.y - topmenu) / cellSize;

    if (row >= 0 && row < this.rows && col >= 0 && col < this.cols) {
      Cell target = this.board.get(row).get(col);

      if (button.equals("LeftButton")) {
        this.handleLeftClick(target);
      }
      else if (button.equals("RightButton")) {
        this.handleRightClick(target);
      }
    }
  }

  //Reveals the given cell. If it has no neighboring mines, triggers flood fill.
  void handleLeftClick(Cell target) {
    if (this.gameOver || target.isRevealed || target.isFlagged) {
      return;
    }

    if (target.hasMine) {
      target.isRevealed = true;
      this.gameOver = true;
      this.won = false;
    }
    else {
      this.revealFlood(target);
      if (this.hasWon()) {
        this.gameOver = true;
        this.won = true;
      }
    }

    this.numClicks += 1;

    int before = this.countRevealed();
    this.revealFlood(target);
    int after = this.countRevealed();
    this.cellsRevealed += (after - before);
  }

  //Flags or unflags the given cell
  void handleRightClick(Cell target) {
    if (!target.isRevealed) {
      target.isFlagged = !target.isFlagged;
    }
  }

  //Recursively reveals the given cell and all neighboring cells with 0 mines
  void revealFlood(Cell start) {
    if (start.isRevealed || start.isFlagged) {
      return;
    }

    start.isRevealed = true;

    if (start.countNeighborMines() == 0) {
      for (Cell neighbor : start.neighbors) {
        this.revealFlood(neighbor);
      }
    }
  }

  //to check whether the player win the game
  boolean hasWon() {
    for (ArrayList<Cell> row : this.board) {
      for (Cell c : row) {
        if (!c.hasMine && !c.isRevealed) {
          return false;
        }
      }
    }
    return true;
  }

  //handles keyboard input, restart game with r, adjust the difficulties with 1,2,3
  public void onKeyEvent(String key) {
    if (key.equals("r")) {
      this.resetGame();
    }
    else if (key.equals("1")) {
      this.setDifficulty(16, 16, 30); 
    }
    else if (key.equals("2")) {
      this.setDifficulty(16, 30, 50); 
    }
    else if (key.equals("3")) {
      this.setDifficulty(30, 40, 70); 
    }
  }

  //to set up the difficulties of the game 
  void setDifficulty(int rows, int cols, int numMines) {
    this.rows = rows;
    this.cols = cols;
    this.numMines = numMines;
    this.seed = new Random().nextInt(); 
    this.rand = new Random(this.seed);
    this.resetGame();
  }

  //restart the game 
  void resetGame() {
    this.rand = new Random(this.seed); 
    this.board = new ArrayList<ArrayList<Cell>>();
    this.gameOver = false;
    this.won = false;

    this.initBoard();
    this.placeMines();
    this.linkNeighbors();

    this.numClicks = 0;
    this.cellsRevealed = 0;
    this.tickCount = 0;
  }

  // to record the time taken
  public void onTick() {
    if (!this.gameOver) {
      this.tickCount += 1;
    }
  }

  // count and returns the total number of revealed cells
  int countRevealed() {
    int count = 0;
    for (ArrayList<Cell> row : this.board) {
      for (Cell c : row) {
        if (c.isRevealed) {
          count++;
        }
      }
    }
    return count;
  }
}

//The Example case
class ExamplesMine {
  Cell empty;
  Cell mine;
  Cell n1;
  Cell n2;
  MinesweeperWorld world;

  ExamplesMine() {
    this.empty = new Cell(false);
    this.mine = new Cell(true);
    this.n1 = new Cell(true);
    this.n2 = new Cell(false);
    this.world = new MinesweeperWorld(3, 3, 0, new Random(1));
  }

  //to start the game
  void testStart(Tester t) {
    MinesweeperWorld game = new MinesweeperWorld(16, 16, 30);
    game.bigBang(30 * 30, 16 * 40 + 2 * 20, 0.2);
  }

  //test the CountNeighborMines method
  void testCountNeighborMines(Tester t) {
    Cell c = new Cell(false);
    Cell m1 = new Cell(true);
    Cell m2 = new Cell(true);
    Cell e = new Cell(false);
    c.addNeighbor(m1);
    c.addNeighbor(m2);
    c.addNeighbor(e);

    t.checkExpect(c.countNeighborMines(), 2);

    c = new Cell(false);
    t.checkExpect(c.countNeighborMines(), 0);

    c.addNeighbor(new Cell(true));
    t.checkExpect(c.countNeighborMines(), 1);
  }

  //test the addNeighbor method
  void testAddNeighbor(Tester t) {
    Cell c1 = new Cell(false);
    Cell c2 = new Cell(true);
    t.checkExpect(c1.neighbors.size(), 0);
    c1.addNeighbor(c2);
    t.checkExpect(c1.neighbors.size(), 1);
    t.checkExpect(c1.neighbors.get(0), c2);
  }

  //test the HandLeftClick
  void testHandleLeftClick(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(2, 2, 0, new Random(1));
    Cell c00 = w.board.get(0).get(0);
    Cell c01 = w.board.get(0).get(1);

    w.handleLeftClick(c00);
    t.checkExpect(c00.isRevealed, true);
    t.checkExpect(c01.isRevealed, true);

    MinesweeperWorld w2 = new MinesweeperWorld(2, 2, 1, new Random(2));
    Cell c10 = w2.board.get(1).get(0);
    if (!c10.hasMine) {
      w2.handleLeftClick(c10);
      t.checkExpect(c10.isRevealed, true);
    }

    MinesweeperWorld w3 = new MinesweeperWorld(2, 2, 4, new Random(5));
    Cell c11 = w3.board.get(1).get(1);
    w3.handleLeftClick(c11);
    t.checkExpect(w3.gameOver, c11.hasMine);
  }

  //test the combineRow method
  void testCombineRow(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(1, 1, 0, new Random(1));

    WorldImage img1 = new RectangleImage(10, 20, "solid", Color.RED);
    WorldImage img2 = new RectangleImage(10, 20, "solid", Color.BLUE);
    WorldImage img3 = new RectangleImage(10, 20, "solid", Color.GREEN);

    ArrayList<WorldImage> row1 = new ArrayList<WorldImage>();
    row1.add(img1);
    row1.add(img2);
    row1.add(img3);

    WorldImage combined = w.combineRow(row1);
    t.checkExpect(combined.getWidth(), 30.0);
    t.checkExpect(combined.getHeight(), 20.0);

    ArrayList<WorldImage> empty = new ArrayList<WorldImage>();
    WorldImage result = w.combineRow(empty);
    t.checkExpect(result.getWidth(), 0.0);
    t.checkExpect(result.getHeight(), 0.0);
  }

  //test the combineColumn method
  void testCombineColumn(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(1, 1, 0, new Random(1));

    WorldImage img1 = new RectangleImage(20, 10, "solid", Color.RED);
    WorldImage img2 = new RectangleImage(20, 10, "solid", Color.BLUE);
    WorldImage img3 = new RectangleImage(20, 10, "solid", Color.GREEN);

    ArrayList<WorldImage> col1 = new ArrayList<WorldImage>();
    col1.add(img1);
    col1.add(img2);
    col1.add(img3);

    WorldImage combined = w.combineColumn(col1);
    t.checkExpect(combined.getHeight(), 30.0);
    t.checkExpect(combined.getWidth(), 20.0);

    ArrayList<WorldImage> empty = new ArrayList<WorldImage>();
    WorldImage result = w.combineColumn(empty);
    t.checkExpect(result.getHeight(), 0.0);
    t.checkExpect(result.getWidth(), 0.0);
  }

  //test the hasWon method
  void testHasWon(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(2, 2, 1, new Random(1));
    for (ArrayList<Cell> row : w.board) {
      for (Cell c : row) {
        if (!c.hasMine) {
          c.isRevealed = true;
        }
      }
    }
    t.checkExpect(w.hasWon(), true);

    MinesweeperWorld w2 = new MinesweeperWorld(2, 2, 1, new Random(1));
    t.checkExpect(w2.hasWon(), false);

    for (ArrayList<Cell> row : w2.board) {
      for (Cell c : row) {
        if (!c.hasMine) {
          c.isRevealed = true;
        }
      }
    }
    t.checkExpect(w2.hasWon(), true);
  }

  //test the resetGame method
  void testResetGame(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(2, 2, 1, new Random(1));
    w.handleLeftClick(w.board.get(0).get(0));
    w.resetGame();

    int mineCount = 0;
    for (ArrayList<Cell> row : w.board) {
      for (Cell c : row) {
        if (c.hasMine) {
          mineCount++;
        }
        t.checkExpect(c.isRevealed, false);
        t.checkExpect(c.isFlagged, false);
      }
    }
    t.checkExpect(mineCount, 1);
    t.checkExpect(w.gameOver, false);
    t.checkExpect(w.numClicks, 0);
    t.checkExpect(w.cellsRevealed, 0);
    t.checkExpect(w.tickCount, 0);
  }

  //test the OnTick method
  void testOnTick(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(2, 2, 1, new Random(1));
    int before = w.tickCount;
    w.onTick();
    t.checkExpect(w.tickCount, before + 1);

    w.gameOver = true;
    w.onTick();
    t.checkExpect(w.tickCount, before + 1);

    w.gameOver = false;
    w.onTick();
    t.checkExpect(w.tickCount, before + 2);
  }

  //Test the handleRightClick
  void testHandleRightClick(Tester t) {
    Cell c = new Cell(false);
    t.checkExpect(c.isFlagged, false);
    c.isFlagged = true;
    t.checkExpect(c.isFlagged, true);
    c.isRevealed = true;
    c.isFlagged = false;
    t.checkExpect(c.isFlagged, false);

    MinesweeperWorld w = new MinesweeperWorld(2, 2, 0, new Random(1));
    Cell c0 = w.board.get(0).get(0);
    w.handleRightClick(c0);
    t.checkExpect(c0.isFlagged, true);
    w.handleRightClick(c0);
    t.checkExpect(c0.isFlagged, false);
  }

  //test the RevealFlood method
  void testRevealFlood(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(3, 3, 0, new Random(1));
    Cell start = w.board.get(1).get(1);
    t.checkExpect(start.isRevealed, false);
    w.revealFlood(start);
    for (ArrayList<Cell> row : w.board) {
      for (Cell c : row) {
        t.checkExpect(c.isRevealed, true);
      }
    }

    MinesweeperWorld w2 = new MinesweeperWorld(3, 3, 1, new Random(5));
    Cell center = w2.board.get(1).get(1);
    w2.revealFlood(center);
    t.checkExpect(center.isRevealed, true);
  }

  //test the onMouseClicked method
  void testOnMouseClicked(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(3, 3, 0, new Random(1));
    Posn p = new Posn(20, 60); 
    w.onMouseClicked(p, "LeftButton");
    int revealed = w.countRevealed();
    t.checkExpect(revealed > 0, true);

    Posn p2 = new Posn(1000, 1000); 
    w.onMouseClicked(p2, "RightButton");
    t.checkExpect(w.countRevealed(), revealed);

    Posn p3 = new Posn(40, 60);
    w.onMouseClicked(p3, "RightButton");
    t.checkExpect(w.board.get(1).get(2).isFlagged, false);
  }

  //test countRevealed method
  void testCountRevealed(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(2, 2, 0, new Random(1));
    t.checkExpect(w.countRevealed(), 0);
    w.board.get(0).get(0).isRevealed = true;
    t.checkExpect(w.countRevealed(), 1);
    w.board.get(0).get(1).isRevealed = true;
    t.checkExpect(w.countRevealed(), 2);
  }

  //test setDifficulty indirectly via onKeyEvent
  void testOnKeyEvent(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(2, 2, 0, new Random(1));
    w.onKeyEvent("1");
    t.checkExpect(w.rows, 16);
    t.checkExpect(w.cols, 16);
    t.checkExpect(w.numMines, 30);

    w.onKeyEvent("2");
    t.checkExpect(w.cols, 30);
    t.checkExpect(w.numMines, 50);

    w.onKeyEvent("3");
    t.checkExpect(w.rows, 30);
    t.checkExpect(w.cols, 40);
    t.checkExpect(w.numMines, 70);
  }

  //test the draw method
  void testDraw(Tester t) {
    Cell unrevealed = new Cell(false);
    WorldImage expected = new OverlayImage(
        new RectangleImage(20, 20, "outline", Color.GRAY),
        new RectangleImage(20, 20, "solid", Color.DARK_GRAY));
    t.checkExpect(unrevealed.draw(20), expected);

    Cell flagged = new Cell(false);
    flagged.isFlagged = true;
    WorldImage expectedFlagged = new OverlayImage(
        new RectangleImage(20, 20, "outline", Color.GRAY),
        new OverlayImage(
            new TextImage("F", 20 / 1.5, Color.ORANGE),
            new RectangleImage(20, 20, "solid", Color.DARK_GRAY)));
    t.checkExpect(flagged.draw(20), expectedFlagged);
  }

  //test the makesceen method
  void testMakeSceneSimple(Tester t) {
    MinesweeperWorld w = new MinesweeperWorld(1, 1, 0, new Random(1));
    w.tickCount = 20;
    w.numClicks = 3;
    w.cellsRevealed = 1;

    WorldScene expected = new WorldScene(20, 20 + 40);
    WorldImage board = w.buildBoardImage(20);
    expected.placeImageXY(board, 10, 10 + 40);

    WorldImage info = new TextImage("Mines: 0   Clicks: 3   Revealed: 1   Time: 2s",
        14, Color.BLACK);
    expected.placeImageXY(info, 10, 20);

    t.checkExpect(w.makeScene(), expected);
  }
} 