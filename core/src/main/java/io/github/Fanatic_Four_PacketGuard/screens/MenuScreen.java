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

public class MenuScreen implements Screen {
    private final Game game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer sr;
    private BitmapFont fontTitle, fontSub, fontMenu, fontMenuNum, fontSmall, fontMicro, fontBadge, fontCode;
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
    private int selectedIndex = 0;
    private float highlightY = 0f;
    private final Vector2 mousePos = new Vector2();

    private static final String[] MENU_ITEMS = {
        "STORY MODE",
        "FREEPLAY",
        "LESSON NOTEBOOK",
        "TUTORIAL BRIEFING",
        "OPTIONS"
    };
    private final Rectangle[] menuBounds = new Rectangle[MENU_ITEMS.length];

    private static final String[] TOP_CHIPS = {
        "LOGIN / PROFILE",
        "SERVER STATUS: ONLINE",
        "LEADERBOARD"
    };
    private final Rectangle[] chipBounds = new Rectangle[TOP_CHIPS.length];
    private final Rectangle helpBtnBounds = new Rectangle();

    private static final int PARTICLE_COUNT = 38;
    private final float[] pX = new float[PARTICLE_COUNT];
    private final float[] pY = new float[PARTICLE_COUNT];
    private final float[] pSpeed = new float[PARTICLE_COUNT];
    private final float[] pSize = new float[PARTICLE_COUNT];
    private final float[] pPhase = new float[PARTICLE_COUNT];

    private static final String[] STREAM_TOKENS = {
        "01", "10", "FF", "A*", "443", "SYN", "ACK", "0x7F", "TLS", "256", "HEX", "0x1A"
    };
    private static final int STREAM_COUNT = 14;
    private final float[] sX = new float[STREAM_COUNT];
    private final float[] sY = new float[STREAM_COUNT];
    private final float[] sSpeed = new float[STREAM_COUNT];
    private final int[] sToken = new int[STREAM_COUNT];

    private static final float[][] NET_NODES = {
        { 0.08f, 0.80f }, { 0.16f, 0.64f }, { 0.11f, 0.44f }, { 0.22f, 0.30f },
        { 0.80f, 0.72f }, { 0.90f, 0.56f }, { 0.84f, 0.36f }, { 0.93f, 0.22f },
        { 0.73f, 0.50f }, { 0.27f, 0.78f }
    };
    private static final int[][] NET_EDGES = {
        { 0, 1 }, { 1, 2 }, { 2, 3 }, { 1, 9 },
        { 4, 5 }, { 5, 6 }, { 6, 7 }, { 4, 8 }, { 8, 6 }
    };

    private static final float[][] DIAMONDS = {
        { 0.27f, 0.78f, 15f },
        { 0.72f, 0.81f, 17f },
        { 0.76f, 0.67f, 13f },
        { 0.15f, 0.23f, 12f }
    };

    private static final float[][] HEXAGONS = {
        { 0.54f, 0.43f, 38f },
        { 0.36f, 0.62f, 26f },
        { 0.65f, 0.26f, 30f },
        { 0.20f, 0.54f, 22f }
    };

    // Hybrid Palette: #5 Navy/Cyan + #3 Emerald/Teal + #1 Yellow Warning + #5 Red Alert
    private static final Color BG_LEFT      = new Color(0.020f, 0.048f, 0.078f, 1f);
    private static final Color BG_RIGHT     = new Color(0.048f, 0.175f, 0.250f, 1f);
    private static final Color CYAN_BRIGHT  = new Color(0.32f, 0.85f, 1f, 1f);
    private static final Color CYAN_GLOW    = new Color(0.20f, 0.70f, 0.88f, 1f);
    private static final Color EMERALD_OK   = new Color(0.18f, 0.90f, 0.64f, 1f);
    private static final Color AMBER_WARN   = new Color(1.00f, 0.78f, 0.18f, 1f);
    private static final Color RED_ALERT    = new Color(0.95f, 0.28f, 0.34f, 1f);
    private static final Color WHITE_PURE   = new Color(0.95f, 0.98f, 1f, 1f);
    private static final Color TEXT_MUTED   = new Color(0.68f, 0.80f, 0.88f, 1f);
    private static final Color TEXT_DIM     = new Color(0.45f, 0.58f, 0.68f, 1f);
    private static final Color PANEL_DARK   = new Color(0.035f, 0.095f, 0.145f, 0.86f);
    private static final Color PANEL_HOVER  = new Color(0.10f, 0.34f, 0.46f, 0.90f);

    public MenuScreen(Game game) {
        this.game = game;
        for (int i = 0; i < menuBounds.length; i++) menuBounds[i] = new Rectangle();
        for (int i = 0; i < chipBounds.length; i++) chipBounds[i] = new Rectangle();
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
            fontTitle = makeTtf(titleGen, 92, WHITE_PURE);
            fontMenu  = makeTtf(titleGen, 26, WHITE_PURE);
            fontBadge = makeTtf(titleGen, 20, WHITE_PURE);
            titleGen.dispose();
        } else {
            fontTitle = createFont(WHITE_PURE);
            fontMenu  = createFont(WHITE_PURE);
            fontBadge = createFont(WHITE_PURE);
        }

        if (hasUiTtf) {
            FreeTypeFontGenerator uiGen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_UI_PATH));
            fontSub     = makeTtf(uiGen, 15, CYAN_BRIGHT);
            fontMenuNum = makeTtf(uiGen, 14, TEXT_MUTED);
            fontSmall   = makeTtf(uiGen, 13, WHITE_PURE);
            fontMicro   = makeTtf(uiGen, 12, TEXT_MUTED);
            fontCode    = makeTtf(uiGen, 11, CYAN_GLOW);
            uiGen.dispose();
        } else {
            fontSub     = createFont(CYAN_BRIGHT);
            fontMenuNum = createFont(TEXT_MUTED);
            fontSmall   = createFont(WHITE_PURE);
            fontMicro   = createFont(TEXT_MUTED);
            fontCode    = createFont(CYAN_GLOW);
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
            pSpeed[i] = MathUtils.random(0.015f, 0.05f);
            pSize[i] = MathUtils.random(1.4f, 3.0f);
            pPhase[i] = MathUtils.random(0f, MathUtils.PI2);
        }

        for (int i = 0; i < STREAM_COUNT; i++) {
            sX[i] = MathUtils.random(0.02f, 0.25f);
            sY[i] = MathUtils.random(0.08f, 0.96f);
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

    private BitmapFont createFont(Color color) {
        BitmapFont f = new BitmapFont();
        f.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        f.setColor(color);
        f.setUseIntegerPositions(false);
        return f;
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        if (w <= 0 || h <= 0) return;

        float cx = w / 2f;
        float uiScale = MathUtils.clamp(Math.min(w / 1280f, h / 720f), 0.55f, 1.35f);
        float introAlpha = Math.min(1f, elapsed / 0.7f);
        float pulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 2.8f);

        fontTitle.getData().setScale(hasTitleTtf ? uiScale : 4.2f * uiScale);
        fontMenu.getData().setScale(hasTitleTtf ? uiScale : 1.3f * uiScale);
        fontBadge.getData().setScale(hasTitleTtf ? uiScale : 1.0f * uiScale);
        fontSub.getData().setScale(hasUiTtf ? uiScale : 0.9f * uiScale);
        fontMenuNum.getData().setScale(hasUiTtf ? uiScale : 0.8f * uiScale);
        fontSmall.getData().setScale(hasUiTtf ? uiScale : 0.75f * uiScale);
        fontMicro.getData().setScale(hasUiTtf ? uiScale : 0.65f * uiScale);
        fontCode.getData().setScale(hasUiTtf ? uiScale : 0.65f * uiScale);

        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selectedIndex = (selectedIndex + 1) % MENU_ITEMS.length;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selectedIndex = (selectedIndex - 1 + MENU_ITEMS.length) % MENU_ITEMS.length;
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
            if (sY[i] < 0.05f) {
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

        // Bottom-left chamfered Telemetry panel
        float telW = 210f * uiScale;
        float telH = 82f * uiScale;
        float telX = 20f * uiScale;
        float telY = 50f * uiScale;
        float cCut = 12f * uiScale;
        sr.setColor(0.02f, 0.06f, 0.10f, 0.72f * introAlpha);
        sr.rect(telX, telY, telW - cCut, telH);
        sr.rect(telX + telW - cCut, telY, cCut, telH - cCut);
        sr.triangle(telX + telW - cCut, telY + telH - cCut,
                    telX + telW - cCut, telY + telH,
                    telX + telW, telY + telH - cCut);

        // Bottom-right vertical spectrum bars
        float eqW = 148f * uiScale;
        float eqH = 56f * uiScale;
        float eqX = w - eqW - 20f * uiScale;
        float eqY = 50f * uiScale;
        sr.setColor(0.02f, 0.06f, 0.10f, 0.65f * introAlpha);
        sr.rect(eqX, eqY, eqW, eqH);

        int barCount = 12;
        float bGap = 4f * uiScale;
        float bW = (eqW - 20f * uiScale - (barCount - 1) * bGap) / barCount;
        for (int i = 0; i < barCount; i++) {
            float wave = 0.25f + 0.75f * (0.5f + 0.5f * MathUtils.sin(elapsed * (3.0f + i * 0.22f) + i * 0.8f));
            float bH = (eqH - 22f * uiScale) * wave;
            Color bc = (i >= 10) ? AMBER_WARN : EMERALD_OK;
            sr.setColor(bc.r, bc.g, bc.b, 0.70f * introAlpha);
            sr.rect(eqX + 10f * uiScale + i * (bW + bGap), eqY + 8f * uiScale, bW, bH);
        }

        // Bottom status bar strip
        sr.setColor(0.01f, 0.025f, 0.04f, 0.90f);
        sr.rect(0, 0, w, 34f * uiScale);
        sr.end();

        // 2. Grid, Chamfered Panels, Corner Brackets, Network Graph & Hexagons
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.05f * introAlpha);
        float step = 48f * uiScale;
        for (float x = 0; x <= w; x += step) sr.line(x, 0, x, h);
        for (float y = 0; y <= h; y += step) sr.line(0, y, w, y);

        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.42f * introAlpha);
        drawChamferRect(telX, telY, telW, telH, cCut);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.85f * introAlpha);
        sr.line(telX, telY + telH, telX + 46f * uiScale, telY + telH);

        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.35f * introAlpha);
        sr.rect(eqX, eqY, eqW, eqH);

        Gdx.gl.glLineWidth(2.2f);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, (0.28f + 0.16f * pulse) * introAlpha);
        sr.line(splitBottomX, 0, splitTopX, h);
        Gdx.gl.glLineWidth(1f);

        float bPad = 14f * uiScale;
        float bLen = 28f * uiScale;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.45f * introAlpha);
        sr.line(bPad, h - bPad, bPad + bLen, h - bPad);
        sr.line(bPad, h - bPad, bPad, h - bPad - bLen);
        sr.line(w - bPad, h - bPad, w - bPad - bLen, h - bPad);
        sr.line(w - bPad, h - bPad, w - bPad, h - bPad - bLen);

        sr.setColor(CYAN_GLOW.r, CYAN_GLOW.g, CYAN_GLOW.b, 0.30f * introAlpha);
        sr.line(0, 34f * uiScale, w, 34f * uiScale);

        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.15f * introAlpha);
        for (int[] edge : NET_EDGES) {
            sr.line(NET_NODES[edge[0]][0] * w, NET_NODES[edge[0]][1] * h,
                    NET_NODES[edge[1]][0] * w, NET_NODES[edge[1]][1] * h);
        }

        for (int i = 0; i < HEXAGONS.length; i++) {
            float hx = HEXAGONS[i][0] * w;
            float hy = HEXAGONS[i][1] * h + MathUtils.sin(elapsed * 0.9f + i * 1.4f) * 8f * uiScale;
            float hr = HEXAGONS[i][2] * uiScale;
            float rot = elapsed * (i % 2 == 0 ? 8f : -6f) + i * 25f;
            sr.setColor(i % 2 == 0 ? CYAN_BRIGHT : EMERALD_OK);
            sr.setColor(sr.getColor().r, sr.getColor().g, sr.getColor().b, 0.12f * introAlpha);
            drawHexagon(hx, hy, hr, rot);
        }
        sr.end();

        // 3. Traveling Packets, Particles & CRT Scanline
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (float[] node : NET_NODES) {
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.35f * introAlpha);
            sr.circle(node[0] * w, node[1] * h, 3.2f * uiScale, 12);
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

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            float flicker = 0.35f + 0.65f * (0.5f + 0.5f * MathUtils.sin(elapsed * 2.4f + pPhase[i]));
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.28f * flicker * introAlpha);
            sr.circle(pX[i] * w, pY[i] * h, pSize[i] * uiScale, 10);
        }

        float beamT = (elapsed * 0.28f) % 1f;
        float bx = MathUtils.lerp(splitBottomX, splitTopX, beamT);
        float by = h * beamT;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.45f * introAlpha);
        sr.circle(bx, by, 5.5f * uiScale, 14);
        sr.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, 0.90f * introAlpha);
        sr.circle(bx, by, 2.2f * uiScale, 12);

        float scanY = h - ((elapsed * 95f * uiScale) % (h + 80f)) + 40f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.03f * introAlpha);
        sr.rect(0, scanY - 14f * uiScale, w, 28f * uiScale);
        sr.end();

        // 4. Floating Diamond Nodes
        for (int i = 0; i < DIAMONDS.length; i++) {
            float dx = DIAMONDS[i][0] * w;
            float dy = DIAMONDS[i][1] * h + MathUtils.sin(elapsed * 1.5f + i * 1.7f) * 6f * uiScale;
            float ds = DIAMONDS[i][2] * uiScale;
            float dPulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 3.0f + i);

            sr.begin(ShapeRenderer.ShapeType.Filled);
            sr.setColor(0.06f, 0.14f, 0.22f, 0.72f * introAlpha);
            drawFilledDiamond(dx, dy, ds);
            sr.setColor(i == 2 ? AMBER_WARN : CYAN_BRIGHT);
            sr.circle(dx, dy, 2.4f * uiScale, 10);
            sr.end();

            sr.begin(ShapeRenderer.ShapeType.Line);
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, (0.40f + 0.35f * dPulse) * introAlpha);
            drawOutlineDiamond(dx, dy, ds);
            sr.end();
        }

        // 5. Hero Logo Glow, Radar Sweep & Open Curved Arcs
        float logoY = h * 0.725f + MathUtils.sin(elapsed * 1.9f) * 3.0f * uiScale;
        float orbitR = 128f * uiScale;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 4; i >= 1; i--) {
            float glowR = orbitR * (0.75f + i * 0.25f);
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, (0.018f + 0.01f * pulse) * introAlpha);
            sr.circle(cx, logoY, glowR, 40);
        }
        float sweepAngle = (-elapsed * 72f) % 360f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.09f * introAlpha);
        sr.arc(cx, logoY, orbitR * 0.96f, sweepAngle, 42f, 24);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.30f * introAlpha);
        sr.circle(cx, logoY, orbitR, 64);

        for (int i = 0; i < 24; i++) {
            float deg = i * 15f + (elapsed * 6f);
            float rad = MathUtils.degreesToRadians * deg;
            float rIn = orbitR * (i % 3 == 0 ? 0.94f : 0.97f);
            float rOut = orbitR * 1.02f;
            sr.setColor(i % 6 == 0 ? AMBER_WARN : CYAN_BRIGHT);
            sr.line(cx + MathUtils.cos(rad) * rIn, logoY + MathUtils.sin(rad) * rIn,
                    cx + MathUtils.cos(rad) * rOut, logoY + MathUtils.sin(rad) * rOut);
        }

        float rotA = (elapsed * 38f) % 360f;
        float rotB = (-elapsed * 28f) % 360f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.55f * introAlpha);
        drawOpenArc(cx, logoY, orbitR * 1.07f, rotA, 55f, 20);
        drawOpenArc(cx, logoY, orbitR * 1.07f, rotA + 180f, 55f, 20);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.42f * introAlpha);
        drawOpenArc(cx, logoY, orbitR * 0.84f, rotB, 65f, 20);
        sr.end();

        // 6. Top Center Trapezoid Header (drawn AFTER radar ring so it stays crisp and on top)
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

        // 7. Top-Right Chamfered Utility Chips
        float chipW = 166f * uiScale;
        float chipH = 26f * uiScale;
        float chipGap = 7f * uiScale;
        float chipRightX = w - 26f * uiScale;
        float chipStartY = h - 42f * uiScale;

        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);

        for (int i = 0; i < TOP_CHIPS.length; i++) {
            float cyPos = chipStartY - i * (chipH + chipGap);
            float cxPos = chipRightX - chipW;
            chipBounds[i].set(cxPos, cyPos, chipW, chipH);
            boolean chipHover = chipBounds[i].contains(mousePos.x, mousePos.y);

            sr.begin(ShapeRenderer.ShapeType.Filled);
            sr.setColor(chipHover ? PANEL_HOVER : PANEL_DARK);
            sr.rect(cxPos, cyPos, chipW, chipH);
            sr.end();

            sr.begin(ShapeRenderer.ShapeType.Line);
            Color border = (i == 1) ? EMERALD_OK : (chipHover ? WHITE_PURE : CYAN_BRIGHT);
            sr.setColor(border.r, border.g, border.b, (chipHover ? 0.95f : 0.42f) * introAlpha);
            drawChamferRect(cxPos, cyPos, chipW, chipH, 6f * uiScale);
            sr.end();
        }

        // 8. Protocol Menu Stack
        float menuW = Math.min(w * 0.44f, 510f * uiScale);
        float rowH  = 46f * uiScale;
        float menuX = cx - menuW / 2f;
        float menuTopY = h * 0.385f;

        for (int i = 0; i < MENU_ITEMS.length; i++) {
            float ry = menuTopY - (i + 1) * rowH;
            menuBounds[i].set(menuX, ry, menuW, rowH);
            if (menuBounds[i].contains(mousePos.x, mousePos.y)) {
                selectedIndex = i;
            }
        }

        highlightY = menuTopY - (selectedIndex + 1) * rowH;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(PANEL_DARK.r, PANEL_DARK.g, PANEL_DARK.b, 0.88f * introAlpha);
        sr.rect(menuX, menuTopY - MENU_ITEMS.length * rowH, menuW, MENU_ITEMS.length * rowH);

        sr.setColor(0.11f, 0.44f, 0.58f, (0.88f + 0.10f * pulse) * introAlpha);
        sr.rect(menuX, highlightY, menuW, rowH);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, introAlpha);
        sr.rect(menuX, highlightY, 4.5f * uiScale, rowH);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.38f * introAlpha);
        sr.rect(menuX, menuTopY - MENU_ITEMS.length * rowH, menuW, MENU_ITEMS.length * rowH);
        for (int i = 1; i < MENU_ITEMS.length; i++) {
            float ly = menuTopY - i * rowH;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.18f * introAlpha);
            sr.line(menuX, ly, menuX + menuW, ly);
        }
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.95f * introAlpha);
        sr.rect(menuX, highlightY, menuW, rowH);
        sr.end();

        // Bottom-right status green dot + Help '?' circle
        float helpR = 11f * uiScale;
        float helpX = w - 22f * uiScale;
        float helpY = 17f * uiScale;
        helpBtnBounds.set(helpX - helpR, helpY - helpR, helpR * 2f, helpR * 2f);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, (0.3f * pulse) * introAlpha);
        sr.circle(w - 150f * uiScale, 17f * uiScale, 5.5f * uiScale, 12);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, introAlpha);
        sr.circle(w - 150f * uiScale, 17f * uiScale, 2.8f * uiScale, 12);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(TEXT_MUTED.r, TEXT_MUTED.g, TEXT_MUTED.b, 0.7f * introAlpha);
        sr.circle(helpX, helpY, helpR, 20);
        sr.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // 9. Draw Logos, Code Streams, Telemetry & Crisp Text
        batch.begin();

        fontCode.setColor(CYAN_GLOW.r, CYAN_GLOW.g, CYAN_GLOW.b, 0.22f * introAlpha);
        for (int i = 0; i < STREAM_COUNT; i++) {
            fontCode.draw(batch, STREAM_TOKENS[sToken[i]], sX[i] * w, sY[i] * h);
        }

        // Bottom-left telemetry panel text
        float tx = telX + 10f * uiScale;
        fontCode.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.88f * introAlpha);
        fontCode.draw(batch, "// SYS TELEMETRY", tx, telY + telH - 10f * uiScale);
        fontCode.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.88f * introAlpha);
        fontCode.draw(batch, "IDS: ACTIVE   TLS: OK", tx, telY + telH - 29f * uiScale);
        fontCode.setColor(TEXT_MUTED.r, TEXT_MUTED.g, TEXT_MUTED.b, 0.88f * introAlpha);
        fontCode.draw(batch, "FIREWALL: LAYER 7", tx, telY + telH - 46f * uiScale);
        fontCode.setColor(RED_ALERT.r, RED_ALERT.g, RED_ALERT.b, 0.90f * introAlpha);
        fontCode.draw(batch, "THREAT: LOW  //  0 BREACH", tx, telY + telH - 63f * uiScale);

        fontMicro.setColor(TEXT_MUTED.r, TEXT_MUTED.g, TEXT_MUTED.b, 0.85f * introAlpha);
        fontMicro.draw(batch, "TRAFFIC SPECTRUM", eqX + 10f * uiScale, eqY + eqH - 6f * uiScale);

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

        // Big Hero Logo (218f, framed cleanly inside 128f radar ring)
        if (logoTexture != null) {
            float logoSize = (218f + pulse * 4f) * uiScale;
            batch.setColor(1f, 1f, 1f, introAlpha);
            batch.draw(logoTexture, cx - logoSize / 2f, logoY - logoSize / 2f, logoSize, logoSize);
            batch.setColor(Color.WHITE);
        }

        fontTitle.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, introAlpha);
        drawCentered(fontTitle, "PACKETGUARD", cx, h * 0.560f);

        fontSub.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.90f * introAlpha);
        drawCentered(fontSub, "A  DYNAMIC  PATHFINDING  NETWORK  DEFENSE  GAME", cx, h * 0.435f);

        fontMicro.setColor(TEXT_MUTED.r, TEXT_MUTED.g, TEXT_MUTED.b, introAlpha);
        drawCentered(fontMicro, "SELECT PROTOCOL", cx, menuTopY + 18f * uiScale);

        for (int i = 0; i < MENU_ITEMS.length; i++) {
            boolean active = (i == selectedIndex);
            float ry = menuTopY - (i + 1) * rowH;
            float textY = ry + rowH * 0.67f;

            fontMenuNum.setColor(active ? AMBER_WARN : TEXT_DIM);
            fontMenuNum.draw(batch, String.format("%02d", i + 1), menuX + 24f * uiScale, ry + rowH * 0.61f);

            fontMenu.setColor(active ? WHITE_PURE : new Color(0.68f, 0.78f, 0.85f, introAlpha));
            drawCentered(fontMenu, MENU_ITEMS[i], cx, textY);

            float chevronOffset = active ? MathUtils.sin(elapsed * 6f) * 3f * uiScale : 0f;
            fontMenu.setColor(active ? WHITE_PURE : TEXT_DIM);
            fontMenu.draw(batch, ">", menuX + menuW - 26f * uiScale + chevronOffset, textY);
        }

        for (int i = 0; i < TOP_CHIPS.length; i++) {
            Rectangle b = chipBounds[i];
            fontSmall.setColor(i == 1 ? EMERALD_OK : WHITE_PURE);
            drawCentered(fontSmall, TOP_CHIPS[i], b.x + b.width / 2f, b.y + b.height * 0.69f);
        }

        float hx = 22f * uiScale;
        float hy = 21f * uiScale;
        hx = drawHint(hx, hy, "[ENTER]", AMBER_WARN, " SELECT", TEXT_MUTED, 22f * uiScale);
        drawHint(hx, hy, "[UP / DOWN]", CYAN_BRIGHT, " NAVIGATE", TEXT_MUTED, 0f);

        fontMicro.setColor(TEXT_MUTED.r, TEXT_MUTED.g, TEXT_MUTED.b, introAlpha);
        drawRightAligned(fontMicro, "OPERATOR: CADET_07", w - 166f * uiScale, hy);
        fontMicro.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, introAlpha);
        drawRightAligned(fontMicro, "NETWORK ONLINE", w - 42f * uiScale, hy);
        fontSmall.setColor(WHITE_PURE.r, WHITE_PURE.g, WHITE_PURE.b, introAlpha);
        drawCentered(fontSmall, "?", helpX, helpY + 5f * uiScale);

        batch.end();

        boolean clickedSelected = Gdx.input.justTouched() && menuBounds[selectedIndex].contains(mousePos.x, mousePos.y);
        if (clickedSelected || Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            onMenuSelect(selectedIndex);
        }
    }

    private float drawHint(float x, float y, String key, Color keyColor, String label, Color labelColor, float trailingGap) {
        fontMicro.setColor(keyColor);
        layout.setText(fontMicro, key);
        fontMicro.draw(batch, key, x, y);
        x += layout.width;

        fontMicro.setColor(labelColor);
        layout.setText(fontMicro, label);
        fontMicro.draw(batch, label, x, y);
        return x + layout.width + trailingGap;
    }

    private void onMenuSelect(int index) {
        Gdx.app.log("MenuScreen", "Selected: " + MENU_ITEMS[index]);
        // Wire up each mode when its screen is ready:
        // switch (index) {
        //     case 0: game.setScreen(new StoryScreen(game)); break;
        //     case 1: game.setScreen(new FreeplayScreen(game)); break;
        //     case 2: game.setScreen(new NotebookScreen(game)); break;
        //     case 3: game.setScreen(new TutorialScreen(game)); break;
        //     case 4: game.setScreen(new OptionsScreen(game)); break;
        // }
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

    private void drawHexagon(float cx, float cy, float r, float degOffset) {
        for (int i = 0; i < 6; i++) {
            float a1 = MathUtils.degreesToRadians * (degOffset + i * 60f);
            float a2 = MathUtils.degreesToRadians * (degOffset + (i + 1) * 60f);
            sr.line(cx + MathUtils.cos(a1) * r, cy + MathUtils.sin(a1) * r,
                    cx + MathUtils.cos(a2) * r, cy + MathUtils.sin(a2) * r);
        }
    }

    private void drawFilledDiamond(float cx, float cy, float s) {
        sr.triangle(cx, cy + s, cx + s, cy, cx, cy - s);
        sr.triangle(cx, cy + s, cx, cy - s, cx - s, cy);
    }

    private void drawOutlineDiamond(float cx, float cy, float s) {
        sr.line(cx, cy + s, cx + s, cy);
        sr.line(cx + s, cy, cx, cy - s);
        sr.line(cx, cy - s, cx - s, cy);
        sr.line(cx - s, cy, cx, cy + s);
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
        fontTitle.dispose();
        fontSub.dispose();
        fontMenu.dispose();
        fontMenuNum.dispose();
        fontSmall.dispose();
        fontMicro.dispose();
        fontBadge.dispose();
        fontCode.dispose();
        if (logoTexture != null) {
            logoTexture.dispose();
        }
        if (ffLogoTexture != null) {
            ffLogoTexture.dispose();
        }
    }
}
