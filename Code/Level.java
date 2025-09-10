import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.io.*;

import javax.imageio.ImageIO;
import javax.swing.JPanel;


public class Level extends JPanel {
    Player player;
    int level;
    int l4Counter = 1;
    static int lX;
    static int lY;


    public Level(int level){
        lX = 0;
        lY = 0;
        this.level = level;
        try {
            createLevel(level);
        }
        catch (Exception e) {
            System.out.println(e);
        }

    }


    //keep track of the staring loc - for level 4
    public static void moveL(int xChange, int yChange){
        lX += xChange;
        lY += yChange;
    }
    //creates the level
    public void createLevel(int level) throws FileNotFoundException, IOException{
        Enemy.enemies = new ArrayList<Enemy>();
        WallTile.tiles = new ArrayList<WallTile>();
        Shockwave.shockwaves = new ArrayList<Shockwave>();
        GrapeBomb.grapeBombs = new ArrayList<GrapeBomb>();
        player = new Player(600, 600);

        //300, -5700
        readTileMap("TileMaps/lvl" + level + ".png", 300,-5700);
    }

    @Override
    //draw everything - all of it
	public void paintComponent(Graphics g) {
		super.paintComponent(g);

        //if on level 4, spawn enemies in waves, based on the moving location, and if all the enemies are cleared
        try {
            if (level == 4 && Enemy.getEnemies().size() == 0 && l4Counter < 6) {
                readTileMap("TileMaps/lvl4" + l4Counter + ".png", 300 + lX, -5700 + lY);
                l4Counter++;
            }
        }
        catch (Exception e) {
            System.out.println("Error oo spooky");
        }

        //draw it ALL
		Graphics2D g2d = (Graphics2D) g;
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
		RenderingHints.VALUE_ANTIALIAS_ON);
        ArrayList<WallTile> wArray = copyArray(WallTile.getTiles());
        for (WallTile wt : wArray) {
            wt.paintComponent(g2d);
        }
        ArrayList<Enemy> eArray = copyArray(Enemy.getEnemies());
        for (Enemy e : eArray) {
            e.paintComponent(g2d);
        }
        ArrayList<GrapeBomb> gbArray = copyArray(GrapeBomb.getGrapes());
        for (GrapeBomb gb : gbArray) {
            gb.paintComponent(g2d);
        }
        ArrayList<Shockwave> sArray = copyArray(Shockwave.getShockwaves());
        for (Shockwave sw : sArray) {
            sw.paintComponent(g2d);
        }
        player.paintComponent(g2d);
	}


    //copies array for Concurrent Modification Exception
    public <T> ArrayList<T> copyArray(ArrayList<T> a) {
        ArrayList<T> aL = new ArrayList<T>();
        for (T e : a) {
            aL.add(e);
        }
        return aL;
    }

    //use cool pixel reading to read an image and convert it to tiles and enemies
    public void readTileMap(String fileName, int startX, int startY) throws FileNotFoundException, IOException {
        int size = 75;
        BufferedImage map = ImageIO.read(new File(fileName));
        int width = map.getWidth();
        int height = map.getHeight();

        //iterate through each pixel
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                //get the bitcode of a specific pixel
                int pColor = map.getRGB(x, y);

                //the bitcode is split very specifically - extract certain sections to find the colors 
                int red = (pColor >> 16) & 0xFF;
                int green = (pColor >> 8) & 0xFF;
                int blue = pColor & 0xFF;
                
                //level 4 has special tiles - overall use colors (with a little bit of deviation allowed) to create tiles and enemies
                if (level == 4) {
                    if (red < 3 && green < 3 && blue < 3) {
                        new WallTile(41, "", x*(size)+startX,y*(size)+startY);
                    }
                    if (red > 252 && green > 252 && blue > 252) {
                        new WallTile(42, "", x*(size)+startX,y*(size)+startY);
                    }
                }
                else {
                    if (red > 31 && red < 37 && green > 174  && green < 180 && blue > 73 && blue < 79) {
                        new WallTile(2, "", x*(size)+startX,y*(size)+startY);
                    }
                    if (red > 153 && red < 159 && green > 87 && green < 93 && blue > 58 && blue < 64) {
                        new WallTile(1, "", x*(size)+startX,y*(size)+startY);
                    }
                    if (red > 177 && red < 183 && green > 177  && green < 183 && blue > 177 && blue < 183) {
                        new WallTile(3, "", x*(size)+startX,y*(size)+startY);
                    }
                    if (red < 3 && green > 252 && blue > 218 && blue < 224) {
                        new WallTile(666, "breakable", x*(size)+startX,y*(size)+startY);
                    }
                    if (red > 150 && red < 156 && green < 3 && blue > 45 && blue < 51) {
                        new WallTile(999, "", x*(size)+startX,y*(size)+startY);
                    }
                    if (red > 67 && red < 73 && green > 67 && green < 73 && blue > 68 && blue < 74) {
                        new WallTile(4, "", x*(size)+startX,y*(size)+startY);
                    }
                }
                
                if (red > 150 && red < 156 && green < 3 && blue > 45 && blue < 51) {
                    new WallTile(999, "", x*(size)+startX,y*(size)+startY);
                }
                if (red > 234 && red < 240 && green > 25 && green < 31 && blue > 33 && blue < 39) {
                    new Apple(x*(size)+startX, y*(size)+startY);
                }
                if (red > 252 && green > 123 && green < 129 && blue < 3) {
                    new Orange(x*(size)+startX, y*(size)+startY);
                }
                if (red > 252 && green > 231 && green < 237 && blue < 3) {
                    new Lemon(x*(size)+startX, y*(size)+startY);
                }
                if (red > 91 && red < 97 && green > 25 && green < 31 && blue > 232 && blue < 238) {
                    new Grape(x*(size)+startX, y*(size)+startY);
                }
                if (red > 252 && green < 3 && blue > 222 && blue < 228) {
                    new Mango(x*(size)+startX, y*(size)+startY);
                }
                
            }
        }
    }
}
