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

public class TutorialBriefingScreen implements Screen {
    private final Game game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer sr;
    private BitmapFont fontHeader, fontPanelTitle, fontStepTitle, fontBody, fontSmall, fontMicro, fontCode, fontBtn;
    private GlyphLayout layout;

    private Texture logoTexture;
    private static final String LOGO_PATH       = "PacketGuardAssets/Logo & Assets/PacketGuard Logo.png";
    private static final String FONT_TITLE_PATH = "PacketGuardAssets/PacketGuard Fonts/AGENCYB.TTF";
    private static final String FONT_UI_PATH    = "PacketGuardAssets/PacketGuard Fonts/BAHNSCHRIFT.TTF";
    private boolean hasTitleTtf = false;
    private boolean hasUiTtf    = false;

    private float elapsed = 0f;
    private int currentStep = 0; // 0..3
    private int selectedNodeCard = 0;
    private final Vector2 mousePos = new Vector2();

    // Attacker Simulation State
    private boolean simRunning = false;
    private float simProgress = 0f;
    private float threatIntegrity = 100f;
    private float coreIntegrity = 100f;
    private float towerPulse = 0f;
    private String simStatus = "READY";

    // Ambient falling cyber tokens
    private static final String[] STREAM_TOKENS = {
        "01", "10", "FF", "A*", "443", "SYN", "ACK", "0x7F", "TLS", "256", "IDS", "FW"
    };
    private static final int STREAM_COUNT = 16;
    private final float[] sX = new float[STREAM_COUNT];
    private final float[] sY = new float[STREAM_COUNT];
    private final float[] sSpeed = new float[STREAM_COUNT];
    private final int[] sToken = new int[STREAM_COUNT];

    // Interactive bounds
    private final Rectangle backToCmdBounds = new Rectangle();
    private final Rectangle[] tabBounds = new Rectangle[4];
    private final Rectangle[] nodeCardBounds = new Rectangle[2];
    private final Rectangle prevBtnBounds = new Rectangle();
    private final Rectangle nextBtnBounds = new Rectangle();
    private final Rectangle archiveBtnBounds = new Rectangle();
    private final Rectangle runPacketBtnBounds = new Rectangle();
    private final Rectangle resetBtnBounds = new Rectangle();

    // Hybrid Cybersecurity Palette (synced with SplashScreen & MenuScreen)
    private static final Color BG_LEFT      = new Color(0.016f, 0.040f, 0.068f, 1f);
    private static final Color BG_RIGHT     = new Color(0.036f, 0.125f, 0.185f, 1f);
    private static final Color PANEL_DARK   = new Color(0.025f, 0.072f, 0.112f, 0.94f);
    private static final Color PANEL_HEADER = new Color(0.048f, 0.155f, 0.225f, 0.96f);
    private static final Color PANEL_HOVER  = new Color(0.10f, 0.34f, 0.46f, 0.95f);
    private static final Color CYAN_BRIGHT  = new Color(0.32f, 0.85f, 1f, 1f);
    private static final Color CYAN_GLOW    = new Color(0.20f, 0.70f, 0.88f, 1f);
    private static final Color EMERALD_OK   = new Color(0.18f, 0.90f, 0.64f, 1f);
    private static final Color AMBER_WARN   = new Color(1.00f, 0.78f, 0.18f, 1f);
    private static final Color ORANGE_ROUTE = new Color(1.00f, 0.56f, 0.22f, 1f);
    private static final Color RED_ALERT    = new Color(0.95f, 0.28f, 0.34f, 1f);
    private static final Color PURPLE_NODE  = new Color(0.72f, 0.44f, 0.98f, 1f);
    private static final Color WHITE_PURE   = new Color(0.95f, 0.98f, 1f, 1f);
    private static final Color TEXT_MUTED   = new Color(0.68f, 0.80f, 0.88f, 1f);
    private static final Color TEXT_DIM     = new Color(0.45f, 0.58f, 0.68f, 1f);

    // Exact Reference Copy (Steps 01 - 04)
    private static final String[] TAB_LABELS = {
        "TARGET DEFENSE", "NODE DEPLOYMENT", "REROUTE & COMBAT", "ALGORITHM VISUALIZER"
    };
    private static final String[] PANEL_TITLES = {
        "TUTORIAL BRIEFING: TARGET DEFENSE",
        "TUTORIAL BRIEFING: NODE DEPLOYMENT",
        "TUTORIAL BRIEFING: REROUTE & COMBAT",
        "TUTORIAL BRIEFING: ALGORITHM VISUALIZER"
    };
    private static final String[] STEP_KICKERS = {
        "TUTORIAL STEP 01: TARGET DEFENSE",
        "TUTORIAL STEP 02: NODE DEPLOYMENT",
        "TUTORIAL STEP 03: REROUTE & COMBAT",
        "TUTORIAL STEP 04: ALGORITHM VISUALIZER"
    };
    private static final String[] STEP_HEADLINES = {
        "Protect the blue Server Core",
        "Change edge weights without blocking every route",
        "Force threats through defensive attack ranges",
        "Compare A*, Dijkstra, and BFS"
    };
    private static final String[] STEP_DESCS = {
        "Prevent malicious packets from crossing the circuit and reducing Core integrity to zero.",
        "Deploy a Firewall at a junction and let the BFS Reachability Guard validate the placement.",
        "Combine traversal delay and directed damage before the malicious packet reaches the Core.",
        "Pause the simulation and inspect how each algorithm explores the same weighted grid."
    };
    private static final String[][] STEP_BULLETS = {
        { "Locate the Malware ingress on the right.", "Follow the highlighted route toward the Core.", "Identify the two central junction vertices." },
        { "Choose a defensive node.", "Place it on an empty circuit vertex.", "A BFS check rejects placements that completely wall the Core." },
        { "Watch A* recalculate the orange route.", "Overlap Antivirus and Encryption ranges.", "Monitor Malware integrity and Core health." },
        { "A* uses g(n) + h(n).", "Dijkstra uses accumulated weight without a heuristic.", "BFS uses equal-cost hops and a FIFO Queue." }
    };
    private static final String[] PACKETBOT_TIPS = {
        "Every open tile is a graph vertex. Connected vertices form the route into the Core.",
        "Accepted nodes increase traversal cost. Illegal full-wall placements preserve bandwidth and are rejected.",
        "A longer route is useful only when it keeps packets exposed to damage and slowing effects.",
        "Compare open-list size, explored vertices, path cost, and path length before entering the mission."
    };
    private static final String[][] NODE_NAMES = {
        { "Firewall", "Antivirus" },
        { "Firewall", "Deep Scan Node" },
        { "Antivirus", "Encryption Relay" },
        { "Deep Scan Node", "Firewall" }
    };
    private static final String[][] NODE_SUBS = {
        { "Blocks & reroutes - 40 Mbps", "Slows nearby packets - 55 Mbps" },
        { "Blocks & reroutes - 40 Mbps", "Priority inspection - 70 Mbps" },
        { "Slows nearby packets - 55 Mbps", "Slows nearby data - 65 Mbps" },
        { "Priority inspection - 70 Mbps", "Blocks & reroutes - 40 Mbps" }
    };

    public TutorialBriefingScreen(Game game) {
        this.game = game;
        for (int i = 0; i < 4; i++) tabBounds[i] = new Rectangle();
        for (int i = 0; i < 2; i++) nodeCardBounds[i] = new Rectangle();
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
            fontHeader     = makeTtf(titleGen, 26, WHITE_PURE);
            fontPanelTitle = makeTtf(titleGen, 20, WHITE_PURE);
            fontBtn        = makeTtf(titleGen, 14, WHITE_PURE);
            titleGen.dispose();
        } else {
            fontHeader     = createFont(WHITE_PURE);
            fontPanelTitle = createFont(WHITE_PURE);
            fontBtn        = createFont(WHITE_PURE);
        }

        if (hasUiTtf) {
            FreeTypeFontGenerator uiGen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_UI_PATH));
            fontStepTitle = makeTtf(uiGen, 15, WHITE_PURE);
            fontBody      = makeTtf(uiGen, 12, TEXT_MUTED);
            fontSmall     = makeTtf(uiGen, 11, WHITE_PURE);
            fontMicro     = makeTtf(uiGen, 10, TEXT_MUTED);
            fontCode      = makeTtf(uiGen, 9, CYAN_GLOW);
            uiGen.dispose();
        } else {
            fontStepTitle = createFont(WHITE_PURE);
            fontBody      = createFont(TEXT_MUTED);
            fontSmall     = createFont(WHITE_PURE);
            fontMicro     = createFont(TEXT_MUTED);
            fontCode      = createFont(CYAN_GLOW);
        }

        if (Gdx.files.internal(LOGO_PATH).exists()) {
            logoTexture = new Texture(Gdx.files.internal(LOGO_PATH), true);
            logoTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        }

        for (int i = 0; i < STREAM_COUNT; i++) {
            sX[i] = MathUtils.random(0.01f, 0.96f);
            sY[i] = MathUtils.random(0.08f, 0.94f);
            sSpeed[i] = MathUtils.random(0.03f, 0.08f);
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

    private void resetSimulation() {
        simRunning = false;
        simProgress = 0f;
        threatIntegrity = 100f;
        coreIntegrity = 100f;
        towerPulse = 0f;
        simStatus = "READY";
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        if (towerPulse > 0f) towerPulse = Math.max(0f, towerPulse - delta * 2.5f);

        // Update interactive attacker simulation
        if (simRunning) {
            float speed = (currentStep == 0) ? 0.30f : (currentStep == 1 ? 0.24f : (currentStep == 2 ? 0.20f : 0.22f));
            simProgress += delta * speed;

            // Fire defense node laser when packet is in central attack zone
            if (currentStep >= 1 && simProgress > 0.28f && simProgress < 0.72f) {
                float dps = (currentStep == 1) ? 18f : (currentStep == 2 ? 42f : 32f);
                threatIntegrity = Math.max(0f, threatIntegrity - delta * dps);
                towerPulse = 1f;
                simStatus = "INTERCEPTING";
            } else {
                simStatus = "BREACHING";
            }

            if (threatIntegrity <= 0f) {
                simStatus = "NEUTRALIZED";
                simRunning = false;
            } else if (simProgress >= 1f) {
                coreIntegrity = Math.max(0f, coreIntegrity - (currentStep == 0 ? 25f : 10f));
                simProgress = 0f;
                threatIntegrity = 100f;
                if (coreIntegrity <= 0f) {
                    simStatus = "CORE BREACHED";
                    simRunning = false;
                }
            }
        }

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        if (w <= 0 || h <= 0) return;

        float cx = w / 2f;
        float uiScale = MathUtils.clamp(Math.min(w / 1280f, h / 720f), 0.55f, 1.35f);
        float pulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 3.0f);

        fontHeader.getData().setScale(hasTitleTtf ? uiScale : 1.3f * uiScale);
        fontPanelTitle.getData().setScale(hasTitleTtf ? uiScale : 1.1f * uiScale);
        fontBtn.getData().setScale(hasTitleTtf ? uiScale : 0.82f * uiScale);
        fontStepTitle.getData().setScale(hasUiTtf ? uiScale : 0.88f * uiScale);
        fontBody.getData().setScale(hasUiTtf ? uiScale : 0.74f * uiScale);
        fontSmall.getData().setScale(hasUiTtf ? uiScale : 0.70f * uiScale);
        fontMicro.getData().setScale(hasUiTtf ? uiScale : 0.64f * uiScale);
        fontCode.getData().setScale(hasUiTtf ? uiScale : 0.60f * uiScale);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            goBackToMenu();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) && currentStep < 3) {
            currentStep++;
            selectedNodeCard = 0;
            resetSimulation();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) && currentStep > 0) {
            currentStep--;
            selectedNodeCard = 0;
            resetSimulation();
        }

        for (int i = 0; i < STREAM_COUNT; i++) {
            sY[i] -= sSpeed[i] * delta;
            if (sY[i] < 0.05f) {
                sY[i] = 0.94f;
                sX[i] = MathUtils.random(0.01f, 0.96f);
                sToken[i] = MathUtils.random(0, STREAM_TOKENS.length - 1);
            }
        }

        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);

        ScreenUtils.clear(BG_LEFT);
        camera.update();
        sr.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        float topBarH = 44f * uiScale;
        float botBarH = 28f * uiScale;

        // 1. Background Grid + Diagonal Cybersecurity Tint
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(BG_RIGHT.r, BG_RIGHT.g, BG_RIGHT.b, 0.25f);
        sr.triangle(w * 0.28f, 0, w, 0, w, h);
        sr.triangle(w * 0.28f, 0, w, h, w * 0.50f, h);

        sr.setColor(0.012f, 0.032f, 0.058f, 0.96f);
        sr.rect(0, h - topBarH, w, topBarH);
        sr.rect(0, 0, w, botBarH);

        float scanY = h - ((elapsed * 85f * uiScale) % (h + 60f)) + 30f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.028f);
        sr.rect(0, scanY - 12f * uiScale, w, 24f * uiScale);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.045f);
        float step = 46f * uiScale;
        for (float x = 0; x <= w; x += step) sr.line(x, 0, x, h);
        for (float y = 0; y <= h; y += step) sr.line(0, y, w, y);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.30f);
        sr.line(0, h - topBarH, w, h - topBarH);
        sr.line(0, botBarH, w, botBarH);
        sr.end();

        // 2. Top Trapezoid ("INITIAL THREAT BRIEFING")
        float trapWTop = 440f * uiScale;
        float trapWBot = 370f * uiScale;
        float trapH    = 46f * uiScale;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.03f, 0.09f, 0.145f, 0.96f);
        sr.triangle(cx - trapWTop / 2f, h, cx + trapWTop / 2f, h, cx + trapWBot / 2f, h - trapH);
        sr.triangle(cx - trapWTop / 2f, h, cx + trapWBot / 2f, h - trapH, cx - trapWBot / 2f, h - trapH);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.78f);
        sr.line(cx - trapWBot / 2f, h - trapH, cx + trapWBot / 2f, h - trapH);
        sr.line(cx - trapWTop / 2f, h, cx - trapWBot / 2f, h - trapH);
        sr.line(cx + trapWTop / 2f, h, cx + trapWBot / 2f, h - trapH);
        sr.end();

        // Top-right Back button
        float chipW = 160f * uiScale;
        float chipH = 26f * uiScale;
        backToCmdBounds.set(w - chipW - 18f * uiScale, h - topBarH / 2f - chipH / 2f, chipW, chipH);
        boolean backHover = backToCmdBounds.contains(mousePos.x, mousePos.y);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(backHover ? PANEL_HOVER : PANEL_DARK);
        drawChamferFill(backToCmdBounds.x, backToCmdBounds.y, chipW, chipH, 6f * uiScale);
        sr.end();
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(backHover ? WHITE_PURE : CYAN_BRIGHT);
        drawChamferRect(backToCmdBounds.x, backToCmdBounds.y, chipW, chipH, 6f * uiScale);
        sr.end();

        // 3. LEFT SIDE: Exact Reference Graph + Interactive Attacker
        drawLeftGraphScene(w, h, uiScale, pulse);

        // 4. LEFT BOTTOM: Telemetry & Attacker Controls Panel (Matches Screenshot)
        float simBoxW = 292f * uiScale;
        float simBoxH = 72f * uiScale;
        float simBoxX = w * 0.34f - simBoxW / 2f;
        float simBoxY = botBarH + 14f * uiScale;
        runPacketBtnBounds.set(simBoxX + 10f * uiScale, simBoxY + 9f * uiScale, 180f * uiScale, 25f * uiScale);
        resetBtnBounds.set(simBoxX + 198f * uiScale, simBoxY + 9f * uiScale, 84f * uiScale, 25f * uiScale);
        boolean runHover = runPacketBtnBounds.contains(mousePos.x, mousePos.y);
        boolean rstHover = resetBtnBounds.contains(mousePos.x, mousePos.y);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(PANEL_DARK);
        drawChamferFill(simBoxX, simBoxY, simBoxW, simBoxH, 8f * uiScale);

        // Mini progress bars for Threat Integrity (Red) & Core Integrity (Emerald)
        float mbY = simBoxY + 42f * uiScale;
        float mbW = 78f * uiScale;
        float mbH = 5f * uiScale;
        sr.setColor(0.08f, 0.14f, 0.19f, 1f);
        sr.rect(simBoxX + 106f * uiScale, mbY, mbW, mbH);
        sr.rect(simBoxX + 202f * uiScale, mbY, mbW, mbH);
        sr.setColor(RED_ALERT);
        sr.rect(simBoxX + 106f * uiScale, mbY, mbW * (threatIntegrity / 100f), mbH);
        sr.setColor(EMERALD_OK);
        sr.rect(simBoxX + 202f * uiScale, mbY, mbW * (coreIntegrity / 100f), mbH);

        sr.setColor(simRunning || runHover ? new Color(0.14f, 0.46f, 0.60f, 0.96f) : new Color(0.06f, 0.22f, 0.30f, 0.92f));
        drawChamferFill(runPacketBtnBounds.x, runPacketBtnBounds.y, runPacketBtnBounds.width, runPacketBtnBounds.height, 6f * uiScale);
        sr.setColor(rstHover ? new Color(0.14f, 0.24f, 0.32f, 0.96f) : new Color(0.05f, 0.13f, 0.19f, 0.92f));
        drawChamferFill(resetBtnBounds.x, resetBtnBounds.y, resetBtnBounds.width, resetBtnBounds.height, 6f * uiScale);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.48f);
        drawChamferRect(simBoxX, simBoxY, simBoxW, simBoxH, 8f * uiScale);
        sr.setColor(CYAN_BRIGHT);
        drawChamferRect(runPacketBtnBounds.x, runPacketBtnBounds.y, runPacketBtnBounds.width, runPacketBtnBounds.height, 6f * uiScale);
        sr.setColor(TEXT_DIM);
        drawChamferRect(resetBtnBounds.x, resetBtnBounds.y, resetBtnBounds.width, resetBtnBounds.height, 6f * uiScale);
        sr.end();

        // 5. RIGHT SIDE: Chamfered Tutorial Briefing Card
        float pW = Math.min(w * 0.41f, 504f * uiScale);
        float pH = 428f * uiScale;
        float pX = w - pW - 30f * uiScale;
        float pY = (h - topBarH + botBarH) / 2f - pH / 2f;
        float pCut = 14f * uiScale;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(PANEL_DARK);
        drawChamferFill(pX, pY, pW, pH, pCut);
        sr.setColor(PANEL_HEADER);
        drawChamferFill(pX, pY + pH - 44f * uiScale, pW, 44f * uiScale, pCut);
        sr.setColor(AMBER_WARN);
        sr.rect(pX, pY + pH - 44f * uiScale, 4f * uiScale, 44f * uiScale);

        // Step Tabs
        float tabY = pY + pH - 80f * uiScale;
        float tabH = 28f * uiScale;
        float tabGap = 6f * uiScale;
        float tabW = (pW - 24f * uiScale - 3 * tabGap) / 4f;
        for (int i = 0; i < 4; i++) {
            float tx = pX + 12f * uiScale + i * (tabW + tabGap);
            tabBounds[i].set(tx, tabY, tabW, tabH);
            boolean isActive = (i == currentStep);
            sr.setColor(isActive ? new Color(0.11f, 0.36f, 0.48f, 0.96f) : new Color(0.025f, 0.068f, 0.105f, 0.92f));
            drawChamferFill(tx, tabY, tabW, tabH, 5f * uiScale);
            if (isActive) {
                sr.setColor(AMBER_WARN);
                sr.rect(tx, tabY, 3.5f * uiScale, tabH);
            }
        }

        // Inner Description Box
        float descBoxX = pX + 12f * uiScale;
        float descBoxY = tabY - 144f * uiScale;
        float descBoxW = pW - 24f * uiScale;
        float descBoxH = 134f * uiScale;
        sr.setColor(0.018f, 0.055f, 0.090f, 0.88f);
        drawChamferFill(descBoxX, descBoxY, descBoxW, descBoxH, 8f * uiScale);

        // Recommended Node Cards (2 cards)
        float cardY = descBoxY - 84f * uiScale;
        float cardH = 60f * uiScale;
        float cardGap = 10f * uiScale;
        float cardW = (descBoxW - cardGap) / 2f;
        for (int i = 0; i < 2; i++) {
            float cxCard = descBoxX + i * (cardW + cardGap);
            nodeCardBounds[i].set(cxCard, cardY, cardW, cardH);
            boolean isSel = (selectedNodeCard == i);
            sr.setColor(isSel ? new Color(0.06f, 0.25f, 0.22f, 0.95f) : new Color(0.024f, 0.075f, 0.115f, 0.90f));
            drawChamferFill(cxCard, cardY, cardW, cardH, 8f * uiScale);
            if (isSel) {
                sr.setColor(EMERALD_OK);
                sr.rect(cxCard, cardY, 3.5f * uiScale, cardH);
            }
            float icX = cxCard + 26f * uiScale;
            float icY = cardY + cardH / 2f;
            Color icColor = (currentStep == 2 && i == 1) ? PURPLE_NODE : (isSel ? EMERALD_OK : CYAN_BRIGHT);
            sr.setColor(icColor.r, icColor.g, icColor.b, 0.16f);
            sr.circle(icX, icY, 15f * uiScale, 6);
            sr.setColor(icColor);
            sr.circle(icX, icY, 5.5f * uiScale, 6);
        }

        // PacketBot Tip Strip
        float tipY = cardY - 40f * uiScale;
        float tipH = 30f * uiScale;
        sr.setColor(0.018f, 0.055f, 0.090f, 0.92f);
        drawChamferFill(descBoxX, tipY, descBoxW, tipH, 6f * uiScale);
        sr.setColor(EMERALD_OK);
        sr.rect(descBoxX, tipY, 3f * uiScale, tipH);

        // Bottom Buttons Row
        float btnRowY = pY + 14f * uiScale;
        float btnH = 32f * uiScale;
        float prevW = currentStep > 0 ? 84f * uiScale : 0f;
        float archW = 112f * uiScale;
        float gapBtn = 8f * uiScale;
        float nextW = descBoxW - prevW - archW - (currentStep > 0 ? 2 * gapBtn : gapBtn);

        if (currentStep > 0) {
            prevBtnBounds.set(descBoxX, btnRowY, prevW, btnH);
            sr.setColor(prevBtnBounds.contains(mousePos.x, mousePos.y) ? PANEL_HOVER : new Color(0.04f, 0.11f, 0.16f, 0.95f));
            drawChamferFill(prevBtnBounds.x, prevBtnBounds.y, prevBtnBounds.width, prevBtnBounds.height, 6f * uiScale);
        } else {
            prevBtnBounds.set(0, 0, 0, 0);
        }
        float nextX = descBoxX + (currentStep > 0 ? prevW + gapBtn : 0f);
        nextBtnBounds.set(nextX, btnRowY, nextW, btnH);
        sr.setColor(nextBtnBounds.contains(mousePos.x, mousePos.y) ? new Color(0.14f, 0.46f, 0.60f, 0.98f) : new Color(0.07f, 0.25f, 0.36f, 0.96f));
        drawChamferFill(nextBtnBounds.x, nextBtnBounds.y, nextBtnBounds.width, nextBtnBounds.height, 7f * uiScale);
        sr.setColor(currentStep == 3 ? EMERALD_OK : AMBER_WARN);
        sr.rect(nextBtnBounds.x, nextBtnBounds.y, 4f * uiScale, btnH);

        archiveBtnBounds.set(descBoxX + descBoxW - archW, btnRowY, archW, btnH);
        sr.setColor(archiveBtnBounds.contains(mousePos.x, mousePos.y) ? PANEL_HOVER : new Color(0.04f, 0.11f, 0.16f, 0.95f));
        drawChamferFill(archiveBtnBounds.x, archiveBtnBounds.y, archiveBtnBounds.width, archiveBtnBounds.height, 6f * uiScale);
        sr.end();

        // Outlines
        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.58f);
        drawChamferRect(pX, pY, pW, pH, pCut);
        sr.line(pX, pY + pH - 44f * uiScale, pX + pW, pY + pH - 44f * uiScale);

        for (int i = 0; i < 4; i++) {
            Rectangle b = tabBounds[i];
            sr.setColor(i == currentStep ? CYAN_BRIGHT : (i < currentStep ? EMERALD_OK : TEXT_DIM));
            drawChamferRect(b.x, b.y, b.width, b.height, 5f * uiScale);
        }

        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.32f);
        drawChamferRect(descBoxX, descBoxY, descBoxW, descBoxH, 8f * uiScale);
        sr.line(descBoxX, descBoxY + descBoxH - 52f * uiScale, descBoxX + descBoxW, descBoxY + descBoxH - 52f * uiScale);

        for (int i = 0; i < 2; i++) {
            Rectangle b = nodeCardBounds[i];
            Color c = (currentStep == 2 && i == 1) ? PURPLE_NODE : (selectedNodeCard == i ? EMERALD_OK : CYAN_GLOW);
            sr.setColor(c);
            drawChamferRect(b.x, b.y, b.width, b.height, 8f * uiScale);
            drawHexagon(b.x + 26f * uiScale, b.y + b.height / 2f, 15f * uiScale, elapsed * 16f * (i == 0 ? 1f : -1f));
        }

        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.35f);
        drawChamferRect(descBoxX, tipY, descBoxW, tipH, 6f * uiScale);
        if (currentStep > 0) {
            sr.setColor(TEXT_DIM);
            drawChamferRect(prevBtnBounds.x, prevBtnBounds.y, prevBtnBounds.width, prevBtnBounds.height, 6f * uiScale);
        }
        sr.setColor(currentStep == 3 ? EMERALD_OK : CYAN_BRIGHT);
        drawChamferRect(nextBtnBounds.x, nextBtnBounds.y, nextBtnBounds.width, nextBtnBounds.height, 7f * uiScale);
        sr.setColor(TEXT_DIM);
        drawChamferRect(archiveBtnBounds.x, archiveBtnBounds.y, archiveBtnBounds.width, archiveBtnBounds.height, 6f * uiScale);
        sr.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // 6. TEXT LAYER
        batch.begin();

        fontCode.setColor(CYAN_GLOW.r, CYAN_GLOW.g, CYAN_GLOW.b, 0.14f);
        for (int i = 0; i < STREAM_COUNT; i++) {
            fontCode.draw(batch, STREAM_TOKENS[sToken[i]], sX[i] * w, sY[i] * h);
        }

        // Top Bar Logo & Title
        if (logoTexture != null) {
            float ls = 28f * uiScale;
            batch.draw(logoTexture, 18f * uiScale, h - topBarH / 2f - ls / 2f, ls, ls);
        }
        fontHeader.setColor(WHITE_PURE);
        fontHeader.draw(batch, "PACKETGUARD", 52f * uiScale, h - 10f * uiScale);
        fontMicro.setColor(CYAN_BRIGHT);
        fontMicro.draw(batch, "LEVEL 1", cx - trapWBot / 2f + 12f * uiScale, h - 18f * uiScale);
        fontPanelTitle.setColor(WHITE_PURE);
        drawCentered(fontPanelTitle, "INITIAL THREAT BRIEFING", cx, h - 15f * uiScale);
        fontMicro.setColor(backHover ? WHITE_PURE : CYAN_BRIGHT);
        drawCentered(fontMicro, "<- BACK TO COMMAND", backToCmdBounds.x + backToCmdBounds.width / 2f, backToCmdBounds.y + 18f * uiScale);

        // Bottom Bar Text
        fontCode.setColor(CYAN_BRIGHT);
        fontCode.draw(batch, "DSA INFORMATION TRACKER  //  Graphs & Adjacency Lists   •   A* Shortest Path   •   Min-Heap / Priority Queue",
                14f * uiScale, 17f * uiScale);
        fontMicro.setColor(EMERALD_OK);
        drawRightAligned(fontMicro, "NETWORK ONLINE", w - 18f * uiScale, 17f * uiScale);

        // Telemetry Box Labels
        fontCode.setColor(CYAN_BRIGHT);
        fontCode.draw(batch, "BANDWIDTH: 160 / 160", simBoxX + 10f * uiScale, simBoxY + simBoxH - 9f * uiScale);
        fontCode.setColor(RED_ALERT);
        fontCode.draw(batch, "THREAT: " + Math.round(threatIntegrity) + "%", simBoxX + 106f * uiScale, simBoxY + simBoxH - 9f * uiScale);
        fontCode.setColor(EMERALD_OK);
        fontCode.draw(batch, "CORE: " + Math.round(coreIntegrity) + "%", simBoxX + 202f * uiScale, simBoxY + simBoxH - 9f * uiScale);

        fontCode.setColor(WHITE_PURE);
        drawCentered(fontCode, simRunning ? "PAUSE ATTACKER" : "RUN TEST PACKET",
                runPacketBtnBounds.x + runPacketBtnBounds.width / 2f, runPacketBtnBounds.y + 16f * uiScale);
        drawCentered(fontCode, "RESET",
                resetBtnBounds.x + resetBtnBounds.width / 2f, resetBtnBounds.y + 16f * uiScale);

        drawLeftGraphLabels(w, h, uiScale);

        // Right Panel Text
        fontPanelTitle.setColor(WHITE_PURE);
        fontPanelTitle.draw(batch, PANEL_TITLES[currentStep], pX + 16f * uiScale, pY + pH - 14f * uiScale);

        for (int i = 0; i < 4; i++) {
            Rectangle b = tabBounds[i];
            fontCode.setColor(i == currentStep ? WHITE_PURE : (i < currentStep ? EMERALD_OK : TEXT_DIM));
            String prefix = (i < currentStep) ? "✓ " : String.format("%02d ", i + 1);
            drawCentered(fontCode, prefix + TAB_LABELS[i], b.x + b.width / 2f, b.y + 18f * uiScale);
        }

        fontCode.setColor(AMBER_WARN);
        fontCode.draw(batch, STEP_KICKERS[currentStep], descBoxX + 12f * uiScale, descBoxY + descBoxH - 11f * uiScale);
        fontStepTitle.setColor(WHITE_PURE);
        fontStepTitle.draw(batch, STEP_HEADLINES[currentStep], descBoxX + 12f * uiScale, descBoxY + descBoxH - 29f * uiScale);
        fontBody.setColor(TEXT_MUTED);
        fontBody.draw(batch, STEP_DESCS[currentStep], descBoxX + 12f * uiScale, descBoxY + descBoxH - 61f * uiScale);

        for (int i = 0; i < STEP_BULLETS[currentStep].length; i++) {
            fontSmall.setColor(CYAN_BRIGHT);
            fontSmall.draw(batch, "•", descBoxX + 16f * uiScale, descBoxY + descBoxH - 83f * uiScale - i * 16f * uiScale);
            fontSmall.setColor(WHITE_PURE);
            fontSmall.draw(batch, STEP_BULLETS[currentStep][i], descBoxX + 28f * uiScale, descBoxY + descBoxH - 83f * uiScale - i * 16f * uiScale);
        }

        fontCode.setColor(CYAN_BRIGHT);
        fontCode.draw(batch, "RECOMMENDED NODES", descBoxX, cardY + cardH + 14f * uiScale);
        for (int i = 0; i < 2; i++) {
            Rectangle b = nodeCardBounds[i];
            fontSmall.setColor(selectedNodeCard == i ? WHITE_PURE : TEXT_MUTED);
            fontSmall.draw(batch, NODE_NAMES[currentStep][i], b.x + 50f * uiScale, b.y + b.height - 17f * uiScale);
            fontCode.setColor(selectedNodeCard == i ? EMERALD_OK : TEXT_DIM);
            fontCode.draw(batch, NODE_SUBS[currentStep][i], b.x + 50f * uiScale, b.y + b.height - 35f * uiScale);
        }

        fontCode.setColor(EMERALD_OK);
        fontCode.draw(batch, "PACKETBOT: ", descBoxX + 10f * uiScale, tipY + 19f * uiScale);
        fontCode.setColor(TEXT_MUTED);
        fontCode.draw(batch, PACKETBOT_TIPS[currentStep], descBoxX + 74f * uiScale, tipY + 19f * uiScale);

        if (currentStep > 0) {
            fontBtn.setColor(TEXT_MUTED);
            drawCentered(fontBtn, "<- PREVIOUS", prevBtnBounds.x + prevBtnBounds.width / 2f, prevBtnBounds.y + 20f * uiScale);
        }
        fontBtn.setColor(WHITE_PURE);
        String nextLabel = (currentStep < 3) ? "NEXT TUTORIAL STEP" : "ENTER WORKSPACE & DEPLOY";
        drawCentered(fontBtn, nextLabel, nextBtnBounds.x + nextBtnBounds.width / 2f, nextBtnBounds.y + 20f * uiScale);
        fontCode.setColor(TEXT_MUTED);
        drawCentered(fontCode, "BACK TO ARCHIVE", archiveBtnBounds.x + archiveBtnBounds.width / 2f, archiveBtnBounds.y + 20f * uiScale);

        batch.end();

        // 7. Click Handling
        if (Gdx.input.justTouched()) {
            if (backToCmdBounds.contains(mousePos.x, mousePos.y) || archiveBtnBounds.contains(mousePos.x, mousePos.y)) {
                goBackToMenu();
            } else if (prevBtnBounds.contains(mousePos.x, mousePos.y) && currentStep > 0) {
                currentStep--;
                selectedNodeCard = 0;
                resetSimulation();
            } else if (nextBtnBounds.contains(mousePos.x, mousePos.y)) {
                if (currentStep < 3) {
                    currentStep++;
                    selectedNodeCard = 0;
                    resetSimulation();
                } else {
                    goBackToMenu();
                }
            } else if (runPacketBtnBounds.contains(mousePos.x, mousePos.y)) {
                if (threatIntegrity <= 0f || coreIntegrity <= 0f) resetSimulation();
                simRunning = !simRunning;
            } else if (resetBtnBounds.contains(mousePos.x, mousePos.y)) {
                resetSimulation();
            } else {
                for (int i = 0; i < 4; i++) {
                    if (tabBounds[i].contains(mousePos.x, mousePos.y)) {
                        currentStep = i;
                        selectedNodeCard = 0;
                        resetSimulation();
                    }
                }
                for (int i = 0; i < 2; i++) {
                    if (nodeCardBounds[i].contains(mousePos.x, mousePos.y)) {
                        selectedNodeCard = i;
                    }
                }
            }
        }
    }

    private void drawLeftGraphScene(float w, float h, float s, float pulse) {
        float coreX = w * 0.145f;
        float coreY = h * 0.48f;
        float gLeft = w * 0.235f;
        float gRight = w * 0.365f;
        float gTop = h * 0.61f;
        float gMid = h * 0.48f;
        float gBot = h * 0.34f;
        float ingX = w * 0.46f;
        float ingY = h * 0.48f;
        float fwX  = (gLeft + gRight) / 2f;
        float fwY  = gMid;

        Color routeColor = (currentStep == 0) ? CYAN_BRIGHT :
                           (currentStep == 1 ? AMBER_WARN :
                           (currentStep == 2 ? ORANGE_ROUTE : AMBER_WARN));

        // 1. Background glows
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.06f + 0.04f * pulse);
        sr.circle(coreX, coreY, 64f * s, 28);
        sr.setColor(RED_ALERT.r, RED_ALERT.g, RED_ALERT.b, 0.08f + 0.04f * pulse);
        sr.circle(ingX, ingY, 34f * s, 20);
        // Attack range aura for Step 03 & Step 04
        if (currentStep >= 2) {
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.07f + 0.04f * pulse);
            sr.circle(fwX, fwY, 76f * s, 32);
        }
        sr.end();

        // 2. Graph edges (dashed for Steps 02-04, solid cyan for Step 01)
        sr.begin(ShapeRenderer.ShapeType.Line);
        Gdx.gl.glLineWidth(2.6f);
        boolean dashed = (currentStep >= 1);
        sr.setColor(routeColor.r, routeColor.g, routeColor.b, 0.78f + 0.2f * pulse);
        drawEdge(coreX + 42f * s, coreY, gLeft, gMid, dashed);
        drawEdge(gLeft, gMid, gLeft, gTop, dashed);
        drawEdge(gLeft, gTop, gRight, gTop, dashed);
        drawEdge(gRight, gTop, gRight, gMid, dashed);
        drawEdge(gLeft, gMid, gLeft, gBot, dashed);
        drawEdge(gLeft, gBot, gRight, gBot, dashed);
        drawEdge(gRight, gBot, gRight, gMid, dashed);
        drawEdge(gRight, gMid, ingX - 24f * s, ingY, dashed);
        Gdx.gl.glLineWidth(1f);

        // Server Core double diamond + inner square
        sr.setColor(CYAN_BRIGHT);
        drawOutlineDiamond(coreX, coreY, 44f * s);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.35f);
        drawOutlineDiamond(coreX, coreY, 54f * s);
        sr.setColor(WHITE_PURE);
        sr.rect(coreX - 8f * s, coreY - 8f * s, 16f * s, 16f * s);

        // 6 Main Vertices + 4 Floating Corner Diamonds
        float[][] verts = {
            { gLeft, gTop }, { gRight, gTop },
            { gLeft, gMid }, { gRight, gMid },
            { gLeft, gBot }, { gRight, gBot }
        };
        for (float[] v : verts) {
            sr.setColor(CYAN_BRIGHT);
            drawOutlineDiamond(v[0], v[1], 18f * s);
        }
        float[][] corners = {
            { gLeft - 14f * s, gTop + 62f * s }, { gRight - 10f * s, gTop + 62f * s },
            { gLeft - 10f * s, gBot - 52f * s }, { gRight + 12f * s, gBot - 52f * s }
        };
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.35f);
        for (float[] c : corners) drawOutlineDiamond(c[0], c[1], 12f * s);

        // Malware Ingress target box
        sr.setColor(RED_ALERT);
        sr.rect(ingX - 20f * s, ingY - 20f * s, 40f * s, 40f * s);

        // Floating MALWARE crosshair node (all steps)
        float mX = w * 0.43f;
        float mY = h * 0.65f;
        sr.setColor(RED_ALERT);
        sr.circle(mX, mY, 16f * s, 20);
        sr.line(mX - 22f * s, mY, mX + 22f * s, mY);
        sr.line(mX, mY - 22f * s, mX, mY + 22f * s);

        // Floating DDOS PACKET orange triple-wave node (Steps 03 & 04)
        if (currentStep >= 2) {
            float dX = w * 0.37f;
            float dY = h * 0.75f;
            sr.setColor(ORANGE_ROUTE);
            sr.circle(dX, dY, 15f * s, 20);
            sr.line(dX - 8f * s, dY + 4f * s, dX + 8f * s, dY + 4f * s);
            sr.line(dX - 8f * s, dY, dX + 8f * s, dY);
            sr.line(dX - 8f * s, dY - 4f * s, dX + 8f * s, dY - 4f * s);
        }

        // Defense node attack range ring (Steps 03 & 04)
        if (currentStep >= 2) {
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.35f);
            sr.circle(fwX, fwY, 76f * s, 32);
        }

        // Purple Encryption Node + yellow F-score boxes (Step 04)
        if (currentStep == 3) {
            float pNodeX = w * 0.43f;
            float pNodeY = h * 0.25f;
            sr.setColor(PURPLE_NODE);
            sr.rect(pNodeX - 16f * s, pNodeY - 16f * s, 32f * s, 32f * s);
            sr.rect(pNodeX - 7f * s, pNodeY - 7f * s, 14f * s, 14f * s);

            float[] fx = { pNodeX - 58f * s, pNodeX - 16f * s, pNodeX + 26f * s };
            sr.setColor(AMBER_WARN);
            for (float xBox : fx) {
                sr.rect(xBox, pNodeY - 56f * s, 36f * s, 24f * s);
            }
        }
        sr.end();

        // 3. Filled Nodes, Deployed Firewall, Laser Beam & Live Attacker Packet
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (float[] v : verts) {
            sr.setColor(CYAN_BRIGHT);
            sr.circle(v[0], v[1], 3.2f * s, 12);
        }

        // Center Deployed Firewall / Antivirus node (Steps 02–04)
        if (currentStep >= 1) {
            sr.setColor(currentStep == 1 ? EMERALD_OK : CYAN_BRIGHT);
            sr.circle(fwX, fwY, (13f + towerPulse * 3f) * s, 6);
            sr.setColor(WHITE_PURE);
            sr.circle(fwX, fwY, 4.5f * s, 6);
        }

        // Active Test Attacker Packet
        if (simRunning || simProgress > 0f) {
            Vector2 atk = getAttackerPos(simProgress, coreX, coreY, gLeft, gRight, gTop, gMid, ingX, ingY);
            // Draw laser beam from deployed defense node when attacking
            if (towerPulse > 0.1f && currentStep >= 1) {
                sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.85f * towerPulse);
                sr.rectLine(fwX, fwY, atk.x, atk.y, 2.5f * s);
            }
            // Draw Attacker Packet (Red Malware or Orange DDoS)
            Color atkColor = (currentStep >= 2) ? ORANGE_ROUTE : RED_ALERT;
            sr.setColor(atkColor.r, atkColor.g, atkColor.b, 0.35f);
            sr.circle(atk.x, atk.y, 12f * s, 14);
            sr.setColor(atkColor);
            sr.circle(atk.x, atk.y, 6.2f * s, 14);
            sr.setColor(WHITE_PURE);
            sr.circle(atk.x, atk.y, 2.2f * s, 10);
        }

        // PacketBot Mascot (bottom-left)
        float botX = w * 0.145f;
        float botY = h * 0.19f + MathUtils.sin(elapsed * 2.5f) * 3f * s;
        sr.setColor(WHITE_PURE);
        sr.rect(botX - 18f * s, botY - 8f * s, 36f * s, 26f * s);
        sr.setColor(0.06f, 0.22f, 0.30f, 1f);
        sr.rect(botX - 13f * s, botY - 3f * s, 26f * s, 16f * s);
        sr.setColor(CYAN_BRIGHT);
        sr.circle(botX - 6f * s, botY + 5f * s, 2.5f * s, 10);
        sr.circle(botX + 6f * s, botY + 5f * s, 2.5f * s, 10);
        sr.end();
    }

    private Vector2 getAttackerPos(float t, float coreX, float coreY, float gLeft, float gRight, float gTop, float gMid, float ingX, float ingY) {
        if (t < 0.18f) {
            float u = t / 0.18f;
            return new Vector2(MathUtils.lerp(ingX, gRight, u), ingY);
        } else if (t < 0.36f) {
            float u = (t - 0.18f) / 0.18f;
            return new Vector2(gRight, MathUtils.lerp(gMid, gTop, u));
        } else if (t < 0.64f) {
            float u = (t - 0.36f) / 0.28f;
            return new Vector2(MathUtils.lerp(gRight, gLeft, u), gTop);
        } else if (t < 0.82f) {
            float u = (t - 0.64f) / 0.18f;
            return new Vector2(gLeft, MathUtils.lerp(gTop, gMid, u));
        } else {
            float u = (t - 0.82f) / 0.18f;
            return new Vector2(MathUtils.lerp(gLeft, coreX, u), coreY);
        }
    }

    private void drawEdge(float x1, float y1, float x2, float y2, boolean dashed) {
        if (!dashed) {
            sr.line(x1, y1, x2, y2);
            return;
        }
        float dist = Vector2.dst(x1, y1, x2, y2);
        int segs = Math.max(4, (int) (dist / 14f));
        for (int i = 0; i < segs; i += 2) {
            float t1 = i / (float) segs;
            float t2 = Math.min(1f, (i + 1) / (float) segs);
            sr.line(MathUtils.lerp(x1, x2, t1), MathUtils.lerp(y1, y2, t1),
                    MathUtils.lerp(x1, x2, t2), MathUtils.lerp(y1, y2, t2));
        }
    }

    private void drawLeftGraphLabels(float w, float h, float s) {
        fontCode.setColor(CYAN_BRIGHT);
        drawCentered(fontCode, "SERVER CORE", w * 0.145f, h * 0.48f - 58f * s);
        fontCode.setColor(RED_ALERT);
        drawCentered(fontCode, "MALWARE INGRESS", w * 0.46f, h * 0.48f - 30f * s);
        drawCentered(fontCode, "MALWARE", w * 0.43f, h * 0.65f - 26f * s);
        fontCode.setColor(CYAN_BRIGHT);
        drawCentered(fontCode, "PACKETBOT", w * 0.145f, h * 0.19f - 16f * s);

        if (currentStep >= 2) {
            fontCode.setColor(ORANGE_ROUTE);
            drawCentered(fontCode, "DDOS PACKET", w * 0.37f, h * 0.75f - 24f * s);
        }
        if (currentStep >= 1) {
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, currentStep == 1 ? "PLACEMENT VALID" : "ATTACK RANGE", (w * 0.235f + w * 0.365f) / 2f, h * 0.48f - 20f * s);
        }
        if (currentStep == 3) {
            float pNodeX = w * 0.43f;
            float pNodeY = h * 0.25f;
            fontCode.setColor(AMBER_WARN);
            drawCentered(fontCode, "F=12", pNodeX - 40f * s, pNodeY - 40f * s);
            drawCentered(fontCode, "F=14", pNodeX + 2f * s,  pNodeY - 40f * s);
            drawCentered(fontCode, "F=18", pNodeX + 44f * s, pNodeY - 40f * s);
        }
    }

    private void goBackToMenu() {
        game.setScreen(new MenuScreen(game));
        dispose();
    }

    private void drawChamferFill(float x, float y, float w, float h, float cut) {
        sr.rect(x, y, w - cut, h);
        sr.rect(x + w - cut, y, cut, h - cut);
        sr.triangle(x + w - cut, y + h - cut, x + w - cut, y + h, x + w, y + h - cut);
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
        fontHeader.dispose();
        fontPanelTitle.dispose();
        fontStepTitle.dispose();
        fontBody.dispose();
        fontSmall.dispose();
        fontMicro.dispose();
        fontCode.dispose();
        fontBtn.dispose();
        if (logoTexture != null) logoTexture.dispose();
    }
}
