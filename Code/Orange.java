import java.io.File;
import java.io.IOException;

import java.awt.*;
import javax.imageio.ImageIO;
//import javax.swing.*;

import java.awt.image.BufferedImage;
public class Orange extends Enemy {

    Image rollImage;

    int rollTimer;
    double rollSpeed;
    int rotation = 0;

    public Orange (int x, int y) throws IOException {
        super(x, y);
        health = 4;
        damage = 1;
        enemyType = "orange";
        rollTimer = 0;
        rollSpeed = 0;
        loadImage();
    }

    //load images
    public void loadImage() throws IOException {
        enemyImage = ImageIO.read(new File("Drawings/Characters/OrangeAnims/OrangeEnemy.png"));
        for (int i = 1; i < 7; i++) {
            runAnims.add(ImageIO.read(new File("Drawings/Characters/OrangeAnims/OrangeRun" + i + ".png")));
        }  
        enemyImageAngry = ImageIO.read(new File("Drawings/Characters/OrangeAnims/AngryOrangeEnemy.png"));
        for (int i = 1; i < 7; i++) {
            runAnimsAngry.add(ImageIO.read(new File("Drawings/Characters/OrangeAnims/AngryOrangeRun" + i + ".png")));
        } 
        rollImage = ImageIO.read(new File("Drawings/Characters/OrangeAnims/AngryOrangeRoll.png"));

        ratio = (double) enemyImage.getHeight(null) / enemyImage.getWidth(null);
    }

    //this method rotates the orange for its moving method
    public BufferedImage rotate(Image img)
    {
 
        // Getting Dimensions of image
        int width = img.getWidth(null);
        int height = img.getHeight(null);
 
        // Creating a new buffered image
        BufferedImage newImage;
        newImage = new BufferedImage(
            img.getWidth(null),
            img.getHeight(null),
            BufferedImage.TYPE_INT_ARGB
        );

 
        // creating Graphics in buffered image
        Graphics2D g2 = newImage.createGraphics();
 
        g2.rotate(Math.toRadians(rotation), width / 2, height / 2);

        g2.drawImage(img, 0, 0, width, height - 10, null);
        g2.dispose();

        return newImage;
    }

    //only look for the player if not rolling
    @Override
    public void lookForPlayer(Graphics g) {
        if (rollSpeed == 0) super.lookForPlayer(g);
    }

    @Override
    //move the player differently if it rolling / ramping up speed
    public void paintComponent(Graphics g) {
        lookForPlayer(g);
        enemyAI();
        if (rollTimer == 0) {
            super.paintComponent(g);
        }
        else {
            //change the angle and the speed of the orange until it hits a wall
            if (launch != 0 && !checkIfWallX(x+launch)) {
                x += launch;
                if (onGround) launch = 0;
                rollSpeed = 0;
            }
            else if (checkIfWallX((int)(x+rollSpeed*direction)) && moving) {
                rollSpeed = 0;
                rollTimer = 0;
                direction *= -1;
                rotation = 0;
            }
            else if (!checkIfWallX((int)(x+rollSpeed*direction)) && moving){
                x += (int)(rollSpeed*direction);
                rollSpeed += 0.2;
            }
            

            if (!checkIfWallY(y-ySpeed, g, 0)) {
                y -= ySpeed;
            }
            if (onGround == false && counter % 5 == 0) {
                ySpeed += gravity;
            }
            counter++;
        }
        //draw the orange - rotated or running or still
        if (!seenPlayer){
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
            if (rollTimer != 0){
                if (counter % 50 == 0) {
                    Runner.dj.playEffect("rolling.wav");
                }
                g.drawImage(rotate(rollImage), x, y, size,(int)(size * ratio), null);
                if (direction == 1) {
                    rotation += rollSpeed;
                }
                else {
                    rotation -= rollSpeed;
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


    //AI starts the rolling if the player is spotted
    @Override
    public void enemyAI() {
        playerCollision();
        if (!seenPlayer) {
            super.enemyAI();
        }
        else {
            rollTimer = 1;
            if (moving!=true) moving = true;
        }
        brek++;
    }
     
}
