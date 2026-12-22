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
    private BitmapFont fontPacket, fontGuard, fontSub, fontTag, fontSmall, fontBtn, fontMicro, fontCode, fontBadge;
    private GlyphLayout layout;

    private Texture logoTexture;
    private Texture ffLogoTexture;
    private static final String LOGO_PATH       = "PacketGuardAssets/Logo & Assets/PacketGuard Logo.png";
    private static final String FF_LOGO_PATH    = "PacketGuardAssets/Logo & Assets/Fanatic Four Logo.jpg";
    private static final String FONT_TITLE_PATH = "PacketGuardAssets/PacketGuard Fonts/AGENCYB.TTF";
    private static final String FONT_UI_PATH    = "PacketGuardAssets/PacketGuard Fonts/BAHNSCHRIFT.TTF";

    private boolean hasTitleTtf = false;
    private boolean hasUiTtf    = false;

    private float elapsed = 0f;
    private static final float LOAD_DURATION = 3.2f;
    private final Rectangle enterBtnBounds = new Rectangle();
    private final Vector2 mousePos = new Vector2();

    // Floating background particles (normalized 0..1)
    private static final int PARTICLE_COUNT = 34;
    private final float[] pX = new float[PARTICLE_COUNT];
    private final float[] pY = new float[PARTICLE_COUNT];
    private final float[] pSpeed = new float[PARTICLE_COUNT];
    private final float[] pSize = new float[PARTICLE_COUNT];
    private final float[] pPhase = new float[PARTICLE_COUNT];

    // Falling hex/binary stream tokens
    private static final String[] STREAM_TOKENS = {
        "01", "10", "FF", "A*", "443", "SYN", "ACK", "0x7F", "TLS", "256", "HEX", "0x1A"
    };
    private static final int STREAM_COUNT = 14;
    private final float[] sX = new float[STREAM_COUNT];
    private final float[] sY = new float[STREAM_COUNT];
    private final float[] sSpeed = new float[STREAM_COUNT];
    private final int[] sToken = new int[STREAM_COUNT];

    // Background network graph nodes & edges
    private static final float[][] NET_NODES = {
        { 0.08f, 0.80f }, { 0.16f, 0.64f }, { 0.11f, 0.44f }, { 0.22f, 0.30f },
        { 0.80f, 0.72f }, { 0.90f, 0.56f }, { 0.84f, 0.36f }, { 0.93f, 0.22f },
        { 0.73f, 0.50f }, { 0.27f, 0.78f }
    };
    private static final int[][] NET_EDGES = {
        { 0, 1 }, { 1, 2 }, { 2, 3 }, { 1, 9 },
        { 4, 5 }, { 5, 6 }, { 6, 7 }, { 4, 8 }, { 8, 6 }
    };

    private static final String[] STATUS_LABELS = {
        "FIREWALL CORE",
        "THREAT DETECTOR",
        "PRIORITY QUEUE"
    };

    // Hybrid Palette: #5 Navy/Cyan + #3 Emerald/Teal + #1 Yellow Warning + #5 Red Alert
    private static final Color BG_LEFT      = new Color(0.020f, 0.048f, 0.078f, 1f);
    private static final Color BG_RIGHT     = new Color(0.042f, 0.150f, 0.220f, 1f);
    private static final Color CYAN_BRIGHT  = new Color(0.32f, 0.85f, 1f, 1f);
    private static final Color CYAN_SOFT    = new Color(0.18f, 0.62f, 0.78f, 0.55f);
    private static final Color CYAN_GLOW    = new Color(0.20f, 0.70f, 0.88f, 1f);
    private static final Color EMERALD_OK   = new Color(0.18f, 0.90f, 0.64f, 1f);
    private static final Color AMBER_WARN   = new Color(1.00f, 0.78f, 0.18f, 1f);
    private static final Color RED_ALERT    = new Color(0.95f, 0.28f, 0.34f, 1f);
    private static final Color GRID_SUBTLE  = new Color(0.12f, 0.35f, 0.45f, 0.10f);
    private static final Color WHITE_PURE   = new Color(0.95f, 0.98f, 1f, 1f);
    private static final Color TEXT_SUB     = new Color(0.75f, 0.85f, 0.92f, 1f);
    private static final Color TEXT_TAG     = new Color(0.68f, 0.80f, 0.88f, 1f);
    private static final Color TEXT_MICRO   = new Color(0.54f, 0.68f, 0.76f, 1f);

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
            fontBadge  = makeTtf(titleGen, 20, WHITE_PURE);
            titleGen.dispose();
        } else {
            fontPacket = createFont(WHITE_PURE, true);
            fontGuard  = createFont(CYAN_BRIGHT, true);
            fontBtn    = createFont(WHITE_PURE, true);
            fontBadge  = createFont(WHITE_PURE, true);
        }

        if (hasUiTtf) {
            FreeTypeFontGenerator uiGen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_UI_PATH));
            fontSub   = makeTtf(uiGen, 18, TEXT_SUB);
            fontTag   = makeTtf(uiGen, 19, TEXT_TAG);
            fontSmall = makeTtf(uiGen, 15, CYAN_BRIGHT);
            fontMicro = makeTtf(uiGen, 12, TEXT_MICRO);
            fontCode  = makeTtf(uiGen, 11, CYAN_GLOW);
            uiGen.dispose();
        } else {
            fontSub   = createFont(TEXT_SUB, true);
            fontTag   = createFont(TEXT_TAG, true);
            fontSmall = createFont(CYAN_BRIGHT, true);
            fontMicro = createFont(TEXT_MICRO, true);
            fontCode  = createFont(CYAN_GLOW, true);
        }

        if (Gdx.files.internal(LOGO_PATH).exists()) {
            logoTexture = new Texture(Gdx.files.internal(LOGO_PATH), true);
            logoTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        }

        if (Gdx.files.internal(FF_LOGO_PATH).exists()) {
            ffLogoTexture = new Texture(Gdx.files.internal(FF_LOGO_PATH), true);
            ffLogoTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        }

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            pX[i] = MathUtils.random(0f, 1f);
            pY[i] = MathUtils.random(0f, 1f);
            pSpeed[i] = MathUtils.random(0.02f, 0.07f);
            pSize[i] = MathUtils.random(1.4f, 3.0f);
            pPhase[i] = MathUtils.random(0f, MathUtils.PI2);
        }

        for (int i = 0; i < STREAM_COUNT; i++) {
            sX[i] = MathUtils.random(0.02f, 0.25f);
            sY[i] = MathUtils.random(0.10f, 0.96f);
            sSpeed[i] = MathUtils.random(0.04f, 0.11f);
            sToken[i] = MathUtils.random(0, STREAM_TOKENS.length - 1);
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

        float uiScale = MathUtils.clamp(Math.min(w / 1280f, h / 720f), 0.55f, 1.35f);

        if (hasTitleTtf) {
            fontPacket.getData().setScale(uiScale);
            fontGuard.getData().setScale(uiScale);
            fontBtn.getData().setScale(uiScale);
            fontBadge.getData().setScale(uiScale);
        } else {
            fontPacket.getData().setScale(3.2f * uiScale);
            fontGuard.getData().setScale(3.2f * uiScale);
            fontBtn.getData().setScale(1.0f * uiScale);
            fontBadge.getData().setScale(1.0f * uiScale);
        }

        if (hasUiTtf) {
            fontSub.getData().setScale(uiScale);
            fontTag.getData().setScale(uiScale);
            fontSmall.getData().setScale(uiScale);
            fontMicro.getData().setScale(uiScale);
            fontCode.getData().setScale(uiScale);
        } else {
            fontSub.getData().setScale(1.05f * uiScale);
            fontTag.getData().setScale(1.1f * uiScale);
            fontSmall.getData().setScale(0.85f * uiScale);
            fontMicro.getData().setScale(0.75f * uiScale);
            fontCode.getData().setScale(0.65f * uiScale);
        }

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            pY[i] += pSpeed[i] * delta;
            if (pY[i] > 1.02f) {
                pY[i] = -0.02f;
                pX[i] = MathUtils.random(0f, 1f);
            }
        }

        for (int i = 0; i < STREAM_COUNT; i++) {
            sY[i] -= sSpeed[i] * delta;
            if (sY[i] < 0.08f) {
                sY[i] = 0.96f;
                sX[i] = MathUtils.random(0.02f, 0.25f);
                sToken[i] = MathUtils.random(0, STREAM_TOKENS.length - 1);
            }
        }

        ScreenUtils.clear(BG_LEFT);

        camera.update();
        sr.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // 1. Diagonal Split Background
        float splitBottomX = w * 0.21f;
        float splitTopX    = w * 0.43f;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(BG_RIGHT);
        sr.triangle(splitBottomX, 0, w, 0, w, h);
        sr.triangle(splitBottomX, 0, w, h, splitTopX, h);

        // Bottom-left chamfered Boot Telemetry panel (#5 + #3)
        float telW = 210f * uiScale;
        float telH = 82f * uiScale;
        float telX = 20f * uiScale;
        float telY = 48f * uiScale;
        float cCut = 12f * uiScale;
        sr.setColor(0.02f, 0.06f, 0.10f, 0.72f * introAlpha);
        sr.rect(telX, telY, telW - cCut, telH);
        sr.rect(telX + telW - cCut, telY, cCut, telH - cCut);
        sr.triangle(telX + telW - cCut, telY + telH - cCut,
                    telX + telW - cCut, telY + telH,
                    telX + telW, telY + telH - cCut);

        // Bottom-right vertical spectrum equalizer panel (#5)
        float eqW = 148f * uiScale;
        float eqH = 56f * uiScale;
        float eqX = w - eqW - 20f * uiScale;
        float eqY = 48f * uiScale;
        sr.setColor(0.02f, 0.06f, 0.10f, 0.65f * introAlpha);
        sr.rect(eqX, eqY, eqW, eqH);

        int barCount = 12;
        float bGap = 4f * uiScale;
        float bW = (eqW - 20f * uiScale - (barCount - 1) * bGap) / barCount;
        for (int i = 0; i < barCount; i++) {
            float wave = 0.25f + 0.75f * (0.5f + 0.5f * MathUtils.sin(elapsed * (3.2f + i * 0.25f) + i * 0.8f));
            float bH = (eqH - 22f * uiScale) * wave;
            Color bc = (i >= 9 && !ready) ? AMBER_WARN : (ready ? EMERALD_OK : CYAN_BRIGHT);
            sr.setColor(bc.r, bc.g, bc.b, 0.72f * introAlpha);
            sr.rect(eqX + 10f * uiScale + i * (bW + bGap), eqY + 8f * uiScale, bW, bH);
        }
        sr.end();

        // 2. Background Grid, Diagonal Beam, Chamfered Frames & Network Graph Edges
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(GRID_SUBTLE.r, GRID_SUBTLE.g, GRID_SUBTLE.b, GRID_SUBTLE.a * introAlpha);
        float step = 44f * uiScale;
        float gridScroll = (elapsed * 8f * uiScale) % step;
        for (float x = 0; x <= w; x += step) sr.line(x, 0, x, h);
        for (float y = -step; y <= h + step; y += step) sr.line(0, y + gridScroll, w, y + gridScroll);

        // Glowing diagonal beam
        Gdx.gl.glLineWidth(2.0f);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, (0.24f + 0.14f * pulse) * introAlpha);
        sr.line(splitBottomX, 0, splitTopX, h);
        Gdx.gl.glLineWidth(1f);

        // Chamfered outline for Telemetry box
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.42f * introAlpha);
        drawChamferRect(telX, telY, telW, telH, cCut);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.85f * introAlpha);
        sr.line(telX, telY + telH, telX + 46f * uiScale, telY + telH);

        // Equalizer panel border
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.35f * introAlpha);
        sr.rect(eqX, eqY, eqW, eqH);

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

        // Network graph edges
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.14f * introAlpha);
        for (int[] edge : NET_EDGES) {
            sr.line(NET_NODES[edge[0]][0] * w, NET_NODES[edge[0]][1] * h,
                    NET_NODES[edge[1]][0] * w, NET_NODES[edge[1]][1] * h);
        }
        sr.end();

        // 3. Traveling Packets, Beam Pulse, Particles & CRT Scanline
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (float[] node : NET_NODES) {
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.35f * introAlpha);
            sr.circle(node[0] * w, node[1] * h, 3.0f * uiScale, 12);
        }
        for (int i = 0; i < NET_EDGES.length; i++) {
            float t = ((elapsed * (0.28f + i * 0.04f)) + i * 0.23f) % 1f;
            int a = NET_EDGES[i][0];
            int b = NET_EDGES[i][1];
            float px = MathUtils.lerp(NET_NODES[a][0] * w, NET_NODES[b][0] * w, t);
            float py = MathUtils.lerp(NET_NODES[a][1] * h, NET_NODES[b][1] * h, t);
            sr.setColor(i % 3 == 0 ? EMERALD_OK : (i % 3 == 1 ? CYAN_BRIGHT : AMBER_WARN));
            sr.circle(px, py, 2.5f * uiScale, 10);
        }

        float beamT = (elapsed * 0.26f) % 1f;
        float bx = MathUtils.lerp(splitBottomX, splitTopX, beamT);
        float by = h * beamT;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.42f * introAlpha);
        sr.circle(bx, by, 5.5f * uiScale, 14);
        sr.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, 0.88f * introAlpha);
        sr.circle(bx, by, 2.2f * uiScale, 12);

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float flicker = 0.35f + 0.65f * (0.5f + 0.5f * MathUtils.sin(elapsed * 2.5f + pPhase[i]));
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.32f * flicker * introAlpha);
            sr.circle(pX[i] * w, pY[i] * h, pSize[i] * uiScale, 10);
        }

        float scanY = h - ((elapsed * 120f * uiScale) % (h + 80f)) + 40f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.04f * introAlpha);
        sr.rect(0, scanY - 16f * uiScale, w, 32f * uiScale);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.10f * introAlpha);
        sr.rect(0, scanY, w, 1.5f);
        sr.end();

        // 4. Orbital Radar Rings + Open Curved Arcs (matched to MenuScreen: 0.725f & 128f radius)
        float topLogoY = h * 0.725f + MathUtils.sin(elapsed * 1.8f) * 3.0f * uiScale;
        drawOrbitDecor(cx, topLogoY, 128f * uiScale, uiScale, introAlpha);

        if (logoTexture == null) {
            drawGlowingShield(cx, topLogoY, 108f * uiScale, 130f * uiScale, pulse, introAlpha);
        }

        // 5. Top Center Trapezoid Header (drawn AFTER radar ring so it stays crisp and on top)
        float trapWTop = 340f * uiScale;
        float trapWBot = 280f * uiScale;
        float trapH    = 50f * uiScale;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.03f, 0.08f, 0.13f, 0.96f * introAlpha);
        sr.triangle(cx - trapWTop / 2f, h, cx + trapWTop / 2f, h, cx + trapWBot / 2f, h - trapH);
        sr.triangle(cx - trapWTop / 2f, h, cx + trapWBot / 2f, h - trapH, cx - trapWBot / 2f, h - trapH);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.75f * introAlpha);
        sr.line(cx - trapWBot / 2f, h - trapH, cx + trapWBot / 2f, h - trapH);
        sr.line(cx - trapWTop / 2f, h, cx - trapWBot / 2f, h - trapH);
        sr.line(cx + trapWTop / 2f, h, cx + trapWBot / 2f, h - trapH);
        sr.end();

        // 6. Title positioning with crisp vector shield + checkmark
        float titleY = h * 0.505f;
        String packetTxt = "PACKET";
        String guardTxt  = "GUARD";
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

        // 7. Segmented Tactical Progress Bar (#3 Emerald/Teal + #1 Yellow Warning tip)
        float barW = Math.min(w * 0.45f, 420f * uiScale);
        float barH = 10f * uiScale;
        float barX = cx - barW / 2f;
        float barY = h * 0.285f;
        int segments = 24;
        float segGap = 3.5f * uiScale;
        float segW = (barW - (segments - 1) * segGap) / segments;
        int filledSegs = Math.round(segments * progress);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < segments; i++) {
            float sx = barX + i * (segW + segGap);
            if (i < filledSegs) {
                Color segColor = ready ? EMERALD_OK : (i == filledSegs - 1 ? AMBER_WARN : CYAN_BRIGHT);
                sr.setColor(segColor.r, segColor.g, segColor.b, introAlpha);
            } else {
                sr.setColor(0.08f, 0.16f, 0.22f, 0.85f * introAlpha);
            }
            sr.rect(sx, barY, segW, barH);
        }

        // Dynamic spacing for the 3 status dots & labels
        float dotsY = h * 0.225f;
        float dotRadius = 3.4f * uiScale;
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
            Color dotColor = (i == 2 && !ready) ? AMBER_WARN : EMERALD_OK;
            sr.setColor(dotColor.r, dotColor.g, dotColor.b, (0.28f * dotPulse) * introAlpha);
            sr.circle(dotX[i], dotsY, (5.8f + dotPulse * 2f) * uiScale, 16);
            sr.setColor(dotColor.r, dotColor.g, dotColor.b, (0.68f + 0.32f * dotPulse) * introAlpha);
            sr.circle(dotX[i], dotsY, dotRadius, 16);
            cursorX += (dotRadius * 2f) + dotTextGap + labelWidths[i] + itemGap;
        }
        sr.end();

        // 8. Chamfered "ENTER COMMAND CENTER" Button
        float btnW = 274f * uiScale;
        float btnH = 54f * uiScale;
        float btnX = cx - btnW / 2f;
        float btnY = h * 0.125f;
        float btnCut = 12f * uiScale;
        enterBtnBounds.set(btnX, btnY, btnW, btnH);

        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);
        boolean hovered = enterBtnBounds.contains(mousePos.x, mousePos.y);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(hovered ? new Color(0.10f, 0.38f, 0.50f, 0.92f * introAlpha)
                            : new Color(0.03f, 0.12f, 0.18f, 0.82f * introAlpha));
        sr.rect(btnX, btnY, btnW - btnCut, btnH);
        sr.rect(btnX + btnW - btnCut, btnY, btnCut, btnH - btnCut);
        sr.triangle(btnX + btnW - btnCut, btnY + btnH - btnCut,
                    btnX + btnW - btnCut, btnY + btnH,
                    btnX + btnW, btnY + btnH - btnCut);
        if (hovered || ready) {
            sr.setColor(ready ? EMERALD_OK : CYAN_BRIGHT);
            sr.rect(btnX, btnY, 4.5f * uiScale, btnH);
        }
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        Color btnBorder = hovered ? WHITE_PURE : (ready ? EMERALD_OK : CYAN_BRIGHT);
        sr.setColor(btnBorder.r, btnBorder.g, btnBorder.b, (hovered ? 1f : 0.72f + 0.28f * pulse) * introAlpha);
        drawChamferRect(btnX, btnY, btnW, btnH, btnCut);
        sr.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // 9. Draw Code Streams, Telemetry, Logos & Text
        batch.begin();

        fontCode.setColor(CYAN_GLOW.r, CYAN_GLOW.g, CYAN_GLOW.b, 0.20f * introAlpha);
        for (int i = 0; i < STREAM_COUNT; i++) {
            fontCode.draw(batch, STREAM_TOKENS[sToken[i]], sX[i] * w, sY[i] * h);
        }

        // Bottom-left boot telemetry box
        float tx = telX + 10f * uiScale;
        fontCode.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.88f * introAlpha);
        fontCode.draw(batch, "// BOOT TELEMETRY", tx, telY + telH - 10f * uiScale);
        fontCode.setColor(ready ? EMERALD_OK : AMBER_WARN);
        fontCode.draw(batch, ready ? "IDS: ONLINE   TLS: OK" : "IDS: SYNCING  TLS: INIT", tx, telY + telH - 29f * uiScale);
        fontCode.setColor(TEXT_MICRO.r, TEXT_MICRO.g, TEXT_MICRO.b, 0.88f * introAlpha);
        fontCode.draw(batch, "FIREWALL: LAYER 7", tx, telY + telH - 46f * uiScale);
        fontCode.setColor(RED_ALERT.r, RED_ALERT.g, RED_ALERT.b, 0.90f * introAlpha);
        fontCode.draw(batch, "BREACHES: 0  //  SAFE", tx, telY + telH - 63f * uiScale);

        // Equalizer label
        fontMicro.setColor(TEXT_MICRO.r, TEXT_MICRO.g, TEXT_MICRO.b, 0.85f * introAlpha);
        fontMicro.draw(batch, "PACKET FLOW", eqX + 10f * uiScale, eqY + eqH - 6f * uiScale);

        // Top Header: Fanatic Four Logo + Name
        if (ffLogoTexture != null) {
            float ffSize = 34f * uiScale;
            layout.setText(fontBadge, "FANATIC FOUR");
            float groupW = ffSize + 10f * uiScale + layout.width;
            float startX = cx - groupW / 2f;
            float ffY = h - trapH / 2f - ffSize / 2f;

            batch.setColor(1f, 1f, 1f, introAlpha);
            batch.draw(ffLogoTexture, startX, ffY, ffSize, ffSize);
            batch.setColor(Color.WHITE);

            float textX = startX + ffSize + 10f * uiScale;
            fontBadge.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, introAlpha);
            fontBadge.draw(batch, "FANATIC FOUR", textX, h - 10f * uiScale);
            fontMicro.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, introAlpha);
            fontMicro.draw(batch, "GAMES", textX + (layout.width / 2f) - 18f * uiScale, h - 31f * uiScale);
        } else {
            drawCentered(fontBadge, "FANATIC FOUR", cx, h - 12f * uiScale);
            drawCentered(fontMicro, "GAMES", cx, h - 32f * uiScale);
        }

        // Hero Logo (218f, framed cleanly inside 128f radar ring)
        if (logoTexture != null) {
            float mainSize = (218f + pulse * 4f) * uiScale;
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

        drawCentered(fontSub, "D Y N A M I C   N E T W O R K   D E F E N S E", cx, h * 0.430f);
        drawCentered(fontTag, "Adaptive algorithms. Unbreakable defense.", cx, h * 0.370f);

        fontSmall.setColor(ready ? EMERALD_OK : CYAN_BRIGHT);
        fontSmall.draw(batch, ready ? "INITIALIZATION COMPLETE" : "INITIALIZING DEFENSE PROTOCOL",
                barX, barY + 26f * uiScale);
        drawRightAligned(fontSmall, percent + "%", barX + barW, barY + 26f * uiScale);
        String statusText = progress < 0.35f ? "LOADING GRAPH MATRIX..." :
                (progress < 0.70f ? "CALIBRATING A* HEURISTICS..." : "A* PATHFINDER ONLINE  //  GRAPH MATRIX LOADED");
        fontMicro.setColor(TEXT_MICRO.r, TEXT_MICRO.g, TEXT_MICRO.b, introAlpha);
        fontMicro.draw(batch, statusText, barX, barY - 8f * uiScale);

        for (int i = 0; i < STATUS_LABELS.length; i++) {
            fontMicro.draw(batch, STATUS_LABELS[i], dotX[i] + dotRadius + dotTextGap, dotsY + 4.5f * uiScale);
        }

        drawCentered(fontBtn, "ENTER COMMAND CENTER", cx, btnY + 35f * uiScale);
        String subBtn = ready ? (pulse > 0.4f ? "CLICK OR PRESS ENTER" : "SYSTEM READY") : "STANDBY...";
        fontMicro.setColor(ready ? EMERALD_OK : AMBER_WARN);
        drawCentered(fontMicro, subBtn, cx, btnY + 15f * uiScale);

        batch.end();

        if ((Gdx.input.justTouched() && hovered)
                || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.setScreen(new MenuScreen(game));
            dispose();
        }
    }

    private void drawOpenArc(float cx, float cy, float radius, float startDeg, float degrees, int segments) {
        float step = degrees / segments;
        for (int i = 0; i < segments; i++) {
            float a1 = MathUtils.degreesToRadians * (startDeg + i * step);
            float a2 = MathUtils.degreesToRadians * (startDeg + (i + 1) * step);
            sr.line(cx + MathUtils.cos(a1) * radius, cy + MathUtils.sin(a1) * radius,
                    cx + MathUtils.cos(a2) * radius, cy + MathUtils.sin(a2) * radius);
        }
    }

    private void drawChamferRect(float x, float y, float w, float h, float cut) {
        sr.line(x, y, x + w, y);
        sr.line(x + w, y, x + w, y + h - cut);
        sr.line(x + w, y + h - cut, x + w - cut, y + h);
        sr.line(x + w - cut, y + h, x, y + h);
        sr.line(x, y + h, x, y);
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
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.09f * alpha);
        sr.arc(cx, cy, radius * 0.96f, sweepAngle, 42f, 24);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(0.22f, 0.72f, 0.90f, 0.30f * alpha);
        sr.circle(cx, cy, radius, 64);
        sr.setColor(0.22f, 0.72f, 0.90f, 0.16f * alpha);
        sr.circle(cx, cy, radius * 0.78f, 64);

        for (int i = 0; i < 24; i++) {
            float deg = i * 15f + (elapsed * 6f);
            float rad = MathUtils.degreesToRadians * deg;
            float rIn = radius * (i % 3 == 0 ? 0.94f : 0.97f);
            float rOut = radius * 1.02f;
            sr.setColor(i % 6 == 0 ? AMBER_WARN : CYAN_BRIGHT);
            sr.line(cx + MathUtils.cos(rad) * rIn, cy + MathUtils.sin(rad) * rIn,
                    cx + MathUtils.cos(rad) * rOut, cy + MathUtils.sin(rad) * rOut);
        }

        float rotA = (elapsed * 45f) % 360f;
        float rotB = (-elapsed * 32f) % 360f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.55f * alpha);
        drawOpenArc(cx, cy, radius * 1.07f, rotA, 55f, 20);
        drawOpenArc(cx, cy, radius * 1.07f, rotA + 180f, 55f, 20);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.42f * alpha);
        drawOpenArc(cx, cy, radius * 0.84f, rotB, 65f, 20);
        sr.end();

        float a1 = elapsed * 0.95f;
        float a2 = a1 + MathUtils.PI * 0.66f;
        float a3 = a1 + MathUtils.PI * 1.33f;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, alpha);
        sr.circle(cx + MathUtils.cos(a1) * radius, cy + MathUtils.sin(a1) * radius, 3.4f * uiScale, 16);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, alpha);
        sr.circle(cx + MathUtils.cos(a2) * radius, cy + MathUtils.sin(a2) * radius, 2.8f * uiScale, 16);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, alpha);
        sr.circle(cx + MathUtils.cos(a3) * radius, cy + MathUtils.sin(a3) * radius, 2.8f * uiScale, 16);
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
        fontCode.dispose();
        fontBadge.dispose();
        if (logoTexture != null) {
            logoTexture.dispose();
        }
        if (ffLogoTexture != null) {
            ffLogoTexture.dispose();
        }
    }
}
