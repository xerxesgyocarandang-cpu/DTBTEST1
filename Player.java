// ============================================================
//  Player.java  -  The ball at the bottom you control
//  Move LEFT and RIGHT with Arrow Keys or A / D
// ============================================================
import java.awt.*;
import java.awt.geom.*;

public class Player {

    public int x, y;
    public int radius   = 20;
    public int speed    = 7;
    public boolean alive = true;
    public int invTimer  = 0;   // brief invincibility frames after hit

    public boolean movingLeft  = false;
    public boolean movingRight = false;

    private static final Color RED_DARK  = new Color(160, 10, 10);
    private static final Color RED_MID   = new Color(220, 35, 35);
    private static final Color RED_LIGHT = new Color(255, 100, 100);
    private static final Color SHINE     = new Color(255, 200, 200, 160);
    private static final Color OUTLINE   = new Color(80, 0, 0);

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update(int screenW) {
        if (movingLeft  && x - radius > 0)       x -= speed;
        if (movingRight && x + radius < screenW)  x += speed;
        if (invTimer > 0) invTimer--;
    }

    public void draw(Graphics2D g2d) {
        // flicker when briefly invincible
        if (invTimer > 0 && (invTimer / 4) % 2 == 0) return;

        int d = radius * 2;
        int ix = x - radius;
        int iy = y - radius;

        // outer glow/outline
        g2d.setColor(OUTLINE);
        g2d.setStroke(new BasicStroke(4f));
        g2d.drawOval(ix - 2, iy - 2, d + 4, d + 4);

        // gradient fill
        RadialGradientPaint grad = new RadialGradientPaint(
            new Point2D.Double(x - radius * 0.3, y - radius * 0.3),
            radius * 1.2f,
            new float[]{0f, 0.5f, 1f},
            new Color[]{RED_LIGHT, RED_MID, RED_DARK}
        );
        g2d.setPaint(grad);
        g2d.fillOval(ix, iy, d, d);

        // shine
        g2d.setColor(SHINE);
        g2d.fillOval(ix + radius / 4, iy + radius / 5,
                     radius / 2, radius / 3);

        // border
        g2d.setColor(OUTLINE);
        g2d.setStroke(new BasicStroke(2.5f));
        g2d.drawOval(ix, iy, d, d);
    }

    public boolean hits(Block b) {
        Rectangle br = b.getBounds();
        // circle-rect collision
        int nearX = Math.max(br.x, Math.min(x, br.x + br.width));
        int nearY = Math.max(br.y, Math.min(y, br.y + br.height));
        int dx = x - nearX;
        int dy = y - nearY;
        return (dx * dx + dy * dy) < (radius - 4) * (radius - 4);
    }
}
