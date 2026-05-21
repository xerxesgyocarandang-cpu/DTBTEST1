import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements KeyListener {

    static final int W=500, H=600, MENU=0, PLAYING=1, OVER=2;
    int state=MENU;
    int px=250, py=530, pr=25, pspeed=7, pinv=0;
    boolean pleft, pright;
    java.util.List<int[]> blocks = new ArrayList<>();
    int score, highScore, frameCount, spawnTimer;
    int blockSpeed=4, spawnInterval=45, level=1, lives=3;
    String flashMsg=""; int flashTimer=0;
    Color flashColor=Color.WHITE;
    javax.swing.Timer gameTimer;
    Random rng=new Random();
    Color BG=new Color(15,15,25);
    Color GOLD=new Color(255,220,60);
    Color CYAN=new Color(100,200,255);
    Color RED2=new Color(220,50,50);
    BufferedImage logoImg=null;

    public GamePanel() {
        setPreferredSize(new Dimension(W,H));
        setBackground(BG);
        setFocusable(true);
        addKeyListener(this);
        try {
            logoImg = ImageIO.read(new File("logo.png"));
        } catch(Exception e) {
            logoImg = null;
        }
    }

    public void startGame() {
        requestFocusInWindow();
        gameTimer = new javax.swing.Timer(16, e -> { tick(); repaint(); });
        gameTimer.start();
    }

    void init() {
        px=W/2; py=H-50; pinv=0;
        pleft=false; pright=false;
        blocks.clear();
        score=0; frameCount=0; spawnTimer=0;
        blockSpeed=4; spawnInterval=45; level=1; lives=3;
        state=PLAYING;
        flash("GO!", Color.WHITE, 50);
    }

    void flash(String m, Color c, int d) { flashMsg=m; flashColor=c; flashTimer=d; }

    void spawnBlock() {
        int bw=40+rng.nextInt(70);
        int bx=rng.nextInt(Math.max(1,W-bw));
        int spd=blockSpeed+rng.nextInt(3);
        blocks.add(new int[]{bx,-22,bw,20,spd});
    }

    void tick() {
        if(flashTimer>0) flashTimer--;
        if(state!=PLAYING) return;
        frameCount++; score++;
        if(frameCount%300==0) {
            level++;
            blockSpeed=Math.min(blockSpeed+1,18);
            spawnInterval=Math.max(spawnInterval-4,18);
            flash("LEVEL "+level+"!", CYAN, 70);
        }
        if(pleft  && px-pr>0) px-=pspeed;
        if(pright && px+pr<W) px+=pspeed;
        if(pinv>0) pinv--;
        spawnTimer++;
        if(spawnTimer>=spawnInterval){ spawnTimer=0; spawnBlock(); }
        Iterator<int[]> it=blocks.iterator();
        while(it.hasNext()){
            int[] b=it.next();
            b[1]+=b[4];
            if(b[1]>H+b[3]){ it.remove(); continue; }
            if(pinv==0 && hits(b)){
                it.remove(); lives--;
                if(lives<=0){ highScore=Math.max(highScore,score); state=OVER; }
                else { pinv=90; flash("OUCH! "+lives+" lives", RED2, 70); }
            }
        }
    }

    boolean hits(int[] b) {
        int nx=Math.max(b[0],Math.min(px,b[0]+b[2]));
        int ny=Math.max(b[1],Math.min(py,b[1]+b[3]));
        int dx=px-nx, dy=py-ny;
        return dx*dx+dy*dy < (pr-5)*(pr-5);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2=(Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if(state==MENU) drawMenu(g2);
        else if(state==PLAYING){ drawBG(g2); drawBlocks(g2); drawBall(g2); drawHUD(g2); }
        else drawOver(g2);
        drawFlash(g2);
    }

    void drawBG(Graphics2D g) {
        g.setColor(BG); g.fillRect(0,0,W,H);
        g.setColor(new Color(255,255,255,8));
        g.setStroke(new BasicStroke(1f));
        for(int x=0;x<W;x+=40) g.drawLine(x,0,x,H);
        g.setColor(new Color(40,40,60));
        g.setStroke(new BasicStroke(2f));
        g.drawLine(0,H-25,W,H-25);
    }

    void drawBlocks(Graphics2D g) {
        for(int[] b:blocks){
            g.setColor(new Color(0,0,0,60));      g.fillRect(b[0]+3,b[1]+3,b[2],b[3]);
            g.setColor(new Color(50,50,200));      g.fillRect(b[0],b[1],b[2],b[3]);
            g.setColor(new Color(120,120,255,90)); g.fillRect(b[0],b[1],b[2],b[3]/3);
            g.setColor(new Color(20,20,100));
            g.setStroke(new BasicStroke(2f));      g.drawRect(b[0],b[1],b[2],b[3]);
        }
    }

    void drawBall(Graphics2D g) {
        if(pinv>0 && (pinv/4)%2==0) return;
        int r=pr, d=r*2, ix=px-r, iy=py-r;
        if(logoImg!=null) {
            Shape clip = g.getClip();
            g.setClip(new java.awt.geom.Ellipse2D.Float(ix, iy, d, d));
            g.drawImage(logoImg, ix, iy, d, d, null);
            g.setClip(clip);
            g.setColor(new Color(180,130,30));
            g.setStroke(new BasicStroke(3f));
            g.drawOval(ix, iy, d, d);
        } else {
            g.setColor(new Color(80,0,0));
            g.setStroke(new BasicStroke(4f));
            g.drawOval(ix-2,iy-2,d+4,d+4);
            RadialGradientPaint gr=new RadialGradientPaint(
                new Point2D.Double(px-r*.3,py-r*.3), r*1.2f,
                new float[]{0f,.5f,1f},
                new Color[]{new Color(255,100,100),new Color(220,35,35),new Color(120,10,10)}
            );
            g.setPaint(gr); g.fillOval(ix,iy,d,d);
        }
    }

    void drawHUD(Graphics2D g) {
        g.setFont(new Font("Impact",Font.PLAIN,22));
        g.setColor(new Color(0,0,0,120)); g.drawString("SCORE: "+score,14,34);
        g.setColor(GOLD);                 g.drawString("SCORE: "+score,12,32);
        g.setFont(new Font("Impact",Font.PLAIN,14));
        g.setColor(new Color(180,180,180)); g.drawString("BEST: "+highScore,12,52);
        g.setFont(new Font("Impact",Font.PLAIN,22));
        g.setColor(CYAN);
        String ls="LVL "+level;
        g.drawString(ls, W-g.getFontMetrics().stringWidth(ls)-12, 32);
        for(int i=0;i<lives;i++){
            int lx=W/2-(lives*24)/2+i*24+5;
            if(logoImg!=null){
                Shape clip=g.getClip();
                g.setClip(new java.awt.geom.Ellipse2D.Float(lx,8,20,20));
                g.drawImage(logoImg,lx,8,20,20,null);
                g.setClip(clip);
                g.setColor(new Color(180,130,30));
                g.setStroke(new BasicStroke(1.5f));
                g.drawOval(lx,8,20,20);
            } else {
                g.setColor(new Color(120,10,10)); g.fillOval(lx,10,16,16);
                g.setColor(RED2);               g.fillOval(lx+2,12,12,12);
            }
        }
    }

    void drawMenu(Graphics2D g) {
        g.setColor(BG); g.fillRect(0,0,W,H);
        if(logoImg!=null){
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.1f));
            g.drawImage(logoImg,W/2-110,60,220,220,null);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
        }
        g.setFont(new Font("Impact",Font.BOLD,54));
        FontMetrics fm=g.getFontMetrics();
        g.setColor(new Color(0,0,0,150));
        g.drawString("DODGE THE", W/2-fm.stringWidth("DODGE THE")/2+3,153);
        g.drawString("BLOCKS!",   W/2-fm.stringWidth("BLOCKS!")/2+3,  213);
        g.setColor(GOLD);
        g.drawString("DODGE THE", W/2-fm.stringWidth("DODGE THE")/2,150);
        g.setColor(new Color(255,140,40));
        g.drawString("BLOCKS!",   W/2-fm.stringWidth("BLOCKS!")/2,  210);
        g.setFont(new Font("Arial",Font.PLAIN,16));
        g.setColor(new Color(180,190,210));
        ctr(g,"Dodge the falling blocks!",265);
        ctr(g,"Survive as long as you can.",287);
        ctr(g,"Speed increases every 5 seconds.",309);
        g.setFont(new Font("Arial",Font.BOLD,15));
        g.setColor(CYAN); ctr(g,"Arrow Keys or A / D to move",348);
        g.setFont(new Font("Impact",Font.BOLD,26));
        g.setColor(GOLD); ctr(g,"Press ENTER to Play",420);
        drawBall(g);
    }

    void drawOver(Graphics2D g) {
        g.setColor(BG); g.fillRect(0,0,W,H);
        g.setColor(new Color(0,0,0,170)); g.fillRect(0,0,W,H);
        g.setFont(new Font("Impact",Font.BOLD,64));
        FontMetrics fm=g.getFontMetrics();
        g.setColor(new Color(150,0,0));
        g.drawString("GAME OVER",W/2-fm.stringWidth("GAME OVER")/2+3,H/2-65);
        g.setColor(RED2);
        g.drawString("GAME OVER",W/2-fm.stringWidth("GAME OVER")/2,H/2-68);
        g.setFont(new Font("Impact",Font.PLAIN,26));
        g.setColor(GOLD); ctr(g,"Score: "+score,H/2-10);
        g.setFont(new Font("Impact",Font.PLAIN,20));
        g.setColor(new Color(200,200,200));
        ctr(g,"Best: "+highScore,H/2+22);
        ctr(g,"Level: "+level,H/2+50);
        g.setFont(new Font("Impact",Font.BOLD,24));
        g.setColor(GOLD); ctr(g,"Press ENTER to Play Again",H/2+110);
    }

    void drawFlash(Graphics2D g) {
        if(flashTimer<=0) return;
        float a=Math.min(1f,flashTimer/30f);
        g.setFont(new Font("Impact",Font.BOLD,34));
        FontMetrics fm=g.getFontMetrics();
        int tx=W/2-fm.stringWidth(flashMsg)/2, ty=H/2-20;
        g.setColor(new Color(0,0,0,(int)(130*a)));
        g.drawString(flashMsg,tx+2,ty+2);
        Color fc=flashColor;
        g.setColor(new Color(fc.getRed(),fc.getGreen(),fc.getBlue(),(int)(255*a)));
        g.drawString(flashMsg,tx,ty);
    }

    void ctr(Graphics2D g,String t,int y) {
        g.drawString(t,W/2-g.getFontMetrics().stringWidth(t)/2,y);
    }

    public void keyTyped(KeyEvent e){}
    public void keyPressed(KeyEvent e){
        int k=e.getKeyCode();
        if(k==KeyEvent.VK_ENTER){ if(state==MENU||state==OVER) init(); return; }
        if(k==KeyEvent.VK_LEFT ||k==KeyEvent.VK_A) pleft=true;
        if(k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_D) pright=true;
    }
    public void keyReleased(KeyEvent e){
        int k=e.getKeyCode();
        if(k==KeyEvent.VK_LEFT ||k==KeyEvent.VK_A) pleft=false;
        if(k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_D) pright=false;
    }
}
