package io.github.Fanatic_Four_PacketGuard.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class SplashScreen implements Screen {
    private static final float WORLD_W = 1280f;
    private static final float WORLD_H = 720f;

    private final Game game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer sr;
    private BitmapFont fontPacket, fontGuard, fontSub, fontTag, fontSmall, fontBtn, fontMicro;
    private GlyphLayout layout;

    private Texture logoTexture;
    private static final String LOGO_PATH = "PacketGuardAssets/Logo & Assets/PacketGuard Logo.png";
    private static final String FONT_PATH = "fonts/main.ttf";

    private float elapsed = 0f;
    private static final float LOAD_DURATION = 3.2f;
    private final Rectangle enterBtnBounds = new Rectangle();
    private final Vector2 mousePos = new Vector2();

    // Floating background packet particles
    private static final int PARTICLE_COUNT = 28;
    private final float[] pX = new float[PARTICLE_COUNT];
    private final float[] pY = new float[PARTICLE_COUNT];
    private final float[] pSpeed = new float[PARTICLE_COUNT];
    private final float[] pSize = new float[PARTICLE_COUNT];
    private final float[] pPhase = new float[PARTICLE_COUNT];

    // Color Palette
    private static final Color BG_DARK = new Color(0.015f, 0.035f, 0.055f, 1f);
    private static final Color CYAN_BRIGHT = new Color(0.32f, 0.85f, 1f, 1f);
    private static final Color CYAN_SOFT = new Color(0.18f, 0.62f, 0.78f, 0.55f);
    private static final Color GRID_SUBTLE = new Color(0.12f, 0.35f, 0.45f, 0.14f);
    private static final Color GRID_MAJOR = new Color(0.18f, 0.65f, 0.85f, 0.25f);
    private static final Color WHITE_PURE = new Color(0.95f, 0.98f, 1f, 1f);
    private static final Color TEXT_MUTED = new Color(0.55f, 0.68f, 0.76f, 1f);
    private static final Color GREEN_OK = new Color(0.25f, 0.92f, 0.55f, 1f);

    public SplashScreen(Game game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_W, WORLD_H, camera);
        viewport.apply(true);

        batch = new SpriteBatch();
        sr = new ShapeRenderer();
        layout = new GlyphLayout();

        // Crisp FreeType font if assets/fonts/main.ttf exists; otherwise smoothed default
        if (Gdx.files.internal(FONT_PATH).exists()) {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_PATH));
            fontPacket = makeTtf(gen, 54, WHITE_PURE);
            fontGuard  = makeTtf(gen, 54, CYAN_BRIGHT);
            fontSub    = makeTtf(gen, 18, TEXT_MUTED);
            fontTag    = makeTtf(gen, 19, new Color(0.65f, 0.78f, 0.85f, 1f));
            fontSmall  = makeTtf(gen, 15, CYAN_BRIGHT);
            fontBtn    = makeTtf(gen, 17, WHITE_PURE);
            fontMicro  = makeTtf(gen, 13, new Color(0.42f, 0.56f, 0.64f, 1f));
            gen.dispose();
        } else {
            fontPacket = createFont(3.2f, WHITE_PURE);
            fontGuard  = createFont(3.2f, CYAN_BRIGHT);
            fontSub    = createFont(1.05f, TEXT_MUTED);
            fontTag    = createFont(1.1f, new Color(0.65f, 0.78f, 0.85f, 1f));
            fontSmall  = createFont(0.85f, CYAN_BRIGHT);
            fontBtn    = createFont(1.0f, WHITE_PURE);
            fontMicro  = createFont(0.75f, new Color(0.42f, 0.56f, 0.64f, 1f));
        }

        if (Gdx.files.internal(LOGO_PATH).exists()) {
            logoTexture = new Texture(Gdx.files.internal(LOGO_PATH));
            logoTexture.setFilter(TextureFilter.Linear, TextureFilter.Linear);
        }

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            pX[i] = MathUtils.random(0f, WORLD_W);
            pY[i] = MathUtils.random(0f, WORLD_H);
            pSpeed[i] = MathUtils.random(18f, 55f);
            pSize[i] = MathUtils.random(1.5f, 3.2f);
            pPhase[i] = MathUtils.random(0f, MathUtils.PI2);
        }
    }

    private BitmapFont makeTtf(FreeTypeFontGenerator gen, int size, Color color) {
        FreeTypeFontParameter p = new FreeTypeFontParameter();
        p.size = size;
        p.color = color;
        p.minFilter = TextureFilter.Linear;
        p.magFilter = TextureFilter.Linear;
        BitmapFont f = gen.generateFont(p);
        f.setUseIntegerPositions(false);
        return f;
    }

    private BitmapFont createFont(float scale, Color color) {
        BitmapFont f = new BitmapFont();
        f.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        f.getData().setScale(scale);
        f.setColor(color);
        f.setUseIntegerPositions(false);
        return f;
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        float progress = Math.min(1f, elapsed / LOAD_DURATION);
        int percent = Math.round(progress * 100f);
        boolean ready = progress >= 1f;
        float introAlpha = Math.min(1f, elapsed / 0.8f);
        float pulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 3.2f);

        float w = WORLD_W;
        float h = WORLD_H;
        float cx = w / 2f;

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            pY[i] += pSpeed[i] * delta;
            if (pY[i] > h + 10f) {
                pY[i] = -10f;
                pX[i] = MathUtils.random(0f, w);
            }
        }

        ScreenUtils.clear(BG_DARK);

        camera.update();
        sr.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // 1. Background Grid & Major Blueprint Guide Lines
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(GRID_SUBTLE.r, GRID_SUBTLE.g, GRID_SUBTLE.b, GRID_SUBTLE.a * introAlpha);
        float step = 40f;
        float gridScroll = (elapsed * 8f) % step;
        for (float x = 0; x <= w; x += step) sr.line(x, 0, x, h);
        for (float y = -step; y <= h + step; y += step) sr.line(0, y + gridScroll, w, y + gridScroll);

        sr.setColor(GRID_MAJOR.r, GRID_MAJOR.g, GRID_MAJOR.b, GRID_MAJOR.a * introAlpha);
        float[] vLines = { w * 0.085f, w * 0.285f, w * 0.48f, w * 0.725f, w * 0.915f };
        float[] hLines = { h * 0.79f, h * 0.50f, h * 0.14f };
        for (float vx : vLines) sr.line(vx, 0, vx, h);
        for (float hy : hLines) sr.line(0, hy, w, hy);

        // Outer Frame Brackets
        sr.setColor(CYAN_SOFT.r, CYAN_SOFT.g, CYAN_SOFT.b, CYAN_SOFT.a * introAlpha);
        float pad = 18f;
        float bLen = 140f * Math.min(1f, elapsed / 0.6f);
        float bH = 26f;
        sr.line(pad, h - pad, pad + bLen, h - pad);
        sr.line(pad, h - pad, pad, h - pad - bH);
        sr.line(w - pad, h - pad, w - pad - bLen, h - pad);
        sr.line(w - pad, h - pad, w - pad, h - pad - bH);
        sr.line(pad, pad, pad + bLen, pad);
        sr.line(pad, pad, pad, pad + bH);
        sr.line(w - pad, pad, w - pad - bLen, pad);
        sr.line(w - pad, pad, w - pad, pad + bH);
        sr.end();

        // 2. Traveling Circuit Pulses & Particles
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < vLines.length; i++) {
            float py = ((elapsed * (110f + i * 25f) + i * 190f) % (h + 120f)) - 60f;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.22f * introAlpha);
            sr.rect(vLines[i] - 1.5f, py - 35f, 3f, 70f);
            sr.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, 0.85f * introAlpha);
            sr.circle(vLines[i], py, 2.2f, 12);
        }
        for (int i = 0; i < hLines.length; i++) {
            float px = ((elapsed * (140f + i * 35f) + i * 260f) % (w + 160f)) - 80f;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.20f * introAlpha);
            sr.rect(px - 45f, hLines[i] - 1.5f, 90f, 3f);
            sr.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, 0.8f * introAlpha);
            sr.circle(px, hLines[i], 2.0f, 12);
        }

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float flicker = 0.35f + 0.65f * (0.5f + 0.5f * MathUtils.sin(elapsed * 2.5f + pPhase[i]));
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.35f * flicker * introAlpha);
            sr.circle(pX[i], pY[i], pSize[i], 10);
        }

        // Horizontal CRT Scanline Sweep
        float scanY = h - ((elapsed * 130f) % (h + 80f)) + 40f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.045f * introAlpha);
        sr.rect(0, scanY - 18f, w, 36f);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.12f * introAlpha);
        sr.rect(0, scanY, w, 1.5f);
        sr.end();

        // 3. Top Centered Orbital Radar Rings
        float topLogoY = h * 0.74f + MathUtils.sin(elapsed * 1.8f) * 3.5f;
        drawOrbitDecor(cx, topLogoY, 92f, introAlpha);

        if (logoTexture == null) {
            drawGlowingShield(cx, topLogoY, 76f, 92f, pulse, introAlpha);
        }

        // 4. Title positioning
        float titleY = h * 0.535f;
        String packetTxt = "PACKET";
        String guardTxt = "GUARD";
        layout.setText(fontPacket, packetTxt);
        float packetW = layout.width;
        layout.setText(fontGuard, guardTxt);
        float guardW = layout.width;

        float inlineIconSize = 68f;
        float gap = 14f;
        float totalHeaderW = inlineIconSize + gap + packetW + guardW;
        float headerStartX = cx - totalHeaderW / 2f;

        if (logoTexture == null) {
            drawGlowingShield(headerStartX + inlineIconSize / 2f, titleY - 12f, 64f, 76f, pulse, introAlpha);
        }

        // 5. Animated Progress Bar
        float barW = 420f;
        float barH = 5f;
        float barX = cx - barW / 2f;
        float barY = h * 0.295f;
        float fillW = barW * progress;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.10f, 0.18f, 0.25f, 0.9f * introAlpha);
        sr.rect(barX, barY, barW, barH);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, (0.22f + 0.12f * pulse) * introAlpha);
        sr.rect(barX, barY - 3f, fillW, barH + 6f);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, introAlpha);
        sr.rect(barX, barY, fillW, barH);

        if (fillW > 20f) {
            float shineX = barX + ((elapsed * 220f) % (fillW + 40f)) - 20f;
            float clampedX = Math.max(barX, shineX);
            float shineW = Math.min(24f, (barX + fillW) - clampedX);
            if (shineW > 0f) {
                sr.setColor(1f, 1f, 1f, 0.65f * introAlpha);
                sr.rect(clampedX, barY, shineW, barH);
            }
        }

        // 3 Pulsing Green Status Dots
        float dotsY = h * 0.235f;
        for (int i = 0; i < 3; i++) {
            float dotPulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 4.5f - i * 1.1f);
            float dx = cx - 125f + i * 110f;
            sr.setColor(GREEN_OK.r, GREEN_OK.g, GREEN_OK.b, (0.25f * dotPulse) * introAlpha);
            sr.circle(dx, dotsY, 5.5f + dotPulse * 2f, 16);
            sr.setColor(GREEN_OK.r, GREEN_OK.g, GREEN_OK.b, (0.65f + 0.35f * dotPulse) * introAlpha);
            sr.circle(dx, dotsY, 3.2f, 16);
        }
        sr.end();

        // 6. "ENTER COMMAND CENTER" Button
        float btnW = 264f;
        float btnH = 52f;
        float btnX = cx - btnW / 2f;
        float btnY = h * 0.13f;
        enterBtnBounds.set(btnX, btnY, btnW, btnH);

        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);
        boolean hovered = enterBtnBounds.contains(mousePos.x, mousePos.y);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        if (hovered || ready) {
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, (hovered ? 0.22f : 0.10f * pulse) * introAlpha);
            sr.rect(btnX - 4f, btnY - 4f, btnW + 8f, btnH + 8f);
        }
        sr.setColor(hovered ? new Color(0.10f, 0.34f, 0.48f, 0.90f * introAlpha) : new Color(0.03f, 0.11f, 0.17f, 0.78f * introAlpha));
        sr.rect(btnX, btnY, btnW, btnH);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(hovered || ready ? CYAN_BRIGHT.r : CYAN_SOFT.r,
                hovered || ready ? CYAN_BRIGHT.g : CYAN_SOFT.g,
                hovered || ready ? CYAN_BRIGHT.b : CYAN_SOFT.b,
                (hovered ? 1f : (ready ? 0.75f + 0.25f * pulse : 0.6f)) * introAlpha);
        sr.rect(btnX, btnY, btnW, btnH);
        sr.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // 7. Draw Logo Image & Text Overlays
        batch.begin();

        if (logoTexture != null) {
            float mainSize = 132f + pulse * 4f;
            batch.setColor(1f, 1f, 1f, introAlpha);
            batch.draw(logoTexture, cx - mainSize / 2f, topLogoY - mainSize / 2f, mainSize, mainSize);
            batch.draw(logoTexture, headerStartX, titleY - 12f - inlineIconSize / 2f, inlineIconSize, inlineIconSize);
            batch.setColor(Color.WHITE);
        }

        setFontAlpha(introAlpha);

        fontMicro.draw(batch, "PG // SECURE BOOT", pad + 8f, h - pad - 10f);
        drawRightAligned(fontMicro, "01 // GRAPH ENGINE", w - pad - 8f, h - pad - 10f);
        fontMicro.draw(batch, "256 // ACTIVE VERTICES", pad + 8f, pad + 18f);
        drawRightAligned(fontMicro, "A* // HEURISTIC READY", w - pad - 8f, pad + 18f);
        drawCentered(fontMicro, "BUILD 1.0.4 // JAVA CORE EMULATION", cx, pad + 16f);

        float textStartX = headerStartX + inlineIconSize + gap;
        fontPacket.draw(batch, packetTxt, textStartX, titleY + 12f);
        fontGuard.draw(batch, guardTxt, textStartX + packetW, titleY + 12f);

        drawCentered(fontSub, "D Y N A M I C   N E T W O R K   D E F E N S E", cx, h * 0.46f);
        drawCentered(fontTag, "Adaptive algorithms. Unbreakable defense.", cx, h * 0.40f);

        fontSmall.draw(batch, ready ? "INITIALIZATION COMPLETE" : "INITIALIZING DEFENSE PROTOCOL", barX, barY + 20f);
        drawRightAligned(fontSmall, percent + "%", barX + barW, barY + 20f);
        String statusText = progress < 0.35f ? "LOADING GRAPH MATRIX..." :
                (progress < 0.70f ? "CALIBRATING A* HEURISTICS..." : "A* PATHFINDER ONLINE  //  GRAPH MATRIX LOADED");
        fontMicro.draw(batch, statusText, barX, barY - 10f);

        fontMicro.draw(batch, "FIREWALL CORE", cx - 117f, dotsY + 4f);
        fontMicro.draw(batch, "THREAT DETECTOR", cx - 7f, dotsY + 4f);
        fontMicro.draw(batch, "PRIORITY QUEUE", cx + 103f, dotsY + 4f);

        drawCentered(fontBtn, "ENTER COMMAND CENTER", cx, btnY + 34f);
        String subBtn = ready ? (pulse > 0.4f ? "CLICK OR PRESS ENTER" : "SYSTEM READY") : "STANDBY...";
        drawCentered(fontMicro, subBtn, cx, btnY + 15f);

        batch.end();

        if ((Gdx.input.justTouched() && hovered) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            // game.setScreen(new TitleScreen(game));
        }
    }

    private void setFontAlpha(float alpha) {
        fontPacket.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, alpha);
        fontGuard.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, alpha);
        fontSub.setColor(TEXT_MUTED.r, TEXT_MUTED.g, TEXT_MUTED.b, alpha);
        fontTag.setColor(0.65f, 0.78f, 0.85f, alpha);
        fontSmall.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, alpha);
        fontBtn.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, alpha);
        fontMicro.setColor(0.42f, 0.56f, 0.64f, alpha);
    }

    private void drawOrbitDecor(float cx, float cy, float radius, float alpha) {
        float sweepAngle = (-elapsed * 95f) % 360f;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.08f * alpha);
        sr.arc(cx, cy, radius * 0.96f, sweepAngle, 38f, 24);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.22f, 0.72f, 0.90f, 0.30f * alpha);
        sr.circle(cx, cy, radius, 64);
        sr.setColor(0.22f, 0.72f, 0.90f, 0.16f * alpha);
        sr.circle(cx, cy, radius * 0.78f, 64);

        float rotA = (elapsed * 45f) % 360f;
        float rotB = (-elapsed * 32f) % 360f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.45f * alpha);
        sr.arc(cx, cy, radius * 1.10f, rotA, 50f, 20);
        sr.arc(cx, cy, radius * 1.10f, rotA + 180f, 50f, 20);
        sr.setColor(0.55f, 0.45f, 0.95f, 0.38f * alpha);
        sr.arc(cx, cy, radius * 0.66f, rotB, 70f, 20);
        sr.end();

        float a1 = elapsed * 0.95f;
        float a2 = a1 + MathUtils.PI * 0.66f;
        float a3 = a1 + MathUtils.PI * 1.33f;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, alpha);
        sr.circle(cx + MathUtils.cos(a1) * radius, cy + MathUtils.sin(a1) * radius, 3.4f, 16);
        sr.circle(cx + MathUtils.cos(a2) * radius, cy + MathUtils.sin(a2) * radius, 2.6f, 16);
        sr.circle(cx + MathUtils.cos(a3) * radius, cy + MathUtils.sin(a3) * radius, 3.0f, 16);
        sr.end();
    }

    private void drawGlowingShield(float cx, float cy, float w, float h, float pulse, float alpha) {
        float hw = w / 2f;
        float hh = h / 2f;

        float[] x = { cx, cx + hw, cx + hw * 0.90f, cx + hw * 0.55f, cx, cx - hw * 0.55f, cx - hw * 0.90f, cx - hw };
        float[] y = { cy + hh, cy + hh * 0.55f, cy - hh * 0.15f, cy - hh * 0.68f, cy - hh, cy - hh * 0.68f, cy - hh * 0.15f, cy + hh * 0.55f };

        sr.begin(ShapeRenderer.ShapeType.Line);
        Gdx.gl.glLineWidth(4.5f);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, (0.18f + 0.18f * pulse) * alpha);
        for (int i = 0; i < x.length; i++) {
            int next = (i + 1) % x.length;
            sr.line(x[i], y[i], x[next], y[next]);
        }

        Gdx.gl.glLineWidth(2.2f);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, alpha);
        for (int i = 0; i < x.length; i++) {
            int next = (i + 1) % x.length;
            sr.line(x[i], y[i], x[next], y[next]);
        }

        Gdx.gl.glLineWidth(3.2f);
        sr.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, alpha);
        sr.line(cx - hw * 0.34f, cy - hh * 0.02f, cx - hw * 0.06f, cy - hh * 0.30f);
        sr.line(cx - hw * 0.06f, cy - hh * 0.30f, cx + hw * 0.38f, cy + hh * 0.24f);
        sr.end();
        Gdx.gl.glLineWidth(1f);
    }

    private void drawCentered(BitmapFont font, String text, float cx, float y) {
        layout.setText(font, text);
        font.draw(batch, text, cx - layout.width / 2f, y);
    }

    private void drawRightAligned(BitmapFont font, String text, float rx, float y) {
        layout.setText(font, text);
        font.draw(batch, text, rx - layout.width, y);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        sr.dispose();
        fontPacket.dispose();
        fontGuard.dispose();
        fontSub.dispose();
        fontTag.dispose();
        fontSmall.dispose();
        fontBtn.dispose();
        fontMicro.dispose();
        if (logoTexture != null) {
            logoTexture.dispose();
        }
    }
}
