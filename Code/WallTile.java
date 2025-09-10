import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.*;

import javax.imageio.ImageIO;
import javax.swing.*;

public class WallTile extends JPanel{
    String tag;
    int tile;
    int x;
    int y;
    
    Image tileImage;
    static int size = 75;
    double ratio;
    static ArrayList<WallTile> tiles = new ArrayList<WallTile>();
    static int dirtCounter = 1;

    static ArrayList<Image> grass = new ArrayList<Image>();
    static ArrayList<Image> rocks  = new ArrayList<Image>();
    static Image dirt;
    static Image end;
    static Image crack;
    static Image spikes;
    static Image aFloor;
    static Image aGround;

    //loads images all at once rather than each time a new tile is created to save LOTS of time
    static  {
        try {
            load();
        } catch (Exception e) {
            throw new RuntimeException("Initialization failed", e);
        }
    }
    //loads images for the static constructor
    static void load() throws IOException {
        dirt = ImageIO.read(new File("Drawings/Blocks/Grass/Open/OpenGrass.png"));
        end = ImageIO.read(new File("Drawings/Blocks/End.png"));
        for (int i = 0; i < 8; i++) {
            grass.add(ImageIO.read(new File("Drawings/Blocks/Grass/Top/TopGrass" + (i+1) + ".png")));
            if (i < 4) {
                rocks.add(ImageIO.read(new File("Drawings/Blocks/Rocks/Rock" + (i+1) +".png")));
            }
        }
        crack = ImageIO.read(new File("Drawings/Blocks/Dirt/CrackedDirt.png"));
        spikes = ImageIO.read(new File("Drawings/Blocks/Spikes.png"));
        aFloor = ImageIO.read(new File("Drawings/Blocks/ArenaFloor.png"));
        aGround = ImageIO.read(new File("Drawings/Blocks/ArenaFloor2.png"));
    }

    public WallTile (int tile, String tag, int x, int y) {
        this.tag = tag;
        this.tile = tile;
        this.x = x;
        this.y = y;

        loadImage();
        tiles.add(this);
    }

    //moves tiles
    public static void moveAllTiles(int xChange, int yChange) {
        for (WallTile wt : tiles) {
            wt.x += xChange;
            wt.y += yChange;
        }
    }

    @Override
    //gets the bounds of the tiles
    public Rectangle getBounds() {
        return new Rectangle(x,y,size,(int)(size*ratio));
    }

    //loads the image from the pre picked static image, so plenty of time is saved - lost of options for tiles
    private void loadImage() {
        if (tile == 1) {
            tileImage = dirt;
        } else if (tile == 2) {
            tileImage = grass.get(dirtCounter-1);
            if (dirtCounter == 8) dirtCounter = 0;

            dirtCounter++;
        } else if (tile == 3) {
            int rock = (int)(Math.random() * 4);
            tileImage = rocks.get(rock);
        } else if (tile == 4) {
            tileImage = spikes;
        } else if (tile == 666) {
            tileImage = crack;
        } else if (tile == 999) {
            tileImage = end;
        } else if (tile == 41) {
            tileImage = aFloor;
        } else if (tile == 42) {
            tileImage = aGround;
        }
        
        ratio = (double) tileImage.getHeight(null) / tileImage.getWidth(null);
    }


    //draws the tile simply, but only if it is on the screen, since there could be so many tiles
    public void paintComponent(Graphics g) {
        if (x <= 1920 && x >= -getBounds().width && y>=-getBounds().height && y <= 1080) {
            if (tileImage != null) {
                g.drawImage(tileImage, x, y, size, (int) (size * ratio), null);  // Only draw if the image is successfully loaded
            } else {
                System.out.println("Failed to load the image.");
            }
        }
    }
        

    public static synchronized ArrayList<WallTile> getTiles() {
        return tiles;
    }
}
