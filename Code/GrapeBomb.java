import java.awt.*;
import java.io.File;
import java.util.ArrayList;

import javax.imageio.ImageIO;

public class GrapeBomb {

    int x;
    int y;
    int xSpeed;
    int ySpeed;
    int radius;

    Color color;
    static Image explosion;
    int exploding;

    int counter = 0;

    static ArrayList<GrapeBomb> grapeBombs = new ArrayList<GrapeBomb>();

    static {
        try {
            explosion = ImageIO.read(new File("Drawings/Characters/GrapeAnims/GrapeExplosion.png"));
        }
        catch (Exception e) {
            System.out.println("what.");
        }
    }

    public GrapeBomb (int x, int y, int xSpeed, int ySpeed, Color color) {
        this.x = x;
        this.y = y;
        this.xSpeed = xSpeed;
        this.ySpeed = ySpeed;
        this.color = color;
        this.radius = 30;

        grapeBombs.add(this);
    }

    //move all the bombs so it stays relative to the player
    public static void moveAllGrapes(int xChange, int yChange) {
        for (GrapeBomb g : grapeBombs) {
            g.x += xChange;
            g.y += yChange;
        }
    }
    
    //grab the list of bombs
    public static synchronized ArrayList<GrapeBomb> getGrapes() {
        return grapeBombs;
    }


    //moves the bombs, and does most of its logic
    public void paintComponent(Graphics g) {
        //if still a bomb (not exploding)
        if (exploding == 0) {
            //move around with gravity
            y -= ySpeed;
            x += xSpeed;
            
            //gravity
            if (counter % 5 == 0) {
                ySpeed -= 5;
            }

            g.setColor(Color.black);
            g.drawOval(x, y, radius, radius);
            g.setColor(color);
            g.fillOval(x, y, radius, radius);
            //check player collision if an enemy bomb
            if (getBounds().intersects(Player.getPlayer().getBounds()) && color.equals(new Color(128, 0, 128))) {
                if (Player.getPlayer().invincible > 100) {
                    Player.getPlayer().enemyCollision(Player.getPlayer().x - x, 1);
                    Player.getPlayer().invincible = 0;
                    Runner.dj.playEffect("explosion.wav");
                    exploding = 300;
                    y -= exploding/4;
                    x -= exploding/4;
                    grapeBombs.remove(this);
                }
                
            }
            //if a player bomb check enemy collisions
            else if (color.equals(new Color(118,181,197))) {
                for (Enemy e : Enemy.getEnemies()) {
                    if (e.getBounds().intersects(getBounds()) && !e.invincible) {
                        if (!e.invincible) {
                            e.health -= 3;
                            e.invincible = true;
                            if (e.x > x) e.launch = 5;
                            else e.launch = -5;
                            ySpeed = 8;
                            e.onGround = false;
                            Runner.dj.playEffect("explosion.wav");
                            if (e.health <= 0) {
                                if (Player.getPlayer().juices.size() < 3) {
                                    Player.getPlayer().juices.add(e.enemyType);
                                }
                                Enemy.getEnemies().remove(e); 
                            }
                            grapeBombs.remove(this);
                        }
                        
                    }
                }
            }

            checkIfWall(g);
        }
        else {
            //draw the explosion and shrink it down and check its collision
            g.drawImage(explosion, x, y, exploding, exploding, null);
            exploding -= 20;
            x += 10;
            y += 10;
            if (new Rectangle(x, y, exploding, exploding).intersects(Player.getPlayer().getBounds()) && color.equals(new Color(128, 0, 128))) {
                if (Player.getPlayer().invincible > 100) {
                    Player.getPlayer().enemyCollision(Player.getPlayer().x - x, 1);
                    Player.getPlayer().invincible = 0;
                }
            }
            else if (color.equals(new Color(118,181,197))) {
                ArrayList<Enemy> eArray = copyArray(Enemy.getEnemies());
                for (Enemy e : eArray) {
                    if (e.getBounds().intersects(new Rectangle(x, y, exploding, exploding)) && !e.invincible) {
                        if (!e.invincible) {
                            e.health -= 3;
                            e.invincible = true;
                            if (e.x > x) e.launch = 5;
                            else e.launch = -5;
                            ySpeed = 8;
                            e.onGround = false;
                            if (e.health <= 0) {
                                if (Player.getPlayer().juices.size() < 3) {
                                    Player.getPlayer().juices.add(e.enemyType);
                                }
                                Enemy.getEnemies().remove(e); 
                            }
                        }
                        
                    }
                }
            }
            //if almost fully shrunk, delete the bomb
            if (exploding < 21) {
                grapeBombs.remove(this);
            }
        }
        
        counter++;
    }

    //copies array to loop through enemies
    public <T> ArrayList<T> copyArray(ArrayList<T> a) {
        ArrayList<T> aL = new ArrayList<T>();
        for (T e : a) {
            aL.add(e);
        }
        return aL;
    }

    //Since this is a simpler object, we only need to check the wall with one method
    public void checkIfWall(Graphics g) {
        for (WallTile wt : WallTile.getTiles()) {
            if (getBounds().intersects(wt.getBounds()) && exploding == 0) {
                Runner.dj.playEffect("explosion.wav");
                y -= 100;
                x -= 50;
                if (color.equals(new Color(128, 0, 128))) exploding = 300;
                else if (color.equals(new Color(118,181,197))) exploding = 700;

                y -= exploding/4;
                x -= exploding/4;
            }
        }
    }

    //get the boundsS
    public Rectangle getBounds() {
        return new Rectangle(x, y, radius, radius);
    }
}
