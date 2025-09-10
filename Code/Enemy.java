import java.awt.*;
import javax.swing.*;

import java.io.*;

import java.util.ArrayList;


public class Enemy extends JPanel {

    int x;
    int y;

    int startX;
    int startY;

    int size = 75;

    int ySpeed;
    int gravity;
    int moveSpeed;
    boolean onGround = false;
    int direction;
    int brek;
    boolean seenPlayer;
    boolean moving;

    int health;
    int damage;
    boolean invincible = false;
    int iCounter = 0;

    int counter;
    int runCounter;
    double ratio;
    int animFrame;

    String enemyType;

    int launch;

    Image enemyImage;
    ArrayList<Image> runAnims = new ArrayList<Image>();

    Image enemyImageAngry;
    ArrayList<Image> runAnimsAngry = new ArrayList<Image>();

    static ArrayList<Enemy> enemies = new ArrayList<Enemy>();
    
    public Enemy (int x, int y) throws IOException {
        this.x = x;
        this.y = y;
        startX = x;
        startY = y;

        this.counter = 0;

        this.gravity = -5;
        this.moving = false;

        this.moveSpeed = 2;
        this.direction = 1;
        this.brek = 0;

        this.seenPlayer = false;

        enemies.add(this);

    }

    //get the list of all alive enemies
    public static synchronized ArrayList<Enemy> getEnemies() {
        return enemies;
    }

    //moves all the enemies, in respect to the player
    public static void moveAllEnemies(int xChange, int yChange) {
        for (Enemy e : enemies) {
            e.x += xChange;
            e.y += yChange;
            e.startX += xChange;
            e.startY += yChange;
        }
    }

    //basic AI - is extended in classes which inherit this
    public void enemyAI() {
        //randomly chooses actions for the enemy to do, while the player isnt seen - makes the enemy feel alive
        moveSpeed = 2;
        //change direction and move
        if ((int)(Math.random()*25) == 0 && brek > 100){
            if (moving!=true)moving = true;
            direction *= -1;
            brek = 0;
        }
        //jump
        else if ((int)(Math.random()*25) == 1 && brek > 100 && onGround == true){
            jump();
            brek = 0;
        }
        //stop
        else if ((int)(Math.random()*25) == 2 && brek > 100) {
            if (moving!=false)moving = false;
            brek = 0;
            runCounter = 0;
        }
    }

    // jump..... set the y Speed high so it starts jumping - gravity drags this down
    public void jump() {
        ySpeed = 20;
        onGround = false;
    }

    //Check if any block is in the way of a future position of this enemy
    public boolean checkIfWallY(int newY, Graphics g, int att) {
        boolean under = false;
        //check each walltile
        for (WallTile wt : WallTile.getTiles()) {
            //ignore spikes
            if (wt.tile != 4) {
                if (wt.getBounds().intersects(new Rectangle((int)(x+size*((double)1/3)), newY, (int)(size * ((double)2/4)),(int)(size*ratio)))) {
                    //check whether it is going up or down
                    if (ySpeed < 0) {
                        onGround = true;
                        //move it down or up to where its barely away from the walltile
                        if (!checkIfWallY(newY-1, g, 1)) {
                            y = newY-1;
                        }
                        ySpeed = 0;
                        return true;
                    }
                    else {
                        ySpeed = 0;
                        return false;
                    }
                }
                else if (wt.getBounds().intersects(new Rectangle((int)(x+size*((double)1/3)), newY+6, (int)(size * ((double)2/4)),(int)(size*ratio)))) {
                    under = true;
                }
            }
            
        }
        if (under==false && att == 0) {
            onGround = false;
        }
        return false;
    }

    //similar but for the X - simpler code because X is easier to deal with (no gravity and onGround)
    public boolean checkIfWallX(int newX) {
        //check each tile
        for (WallTile wt : WallTile.getTiles()) {
            //pass through spikes
            if (wt.tile != 4) {
                if (!onGround) {
                    if (wt.getBounds().intersects(new Rectangle((int)(newX+size*((double)1/3)), y, (int)(size * ((double)2/4)),(int)(size*ratio)))) {
                        runCounter = 0;
                        return true;
                    }
                }
                //if onground move the hitbox up a lil bit (just the bottom) so it doesnt hit the ground - wont effect any interactions because this is tile based
                else if (onGround) {
                    if (wt.getBounds().intersects(new Rectangle((int)(newX+size*((double)1/3)), y+(int)(size*ratio)/4, (int)(size * ((double)2/4)),(int)(size*ratio)/2))) {
                        runCounter = 0;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    //spot the player
    public void lookForPlayer(Graphics g) {
        //calculate a hitbox of the enemies vision - the vision cone is bigger if it has already seen the player, so it is harder to shake off an enemy than get spotted
        if (direction == 1) {
            if (Player.getPlayer().getBounds().intersects(getBounds().x - size * 6,y-getBounds().height, getBounds().width*40, getBounds().height*2) && !seenPlayer) {
                seenPlayer = true;
            }
            else if(!Player.getPlayer().getBounds().intersects(getBounds().x + moveSpeed*20*direction-getBounds().width*20,getBounds().y-getBounds().height, getBounds().width*40, getBounds().height*3) && seenPlayer) {
                seenPlayer = false;
            }  

        }
        else if (direction == -1) {
            if (Player.getPlayer().getBounds().intersects(getBounds().x - getBounds().width *40 + size * 6,y-getBounds().height, getBounds().width*40, getBounds().height*2) && !seenPlayer) {
                seenPlayer = true;
            }
            else if(!Player.getPlayer().getBounds().intersects(getBounds().x + moveSpeed*20*direction-getBounds().width*20,getBounds().y-getBounds().height, getBounds().width*40, getBounds().height*3) && seenPlayer) {
                seenPlayer = false;
            }  
        }
                                                                                                                                                        
    }

    @Override
    //return the bounds of the enemy, a smaller hitbox than the real one to make the game less frustrating (although it is still very hard)
    public Rectangle getBounds() {
        return new Rectangle((int)(x+size*((double)1/3)),y,(int)(size * ((double)2/4)),(int)(size*ratio));
    }

    //check collisions and do actions
    public void playerCollision() {

        //this moves enemies back to their start position if they wander too far - prevents enemies from leaving their "posts"
        if (Math.abs(startY - y) > 1000 || Math.abs(startX - x) > 2000) {
            x = startX;
            y = startY;
        }

        Player p = Player.getPlayer();
        //keep track of when the enemy has invincibility and turn it off quickly
        if (invincible == true) {
            if (iCounter > 50) {
                invincible = false;
                iCounter = 0;
            }
            else iCounter++;
        }
        //apple boost does damage, check if it has hit the enemy
        if (p.boost.equals("apple") && p.appleSize > 148 && getBounds().intersects(new Rectangle(p.savX, p.savY, 150,(int)((double)p.appleBoost.getHeight(null)/p.appleBoost.getWidth(null) * 150)))) {
            if (!invincible) {
                health -= 3;
                invincible = true;
                if (x > p.x) launch = 5;
                else launch = -5;
                ySpeed = 8;
                onGround = false;
                if (health <= 0) {
                    if (p.juices.size() < 3) {
                        p.juices.add(enemyType);
                    }
                    enemies.remove(this); 
                }
            }
            
        }
        //the orange boost does damage, alongside mango (similarly). Check if they are hitting the enemy
        if ((p.boost.equals("orange") || p.boost.equals("mango")) && getBounds().intersects(p.getBounds())) {
            if (!invincible) {
                health -= 1;
                invincible = true;
                if (x > p.x) launch = 5;
                else launch = -5;
                ySpeed = 8;
                onGround = false;
                if (health <= 0) {
                    if (p.juices.size() < 3) {
                        p.juices.add(enemyType);
                    }
                    enemies.remove(this); 
                }
            }
        }
        //check if the enemy has gotten hit by a normal attack - long if statment to account for a lot - direction, weird hitbox, etc.
        else if (p.attackCounter > 0 && p.attackCounter < 20 && ((getBounds().intersects(p.x+p.size, p.y+p.size/2, ((int)(p.size * 0.666)),(int)(p.size * ((double)p.bladeAttacks.get(p.attackFrame).getHeight(null) / (double)p.bladeAttacks.get(p.attackFrame).getWidth(null)))) && p.flip == 1) || (getBounds().intersects(p.x-p.size/2, p.y+p.size/2, ((int)(p.size * 0.666)),(int)(p.size * ((double)p.bladeAttacks.get(p.attackFrame).getHeight(null) / (double)p.bladeAttacks.get(p.attackFrame).getWidth(null)))) && p.flip == -1))) {

            if (!invincible) {
                health--;
                invincible = true;
                if (x > p.x) launch = 5;
                else launch = -5;
                ySpeed = 8;
                onGround = false;
            }
        
            if (health <= 0) {
                if (p.juices.size() < 3) {
                    p.juices.add(enemyType);
                }
                enemies.remove(this); 
            }

        }   
        //if the player jsut gets hit, well attack the player
        else if (getBounds().intersects(p.getBounds()) && p.invincible > 100) {
            
            p.invincible = 0;
            p.enemyCollision(x-p.x, damage);
            
        };
        
        
    }

    //move the enemy here - drawn in classes that inherit this
    public void paintComponent(Graphics g) {
        //launch the enemy if it has been hit
        if (launch != 0 && !checkIfWallX(x+launch)) {
            x += launch;
            if (onGround) launch = 0;
        }

        //move the enemy as normal if it is moving - for these check if it is hitting a wall
        else if (!checkIfWallX(x+moveSpeed*direction) && moving){
            x += moveSpeed*direction;
            runCounter++;
        }
        
        // change the y by the ySpeed
        if (!checkIfWallY(y-ySpeed, g, 0)) {
            y -= ySpeed;
        }
        //if in air subtract ySpeed by gravity - simulates real physics
        if (onGround == false && counter % 5 == 0) {
            ySpeed += gravity;
        }
        
        
        //keeps track of random stuffz
        counter++;
    }

}
