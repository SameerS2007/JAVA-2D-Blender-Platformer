import java.io.IOException;

import java.util.*;
import java.awt.*;
import java.io.File;
import javax.imageio.ImageIO;

public class Lemon extends Enemy {
    
    int idleFly;
    int aggFly;
    double tarAngle;
    int launchCounter;

    int dashCounter;

    ArrayList<Image> flys = new ArrayList<Image>();
    ArrayList<Image> aFlys = new ArrayList<Image>();

    public Lemon(int x, int y) throws IOException {
        super(x, y);

        enemyType = "lemon";

        idleFly = 0;
        aggFly = 0;
        tarAngle = 0;

        health = 2;
        damage = 1;

        size = 100;

        dashCounter = 0;

        moveSpeed = 4;

        loadImage();
    }
    
    //get the ratio to size the image correctly
    public double ratio(Image img) {
        return (double) img.getHeight(null) / img.getWidth(null);
    }

    //load images
    public void loadImage() throws IOException{
        flys.add(ImageIO.read(new File("Drawings/Characters/LemonAnims/LemonEnemy1.png")));
        flys.add(ImageIO.read(new File("Drawings/Characters/LemonAnims/LemonEnemy2.png")));
        aFlys.add(ImageIO.read(new File("Drawings/Characters/LemonAnims/AngryLemonEnemy1.png")));
        aFlys.add(ImageIO.read(new File("Drawings/Characters/LemonAnims/AngryLemonEnemy2.png")));

        ratio = (double) flys.get(0).getHeight(null) / flys.get(0).getWidth(null);
    }

    //use a huge box to find the player. No need to worry about direction
    @Override
    public void lookForPlayer(Graphics g) {
        if (Player.getPlayer().getBounds().intersects(getBounds().x - size*5,getBounds().y-getBounds().height*8, getBounds().width*20, getBounds().height*16) && !seenPlayer) {
            seenPlayer = true;
        }
        else if(!Player.getPlayer().getBounds().intersects(getBounds().x - size*7,getBounds().y-getBounds().height*10, getBounds().width*28, getBounds().height*20) && seenPlayer) {
            seenPlayer = false;
        }  

    }

    //flys in place, so dont use enemies paintcomponent
    @Override
    public void paintComponent(Graphics g) {
        lookForPlayer(g);
        enemyAI();
        if (launch != 0 && !checkIfWallX(x+launch)) {
            x += launch*2;
            if (counter % 5 == 0) {
                if (launch < 0) launch++;
                else launch--;
            }
            
        }
        //dash the enemy using the calculated angle
        else if (dashCounter != 0 && seenPlayer) {
            if (dashCounter >= 10) {
                dashCounter--;
            }
            if (dashCounter == 10) {
                Runner.dj.playEffect("whoosh.wav");
            }
            if (dashCounter > 2 && dashCounter < 10) {
                if (!checkIfWallX((int)(x+(dashCounter*2 * Math.cos(tarAngle))))) x += (int)(dashCounter*2 * Math.cos(tarAngle));
                else dashCounter = 2;
                if (!checkIfWallY((y-(int)(dashCounter*2 * Math.sin(tarAngle))) , g, 0)) y -= (int)(dashCounter*2 * Math.sin(tarAngle));
                else dashCounter = 2;

                if (counter % 5 == 0) {
                    dashCounter--;
                }
            }
            if (dashCounter <= 2) {
                if (counter % 5 == 0) {
                    dashCounter--;
                }
            }

        }
        //move the enemy player towards the player based on the angle
        else if (seenPlayer) {
            if (!checkIfWallX((int)(x+moveSpeed * Math.cos(tarAngle)))) x += (int)(moveSpeed * Math.cos(tarAngle));
            if (!checkIfWallY(y- (int)(moveSpeed * Math.sin(tarAngle)), g, 0)) y -= (int)(moveSpeed * Math.sin(tarAngle));
        }
       
        //draw the flapping lemon
        if (seenPlayer) {
            if (aggFly < 4) g.drawImage(aFlys.get(0), x, y, size, (int)(size * ratio(flys.get(0))), null);
            else g.drawImage(aFlys.get(1), x, y, size, (int)(size * ratio(flys.get(1))), null);

            if (aggFly == 8) aggFly = 0;
            aggFly++;
        }   
        else {
            if (idleFly < 4) g.drawImage(flys.get(0), x, y, size, (int)(size * ratio(flys.get(0))), null);
            else g.drawImage(flys.get(1), x, y, size, (int)(size * ratio(flys.get(1))), null);

            if (idleFly == 8) idleFly = 0;
            idleFly++;
        }

        counter++;
        if (counter == 1000) counter = 0;
    }

    @Override
    //calculate the angle mainly, and check if needs to dash
    public void enemyAI() {
        playerCollision();
        if (seenPlayer) {
            //calculate the angle using trig
            double distX = Player.getPlayer().x - x;
            double distY = -1 * (Player.getPlayer().y - y + Player.getPlayer().size/2);
            if (dashCounter == 0) tarAngle = Math.atan2(distY, distX);

            if (Math.sqrt(distX * distX + distY * distY) < 200 && dashCounter == 0) {
                dashCounter = 40;
            }
        }
        else if (!seenPlayer && dashCounter != 0) dashCounter = 0;
    }

    @Override
    //this can be simplified because no gravity
    public boolean checkIfWallY(int newY, Graphics g, int att) {
        for (WallTile wt : WallTile.getTiles()) {
            if (wt.getBounds().intersects(new Rectangle((int)(x+size*((double)1/3)), newY, (int)(size * ((double)2/4)),(int)(size*ratio)))) {
                if (!checkIfWallY(newY-1, g, 1) && y < newY) {
                    y = newY-1;
                }
                
                ySpeed = 0;
                return true;
                
            }
        }
        return false;
    }
}
