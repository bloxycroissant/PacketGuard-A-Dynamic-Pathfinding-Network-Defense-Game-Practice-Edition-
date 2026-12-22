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
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class SplashScreen implements Screen {
    private final Game game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer sr;
    private BitmapFont fontPacket, fontGuard, fontSub, fontTag, fontSmall, fontBtn, fontMicro;
    private GlyphLayout layout;

    private Texture logoTexture;
    private static final String LOGO_PATH       = "PacketGuardAssets/Logo & Assets/PacketGuard Logo.png";
    private static final String FONT_TITLE_PATH = "PacketGuardAssets/PacketGuard Fonts/AGENCYB.TTF";
    private static final String FONT_UI_PATH    = "PacketGuardAssets/PacketGuard Fonts/BAHNSCHRIFT.TTF";

    private boolean hasTitleTtf = false;
    private boolean hasUiTtf    = false;

    private float elapsed = 0f;
    private static final float LOAD_DURATION = 3.2f;
    private final Rectangle enterBtnBounds = new Rectangle();
    private final Vector2 mousePos = new Vector2();

    // Floating background packet particles (normalized 0..1 so they scale with window)
    private static final int PARTICLE_COUNT = 30;
    private final float[] pX = new float[PARTICLE_COUNT];
    private final float[] pY = new float[PARTICLE_COUNT];
    private final float[] pSpeed = new float[PARTICLE_COUNT];
    private final float[] pSize = new float[PARTICLE_COUNT];
    private final float[] pPhase = new float[PARTICLE_COUNT];

    private static final String[] STATUS_LABELS = {
        "FIREWALL CORE",
        "THREAT DETECTOR",
        "PRIORITY QUEUE"
    };

    // Color Palette
    private static final Color BG_DARK     = new Color(0.015f, 0.035f, 0.055f, 1f);
    private static final Color CYAN_BRIGHT = new Color(0.32f, 0.85f, 1f, 1f);
    private static final Color CYAN_SOFT   = new Color(0.18f, 0.62f, 0.78f, 0.55f);
    private static final Color GRID_SUBTLE = new Color(0.12f, 0.35f, 0.45f, 0.14f);
    private static final Color GRID_MAJOR  = new Color(0.18f, 0.65f, 0.85f, 0.25f);
    private static final Color WHITE_PURE  = new Color(0.95f, 0.98f, 1f, 1f);
    private static final Color TEXT_SUB    = new Color(0.75f, 0.85f, 0.92f, 1f);
    private static final Color TEXT_TAG    = new Color(0.68f, 0.80f, 0.88f, 1f);
    private static final Color TEXT_MICRO  = new Color(0.54f, 0.68f, 0.76f, 1f);
    private static final Color GREEN_OK    = new Color(0.25f, 0.92f, 0.55f, 1f);

    public SplashScreen(Game game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new ScreenViewport(camera);
        viewport.apply(true);

        batch = new SpriteBatch();
        sr = new ShapeRenderer();
        layout = new GlyphLayout();

        hasTitleTtf = Gdx.files.internal(FONT_TITLE_PATH).exists();
        hasUiTtf    = Gdx.files.internal(FONT_UI_PATH).exists();

        if (hasTitleTtf) {
            FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_TITLE_PATH));
            fontPacket = makeTtf(titleGen, 68, WHITE_PURE);
            fontGuard  = makeTtf(titleGen, 68, CYAN_BRIGHT);
            fontBtn    = makeTtf(titleGen, 22, WHITE_PURE);
            titleGen.dispose();
        } else {
            fontPacket = createFont(WHITE_PURE, true);
            fontGuard  = createFont(CYAN_BRIGHT, true);
            fontBtn    = createFont(WHITE_PURE, true);
        }

        if (hasUiTtf) {
            FreeTypeFontGenerator uiGen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_UI_PATH));
            fontSub   = makeTtf(uiGen, 18, TEXT_SUB);
            fontTag   = makeTtf(uiGen, 19, TEXT_TAG);
            fontSmall = makeTtf(uiGen, 15, CYAN_BRIGHT);
            fontMicro = makeTtf(uiGen, 13, TEXT_MICRO);
            uiGen.dispose();
        } else {
            fontSub   = createFont(TEXT_SUB, true);
            fontTag   = createFont(TEXT_TAG, true);
            fontSmall = createFont(CYAN_BRIGHT, true);
            fontMicro = createFont(TEXT_MICRO, true);
        }

        if (Gdx.files.internal(LOGO_PATH).exists()) {
            // 'true' generates mipmaps so downscaling looks smooth instead of jagged
            logoTexture = new Texture(Gdx.files.internal(LOGO_PATH), true);
            logoTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        }

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            pX[i] = MathUtils.random(0f, 1f);
            pY[i] = MathUtils.random(0f, 1f);
            pSpeed[i] = MathUtils.random(0.025f, 0.08f);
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

    private BitmapFont createFont(Color color, boolean linearFilter) {
        BitmapFont f = new BitmapFont();
        TextureFilter filter = linearFilter ? TextureFilter.Linear : TextureFilter.Nearest;
        f.getRegion().getTexture().setFilter(filter, filter);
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

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        float cx = w / 2f;

        if (w <= 0 || h <= 0) return;

        // Dynamic UI scale based on current window size
        float uiScale = MathUtils.clamp(Math.min(w / 1280f, h / 720f), 0.55f, 1.35f);

        if (hasTitleTtf) {
            fontPacket.getData().setScale(uiScale);
            fontGuard.getData().setScale(uiScale);
            fontBtn.getData().setScale(uiScale);
        } else {
            fontPacket.getData().setScale(3.2f * uiScale);
            fontGuard.getData().setScale(3.2f * uiScale);
            fontBtn.getData().setScale(1.0f * uiScale);
        }

        if (hasUiTtf) {
            fontSub.getData().setScale(uiScale);
            fontTag.getData().setScale(uiScale);
            fontSmall.getData().setScale(uiScale);
            fontMicro.getData().setScale(uiScale);
        } else {
            fontSub.getData().setScale(1.05f * uiScale);
            fontTag.getData().setScale(1.1f * uiScale);
            fontSmall.getData().setScale(0.85f * uiScale);
            fontMicro.getData().setScale(0.75f * uiScale);
        }

        // Update particles (normalized 0..1)
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            pY[i] += pSpeed[i] * delta;
            if (pY[i] > 1.02f) {
                pY[i] = -0.02f;
                pX[i] = MathUtils.random(0f, 1f);
            }
        }

        ScreenUtils.clear(BG_DARK);

        camera.update();
        sr.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // 1. Edge-to-Edge Background Grid & Major Blueprint Guide Lines
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(GRID_SUBTLE.r, GRID_SUBTLE.g, GRID_SUBTLE.b, GRID_SUBTLE.a * introAlpha);
        float step = 40f * uiScale;
        float gridScroll = (elapsed * 8f * uiScale) % step;
        for (float x = 0; x <= w; x += step) sr.line(x, 0, x, h);
        for (float y = -step; y <= h + step; y += step) sr.line(0, y + gridScroll, w, y + gridScroll);

        sr.setColor(GRID_MAJOR.r, GRID_MAJOR.g, GRID_MAJOR.b, GRID_MAJOR.a * introAlpha);
        float[] vLines = { w * 0.085f, w * 0.285f, w * 0.48f, w * 0.725f, w * 0.915f };
        float[] hLines = { h * 0.79f, h * 0.50f, h * 0.14f };
        for (float vx : vLines) sr.line(vx, 0, vx, h);
        for (float hy : hLines) sr.line(0, hy, w, hy);

        // Outer Frame Brackets
        sr.setColor(CYAN_SOFT.r, CYAN_SOFT.g, CYAN_SOFT.b, CYAN_SOFT.a * introAlpha);
        float pad = 18f * uiScale;
        float bLen = 140f * uiScale * Math.min(1f, elapsed / 0.6f);
        float bH = 26f * uiScale;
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
            float py = ((elapsed * (110f + i * 25f) * uiScale + i * 190f) % (h + 120f)) - 60f;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.22f * introAlpha);
            sr.rect(vLines[i] - 1.5f, py - 35f * uiScale, 3f, 70f * uiScale);
            sr.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, 0.85f * introAlpha);
            sr.circle(vLines[i], py, 2.2f * uiScale, 12);
        }
        for (int i = 0; i < hLines.length; i++) {
            float px = ((elapsed * (140f + i * 35f) * uiScale + i * 260f) % (w + 160f)) - 80f;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.20f * introAlpha);
            sr.rect(px - 45f * uiScale, hLines[i] - 1.5f, 90f * uiScale, 3f);
            sr.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, 0.8f * introAlpha);
            sr.circle(px, hLines[i], 2.0f * uiScale, 12);
        }

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float flicker = 0.35f + 0.65f * (0.5f + 0.5f * MathUtils.sin(elapsed * 2.5f + pPhase[i]));
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.35f * flicker * introAlpha);
            sr.circle(pX[i] * w, pY[i] * h, pSize[i] * uiScale, 10);
        }

        // Horizontal CRT Scanline Sweep
        float scanY = h - ((elapsed * 130f * uiScale) % (h + 80f)) + 40f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.045f * introAlpha);
        sr.rect(0, scanY - 18f * uiScale, w, 36f * uiScale);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.12f * introAlpha);
        sr.rect(0, scanY, w, 1.5f);
        sr.end();

        // 3. Top Centered Orbital Radar Rings (enlarged for bigger logo)
        float topLogoY = h * 0.75f + MathUtils.sin(elapsed * 1.8f) * 3.5f * uiScale;
        drawOrbitDecor(cx, topLogoY, 118f * uiScale, uiScale, introAlpha);

        if (logoTexture == null) {
            drawGlowingShield(cx, topLogoY, 96f * uiScale, 116f * uiScale, pulse, introAlpha);
        }

        // 4. Title positioning with crisp vector shield + checkmark
        float titleY = h * 0.525f;
        String packetTxt = "PACKET";
        String guardTxt = "GUARD";
        layout.setText(fontPacket, packetTxt);
        float packetW = layout.width;
        layout.setText(fontGuard, guardTxt);
        float guardW = layout.width;

        float inlineIconSize = 62f * uiScale;
        float gap = 16f * uiScale;
        float totalHeaderW = inlineIconSize + gap + packetW + guardW;
        float headerStartX = cx - totalHeaderW / 2f;

        drawGlowingShield(headerStartX + inlineIconSize / 2f, titleY - 10f * uiScale,
                56f * uiScale, 68f * uiScale, pulse, introAlpha);

        // 5. Animated Progress Bar
        float barW = Math.min(w * 0.45f, 420f * uiScale);
        float barH = 5f * uiScale;
        float barX = cx - barW / 2f;
        float barY = h * 0.295f;
        float fillW = barW * progress;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.10f, 0.18f, 0.25f, 0.9f * introAlpha);
        sr.rect(barX, barY, barW, barH);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, (0.22f + 0.12f * pulse) * introAlpha);
        sr.rect(barX, barY - 3f * uiScale, fillW, barH + 6f * uiScale);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, introAlpha);
        sr.rect(barX, barY, fillW, barH);

        if (fillW > 20f * uiScale) {
            float shineX = barX + ((elapsed * 220f * uiScale) % (fillW + 40f * uiScale)) - 20f * uiScale;
            float clampedX = Math.max(barX, shineX);
            float shineW = Math.min(24f * uiScale, (barX + fillW) - clampedX);
            if (shineW > 0f) {
                sr.setColor(1f, 1f, 1f, 0.65f * introAlpha);
                sr.rect(clampedX, barY, shineW, barH);
            }
        }

        // Dynamic spacing for the 3 status dots & labels so they NEVER overlap
        float dotsY = h * 0.235f;
        float dotRadius = 3.2f * uiScale;
        float dotTextGap = 8f * uiScale;
        float itemGap = 28f * uiScale;
        float[] labelWidths = new float[STATUS_LABELS.length];
        float totalStatusW = 0f;
        for (int i = 0; i < STATUS_LABELS.length; i++) {
            layout.setText(fontMicro, STATUS_LABELS[i]);
            labelWidths[i] = layout.width;
            totalStatusW += (dotRadius * 2f) + dotTextGap + labelWidths[i];
            if (i < STATUS_LABELS.length - 1) totalStatusW += itemGap;
        }
        float[] dotX = new float[STATUS_LABELS.length];
        float cursorX = cx - totalStatusW / 2f;
        for (int i = 0; i < STATUS_LABELS.length; i++) {
            dotX[i] = cursorX + dotRadius;
            float dotPulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 4.5f - i * 1.1f);
            sr.setColor(GREEN_OK.r, GREEN_OK.g, GREEN_OK.b, (0.25f * dotPulse) * introAlpha);
            sr.circle(dotX[i], dotsY, (5.5f + dotPulse * 2f) * uiScale, 16);
            sr.setColor(GREEN_OK.r, GREEN_OK.g, GREEN_OK.b, (0.65f + 0.35f * dotPulse) * introAlpha);
            sr.circle(dotX[i], dotsY, dotRadius, 16);
            cursorX += (dotRadius * 2f) + dotTextGap + labelWidths[i] + itemGap;
        }
        sr.end();

        // 6. "ENTER COMMAND CENTER" Button
        float btnW = 264f * uiScale;
        float btnH = 52f * uiScale;
        float btnX = cx - btnW / 2f;
        float btnY = h * 0.13f;
        enterBtnBounds.set(btnX, btnY, btnW, btnH);

        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);
        boolean hovered = enterBtnBounds.contains(mousePos.x, mousePos.y);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        if (hovered || ready) {
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, (hovered ? 0.22f : 0.10f * pulse) * introAlpha);
            sr.rect(btnX - 4f * uiScale, btnY - 4f * uiScale, btnW + 8f * uiScale, btnH + 8f * uiScale);
        }
        sr.setColor(hovered ? new Color(0.10f, 0.34f, 0.48f, 0.90f * introAlpha)
                            : new Color(0.03f, 0.11f, 0.17f, 0.78f * introAlpha));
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

        // 7. Draw Top Logo Image & Text Overlays
        batch.begin();

        if (logoTexture != null) {
            float mainSize = (175f + pulse * 4f) * uiScale;
            batch.setColor(1f, 1f, 1f, introAlpha);
            batch.draw(logoTexture, cx - mainSize / 2f, topLogoY - mainSize / 2f, mainSize, mainSize);
            batch.setColor(Color.WHITE);
        }

        setFontAlpha(introAlpha);

        fontMicro.draw(batch, "PG // SECURE BOOT", pad + 8f * uiScale, h - pad - 10f * uiScale);
        drawRightAligned(fontMicro, "01 // GRAPH ENGINE", w - pad - 8f * uiScale, h - pad - 10f * uiScale);
        fontMicro.draw(batch, "256 // ACTIVE VERTICES", pad + 8f * uiScale, pad + 18f * uiScale);
        drawRightAligned(fontMicro, "A* // HEURISTIC READY", w - pad - 8f * uiScale, pad + 18f * uiScale);
        drawCentered(fontMicro, "BUILD 1.0.4 // JAVA CORE EMULATION", cx, pad + 16f * uiScale);

        float textStartX = headerStartX + inlineIconSize + gap;
        fontPacket.draw(batch, packetTxt, textStartX, titleY + 12f * uiScale);
        fontGuard.draw(batch, guardTxt, textStartX + packetW, titleY + 12f * uiScale);

        drawCentered(fontSub, "D Y N A M I C   N E T W O R K   D E F E N S E", cx, h * 0.45f);
        drawCentered(fontTag, "Adaptive algorithms. Unbreakable defense.", cx, h * 0.39f);

        fontSmall.draw(batch, ready ? "INITIALIZATION COMPLETE" : "INITIALIZING DEFENSE PROTOCOL",
                barX, barY + 20f * uiScale);
        drawRightAligned(fontSmall, percent + "%", barX + barW, barY + 20f * uiScale);
        String statusText = progress < 0.35f ? "LOADING GRAPH MATRIX..." :
                (progress < 0.70f ? "CALIBRATING A* HEURISTICS..." : "A* PATHFINDER ONLINE  //  GRAPH MATRIX LOADED");
        fontMicro.draw(batch, statusText, barX, barY - 10f * uiScale);

        for (int i = 0; i < STATUS_LABELS.length; i++) {
            fontMicro.draw(batch, STATUS_LABELS[i], dotX[i] + dotRadius + dotTextGap, dotsY + 4.5f * uiScale);
        }

        drawCentered(fontBtn, "ENTER COMMAND CENTER", cx, btnY + 34f * uiScale);
        String subBtn = ready ? (pulse > 0.4f ? "CLICK OR PRESS ENTER" : "SYSTEM READY") : "STANDBY...";
        drawCentered(fontMicro, subBtn, cx, btnY + 15f * uiScale);

        batch.end();

        if ((Gdx.input.justTouched() && hovered)
                || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            // game.setScreen(new TitleScreen(game));
        }
    }

    private void setFontAlpha(float alpha) {
        fontPacket.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, alpha);
        fontGuard.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, alpha);
        fontSub.setColor(TEXT_SUB.r, TEXT_SUB.g, TEXT_SUB.b, alpha);
        fontTag.setColor(TEXT_TAG.r, TEXT_TAG.g, TEXT_TAG.b, alpha);
        fontSmall.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, alpha);
        fontBtn.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, alpha);
        fontMicro.setColor(TEXT_MICRO.r, TEXT_MICRO.g, TEXT_MICRO.b, alpha);
    }

    private void drawOrbitDecor(float cx, float cy, float radius, float uiScale, float alpha) {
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
        sr.circle(cx + MathUtils.cos(a1) * radius, cy + MathUtils.sin(a1) * radius, 3.4f * uiScale, 16);
        sr.circle(cx + MathUtils.cos(a2) * radius, cy + MathUtils.sin(a2) * radius, 2.6f * uiScale, 16);
        sr.circle(cx + MathUtils.cos(a3) * radius, cy + MathUtils.sin(a3) * radius, 3.0f * uiScale, 16);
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
