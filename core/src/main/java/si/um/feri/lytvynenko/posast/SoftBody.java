package si.um.feri.lytvynenko.posast;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 * Mehko telo po Processing primeru "Soft Body" (avtor Ira Greenberg).
 * Sredisce je na "vzmeti" pripeto na cilj (misko), vozlisca na robu pa nihajo
 * glede na hitrost. Cez vozlisca gre zaprta krivulja.
 */
public class SoftBody {

    private static final int NODES = 5;
    private static final int SEGMENTS = 16; // koliko crtic ima del krivulje med dvema vozliscema

    // Processing primer tece pri 30 korakih na sekundo, mi pri 60,
    // zato so konstante preracunane na en krajsi korak.
    private static final float SPRINGING = 0.0022f; // moc vzmeti
    private static final float DAMPING = 0.955f;    // dusenje

    public final Vector2 center = new Vector2();
    private final Vector2 velocity = new Vector2();

    private final Vector2[] nodes = new Vector2[NODES];
    private final float[] angle = new float[NODES];
    private final float[] frequency = new float[NODES];

    // tocke na izrisani krivulji
    private final Vector2[] outline = new Vector2[NODES * SEGMENTS];

    private float radius;
    private float tightness;
    private float rotation = -90;

    public SoftBody(float x, float y, float radius) {
        for (int i = 0; i < NODES; i++) {
            nodes[i] = new Vector2();
            frequency[i] = MathUtils.random(2.5f, 6f);
        }
        for (int i = 0; i < outline.length; i++) {
            outline[i] = new Vector2();
        }
        reset(x, y, radius);
    }

    public void reset(float x, float y, float radius) {
        this.radius = radius;
        center.set(x, y);
        velocity.setZero();
        update(x, y);
    }

    /** En korak simulacije. */
    public void update(float targetX, float targetY) {
        // vzmet: dlje kot je cilj, vecji je pospesek
        velocity.x += (targetX - center.x) * SPRINGING;
        velocity.y += (targetY - center.y) * SPRINGING;
        center.add(velocity);
        velocity.scl(DAMPING);

        // hitrost, preracunana na korak originalnega primera
        float vx = velocity.x * 2;
        float vy = velocity.y * 2;

        // hitreje kot se posast premika, bolj napihnjena je krivulja
        tightness = MathUtils.clamp(0.1f - (Math.abs(vx) + Math.abs(vy)) * 0.1f, -1.2f, 0.1f);

        rotation += 0.4f; // pocasno vrtenje, da posast ni nikoli cisto pri miru
        for (int i = 0; i < NODES; i++) {
            float a = rotation + i * 360f / NODES;
            float wobble = MathUtils.sinDeg(angle[i]);
            // majhno "dihanje" tudi v mirovanju
            float r = radius * (1 + 0.08f * wobble);
            nodes[i].set(center.x + MathUtils.cosDeg(a) * r + wobble * vx * 2,
                center.y + MathUtils.sinDeg(a) * r + wobble * vy * 2);
            angle[i] += frequency[i];
        }
        buildOutline();
    }

    /**
     * Zaprta kardinalna krivulja cez vsa vozlisca. To v libGDX nadomesti
     * Processingove curveVertex() in curveTightness().
     */
    private void buildOutline() {
        float k = (1 - tightness) / 2f;
        int index = 0;
        for (int i = 0; i < NODES; i++) {
            Vector2 p0 = nodes[(i + NODES - 1) % NODES];
            Vector2 p1 = nodes[i];
            Vector2 p2 = nodes[(i + 1) % NODES];
            Vector2 p3 = nodes[(i + 2) % NODES];

            // tangenti v zacetni in koncni tocki
            float m1x = (p2.x - p0.x) * k, m1y = (p2.y - p0.y) * k;
            float m2x = (p3.x - p1.x) * k, m2y = (p3.y - p1.y) * k;

            for (int s = 0; s < SEGMENTS; s++) {
                float t = s / (float) SEGMENTS;
                float t2 = t * t;
                float t3 = t2 * t;
                // Hermitove bazne funkcije
                float h1 = 2 * t3 - 3 * t2 + 1;
                float h2 = t3 - 2 * t2 + t;
                float h3 = -2 * t3 + 3 * t2;
                float h4 = t3 - t2;
                outline[index++].set(
                    h1 * p1.x + h2 * m1x + h3 * p2.x + h4 * m2x,
                    h1 * p1.y + h2 * m1y + h3 * p2.y + h4 * m2y);
            }
        }
    }

    /** ShapeRenderer mora biti v nacinu Filled. */
    public void draw(ShapeRenderer shapes, Color color) {
        // telo sestavimo iz trikotnikov od sredisca do roba
        shapes.setColor(color);
        for (int i = 0; i < outline.length; i++) {
            Vector2 a = outline[i];
            Vector2 b = outline[(i + 1) % outline.length];
            shapes.triangle(center.x, center.y, a.x, a.y, b.x, b.y);
        }
        drawEyes(shapes);
    }

    private void drawEyes(ShapeRenderer shapes) {
        // oci pogledajo v smer gibanja
        float lookX = MathUtils.clamp(velocity.x, -3, 3);
        float lookY = MathUtils.clamp(velocity.y, -3, 3);

        for (int side = -1; side <= 1; side += 2) {
            float x = center.x + side * radius * 0.3f + lookX;
            float y = center.y + radius * 0.18f + lookY;
            shapes.setColor(Color.WHITE);
            shapes.circle(x, y, radius * 0.2f, 24);
            shapes.setColor(Color.BLACK);
            shapes.circle(x + lookX, y + lookY, radius * 0.09f, 16);
        }
    }

    /** Za predstavitev: pokaze vozlisca, cez katera gre krivulja. */
    public void drawNodes(ShapeRenderer shapes) {
        shapes.setColor(Color.YELLOW);
        for (int i = 0; i < NODES; i++) {
            shapes.circle(nodes[i].x, nodes[i].y, 4, 12);
        }
        shapes.setColor(Color.RED);
        shapes.circle(center.x, center.y, 4, 12);
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }
}
