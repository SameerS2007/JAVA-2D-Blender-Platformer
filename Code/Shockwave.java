import java.awt.*;
import java.util.ArrayList;

public class Shockwave {
    int direction;
    int lifeTime;
    int speed;
    int width;
    int height;
    int x;
    int y;
    int dist = width;

    static ArrayList<Shockwave> shockwaves = new ArrayList<Shockwave>();

    public Shockwave (int direction, int lifeTime, int speed, int width, int height, int x, int y) {
        this.direction = direction;
        this.lifeTime = lifeTime;
        this.speed = speed;
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;

        shockwaves.add(this);
    }

    public static synchronized ArrayList<Shockwave> getShockwaves() {
        return shockwaves;
    }

    //draw the shockwave
    public void paintComponent(Graphics g) {
        //keep track of how long it lives
        x += speed * direction;
        lifeTime--;

        if (lifeTime == 0) {
            shockwaves.remove(this);
        }

        //player collision
        if (Player.getPlayer().getBounds().intersects(getBounds())) {
            Player.getPlayer().enemyCollision(Player.getPlayer().x - x, 1);
            Player.getPlayer().invincible = 0;
            shockwaves.remove(this);
        }

        checkIfWall();


        //this extends the shockwave the longer it gets to create a cool looking effect
        g.setColor(Color.GRAY);
        for (int i = 0; i < dist / width; i++) {
            if (height - i * 2 > 0) {
                g.fillRect(x - i*width * direction, y + i * 2, width, height - i * 2);
            }
        }
        dist += speed;
    }

    //move all the shockwaves
    public static void moveAllShockwaves(int xChange, int yChange) {
        for (Shockwave sw : shockwaves) {
            sw.x += xChange;
            sw.y += yChange;
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x,y,width,height);
    }

    //check the wall collision - simplest one yet
    public void checkIfWall() {
        for (WallTile wt : WallTile.getTiles()) {
            if (getBounds().intersects(wt.getBounds())) {
                shockwaves.remove(this);
            }
        }
    }

}
