import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class PacManGame extends JFrame {
    private static final int CELL_SIZE = 20;
    private static final int MAZE_WIDTH = 28;
    private static final int MAZE_HEIGHT = 31;
    private static final int WINDOW_WIDTH = MAZE_WIDTH * CELL_SIZE;
    private static final int WINDOW_HEIGHT = MAZE_HEIGHT * CELL_SIZE + 50;
    
    private GamePanel gamePanel;
    private Timer gameTimer;
    private Random random;
    
    // Game state
    private boolean gameRunning = true;
    private boolean gameWon = false;
    private boolean gameLost = false;
    private int score = 0;
    private int powerModeTime = 0;
    private static final int POWER_MODE_DURATION = 600; // 10 seconds at 60 FPS
    
    // Game objects
    private PacMan pacman;
    private ArrayList<Ghost> ghosts;
    private ArrayList<Point> pellets;
    private ArrayList<Point> powerPellets;
    
    // Maze layout (0 = empty, 1 = wall, 2 = pellet, 3 = power pellet)
    private int[][] maze = {
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
        {1,2,2,2,2,2,2,2,2,2,2,2,2,1,1,2,2,2,2,2,2,2,2,2,2,2,2,1},
        {1,2,1,1,1,1,2,1,1,1,1,1,2,1,1,2,1,1,1,1,1,2,1,1,1,1,2,1},
        {1,3,1,0,0,1,2,1,0,0,0,1,2,1,1,2,1,0,0,0,1,2,1,0,0,1,3,1},
        {1,2,1,1,1,1,2,1,1,1,1,1,2,1,1,2,1,1,1,1,1,2,1,1,1,1,2,1},
        {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
        {1,2,1,1,1,1,2,1,1,2,1,1,1,1,1,1,1,1,2,1,1,2,1,1,1,1,2,1},
        {1,2,2,2,2,2,2,1,1,2,2,2,2,1,1,2,2,2,2,1,1,2,2,2,2,2,2,1},
        {1,1,1,1,1,1,2,1,1,1,1,1,0,1,1,0,1,1,1,1,1,2,1,1,1,1,1,1},
        {0,0,0,0,0,1,2,1,1,0,0,0,0,0,0,0,0,0,0,1,1,2,1,0,0,0,0,0},
        {0,0,0,0,0,1,2,1,1,0,1,1,1,0,0,1,1,1,0,1,1,2,1,0,0,0,0,0},
        {1,1,1,1,1,1,2,1,1,0,1,0,0,0,0,0,0,1,0,1,1,2,1,1,1,1,1,1},
        {0,0,0,0,0,0,2,0,0,0,1,0,0,0,0,0,0,1,0,0,0,2,0,0,0,0,0,0},
        {1,1,1,1,1,1,2,1,1,0,1,0,0,0,0,0,0,1,0,1,1,2,1,1,1,1,1,1},
        {0,0,0,0,0,1,2,1,1,0,1,1,1,1,1,1,1,1,0,1,1,2,1,0,0,0,0,0},
        {0,0,0,0,0,1,2,1,1,0,0,0,0,0,0,0,0,0,0,1,1,2,1,0,0,0,0,0},
        {1,1,1,1,1,1,2,1,1,1,1,1,0,1,1,0,1,1,1,1,1,2,1,1,1,1,1,1},
        {1,2,2,2,2,2,2,1,1,2,2,2,2,1,1,2,2,2,2,1,1,2,2,2,2,2,2,1},
        {1,2,1,1,1,1,2,1,1,2,1,1,1,1,1,1,1,1,2,1,1,2,1,1,1,1,2,1},
        {1,2,2,2,2,2,2,2,2,2,2,2,2,1,1,2,2,2,2,2,2,2,2,2,2,2,2,1},
        {1,2,1,1,1,1,2,1,1,1,1,1,2,1,1,2,1,1,1,1,1,2,1,1,1,1,2,1},
        {1,3,1,0,0,1,2,1,0,0,0,1,2,1,1,2,1,0,0,0,1,2,1,0,0,1,3,1},
        {1,2,1,1,1,1,2,1,1,1,1,1,2,1,1,2,1,1,1,1,1,2,1,1,1,1,2,1},
        {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
    };
    
    public PacManGame() {
        setTitle("Pac-Man Game");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        random = new Random();
        initializeGame();
        
        gamePanel = new GamePanel();
        add(gamePanel);
        
        gameTimer = new Timer(16, e -> updateGame()); // ~60 FPS
        gameTimer.start();
        
        addKeyListener(new GameKeyListener());
        setFocusable(true);
    }
    
    private void initializeGame() {
        // Initialize Pac-Man at starting position
        pacman = new PacMan(14, 17);
        
        // Initialize ghosts
        ghosts = new ArrayList<>();
        ghosts.add(new Ghost(13, 11, Color.RED));
        ghosts.add(new Ghost(14, 11, Color.PINK));
        
        // Initialize pellets and power pellets
        pellets = new ArrayList<>();
        powerPellets = new ArrayList<>();
        
        for (int y = 0; y < maze.length; y++) {
            for (int x = 0; x < maze[y].length; x++) {
                if (maze[y][x] == 2) {
                    pellets.add(new Point(x, y));
                } else if (maze[y][x] == 3) {
                    powerPellets.add(new Point(x, y));
                }
            }
        }
    }
    
    private void updateGame() {
        if (!gameRunning) return;
        
        // Update Pac-Man
        pacman.move();
        
        // Update ghosts
        for (Ghost ghost : ghosts) {
            if (ghost.isActive()) {
                ghost.move();
            } else if (ghost.getRespawnTimer() <= 0) {
                ghost.respawn();
            } else {
                ghost.updateRespawnTimer();
            }
        }
        
        // Check pellet collisions
        checkPelletCollisions();
        
        // Check ghost collisions
        checkGhostCollisions();
        
        // Update power mode
        if (powerModeTime > 0) {
            powerModeTime--;
            if (powerModeTime == 0) {
                for (Ghost ghost : ghosts) {
                    ghost.setVulnerable(false);
                }
            }
        }
        
        // Check win condition
        if (pellets.isEmpty() && powerPellets.isEmpty()) {
            gameWon = true;
            gameRunning = false;
        }
        
        gamePanel.repaint();
    }
    
    private void checkPelletCollisions() {
        // Check regular pellets
        for (int i = pellets.size() - 1; i >= 0; i--) {
            Point pellet = pellets.get(i);
            if (pacman.getX() == pellet.x && pacman.getY() == pellet.y) {
                pellets.remove(i);
                score += 10;
            }
        }
        
        // Check power pellets
        for (int i = powerPellets.size() - 1; i >= 0; i--) {
            Point powerPellet = powerPellets.get(i);
            if (pacman.getX() == powerPellet.x && pacman.getY() == powerPellet.y) {
                powerPellets.remove(i);
                score += 50;
                powerModeTime = POWER_MODE_DURATION;
                for (Ghost ghost : ghosts) {
                    ghost.setVulnerable(true);
                }
            }
        }
    }
    
    private void checkGhostCollisions() {
        for (Ghost ghost : ghosts) {
            if (ghost.isActive() && pacman.getX() == ghost.getX() && pacman.getY() == ghost.getY()) {
                if (powerModeTime > 0) {
                    // Pac-Man eats ghost
                    ghost.setActive(false);
                    score += 50;
                } else {
                    // Ghost catches Pac-Man
                    gameLost = true;
                    gameRunning = false;
                }
            }
        }
    }
    
    private class GamePanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw background
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, getWidth(), getHeight());
            
            // Draw maze
            drawMaze(g2d);
            
            // Draw pellets
            drawPellets(g2d);
            
            // Draw power pellets
            drawPowerPellets(g2d);
            
            // Draw Pac-Man
            drawPacMan(g2d);
            
            // Draw ghosts
            drawGhosts(g2d);
            
            // Draw score
            drawScore(g2d);
            
            // Draw game over message
            if (gameWon || gameLost) {
                drawGameOverMessage(g2d);
            }
        }
        
        private void drawMaze(Graphics2D g2d) {
            g2d.setColor(Color.BLUE);
            for (int y = 0; y < maze.length; y++) {
                for (int x = 0; x < maze[y].length; x++) {
                    if (maze[y][x] == 1) {
                        g2d.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    }
                }
            }
        }
        
        private void drawPellets(Graphics2D g2d) {
            g2d.setColor(Color.WHITE);
            for (Point pellet : pellets) {
                g2d.fillOval(pellet.x * CELL_SIZE + CELL_SIZE/2 - 2, 
                            pellet.y * CELL_SIZE + CELL_SIZE/2 - 2, 4, 4);
            }
        }
        
        private void drawPowerPellets(Graphics2D g2d) {
            g2d.setColor(Color.WHITE);
            for (Point powerPellet : powerPellets) {
                g2d.fillOval(powerPellet.x * CELL_SIZE + CELL_SIZE/2 - 6, 
                            powerPellet.y * CELL_SIZE + CELL_SIZE/2 - 6, 12, 12);
            }
        }
        
        private void drawPacMan(Graphics2D g2d) {
            g2d.setColor(Color.YELLOW);
            int x = pacman.getX() * CELL_SIZE + CELL_SIZE/2;
            int y = pacman.getY() * CELL_SIZE + CELL_SIZE/2;
            g2d.fillOval(x - CELL_SIZE/3, y - CELL_SIZE/3, CELL_SIZE*2/3, CELL_SIZE*2/3);
        }
        
        private void drawGhosts(Graphics2D g2d) {
            for (Ghost ghost : ghosts) {
                if (ghost.isActive()) {
                    if (powerModeTime > 0) {
                        g2d.setColor(Color.BLUE);
                    } else {
                        g2d.setColor(ghost.getColor());
                    }
                    int x = ghost.getX() * CELL_SIZE + CELL_SIZE/2;
                    int y = ghost.getY() * CELL_SIZE + CELL_SIZE/2;
                    g2d.fillOval(x - CELL_SIZE/3, y - CELL_SIZE/3, CELL_SIZE*2/3, CELL_SIZE*2/3);
                }
            }
        }
        
        private void drawScore(Graphics2D g2d) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            g2d.drawString("Score: " + score, 10, WINDOW_HEIGHT - 30);
        }
        
        private void drawGameOverMessage(Graphics2D g2d) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            String message = gameWon ? "You Win!" : "Game Over!";
            FontMetrics fm = g2d.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(message)) / 2;
            int y = getHeight() / 2;
            g2d.drawString(message, x, y);
        }
    }
    
    private class GameKeyListener extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            if (!gameRunning) return;
            
            switch (e.getKeyCode()) {
                case KeyEvent.VK_UP:
                    pacman.setDirection(0, -1);
                    break;
                case KeyEvent.VK_DOWN:
                    pacman.setDirection(0, 1);
                    break;
                case KeyEvent.VK_LEFT:
                    pacman.setDirection(-1, 0);
                    break;
                case KeyEvent.VK_RIGHT:
                    pacman.setDirection(1, 0);
                    break;
            }
        }
    }
    
    // Pac-Man class
    private class PacMan {
        private int x, y;
        private int dx, dy;
        
        public PacMan(int x, int y) {
            this.x = x;
            this.y = y;
            this.dx = 0;
            this.dy = 0;
        }
        
        public void move() {
            int newX = x + dx;
            int newY = y + dy;
            
            if (newX >= 0 && newX < MAZE_WIDTH && newY >= 0 && newY < MAZE_HEIGHT) {
                if (maze[newY][newX] != 1) {
                    x = newX;
                    y = newY;
                }
            }
        }
        
        public void setDirection(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
        
        public int getX() { return x; }
        public int getY() { return y; }
    }
    
    // Ghost class
    private class Ghost {
        private int x, y;
        private int dx, dy;
        private Color color;
        private boolean active = true;
        private boolean vulnerable = false;
        private int respawnTimer = 0;
        private static final int RESPAWN_TIME = 300; // 5 seconds
        
        public Ghost(int x, int y, Color color) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.dx = 1;
            this.dy = 0;
        }
        
        public void move() {
            // Simple random movement
            if (random.nextInt(20) == 0) {
                changeDirection();
            }
            
            int newX = x + dx;
            int newY = y + dy;
            
            if (newX >= 0 && newX < MAZE_WIDTH && newY >= 0 && newY < MAZE_HEIGHT) {
                if (maze[newY][newX] != 1) {
                    x = newX;
                    y = newY;
                } else {
                    changeDirection();
                }
            } else {
                changeDirection();
            }
        }
        
        private void changeDirection() {
            int[][] directions = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
            int[] newDir = directions[random.nextInt(directions.length)];
            dx = newDir[0];
            dy = newDir[1];
        }
        
        public void setVulnerable(boolean vulnerable) {
            this.vulnerable = vulnerable;
        }
        
        public void setActive(boolean active) {
            this.active = active;
            if (!active) {
                respawnTimer = RESPAWN_TIME;
            }
        }
        
        public void respawn() {
            x = 13 + random.nextInt(2);
            y = 11;
            active = true;
            respawnTimer = 0;
        }
        
        public void updateRespawnTimer() {
            if (respawnTimer > 0) {
                respawnTimer--;
            }
        }
        
        public int getX() { return x; }
        public int getY() { return y; }
        public Color getColor() { return color; }
        public boolean isActive() { return active; }
        public int getRespawnTimer() { return respawnTimer; }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new PacManGame().setVisible(true);
        });
    }
}
