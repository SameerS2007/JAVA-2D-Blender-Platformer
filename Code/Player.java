import java.awt.*;
import javax.imageio.ImageIO;
import javax.swing.*;

import java.io.*;
import java.awt.event.KeyEvent;

import java.util.ArrayList;

import java.awt.image.BufferedImage;

public class Player extends JPanel {

    //position
    int x;
    int y;

    int startY;
    
    int health;

    int ySpeed;
    int lastKey = 0;
    int gravity;
    int counter;
    int runCounter;
    int attackCounter = 0;
    int wallJumpCounter = 0;

    int animFrame;
    int moving;
    Image blenderImage;
    ArrayList<Image> blenderRuns;
    ArrayList<Image> bladeAttacks;
    ArrayList<Image> blenderFlys;
    Image blenderUpJump;
    Image blenderMidJump;
    Image blenderDownJump;
    Image blenderWallJump;
    Image blenderAttack;
    Image appleBoost;
    Image blenderDrop;

    int attackFrame = 0;

    boolean movingR = false;
    boolean movingL = false;
    boolean xLaunch = false;
    int launchCounter;
    int xLaunchSpeed = 0;
    boolean allowedToMove = true;
    int wallSlide;
    int wallJump;

    String boost = "";

    int appleSize = 0;
    boolean appleLanded = true;
    int savX;
    int savY;

    int rotation;
    double rollSpeed;
    Image blenderRoll;

    int mangoCounter;

    int lemonJuiceFlyCount;

    int keystorage;

    int invincible;

    int moveSpeed = 5;

    int size = 90;
    int flip;
    double ratio;

    boolean onGround = false;

    ArrayList<String> juices = new ArrayList<String>();
    

    static Player player;

    Player(int x, int y) {
        flip = 1;
        moving = 0;

        counter = 0;
        this.x = x;
        this.y = y;
        startY = y;
        ySpeed = 0;
        gravity = -3;
        runCounter = 0;
        animFrame = 1;
        wallSlide = 0;
        wallJump = 0;
        invincible = 0;

        lemonJuiceFlyCount = 0;

        health = 15;

        bladeAttacks = new ArrayList<Image>();
        blenderRuns = new ArrayList<Image>();
        blenderFlys = new ArrayList<Image>();

        player = this;

        loadImage();

    }

    public static Player getPlayer() {
        return player;
    }

    //if collided with launch the player and deal damage - kill it if health is 0 or worse
    public void enemyCollision(int xE, int dmg) {
        onGround = false;
        xLaunchSpeed = 10;
        allowedToMove = false;
        xLaunch = true;
        launchCounter = 1;
        health -= dmg;
        if (health <= 0) {
            Runner.end = 1;
        }
        ySpeed=5;
        if (xE>0) moving = -1;
        else moving = 1;  
        Runner.dj.playEffect("pow.wav");
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int)(x+size*((double)1/3)),y,(int)(size * ((double)2/4)),(int)(size*ratio));
    }

    //load images
    private void loadImage() {
        try {
            blenderImage = ImageIO.read(new File("Drawings/Characters/BlenderPlayer.png"));
            for (int i = 0; i < 6; i++) {
                blenderRuns.add(ImageIO.read(new File("Drawings/Characters/Runs/Run" + (i+1) + ".png")));
            }
            for (int i = 0; i < 2; i++) {
                bladeAttacks.add(ImageIO.read(new File("Drawings/Characters/PowerUps/BlenderBlade" + (i+1) + ".png")));
            }
            blenderUpJump = ImageIO.read(new File("Drawings/Characters/Jumps/JumpingUp.png"));
            blenderMidJump = ImageIO.read(new File("Drawings/Characters/Jumps/MidAir.png"));
            blenderDownJump = ImageIO.read(new File("Drawings/Characters/Jumps/FallingDown.png"));
            blenderWallJump = ImageIO.read(new File("Drawings/Characters/Jumps/BlenderPlayerWallJump.png"));
            blenderAttack = ImageIO.read(new File("Drawings/Characters/BlenderPlayerAttack.png"));
            appleBoost = ImageIO.read(new File("Drawings/Characters/PowerUps/AppleJuicePower.png"));
            blenderRoll = ImageIO.read(new File("Drawings/Characters/BlenderRoll.png"));
            blenderFlys.add(ImageIO.read(new File("Drawings/Characters/BlenderFly1.png")));
            blenderFlys.add(ImageIO.read(new File("Drawings/Characters/BlenderFly2.png")));
            blenderDrop = ImageIO.read(new File("Drawings/Characters/BlenderDropDown.png"));
        } catch (IOException e) {
            e.printStackTrace();  // Print the error message if loading fails
        }
        ratio = (double)blenderImage.getHeight(null)/blenderImage.getWidth(null);
    }

    //make sure the next location isnt a wall in the X direction
    public boolean checkIfWallX(int newX) {
        for (WallTile wt : WallTile.getTiles()) {
            if (!onGround) {
                if (wt.getBounds().intersects(new Rectangle((int)(newX+size*((double)1/3)), y, (int)(size * ((double)2/4)),(int)(size*ratio)))) {
                    //spikes deal damage
                    if (wt.tile == 4) {
                        if (wt.tile == 4) {
                            if (invincible > 100) {
                                enemyCollision(x+flip, 1);
                                invincible = 0;
                            }
                        }
                    }
                    else {
                        //end block should move to the next level
                        if (wt.tile == 999) {
                            Runner.end = 2;
                            if (Runner.level == 4) Runner.end = 3;
                        }
                        wallSlide = flip;
                        runCounter = 0;
                        xLaunchSpeed = 0;
                        return true;
                    }
                }
            }
            else if (onGround) {
                if (wt.getBounds().intersects(new Rectangle((int)(newX+size*((double)1/3)), y+(int)(size*ratio)/4, (int)(size * ((double)2/4)),(int)(size*ratio)/2))) {
                    if (wt.tile == 4) {
                        if (wt.tile == 4) {
                            if (invincible > 100) {
                                enemyCollision(x+flip, 1);
                                invincible = 0;
                            }
                        }
                    }
                    else {
                        if (wt.tile == 999) {
                            Runner.end = 2;
                            if (Runner.level == 4) Runner.end = 3;
                        }
                        xLaunchSpeed = 0;
                        runCounter = 0;
                        return true;
                    }
                }
            }
            
        }
        return false;
    }

    //check if theres a tile in the Y direction of the player
    public boolean checkIfWallY(int newY, Graphics g, int att) {
        boolean under = false;
        ArrayList<WallTile> wArray = copyArray(WallTile.getTiles());
        for (WallTile wt : wArray) {
            if (wt.tile == 4) {
                if (wt.getBounds().intersects(new Rectangle((int)(x+size*((double)1/3)), newY, (int)(size * ((double)2/4)),(int)(size*ratio)))) {
                    if (invincible > 100) {
                        enemyCollision(x+flip, 1);
                        invincible = 0;
                    }
                }
            }
            else if (wt.getBounds().intersects(new Rectangle((int)(x+size*((double)1/3)), newY, (int)(size * ((double)2/4)),(int)(size*ratio)))) {
                if (wt.tile == 999) {
                    if (Runner.level == 4) {
                        Runner.end = 3;
                    }
                    else {
                        Runner.end = 2;
                    }
                }
                else if (boost.equals("mango") && wt.tag.equals("breakable")) {
                    Runner.dj.playEffect("pop.wav");
                    WallTile.getTiles().remove(wt);
                }
                else if (wallJump != 0 && ySpeed <= 0) {
                    onGround = true;
                    appleLanded = true;
                    //this moves the player up so it is barely above the tile
                    if (!checkIfWallY(newY-1, g, att+1)) {
                        WallTile.moveAllTiles(0, -(newY-1-y));
                        Enemy.moveAllEnemies(0, -(newY-1-y));
                        Shockwave.moveAllShockwaves(0, -(newY-1-y));
                        GrapeBomb.moveAllGrapes(0, -(newY-1-y));
                        Level.moveL(0, -(newY-1-y));
                        savY -= newY-1-y;
                        startY -= newY-1-y;
                    }
                    ySpeed = 0;
                    wallSlide = 0;
                    return true;
                }
                else if (ySpeed < 0) {
                    onGround = true;
                    appleLanded = true;
                    if (!checkIfWallY(newY-1, g, att+1)) {
                        WallTile.moveAllTiles(0, -(newY-1-y));
                        Enemy.moveAllEnemies(0, -(newY-1-y));
                        Shockwave.moveAllShockwaves(0, -(newY-1-y));
                        GrapeBomb.moveAllGrapes(0, -(newY-1-y));
                        Level.moveL(0, -(newY-1-y));
                        savY -= newY-1-y;
                        startY -= newY-1-y;
                    }
                    ySpeed = 0;
                    wallSlide = 0;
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
        if (under==false && att == 0) {
            onGround = false;
        }
        return false;
    }

    //rotate method for the player for the orange boost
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

    //copies array to loop through wallTiles
    public <T> ArrayList<T> copyArray(ArrayList<T> a) {
        ArrayList<T> aL = new ArrayList<T>();
        for (T e : a) {
            aL.add(e);
        }
        return aL;
    }

    //handles a lot of player logic - we move everything but the player so it LOOKS like the player is moving, but we can have a huge map
    public void paintComponent(Graphics g) {
        //if you fall of the map restart the level
        if (y - startY > 1500) {
            Runner.gameLevel = new Level(Runner.level);
        }

        //walljump code, if walljumping theres a little time when you dont have control - that is this
        if (wallJump != 0) {
            if (!checkIfWallX(x+moveSpeed*wallJump*-1)) {
                allowedToMove = false;
                WallTile.moveAllTiles(moveSpeed*wallJump, 0);
                Enemy.moveAllEnemies(moveSpeed*wallJump, 0);
                Shockwave.moveAllShockwaves(moveSpeed*wallJump, 0);
                GrapeBomb.moveAllGrapes(moveSpeed*wallJump, 0);
                Level.moveL(moveSpeed*wallJump, 0);
                savX += moveSpeed*wallJump;
                if (checkIfWallY(y+3, g, -1) || wallJumpCounter > 10) {
                    //return everything to before the walljump
                    if (keystorage != 0) {
                        moving = keystorage;
                        flip = moving  *-1;
                    }
                    wallJumpCounter = 0;
                    onGround = true;
                    wallJump = 0;
                    allowedToMove = true;
                    flip *= -1;
                }
            }
            else { 
                //return everything to before the walljump
                if (keystorage != 0) {
                    moving = keystorage;
                }
                flip *= -1;
                allowedToMove = true;
                wallJump = 0;
                wallSlide = wallJump;
            }
            wallJumpCounter++;
        }

        if (boost.equals("lemon") && counter % 50 == 0) {
            Runner.dj.playEffect("glitter.wav");
        }

        //if lemon boost stay in air - otherwise conduct physics calculation
        if (!boost.equals("lemon")) {
            if (wallSlide != 0 && !checkIfWallY(y+3, g, 0)) {
                if (!checkIfWallX(x-moveSpeed*wallSlide)) {
                    wallSlide = 0;
                }
                if (ySpeed != -3)ySpeed = -3;
                WallTile.moveAllTiles(0, -3);
                Enemy.moveAllEnemies(0, -3);
                Shockwave.moveAllShockwaves(0, -3);
                GrapeBomb.moveAllGrapes(0, -3);
                Level.moveL(0, -3);
                savY -= 3;
                startY -= 3;
            }
            else if (!checkIfWallY(y-ySpeed, g, 0)) {
                WallTile.moveAllTiles(0, ySpeed);
                Enemy.moveAllEnemies(0, ySpeed);
                Shockwave.moveAllShockwaves(0, ySpeed);
                GrapeBomb.moveAllGrapes(0, ySpeed);
                Level.moveL(0, ySpeed);
                savY += ySpeed;
                startY += ySpeed;
            }
    
            if (!onGround && counter % 5 == 0 && wallSlide == 0) {
                ySpeed += gravity;
            }
        }
       

        //if orange boost use same code from orange,and when you jump keep momentum
        if (boost.equals("orange")){
            if (counter % 50 == 0) {
                Runner.dj.playEffect("rolling.wav");
            }
            if (!checkIfWallX((int)(x+rollSpeed*flip))){
                WallTile.moveAllTiles((int)(-rollSpeed*flip), 0);
                Enemy.moveAllEnemies((int)(-rollSpeed*flip), 0);
                Shockwave.moveAllShockwaves((int)(-rollSpeed*flip), 0);
                GrapeBomb.moveAllGrapes((int)(-rollSpeed*flip), 0);
                Level.moveL((int)(-rollSpeed*flip), 0);
                savX -= (int)(rollSpeed*flip);
                rollSpeed += 0.2;
            }
            else {
                rollSpeed = 0;
                boost = "";
            }
        }
        //attacking cooldown
        if (attackCounter != 0) {
            attackCounter++;
            if (attackCounter > 80) {
                attackCounter = 0;
            }
        }
        //calculate what happens when the player is launched
        if (xLaunch && !checkIfWallX(x+xLaunchSpeed*moving)) {
            if (boost.equals("lemon")) {
                boost = "";
            }
            if(!onGround) {
                WallTile.moveAllTiles(-xLaunchSpeed*moving, 0);
                Enemy.moveAllEnemies(-xLaunchSpeed*moving, 0);
                Shockwave.moveAllShockwaves(-xLaunchSpeed*moving, 0);
                GrapeBomb.moveAllGrapes(-xLaunchSpeed*moving, 0);
                Level.moveL(-xLaunchSpeed*moving, 0);
                savX -= xLaunchSpeed * moving;
            }
            else {
                if (keystorage != 0) {
                    moving = keystorage;
                }
                else if (lastKey != 0) {
                    flip = lastKey;
                    moving = lastKey;
                }
                else {
                    moving = 0;
                }
                xLaunch = false;
            }
        }
        //move the player back one step to account for the player moving so far, if hit a wall
        else if (xLaunch && checkIfWallX(x+10*moving)) {
            WallTile.moveAllTiles(5*moving, 0);
            Enemy.moveAllEnemies(5*moving, 0);
            Shockwave.moveAllShockwaves(5*moving, 0);
            GrapeBomb.moveAllGrapes(5*moving, 0);
            Level.moveL(5*moving, 0);
            savX += 5*moving;
        }
        //general moving
        else if(moving == 1 && !checkIfWallX(x+moveSpeed) && allowedToMove) {
            WallTile.moveAllTiles(-moveSpeed, 0);
            Enemy.moveAllEnemies(-moveSpeed, 0);
            Shockwave.moveAllShockwaves(-moveSpeed, 0);
            GrapeBomb.moveAllGrapes(-moveSpeed, 0);
            Level.moveL(-moveSpeed, 0);
            
            savX -= moveSpeed;
            runCounter++;
            if(xLaunch!=false) xLaunch = false;
            if (lastKey != 0) {
                flip = lastKey;
                moving = lastKey;
            }
        }
        //general moving pt. 2
        else if (moving == -1 && !checkIfWallX(x-moveSpeed) && allowedToMove) {
            if(xLaunch!=false) xLaunch = false;
            if (lastKey != 0) {
                flip = lastKey;
                moving = lastKey;
            }
            WallTile.moveAllTiles(moveSpeed, 0);
            Enemy.moveAllEnemies(moveSpeed, 0);
            Shockwave.moveAllShockwaves(moveSpeed, 0);
            GrapeBomb.moveAllGrapes(moveSpeed, 0);
            Level.moveL(moveSpeed, 0);
            savX += moveSpeed;
            runCounter++;
        }
        
        //tracking invinicibility frames
        if (invincible < 101){
            invincible++;
        }

        //end mango boost
        if (onGround && boost.equals("mango")) {
            boost = "";
            Runner.dj.playEffect("shockwave.wav");
        } 

        //draw the apple explosion
        if (boost.equals("apple")) {
            g.drawImage(appleBoost, savX, savY, appleSize,(int)((double)appleBoost.getHeight(null)/appleBoost.getWidth(null) * appleSize), null);
            appleSize -= 10;
            savX += 5;
            savY += 5;
            if (appleSize <= 0) {
                boost = "";
            }
        }
        
        //draw the blade
        if (attackCounter > 0 && attackCounter < 20) {
            if (attackCounter % 5 == 0) {
                if (attackFrame == 1) attackFrame = 0;
                else attackFrame = 1;
            }
            if (flip == -1) {
                g.drawImage(bladeAttacks.get(attackFrame), x + (int)(size*1.15)-size, y+size/2, (int)(size * 0.666)*-1,(int)(size * ((double)bladeAttacks.get(attackFrame).getHeight(null) / (double)bladeAttacks.get(attackFrame).getWidth(null))), null);
            }
            else {
                g.drawImage(bladeAttacks.get(attackFrame), x+size, y+size/2, (int)(size * 0.666),(int)(size * ((double)bladeAttacks.get(attackFrame).getHeight(null) / (double)bladeAttacks.get(attackFrame).getWidth(null))), null);
            }
        }

        //draw something from all the possible player frames - lots of logic, based on boosts, running frames, and direction
        if (boost.equals("mango")) {
            if (flip == -1) {
                g.drawImage(blenderDrop, x, y, size,(int)(size * ratio * 0.8), null);
            }
            else {
                g.drawImage(blenderDrop, x + (int)(size*1.15), y, size * -1,(int)(size * ratio * 0.8), null);
            }
        }
        else if (boost.equals("lemon")) {
            if (flip == 1) {
                g.drawImage(blenderFlys.get(lemonJuiceFlyCount), x-size/3, y, (int)(size*1.8),(int)(size * ratio) , null);
            }
            else {
                g.drawImage(blenderFlys.get(lemonJuiceFlyCount), x+size*3/2, y, -1 * (int)(size*1.8),(int)(size * ratio) , null);
            }
            if (counter % 5 == 0 && lemonJuiceFlyCount == 0) lemonJuiceFlyCount = 1;
            else if (counter % 5 == 0 && lemonJuiceFlyCount == 1) lemonJuiceFlyCount = 0;
        }
        else if (boost.equals("orange")) { 
            g.drawImage(rotate(blenderRoll), x, y, (int)(size * ratio),(int)(size * ratio) , null);
            rotation += (int)(rollSpeed)*flip;
        }
        else {
            if (blenderImage != null) {
                if (wallSlide != 0) {
                    if (flip == -1) {
                        g.drawImage(blenderWallJump, x, y, size,(int)(size * ratio), null);
                    }
                    else {
                        g.drawImage(blenderWallJump, x + (int)(size*1.15), y, size * -1,(int)(size * ratio), null);
                    }
                }
                else if (!onGround) {
                    if (ySpeed > 2) {
                        if (flip == 1) {
                            g.drawImage(blenderUpJump, x, y, size,(int)(size * ratio), null);
                        }
                        else {
                            g.drawImage(blenderUpJump, x + (int)(size*1.15), y, size * flip,(int)(size * ratio), null);
                        }
                    }
                    else if (ySpeed < -2) {
                        if (flip == 1) {
                            g.drawImage(blenderDownJump, x, y, size,(int)(size * ratio), null);
                        }
                        else {
                            g.drawImage(blenderDownJump, x + (int)(size*1.15), y, size * flip,(int)(size * ratio), null);
                        }
                    }   
                    else {
                        if (flip == 1) {
                            g.drawImage(blenderMidJump, x, y, size,(int)(size * ratio), null);
                        }
                        else {
                            g.drawImage(blenderMidJump, x + (int)(size*1.15), y, size * flip,(int)(size * ratio), null);
    
                        }
                    }
                }
                else if (runCounter == 0) {
                    if (flip == 1) {
                        g.drawImage(blenderImage, x, y, size,(int)(size * ratio), null);
                    }
                    else {
                        g.drawImage(blenderImage, x +(int)(size*1.15), y, size * flip,(int)(size * ratio), null);
                    }
                }
                else if (runCounter != 0) {
                    int frame = (runCounter/4) % 6;
                    if (flip == 1) {
                        g.drawImage(blenderRuns.get(frame), x, y, size,(int)(size * ratio), null);
                    }
                    else {
                        g.drawImage(blenderRuns.get(frame), x + (int)(size*1.15), y, size * flip,(int)(size * ratio), null);
                    }
                    
                }
            } else {
                System.out.println("Failed to load the image.");
            }    
        }
        
        counter++;
        //keep track of launch duration
        if (launchCounter > 0) launchCounter++;
        if (launchCounter > 40 || onGround) {
            allowedToMove = true;
            launchCounter = 0;
        }
    }

    //key binds and what they do - movement and boosts
    public void movement(KeyEvent e, String keyPressed) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_P) {
            health = 999;
            Runner.dj.playEffect("cheater.wav");
        }
        if (keyPressed.equals("pressed")) {
            if (key == KeyEvent.VK_D && allowedToMove && !boost.equals("orange")) {
                moveSpeed = 5;
                xLaunch = false;
                if (wallSlide == -1) {
                    wallSlide = 0;
                }
                movingR = true;
                moving = 1;
                flip = 1;
                lastKey = 1;
            }
            else if (key == KeyEvent.VK_D) {
                keystorage = 1;
            }
            else if (key == KeyEvent.VK_A && allowedToMove && !boost.equals("orange")) {
                moveSpeed = 5;
                xLaunch = false;
                if (wallSlide == 1) {
                    wallSlide = 0;
                }
                movingL = true;
                moving = -1;
                flip = -1;
                lastKey = -1;
            }
            else if (key == KeyEvent.VK_A) {
                keystorage = -1;
            }
            else if (key == KeyEvent.VK_W && onGround && boost.equals("orange")) {
                boost = "";
                xLaunch = true;
                xLaunchSpeed = (int)(rollSpeed);
                onGround = false;
                ySpeed = 15;
                moving = flip;
                Runner.dj.playEffect("pop.wav");
            }
            else if (key == KeyEvent.VK_W && (onGround || wallSlide != 0)) {
                ySpeed = 15;
                counter = 0;
                if(wallSlide != 0) {
                    flip *= -1;
                    wallJump = wallSlide;
                    wallSlide = 0;
                }
                onGround = false;
            }
            else if(key == KeyEvent.VK_SPACE && wallSlide == 0 && allowedToMove) {
                if (attackCounter == 0) {
                    attackCounter = 1;
                    Runner.dj.playEffect("blade.wav");
                }
            }
            else if(key == KeyEvent.VK_Q && juices.contains("apple") && (onGround || appleLanded)) {
                Runner.dj.playEffect("pop.wav");
                juices.remove("apple");
                savX = x;
                savY = y;
                boost = "apple";
                appleSize = 150;
                ySpeed = 30;
                onGround = false;
                appleLanded = false;
                moveSpeed = 5;
                xLaunch = false;
            }
            else if(key == KeyEvent.VK_T && juices.contains("orange") && onGround) {
                juices.remove("orange");
                boost = "orange";
                rollSpeed = 1;
            }
            else if (key == KeyEvent.VK_F && juices.contains("lemon") && !boost.equals("lemon")) {
                xLaunch = false;
                moveSpeed = 5;
                juices.remove("lemon");
                boost = "lemon";
                ySpeed = 0;
            }
            else if (key == KeyEvent.VK_X && juices.contains("mango") && !onGround) {
                juices.remove("mango");
                boost = "mango";
                ySpeed = -20;
            }
            else if (key == KeyEvent.VK_G && juices.contains("grape")) {
                new GrapeBomb(x + size/2, y + (int)(size*ratio) / 2, 8 * flip, 23, new Color(118,181,197));
                juices.remove("grape");
            }
            
        }   
        else {
            if (key == KeyEvent.VK_D || key == KeyEvent.VK_A && !allowedToMove) {
                keystorage = 0;
            }
            if (key == KeyEvent.VK_D) {
                lastKey = 0;
                movingR = false;
                if (movingL) {
                    moving = -1;
                    flip = -1;
                }
                else {
                    moving = 0;
                    runCounter = 0;
                }
            }
            else if (key == KeyEvent.VK_A) {
                lastKey = 0;
                movingL = false;
                if (movingR) {
                    moving = 1;
                    flip = 1;
                }
                else {
                    moving = 0;
                    runCounter = 0;
                }
            }
            else if (key == KeyEvent.VK_F && boost.equals("lemon")) {
                boost = "";
            }
        }
    }
}