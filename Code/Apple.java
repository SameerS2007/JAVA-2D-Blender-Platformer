import java.awt.*;
import javax.imageio.ImageIO;
//import javax.swing.*;

import java.io.*;

public class Apple extends Enemy {
    public Apple (int x, int y) throws IOException {
        super(x, y);
        health = 3;
        damage = 1;
        enemyType = "apple";
        loadImage();
    }

    //loads the images
    public void loadImage() throws IOException {
        enemyImage = ImageIO.read(new File("Drawings/Characters/AppleAnims/AppleEnemy.png"));
        for (int i = 1; i < 7; i++) {
            runAnims.add(ImageIO.read(new File("Drawings/Characters/AppleAnims/AppleRun" + i + ".png")));
        }  
        enemyImageAngry = ImageIO.read(new File("Drawings/Characters/AppleAnims/AngryAppleEnemy.png"));
        for (int i = 1; i < 7; i++) {
            runAnimsAngry.add(ImageIO.read(new File("Drawings/Characters/AppleAnims/AngryAppleRun" + i + ".png")));
        } 
       

        ratio = (double) enemyImage.getHeight(null) / enemyImage.getWidth(null);
    }

    @Override
    //runs methods and draws enemy
    public void paintComponent(Graphics g) {
        lookForPlayer(g);
        enemyAI();
        super.paintComponent(g);
        if (!seenPlayer){
            if (moving) {
                //draws based on what animation frame the enemy should be in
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
    //this flips the apple when the player jumps over it. A little delay to make this possible for the player without getting hit
    public void lookForPlayer(Graphics g) {
        super.lookForPlayer(g);
        if (seenPlayer && Player.getPlayer().x < x && direction == 1) {
            brek++;
        }
        else if (seenPlayer && Player.getPlayer().x > x && direction == -1) {
            brek++;
        }

        if (brek > 8) {
            direction *= -1;
            brek = 0;
        }
    }

    @Override
    //make the enemy run at the player aggresively if seen the player. Jump if there's a wall
    public void enemyAI() {
        playerCollision();
        if (!seenPlayer) {
            super.enemyAI();
        }
        else {
            moveSpeed = 4;
            if (moving!=true) moving = true;
            if (checkIfWallX(x+moveSpeed*direction) && onGround){
                jump();
            }
        }
    }
}
