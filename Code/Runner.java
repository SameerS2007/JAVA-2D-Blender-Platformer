import javax.swing.*;
import java.awt.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.imageio.ImageIO;

import java.io.File;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class Runner extends JPanel {
    Image BG;
    Image UI;
    Image HomeScreen;
    Image start;
    Image lSelect;
    Image UIBG;
    Image L1;
    Image L2;
    Image L3;
    Image L4;
    Image back;
    Image locked;
    Image pause;
    Image quit;
    Image mainMenu;
    Image Win;
    static AudioManager dj;
    static Level gameLevel;
    Player player;

    static int level;
    ArrayList<String> unlockedLevels = new ArrayList<String>();

    ArrayList<WallTile> collision = new ArrayList<WallTile>();
    public static int end = 0;

    //loads images and other variables
    public Runner() throws IOException, FileNotFoundException{
        dj = new AudioManager();
        setOpaque(false);
        try {
            BG = ImageIO.read(new File("Drawings/BG.png"));
            UI = ImageIO.read(new File("Drawings/TopUI.png"));
            HomeScreen = ImageIO.read(new File("Drawings/HomeScreen.png"));
            start = ImageIO.read(new File("Drawings/NewGame.png"));
            lSelect = ImageIO.read(new File("Drawings/LevelSelect.png"));
            UIBG = ImageIO.read(new File("Drawings/Screen.png"));
            L1 = ImageIO.read(new File("Drawings/Level1Pic.png"));
            L2 = ImageIO.read(new File("Drawings/Level2Pic.png"));
            L3 = ImageIO.read(new File("Drawings/Level3Pic.png"));
            L4 = ImageIO.read(new File("Drawings/Level4Pic.png"));
            back = ImageIO.read(new File("Drawings/Back.png"));
            locked = ImageIO.read(new File("Drawings/Locked.png"));
            pause = ImageIO.read(new File("Drawings/Pause.png"));
            quit = ImageIO.read(new File("Drawings/Quit.png"));
            mainMenu = ImageIO.read(new File("Drawings/MainMenu.png"));
            Win = ImageIO.read(new File("Drawings/YouWin.png"));
        }catch(IOException e) {
            e.printStackTrace();
        }
        

        level = 1;
        unlockedLevels.add("l1");
        gameLevel = new Level(level);
        player = gameLevel.player;

        //creates the keyListener
        addKeyListener(new KeyListener() {
            
			@Override
			public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    gameLevel = new Level(level);
                }
				player.movement(e, "pressed");
            }

            @Override
			public void keyTyped(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e){
                player.movement(e, "released");
			}

        });
        setFocusable(true);
    }
    
    @Override
    //draws the bg
	public void paintComponent(Graphics g) {
		g.drawImage(BG, 0,0,null);
        gameLevel.paintComponent(g);
	}

    public static void main(String[] args) throws InterruptedException, FileNotFoundException, IOException, LineUnavailableException, UnsupportedAudioFileException
    {
        //creates the frame
        JFrame frame = new JFrame("Gaming");
        frame.getContentPane().setBackground(new Color(0, 0, 0, 0));
        Runner runner = new Runner();   

        int width = 1920;
        int height = 1080;
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setLayout(new BorderLayout());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setResizable(false);

        //creates all the panels from their methods
        JPanel mainPanel = new JPanel(new CardLayout());

        JPanel topPanel = createTop(runner, mainPanel);

        JPanel homeScreen = createHome(runner, mainPanel);
        homeScreen.setPreferredSize(new Dimension(1920,1080));

        JPanel lSelectScreen = createLSelect(runner, mainPanel);
        lSelectScreen.setPreferredSize(new Dimension(1920,1080));

        JPanel pauseScreen = createPause(runner, mainPanel);
        pauseScreen.setPreferredSize(new Dimension(1920,1080));

        mainPanel.add(homeScreen, "homeScreen");
        mainPanel.add(topPanel, "topPanel");
        mainPanel.add(lSelectScreen, "lSelectScreen");
        mainPanel.add(pauseScreen, "pauseScreen");

        frame.add(mainPanel, BorderLayout.NORTH);

        long lastTime = System.nanoTime();
        final double amountOfTicks = 60.0;
        double ns = 1000000000 / amountOfTicks;
        double delta = 0;
        //musicccc
        Runner.dj.playBGM("menu.wav");

        //game loop
        while(end == 0 || end == 1 || end == 2){
            long now = System.nanoTime();
            delta += (now-lastTime) / ns;
            lastTime = now;


            //redraw
            if (delta >= 1) {
                runner.revalidate();
                mainPanel.repaint();
               
                if (!runner.player.equals(gameLevel.player)) runner.player = gameLevel.player; 

                
                delta--;
            }

            //updates the health
            if (gameLevel != null) {
                for (Component comp : topPanel.getComponents()) {
                    if (comp instanceof JLabel && "health".equals(comp.getName())) {
                        JLabel healthLabel = (JLabel) comp;
                        SwingUtilities.invokeLater(() -> healthLabel.setText(String.valueOf(gameLevel.player.health)));
                    }
                }
            }
            
            //this means go back to menu
            if (Runner.end == 1) {
                ((CardLayout)(mainPanel.getLayout())).show(mainPanel, "homeScreen");
                end = 0;
            }

            //this means go to the next level
            if (Runner.end == 2) {
                Runner.dj.playEffect("levelComplete.wav");
                level++;
                runner.unlockedLevels.add("l" + level);
                gameLevel = new Level(level);
                if (level == 4) {
                    Runner.dj.playBGM("boss.wav");
                }else {
                    Runner.dj.playBGM("easy.wav");
                }
                end = 0;
            }
            
            Thread.sleep(10);
        }

        //this is if you win the game
        if (Runner.end == 3) {
            JPanel win = new JPanel() {
                @Override
                public void paintComponent(Graphics g) {
                    g.drawImage(runner.Win, 0, 0, 1920, 1080, null);
                }
            };
            Runner.dj.stopBGM();
            Runner.dj.playEffect("win.wav");

            mainPanel.add(win, "win");
            ((CardLayout)mainPanel.getLayout()).show(mainPanel, "win");

            Thread.sleep(3000);
        }

        System.exit(0);
        
    }


    //creates the Home UI with images and buttons
    public static JPanel createHome(Runner runner, JPanel mainPanel) {
        JPanel homeScreen = new JPanel(null) {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.HomeScreen, 0, 0, null);
            }
        };

        JButton start = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.start, 0, 0, null);
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }
            }
        };

        JButton lSelect = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.lSelect, 0, 0, null);
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }
            }
        };

        JButton quit = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.quit, 0, 0, null);
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }
            }
        };

        start.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "topPanel");
            gameLevel = new Level(1);
            runner.requestFocusInWindow();
            Runner.dj.playBGM("easy.wav");
        });

        lSelect.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "lSelectScreen");
        });

        quit.addActionListener(e -> {
            Runner.end = 4;
        });


        start.setBounds(new Rectangle(700, 300, runner.start.getWidth(null), runner.start.getHeight(null)));
        lSelect.setBounds(new Rectangle(650, 500, runner.lSelect.getWidth(null), runner.lSelect.getHeight(null)));
        quit.setBounds(new Rectangle(700, 700, runner.quit.getWidth(null), runner.quit.getHeight(null)));

        start.setBorder(null);
        lSelect.setBorder(null);
        quit.setBorder(null);

        homeScreen.add(start);
        homeScreen.add(lSelect);
        homeScreen.add(quit);

        return homeScreen;
    }


    //creates the GameUI with the game as well (top bar + game)
    public static JPanel createTop(Runner runner, JPanel mainPanel) {
        JPanel topPanel = new JPanel(null) {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(runner.UI, 0, 0, runner.UI.getWidth(null), runner.UI.getHeight(null), null);
            }
        };

        topPanel.setPreferredSize(new Dimension(1920, runner.UI.getHeight(null)));

        ImageIcon juices = new ImageIcon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y){
                for (int i = 0; i < 3; i++) {
                    g.setColor(Color.BLACK);
                    String s = null;
                    if (Player.getPlayer().juices.size() > i) {
                        s = Player.getPlayer().juices.get(i);
                    }
                    
                    if (s != null) {
                        if (s.equals("apple")) {
                            g.setColor(Color.RED);
                            g.fillRect(x + i*59, y, 31, 34);
                        }
                        else if (s.equals("orange")) {
                            g.setColor(Color.ORANGE);
                            g.fillRect(x + i*59, y, 31, 34);
                        }
                        else if (s.equals("lemon")) {
                            g.setColor(Color.YELLOW);
                            g.fillRect(x + i*59, y, 31, 34);
                        }
                        else if (s.equals("mango")) {
                            g.setColor(Color.ORANGE);
                            g.fillRect(x + i*59, y, 31, 34);
                            g.setColor(Color.YELLOW);
                            g.fillOval(x + i*59+8, y+7, 15, 15);

                        }
                        else if (s.equals("grape")) {
                            g.setColor(new Color(128, 0, 128));
                            g.fillRect(x + i*59, y, 31, 34);
                        }
                    }
                
                }
            }

            @Override
            public int getIconWidth() {
                return 100; // Width of the icon
            }

            @Override
            public int getIconHeight() {
                return 40; // Height of the icon
            }
        };

        JLabel labelJuice = new JLabel(juices);
        labelJuice.setOpaque(false);
        labelJuice.setBounds(1562,-73,300,230);

        JLabel healthBox = new JLabel("", SwingConstants.CENTER) {
            @Override
            public void paintComponent(Graphics g) {
                g.setColor(Color.RED);
                g.fillRect(93, 15, Player.getPlayer().health*21, 54);
            }
        };

        JButton pause = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.pause, 0, 0, null);
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20); // 30 is the corner radius
                }
            }
        };

        pause.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "pauseScreen");
            runner.requestFocusInWindow();
        });

        pause.setBounds(1000,0,runner.pause.getWidth(null),runner.pause.getHeight(null));
        pause.setOpaque(false);
        pause.setBorder(null);

        healthBox.setOpaque(false);
        healthBox.setBounds(0,0, 600, 80);

        JLabel healthLabel = new JLabel("", SwingConstants.CENTER);
        healthLabel.setFont(new Font("Arial", Font.BOLD, 28));
        healthLabel.setBounds(385, 19, 150,50);
        healthLabel.setBackground(null);
        healthLabel.setForeground(Color.BLACK);
        healthLabel.setOpaque(false);
        healthLabel.setName("health");
        
        runner.setBounds(0,runner.UI.getHeight(null),1920,1080 - runner.UI.getHeight(null));

        
        topPanel.add(runner, BorderLayout.CENTER);
        topPanel.add(healthLabel);
        topPanel.add(healthBox);
        
        topPanel.add(labelJuice);
        topPanel.add(pause);

        topPanel.setOpaque(false);

        return topPanel;
    }

    //creates the level Select menu
    public static JPanel createLSelect(Runner runner, JPanel mainPanel) {
        JPanel lSelectScreen = new JPanel(null) {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.UIBG, 0, 0, null);
            }
        };

        JButton back = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.back, 0, 0, null);
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }

            }
        };

        JButton l1 = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.L1, 0, 0, null);
                if (getModel().isRollover()  && runner.unlockedLevels.contains("l1")) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }

                if (!runner.unlockedLevels.contains("l1")) {
                    g.drawImage(runner.locked, 0, 0, null);
                }
            }
        };

        JButton l2 = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.L2, 0, 0, null);
                if (getModel().isRollover() && runner.unlockedLevels.contains("l2")) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }

                if (!runner.unlockedLevels.contains("l2")) {
                    g.drawImage(runner.locked, 0, 0, null);
                }
            }
        };

        JButton l3 = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.L3, 0, 0, null);
                if (getModel().isRollover() && runner.unlockedLevels.contains("l3")) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }

                if (!runner.unlockedLevels.contains("l3")) {
                    g.drawImage(runner.locked, 0, 0, null);
                }
            }
        };

        JButton l4 = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.L4, 0, 0, null);
                if (getModel().isRollover() && runner.unlockedLevels.contains("l4")) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }

                if (!runner.unlockedLevels.contains("l4")) {
                    g.drawImage(runner.locked, 0, 0, null);
                }
            }
        };

        back.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "homeScreen");
            runner.requestFocusInWindow();
        });

        l1.addActionListener(e -> {
            if (runner.unlockedLevels.contains("l1")) {
                Runner.level = 1;
                gameLevel = new Level(Runner.level);
                CardLayout cl = (CardLayout) mainPanel.getLayout();
                cl.show(mainPanel, "topPanel");
                runner.requestFocusInWindow();
                Runner.dj.playBGM("easy.wav");
            }
        });

        l2.addActionListener(e -> {
            if (runner.unlockedLevels.contains("l2")) {
                Runner.level = 2;
                gameLevel = new Level(Runner.level);
                CardLayout cl = (CardLayout) mainPanel.getLayout();
                cl.show(mainPanel, "topPanel");
                runner.requestFocusInWindow();
                Runner.dj.playBGM("easy.wav");
            }
        });

        l3.addActionListener(e -> {
            if (runner.unlockedLevels.contains("l3")) {
                Runner.level = 3;
                gameLevel = new Level(Runner.level);
                CardLayout cl = (CardLayout) mainPanel.getLayout();
                cl.show(mainPanel, "topPanel");
                runner.requestFocusInWindow();
                Runner.dj.playBGM("easy.wav");
            }
        });

        l4.addActionListener(e -> {
            if (runner.unlockedLevels.contains("l4")) {
                Runner.level = 4;
                gameLevel = new Level(Runner.level);
                CardLayout cl = (CardLayout) mainPanel.getLayout();
                cl.show(mainPanel, "topPanel");
                runner.requestFocusInWindow();
                Runner.dj.playBGM("boss.wav");
            }
        });

        back.setBounds(new Rectangle(10, 10, runner.back.getWidth(null), runner.back.getHeight(null)));
        l1.setBounds(new Rectangle(200, 300, runner.L1.getWidth(null), runner.L1.getHeight(null)));
        l2.setBounds(new Rectangle(500, 300, runner.L2.getWidth(null), runner.L2.getHeight(null)));
        l3.setBounds(new Rectangle(800, 300, runner.L3.getWidth(null), runner.L3.getHeight(null)));
        l4.setBounds(new Rectangle(1100, 300, runner.L3.getWidth(null), runner.L3.getHeight(null)));

        back.setBorder(null);
        l1.setBorder(null);
        l2.setBorder(null);
        l3.setBorder(null);
        l4.setBorder(null);

        lSelectScreen.add(back);
        lSelectScreen.add(l1);
        lSelectScreen.add(l2);
        lSelectScreen.add(l3);
        lSelectScreen.add(l4);

        return lSelectScreen;
    }


    //creates the pause menu
    public static JPanel createPause(Runner runner, JPanel mainPanel) {
        JPanel pauseScreen = new JPanel(null) {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.UIBG, 0, 0, null);
            }
        };

        JButton back = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.back, 0, 0, null);
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }

            }
        };

        JButton quit = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.quit, 0, 0, null);
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }
            }
        };

        JButton mainMenu = new JButton() {
            @Override
            public void paintComponent(Graphics g) {
                g.drawImage(runner.mainMenu, 0, 0, null);
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
                    // Set the glow color and transparency
                    g2d.setColor(new Color(255, 255, 0, 128)); // Semi-transparent yellow
                    g2d.setStroke(new BasicStroke(4)); // Thickness of the border
        
                    // Draw a rounded rectangle to match the button shape
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 200, 200); // 30 is the corner radius
                }
            }
        };

        quit.addActionListener(e -> {
            Runner.end = 4;
        });

        mainMenu.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "homeScreen");
            Runner.dj.playBGM("menu.wav");
        });

        back.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "topPanel");
            runner.requestFocusInWindow();
        });

        back.setBounds(new Rectangle(10, 10, runner.back.getWidth(null), runner.back.getHeight(null)));
        quit.setBounds(new Rectangle(700, 300, runner.quit.getWidth(null), runner.quit.getHeight(null)));
        mainMenu.setBounds(new Rectangle(600, 500, runner.mainMenu.getWidth(null), runner.mainMenu.getHeight(null)));

        back.setBorder(null);
        mainMenu.setBorder(null);
        quit.setBorder(null);

        pauseScreen.add(back);
        pauseScreen.add(mainMenu);
        pauseScreen.add(quit);

        return pauseScreen;
    }

}