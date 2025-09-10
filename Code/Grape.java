import java.awt.*;
import javax.imageio.ImageIO;

import java.io.*;

public class Grape extends Enemy {

    int bombCooldown;

    public Grape (int x, int y) throws IOException {
        super(x, y);
        health = 4;
        damage = 1;
        enemyType = "grape";
        loadImage();
        size = 130;
    }

    //load the grape pics
    public void loadImage() throws IOException {
        enemyImage = ImageIO.read(new File("Drawings/Characters/GrapeAnims/GrapeEnemy.png"));
        for (int i = 1; i < 7; i++) {
            runAnims.add(ImageIO.read(new File("Drawings/Characters/GrapeAnims/GrapeRun" + i + ".png")));
        }  
        enemyImageAngry = ImageIO.read(new File("Drawings/Characters/GrapeAnims/GrapeAngry.png"));
       
        ratio = (double) enemyImage.getHeight(null) / enemyImage.getWidth(null);
    }

    @Override
    //draw the player, run methods
    public void paintComponent(Graphics g) {
        lookForPlayer(g);
        enemyAI();
        super.paintComponent(g);
        if (!seenPlayer){
            if (moving) {
                //calculates the image based on the frame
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
            //the grape doesnt run when angry - therefore no running code needed
            if (direction == 1) {
                g.drawImage(enemyImageAngry,x,y,size,(int)(size*ratio), null);
            }
            else if (direction == -1) {
                g.drawImage(enemyImageAngry,x + (int)(size*1.15),y,size*direction,(int)(size*ratio), null);
            }
        } 
    }

    @Override
    //flips the grape based on where the player is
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
    //enemy AI which throws bombs - hecka calculations and dealing with divide by 0
    public void enemyAI(){
        playerCollision();
        if (!seenPlayer) {
            super.enemyAI();
        }
        else {
            if (moving) moving = false;
            //calculate stuff for the bomb cacluation
            int xChange = Player.getPlayer().x - x;
            int dir = 1;
            if (xChange != 0) dir = xChange / Math.abs(xChange);
            if (bombCooldown <= 0) {
                new GrapeBomb(x + size/2, y + (int)(size*ratio) / 2, 5 * dir, (int) calculateBombSpeeds(xChange, y - Player.getPlayer().y + 107), new Color(128, 0, 128));
                bombCooldown = 140;
            }
            if (bombCooldown > 0) bombCooldown--;
            
        }
        brek++;
    }

    //calculate the bomb speed using a modified physics equation
    public double calculateBombSpeeds(int x, int y) {
        final int xSpeed = 5;
        double time = Math.abs((double) x / xSpeed / 4.5);
        if (time == 0) return 0;
        double ySpeed = ((double)y/3 - gravity/2 * time * time) / time;


        return ySpeed;
    }

}
