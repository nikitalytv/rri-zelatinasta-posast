package si.um.feri.lytvynenko.posast;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

/**
 * Mehurcek (hrana) po Processing primeru "Bouncy Bubbles" (po kodi Keitha Petersa):
 * gravitacija, odboj od sten in vzmetni trk med mehurcki.
 */
public class Bubble {

    private static final float SPRING = 0.05f;
    private static final float GRAVITY = -0.03f; // v libGDX os y kaze navzgor
    private static final float FRICTION = -0.9f;

    public float x, y;
    public float radius;
    public boolean poison;
    private float vx, vy;

    public Bubble() {
        respawn();
        y = MathUtils.random(radius, PosastGame.HEIGHT - radius); // na zacetku kjerkoli
    }

    /** Nov mehurcek pade z vrha zaslona. */
    public void respawn() {
        radius = MathUtils.random(10f, 22f);
        x = MathUtils.random(radius, PosastGame.WIDTH - radius);
        y = PosastGame.HEIGHT - radius;
        vx = MathUtils.random(-1.5f, 1.5f);
        vy = 0;
        poison = MathUtils.randomBoolean(0.25f); // vsak cetrti je strupen
    }

    /** Trk z mehurcki, ki so v seznamu za tem (da vsak par preverimo enkrat). */
    public void collide(Array<Bubble> bubbles, int index) {
        for (int i = index + 1; i < bubbles.size; i++) {
            Bubble other = bubbles.get(i);
            float dx = other.x - x;
            float dy = other.y - y;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            float minDistance = other.radius + radius;
            if (distance < minDistance) {
                float angle = MathUtils.atan2(dy, dx);
                float targetX = x + MathUtils.cos(angle) * minDistance;
                float targetY = y + MathUtils.sin(angle) * minDistance;
                float ax = (targetX - other.x) * SPRING;
                float ay = (targetY - other.y) * SPRING;
                vx -= ax;
                vy -= ay;
                other.vx += ax;
                other.vy += ay;
            }
        }
    }

    public void move() {
        vy += GRAVITY;
        x += vx;
        y += vy;
        if (x + radius > PosastGame.WIDTH) {
            x = PosastGame.WIDTH - radius;
            vx *= FRICTION;
        } else if (x - radius < 0) {
            x = radius;
            vx *= FRICTION;
        }
        if (y + radius > PosastGame.HEIGHT) {
            y = PosastGame.HEIGHT - radius;
            vy *= FRICTION;
        } else if (y - radius < 0) {
            y = radius;
            vy *= FRICTION;
        }
    }

    public void draw(ShapeRenderer shapes) {
        shapes.setColor(poison ? Color.SCARLET : Color.SKY);
        shapes.circle(x, y, radius, 32);
        // odsev svetlobe
        shapes.setColor(1, 1, 1, 0.5f);
        shapes.circle(x - radius * 0.35f, y + radius * 0.35f, radius * 0.22f, 16);
    }
}
