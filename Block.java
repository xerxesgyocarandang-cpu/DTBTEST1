// ============================================================
//  Block.java  -  A falling block from the top of the screen
// ============================================================
import java.awt.*;

public class Block {

    public int x, y;
    public int width  = 60;
    public int height = 20;
    public int speed;

    private static final Color BLOCK_COLOR    = new Color(50, 50, 200);   // blue block
    private static final Color BLOCK_OUTLINE  = new Color(20, 20, 100);
    private static final Color BLOCK_SHINE    = new Color(120, 120, 255, 80);

    public Block(int x, int speed, int screenW) {
        this.x     = x;
        this.y     = -height;
        this.speed = speed;
        // random width between 40 and 100
        this.width = 40 + (int)(Math.random() * 60);
    }

    // Move block downward
    public void update() {
        y += speed;
    }

    // Draw the block
    public void draw(Graphics2D g2d) {
        // shadow
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillRect(x + 3, y + 3, width, height);

        // main fill
        g2d.setColor(BLOCK_COLOR);
        g2d.fillRect(x, y, width, height);

        // top shine
        g2d.setColor(BLOCK_SHINE);
        g2d.fillRect(x, y, width, height / 3);

        // outline
        g2d.setColor(BLOCK_OUTLINE);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRect(x, y, width, height);
    }

    public Rectangle getBounds() {
        return new Rectangle(x + 3, y + 3, width - 6, height - 3);
    }

    public boolean isOffScreen(int screenH) {
        return y > screenH;
    }
}
