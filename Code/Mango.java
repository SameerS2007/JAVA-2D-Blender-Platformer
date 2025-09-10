import java.awt.*;
import javax.imageio.ImageIO;

import java.io.*;

public class Mango extends Enemy {

    int fallingStage;
    int cooldown = 200;


    public Mango (int x, int y) throws IOException {
        super(x, y);
        health = 6;
        damage = 1;
        size = 160;
        enemyType = "mango";
        loadImage();
        fallingStage = 0;
    }

    //load the mango images
    public void loadImage() throws IOException {
        enemyImage = ImageIO.read(new File("Drawings/Characters/MangoAnims/MangoEnemy.png"));
        for (int i = 1; i < 7; i++) {
            runAnims.add(ImageIO.read(new File("Drawings/Characters/MangoAnims/MangoEnemyRun" + i + ".png")));
        }  
        enemyImageAngry = ImageIO.read(new File("Drawings/Characters/MangoAnims/MangoEnemyAngry.png"));
        for (int i = 1; i < 7; i++) {
            runAnimsAngry.add(ImageIO.read(new File("Drawings/Characters/MangoAnims/MangoEnemyAngryRun" + i + ".png")));
        } 

        ratio = (double) enemyImage.getHeight(null) / enemyImage.getWidth(null);
    }

    @Override
    //get the bounds
    public Rectangle getBounds() {
        return new Rectangle((int)(x+size*((double)1/4)),y,(int)(size * ((double)3/4)),(int)(size*ratio));
    }


    @Override
    //draws the enemy and creates shockwaves
    public void paintComponent(Graphics g) {

        lookForPlayer(g);
        enemyAI();
        
        super.paintComponent(g);

        //after enemy does superJump, create a shockwave
        if (onGround && fallingStage == 1 && cooldown > 200) {
            fallingStage = 0;
            Runner.dj.playEffect("shockwave.wav");
            new Shockwave(1, 200, 20, 30, 20, x+size, y + (int)(size*ratio) - 20);
            new Shockwave(-1, 200, 20, 30, 20, x-30, y + (int)(size*ratio) - 20);
            cooldown = 0;
        }

        cooldown++;
        
        //draw the mango based on the running frame if it is moving
        if (!seenPlayer && fallingStage != 1){
            if (moving) {
                int frame = (runCounter/4) % 6;
                if (direction == 1) {
                    g.drawImage(runAnims.get(frame), x, y, size,(int)(size * ratio), null);
                }
                else {
                    g.drawImage(runAnims.get(frame), x + (int)(size*1.15), y, size * direction,(int)(size * ratio), null);
                }
                
            }
            else if (direction == 1) {
                g.drawImage(enemyImage,x,y,size,(int)(size*ratio), null);
            }
            else if (direction == -1) {
                g.drawImage(enemyImage,x + (int)(size*1.15),y,size*direction,(int)(size*ratio), null);
            }
        }
        else {
            if (moving) {
                int frame = (runCounter/4) % 6;
                if (direction == 1) {
                    g.drawImage(runAnimsAngry.get(frame), x, y, size,(int)(size * ratio), null);
                }
                else {
                    g.drawImage(runAnimsAngry.get(frame), x + (int)(size*1.15), y, size * direction,(int)(size * ratio), null);
                }
                
            }
            else if (direction == 1) {
                g.drawImage(enemyImageAngry,x,y,size,(int)(size*ratio), null);
            }
            else if (direction == -1) {
                g.drawImage(enemyImageAngry,x + (int)(size*1.15),y,size*direction,(int)(size*ratio), null);
            }
        } 
    }

    @Override
    //simple method to change direction
    public void lookForPlayer(Graphics g) {
        super.lookForPlayer(g);
        if (seenPlayer && Player.getPlayer().x < x && direction == 1) {
            direction *= -1;
        }
        else if (seenPlayer && Player.getPlayer().x > x && brek > 20 && direction == -1) {
            direction *= -1;
            brek = 0;
        }
    }

    @Override
    //calculate shockwaves *tremble*
    public void enemyAI() {
        playerCollision();
        if (!seenPlayer) {
            super.enemyAI();
            //the mango should move slower
            moveSpeed = 1;
        }
        else {
            //if the mango is close to the player and on the same y level (exactly) superjump and create shockwaves
            if(Math.abs(Player.getPlayer().x - x) < 800 && Player.getPlayer().y - y == 700-562 && fallingStage == 0 && cooldown > 200) {
                moveSpeed = 0;
                ySpeed = 30;
                onGround = false;
                fallingStage = 1;
            }
            else if (fallingStage == 0) {
                moveSpeed = 2;
                if (moving!=true) moving = true;
                if (checkIfWallX(x+moveSpeed*direction) && onGround){
                    jump();
                }
            }
            
        }
        brek++;
    }
    //chceck if wall in the Y direction with different hitboxes (Mango is wayyy bigger)
    public boolean checkIfWallY(int newY, Graphics g, int att) {
        boolean under = false;
        for (WallTile wt : WallTile.getTiles()) {
            if (wt.getBounds().intersects(new Rectangle(getBounds().x, newY, getBounds().width,getBounds().height))) {
                if (ySpeed < 0) {
                    onGround = true;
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
            else if (wt.getBounds().intersects(new Rectangle(getBounds().x, newY+6, getBounds().width,getBounds().height))) {
                under = true;
            }
        }
        if (under==false && att == 0) {
            onGround = false;
        }
        return false;
    }

    //chceck if wall in the X direction with different hitboxes (Mango is wayyy bigger)
    public boolean checkIfWallX(int newX) {
        for (WallTile wt : WallTile.getTiles()) {
            if (!onGround) {
                if (wt.getBounds().intersects(new Rectangle((int)(newX+size*((double)1/4)), getBounds().y, getBounds().width, getBounds().height))) {
                    runCounter = 0;
                    return true;
                }
            }
            else if (onGround) {
                if (wt.getBounds().intersects(new Rectangle((int)(newX+size*((double)1/4)), y+(int)(size*ratio)/4, getBounds().width,(int)(size*ratio*0.7)))) {
                    runCounter = 0;
                    return true;
                }
            }
        }
        return false;
    }
}
