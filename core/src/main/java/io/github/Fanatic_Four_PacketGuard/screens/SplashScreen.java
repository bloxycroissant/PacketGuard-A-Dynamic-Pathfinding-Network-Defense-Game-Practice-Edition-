package io.github.Fanatic_Four_PacketGuard.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

public class SplashScreen implements Screen {
    private final Game game;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont titleFont;
    private BitmapFont subFont;
    private GlyphLayout layout;

    private Texture logoTexture;

    private float elapsed = 0f;
    private static final float FADE_IN_DURATION = 1.0f;
    private static final float HOLD_DURATION = 1.8f;
    private static final float FADE_OUT_DURATION = 0.8f;
    private static final float TOTAL_DURATION = FADE_IN_DURATION + HOLD_DURATION + FADE_OUT_DURATION;

    public SplashScreen(Game game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        layout = new GlyphLayout();

        titleFont = new BitmapFont();
        titleFont.getData().setScale(2.8f);
        titleFont.setColor(0.22f, 0.88f, 1f, 1f); // Glowing cyan

        subFont = new BitmapFont();
        subFont.getData().setScale(1.3f);
        subFont.setColor(0.75f, 0.80f, 0.95f, 1f); // Soft cosmic silver

        if (Gdx.files.internal("logo.png").exists()) {
            logoTexture = new Texture(Gdx.files.internal("logo.png"));
        }
    }

    @Override
    public void render(float delta) {
        elapsed += delta;

                float alpha;
        if (elapsed < FADE_IN_DURATION) {
            alpha = elapsed / FADE_IN_DURATION;
        } else if (elapsed < FADE_IN_DURATION + HOLD_DURATION) {
            alpha = 1f;
        } else {
            float fadeOutProgress = (elapsed - FADE_IN_DURATION - HOLD_DURATION) / FADE_OUT_DURATION;
            alpha = Math.max(0f, 1f - fadeOutProgress);
        }

        // Deep navy background (#0A0E1A)
        ScreenUtils.clear(0.04f, 0.055f, 0.10f, 1f);

        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();

        // Draw subtle animated circuit grid lines
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.15f, 0.65f, 0.9f, 0.12f * alpha);
        int gridSize = 48;
        for (int x = 0; x < width; x += gridSize) {
            shapeRenderer.line(x, 0, x, height);
        }
        for (int y = 0; y < height; y += gridSize) {
            shapeRenderer.line(0, y, width, y);
        }
        shapeRenderer.end();

        // Draw glowing loading bar at the bottom
        float progress = Math.min(1f, elapsed / TOTAL_DURATION);
        float barWidth = width * 0.4f;
        float barHeight = 6f;
        float barX = (width - barWidth) / 2f;
        float barY = height * 0.22f;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.12f, 0.16f, 0.26f, alpha);
        shapeRenderer.rect(barX, barY, barWidth, barHeight);
        shapeRenderer.setColor(0.22f, 0.88f, 1f, alpha);
        shapeRenderer.rect(barX, barY, barWidth * progress, barHeight);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // Draw logo & text
        batch.begin();

        float centerY = height * 0.55f;
        if (logoTexture != null) {
            float logoSize = 180f;
            batch.setColor(1f, 1f, 1f, alpha);
            batch.draw(logoTexture, (width - logoSize) / 2f, centerY - 20f, logoSize, logoSize);
            batch.setColor(Color.WHITE);
        }

        // Title
        titleFont.setColor(0.22f, 0.88f, 1f, alpha);
        String title = "PACKETGUARD";
        layout.setText(titleFont, title);
        float titleY = (logoTexture != null) ? centerY - 50f : centerY + 35f;
        titleFont.draw(batch, title, (width - layout.width) / 2f, titleY);

        // Subtitle
        subFont.setColor(0.75f, 0.80f, 0.95f, alpha);
        String subtitle = "FANATIC FOUR  |  DYNAMIC PATHFINDING DEFENSE";
        layout.setText(subFont, subtitle);
        subFont.draw(batch, subtitle, (width - layout.width) / 2f, titleY - 45f);

        batch.end();

        // Allow skipping early on click or key press, or transition when finished
        if (elapsed >= TOTAL_DURATION || Gdx.input.justTouched()) {
            dispose();
        }
    }

    @Override
    public void resize(int width, int height) {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        titleFont.dispose();
        subFont.dispose();
        if (logoTexture != null) {
            logoTexture.dispose();
        }
    }
}