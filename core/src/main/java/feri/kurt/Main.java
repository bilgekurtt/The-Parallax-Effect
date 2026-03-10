package feri.kurt;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.List;

public class Main extends ApplicationAdapter {

    enum Scene { FOREST, MOON }

    SpriteBatch batch;
    OrthographicCamera camera;
    BitmapFont font;

    boolean parallaxEnabled = true;
    Scene currentScene = Scene.FOREST;

    static final float HORIZONTAL_SPEED = 100f;
    static final float VERTICAL_SPEED   = 150f;
    static final float VIEWPORT_W       = 800f;
    static final float VIEWPORT_H       = 480f;
    static final float SCREEN_TOP       = VIEWPORT_H; // 480
    static final float SCREEN_BOTTOM    = 0f;

    List<ParallaxLayer> forestLayers = new ArrayList<>();

    Texture bgMoon,    bgMoonRepeat;
    Texture cloudsFar, cloudsFarRepeat;
    Texture cloudsMid;
    Texture cloudsNear;

    float moonScrollY = 0f;

    @Override
    public void create() {
        batch  = new SpriteBatch();
        font   = new BitmapFont();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, VIEWPORT_W, VIEWPORT_H);
        camera.position.set(0, VIEWPORT_H / 2f, 0);

        // Forest layers
        forestLayers.add(new ParallaxLayer(new Texture("forest/bg_forest.png"),  0.1f));
        forestLayers.add(new ParallaxLayer(new Texture("forest/forest_far.png"),  0.3f));
        forestLayers.add(new ParallaxLayer(new Texture("forest/forest_mid.png"),  0.6f));
        forestLayers.add(new ParallaxLayer(new Texture("forest/forest_near.png"), 1.0f));

        // Moon textures
        bgMoon          = new Texture("moon/bg_moon.png");
        bgMoonRepeat    = new Texture("moon/bg_moon_repeat.png");
        cloudsFar       = new Texture("moon/clouds_far.png");
        cloudsFarRepeat = new Texture("moon/clouds_far_repeat.png");
        cloudsMid       = new Texture("moon/clouds_mid.png");
        cloudsNear       = new Texture("moon/clouds_near.png");
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        handleInput(delta);

        if (currentScene == Scene.FOREST)
            ScreenUtils.clear(0.15f, 0.15f, 0.20f, 1f);
        else
            ScreenUtils.clear(0.02f, 0.02f, 0.08f, 1f);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        if (currentScene == Scene.FOREST) renderForestScene();
        else                              renderMoonScene();
        batch.end();

        // HUD drawn in screen space
        batch.getProjectionMatrix().setToOrtho2D(
            0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.begin();
        renderUI();
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        for (ParallaxLayer l : forestLayers) l.texture.dispose();
        bgMoon.dispose();        bgMoonRepeat.dispose();
        cloudsFar.dispose();     cloudsFarRepeat.dispose();
        cloudsMid.dispose();
        cloudsNear.dispose();
    }

    private void handleInput(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.P))
            parallaxEnabled = !parallaxEnabled;

        // Scene switching
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) && currentScene == Scene.FOREST) {
            currentScene = Scene.MOON;
            moonScrollY  = 0f;
            camera.position.set(0, VIEWPORT_H / 2f, 0);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) && currentScene == Scene.MOON)
            currentScene = Scene.FOREST;

        // Movement
        if (currentScene == Scene.FOREST) {
            if (Gdx.input.isKeyPressed(Input.Keys.A)) camera.position.x -= HORIZONTAL_SPEED * delta;
            if (Gdx.input.isKeyPressed(Input.Keys.D)) camera.position.x += HORIZONTAL_SPEED * delta;
        } else {
            if (Gdx.input.isKeyPressed(Input.Keys.W))
                moonScrollY = Math.max(0f, moonScrollY - VERTICAL_SPEED * delta);
            if (Gdx.input.isKeyPressed(Input.Keys.S))
                moonScrollY += VERTICAL_SPEED * delta;
        }
    }

    private void renderForestScene() {
        for (ParallaxLayer layer : forestLayers) {
            float texW = layer.texture.getWidth();
            float texH = layer.texture.getHeight();

            float offsetX = parallaxEnabled
                ? camera.position.x * layer.parallaxSpeed
                : camera.position.x;

            float wrapped = offsetX % texW;
            float startX  = -wrapped - texW;

            for (int i = 0; i < 10; i++)
                batch.draw(layer.texture, startX + i * texW, camera.position.y - texH / 2f);
        }
    }

    private void renderMoonScene() {
        drawTopAndRepeat(bgMoon,    bgMoonRepeat,    0.1f, SCREEN_TOP);
        drawTopAndRepeat(cloudsFar, cloudsFarRepeat, 0.3f, SCREEN_TOP);
        drawTopAndRepeat(cloudsMid, cloudsMid, 0.6f, VIEWPORT_H / 2f);
        drawTopAndRepeat(cloudsNear, cloudsNear, 1.0f, VIEWPORT_H / 2f);
    }

    private void drawTopAndRepeat(Texture header, Texture rep, float speed, float topY) {
        float shift = parallaxEnabled ? moonScrollY * speed : moonScrollY;

        float hdrH = header.getHeight(), hdrW = header.getWidth();
        float repH = rep.getHeight(),    repW = rep.getWidth();

        // Handle scrolling vertically and tiling
        float headerY = topY - hdrH + shift;

        if (headerY < SCREEN_TOP && headerY + hdrH > SCREEN_BOTTOM)
            batch.draw(header, -hdrW / 2f, headerY);

        int startJ = (int) Math.max(0.0, Math.floor((headerY - SCREEN_TOP) / repH));
        int maxJ   = startJ + (int)(VIEWPORT_H / repH) + 4;

        for (int j = startJ; j < maxJ; j++) {
            float tileY = headerY - (j + 1) * repH;

            if (tileY >= SCREEN_TOP)           continue;
            if (tileY + repH <= SCREEN_BOTTOM) break;

            batch.draw(rep, -repW / 2f, tileY);
        }
    }

    private void renderUI() {
        int h = Gdx.graphics.getHeight();
        font.draw(batch,
            "Scene: " + (currentScene == Scene.FOREST ? "Forest" : "Moon") +
                " (  <- / ->  to switch scenes)",
            10, h - 10);
        font.draw(batch,
            "Parallax: " + (parallaxEnabled ? "ON" : "OFF") + "  (P to toggle)",
            10, h - 30);
        font.draw(batch,
            currentScene == Scene.FOREST
                ? "A / D - scroll left / right"
                : "W / S - scroll up / down",
            10, h - 50);
        font.draw(batch, "Toggle parallax ON/OFF to see the depth difference!", 10, h - 70);
    }
}
