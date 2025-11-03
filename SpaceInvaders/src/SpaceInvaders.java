import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class SpaceInvaders extends JPanel implements ActionListener, KeyListener{

    class Block{
        int x;
        int y;
        int width;
        int height;
        Image img;
        boolean alive = true;// used for aliens
        boolean used = false; //used for bullets

        Block(int x, int y, int width, int height, Image img){
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.img = img;
        }
    }

    //board
    int tileSize = 32;
    int rows = 16;
    int columns = 16;
    int boardWidth = tileSize * columns; //32*16 = 512px
    int boardHeight = tileSize * rows; //32*16

    Image shipImg;
    Image alienImg;
    Image alienCyanImg;
    Image alienMagentaImg;
    Image alienYellowImg;
    ArrayList<Image> alienImgArray;

   
    //gameTimer
    Timer gameLoop;

    //Score
    int score = 0;
    boolean gameOver = false;


    //ship
    Block ship;
    int shipWidth = tileSize*2; //64px
    int shipHeight = tileSize; //32px
    int shipVelocityX = tileSize;
    int shipX = tileSize*columns/2 - tileSize; // Centers the ship on the board, the subtraction of the tile size is due to the ship have a width of 64px, therefore, an additional tile must be subtracted to account for the odd sizing and initial drawing position of the ship.
    int shipY = boardHeight - tileSize*2; // Raise the Ship by 2 tiles from the bottom of the window.

    //aliens
    ArrayList<Block> aliensArray;
    int alienWidth = tileSize*2;
    int alienHeight = tileSize;
    int alienX = tileSize;
    int alienY = tileSize;
    int alienVelocityX = 1;//alien moving speed

    int alienRows = 2;
    int alienColumns = 3;
    int alienCount = 0; //number of aliens to defeat

    //bullets
    ArrayList<Block> bulletArray;
    int bulletWidth = tileSize/8;
    int bulletHeight = tileSize/2;
    int bulletVelocityY = -10; //bullet moving speed

    public SpaceInvaders(){
        setPreferredSize(new Dimension(boardWidth,boardHeight));//Distinguishes this classes component from the windows Menu Bar since the overall size of the App window takes the Menubar in account for the initial size of the window.
        setBackground(Color.black);
        setFocusable(true);//Allows this class to be focused on.
        addKeyListener(this);//Allows the keyboard to focus on this class for I/O's.
  

        //load images
        shipImg = new ImageIcon(getClass().getResource("img/ship.png")).getImage();
        alienCyanImg = new ImageIcon(getClass().getResource("img/alien-cyan.png")).getImage();
        alienMagentaImg = new ImageIcon(getClass().getResource("img/alien-magenta.png")).getImage();
        alienYellowImg = new ImageIcon(getClass().getResource("img/alien-yellow.png")).getImage();
        alienImg = new ImageIcon(getClass().getResource("img/alien.png")).getImage();

        alienImgArray = new ArrayList<Image>();
        alienImgArray.add(alienImg);
        alienImgArray.add(alienCyanImg);
        alienImgArray.add(alienMagentaImg);
        alienImgArray.add(alienYellowImg);

        ship = new Block(shipX,shipY, shipWidth,shipHeight,shipImg);
        aliensArray = new ArrayList<Block>();
        bulletArray = new ArrayList<Block>();
        bulletArray = new ArrayList<Block>();


        createAliens();

        //game timer
        gameLoop = new Timer(1000/60, this);
        gameLoop.start();
    }

    @SuppressWarnings("override")
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g){
       g.drawImage(ship.img,ship.x,ship.y,ship.width,ship.height,null);

       //aliens
       for(int i = 0; i < aliensArray.size(); i++){
            Block alien = aliensArray.get(i);
            if(alien.alive == true){
                g.drawImage(alien.img,alien.x, alien.y,alien.width,alien.height,null);
            }
        g.setColor(Color.white);
        g.setFont(new Font("Arial",Font.PLAIN,32));//Draws the score at the specified position.
       }

       //bullets
       g.setColor(Color.white);
       for(int i = 0;i < bulletArray.size(); i++){
            Block bullet = bulletArray.get(i);//Selects an individual bullet object
            if(!bullet.used){//Checks if the bullet is used before drawing
                g.fillRect(bullet.x, bullet.y, bullet.width, bullet.height);// draws the selected bullet object at its specified position.
            }
       }
         if(gameOver){
             g.drawString("Game Over: " + String.valueOf(score), 10, 35);
            }else{
             g.drawString(String.valueOf(score), 10, 35);
            }
    }

    public void move(){
        //aliens
        for(int i = 0; i < aliensArray.size();i++){
            Block alien = aliensArray.get(i);
            if(alien.alive){
                alien.x += alienVelocityX;

                //if alien touches the borders
                if(alien.x+ alien.width >= boardWidth || alien.x <= 0){
                    alienVelocityX *= -1;
                    alien.x += alienVelocityX*2; //Makes aliens speed up each time they touch the border of the screen.

                    //move all aliens down by one row
                    for (int j = 0; j < aliensArray.size(); j++){
                        aliensArray.get(j).y += alienHeight; //selects every alien object within the array and shifts them down by thier specified size or 1 row.
                    }
                }

                if(alien.y >= ship.y){
                    gameOver = true;
                }
            }
        }
        for(int i = 0; i < bulletArray.size(); i++){
            Block bullet = bulletArray.get(i);
            bullet.y += bulletVelocityY;

            //bullet collision with aliens
            for(int j = 0; j < aliensArray.size(); j++){
                Block alien = aliensArray.get(j);
                if(!bullet.used && alien.alive && detectCollision(bullet, alien)){
                    bullet.used = true;
                    alien.alive = false;
                    alienCount--;
                    score += 100;
                }
            }
        }
        while ((bulletArray.size() > 0 ) && (bulletArray.get(0).used || bulletArray.get(0).y < 0)){// checks if the bullet either collides with an alien or flies off the screen.
            bulletArray.remove(0); //removes the first element of the array
        }
   
        //next level
        if (alienCount == 0) {
            //increase the number of aliens in columns and rows by 1
            alienVelocityX = 1;
            score += alienColumns * alienRows * 100; //Bonus Points
            alienColumns = Math.min(alienColumns + 1, rows - 6); //cap row at 16-6 = 10
            alienRows = Math.min(alienRows + 1, rows - 6); //cap row at 16-6 = 10
            aliensArray.clear();
            bulletArray.clear();
            alienVelocityX = 1;
            createAliens();
        }
    }

    public void createAliens(){
        Random random = new Random();
        for (int r = 0; r < alienRows; r++){
            for(int c = 0; c < alienColumns; c++){
                int randomImgIndex = random.nextInt(alienImgArray.size());// Picks an integer between 0 and the alienImgArray size {0.alienImgArray.size()-1}.
                Block alien = new Block(
                    alienX + c*alienWidth, 
                    alienY + r*alienHeight,
                    alienWidth,alienHeight,
                    alienImgArray.get(randomImgIndex)

                    /*The function starts by iterating through the alienRows. Then, the function iterates through each column of
                      the specified row. For each column within the row the function creates an alien object / image with an
                      x position of its specified column and a y position of its specified row. These values are calculates using
                      an offset from the initial position of the first alien plus the dimensions of the alien object times the
                      specified rows and column. The object sizes the alien image using the previously specified alien image
                      dimensions and the last parameter of the object randomly selects 
                      an image from the "alienImgArray" ArrayList.
                    */
                );
                aliensArray.add(alien);
            }
        }
        alienCount = aliensArray.size(); // 6
    }

    @Override
    public void actionPerformed(ActionEvent e) {
      move();
      repaint();
      if(gameOver){
        gameLoop.stop();
      }
    }

    @Override
    public void keyTyped(KeyEvent e) {
     
    }

    public boolean detectCollision(Block a, Block b){
        return  a.x < b.x + b.width &&
                a.x + a.width > b.x && 
                a.y < b.y + b.height &&
                a.y + a.height > b.y;
    }

    @Override
    public void keyPressed(KeyEvent e) {
     
    }

    @Override
    public void keyReleased(KeyEvent e) {
       if (gameOver){ //any key to restart, no specific key check allows any key to be pressed
        ship.x = shipX;
        aliensArray.clear();
        bulletArray.clear();
        score = 0;
        alienVelocityX = 1;
        alienColumns = 3;
        alienRows = 2;
        gameOver = false;
        createAliens();
        gameLoop.start();   
     
    }
      if((e.getKeyCode() == KeyEvent.VK_LEFT | e.getKeyCode() == KeyEvent.VK_A) && ship.x - shipVelocityX >= 0){
        ship.x -= shipVelocityX;//moves left one tile
      }else if ((e.getKeyCode() == KeyEvent.VK_RIGHT | e.getKeyCode() == KeyEvent.VK_D) && ship.x + shipVelocityX < boardWidth - tileSize) {
          ship.x += shipVelocityX;//moves right one tile
      }else if(e.getKeyCode() == KeyEvent.VK_SPACE | e.getKeyCode() == KeyEvent.VK_V){
        Block bullet = new Block(ship.x + shipWidth/2, ship.y, bulletWidth, bulletHeight, null);//creates bullet with a specified coordinates and dimensions.
        bulletArray.add(bullet); //Adds bullet to bulletsArray ArrayList
      }
    }

    
}
  