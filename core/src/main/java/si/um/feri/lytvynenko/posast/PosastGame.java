package si.um.feri.lytvynenko.posast;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Zelatinasta posast: z misko vodis posast, ki je modre mehurcke (tocke)
 * in se izogiba rdecim (strup). Na voljo imas 60 sekund.
 */
public class PosastGame extends ApplicationAdapter {

    public static final float WIDTH = 640;
    public static final float HEIGHT = 360;

    private static final float STEP = 1 / 60f;
    private static final float GAME_TIME = 60;
    private static final float START_RADIUS = 36;
    private static final float MIN_RADIUS = 24;
    private static final float MAX_RADIUS = 70;
    private static final int BUBBLE_COUNT = 12;

    private final Color background = new Color(0.07f, 0.07f, 0.12f, 1);
    private final Color monsterColor = new Color(0.45f, 0.85f, 0.35f, 1);

    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;
    private Viewport viewport;
    private Preferences preferences;

    private SoftBody monster;
    private final Array<Bubble> bubbles = new Array<>();
    private final Vector2 mouse = new Vector2();

    private float accumulator;
    private float timeLeft;
    private int score;
    private int bestScore;
    private boolean showNodes;

    @Override
    public void create() {
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        viewport = new FitViewport(WIDTH, HEIGHT);
        preferences = Gdx.app.getPreferences("zelatinasta-posast");
        bestScore = preferences.getInteger("best", 0);
        monster = new SoftBody(WIDTH / 2, HEIGHT / 2, START_RADIUS);
        newGame();
    }

    private void newGame() {
        score = 0;
        timeLeft = GAME_TIME;
        accumulator = 0;
        monster.reset(WIDTH / 2, HEIGHT / 2, START_RADIUS);
        mouse.set(WIDTH / 2, HEIGHT / 2);
        bubbles.clear();
        for (int i = 0; i < BUBBLE_COUNT; i++) {
            bubbles.add(new Bubble());
        }
    }

    @Override
    public void render() {
        handleInput();

        // fiksni korak, da je fizika enaka na hitrih in pocasnih racunalnikih
        accumulator += Math.min(Gdx.graphics.getDeltaTime(), 0.1f);
        while (accumulator >= STEP) {
            update();
            accumulator -= STEP;
        }
        draw();
    }

    private void handleInput() {
        mouse.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouse);

        if (Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            showNodes = !showNodes;
        }
        if (timeLeft <= 0 && (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.R))) {
            newGame();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }

    private void update() {
        monster.update(mouse.x, mouse.y);
        for (int i = 0; i < bubbles.size; i++) {
            bubbles.get(i).collide(bubbles, i);
            bubbles.get(i).move();
        }

        // po koncu igre se vse se vedno giblje, tock pa ni vec
        if (timeLeft <= 0) return;

        eat();
        timeLeft -= STEP;
        if (timeLeft <= 0 && score > bestScore) {
            bestScore = score;
            preferences.putInteger("best", bestScore);
            preferences.flush();
        }
    }

    private void eat() {
        for (Bubble bubble : bubbles) {
            float reach = monster.getRadius() + bubble.radius * 0.3f;
            if (monster.center.dst2(bubble.x, bubble.y) > reach * reach) continue;

            if (bubble.poison) {
                score = Math.max(0, score - 3);
                monster.setRadius(Math.max(MIN_RADIUS, monster.getRadius() - 6));
            } else {
                score++;
                monster.setRadius(Math.min(MAX_RADIUS, monster.getRadius() + 2));
            }
            bubble.respawn();
        }
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(background);
        shapes.rect(0, 0, WIDTH, HEIGHT);
        for (Bubble bubble : bubbles) {
            bubble.draw(shapes);
        }
        monster.draw(shapes, monsterColor);
        if (showNodes) {
            monster.drawNodes(shapes);
        }
        shapes.end();

        batch.begin();
        font.draw(batch, "Tocke: " + score + "    Rekord: " + bestScore, 10, HEIGHT - 10);
        font.draw(batch, "Preostane: " + (int) Math.ceil(Math.max(0, timeLeft)) + " s", WIDTH - 110, HEIGHT - 10);
        if (timeLeft > GAME_TIME - 5) {
            font.draw(batch, "Z misko vodi posast. Jej modre mehurcke, rdecih se izogibaj.  [D] vozlisca",
                0, 30, WIDTH, 1, false);
        }
        if (timeLeft <= 0) {
            font.draw(batch, "Konec igre! Tocke: " + score + "\nKlikni ali pritisni R za novo igro",
                0, HEIGHT / 2 + 20, WIDTH, 1, false);
        }
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }
}
