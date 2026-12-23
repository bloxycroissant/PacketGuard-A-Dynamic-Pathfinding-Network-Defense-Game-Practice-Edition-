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
import com.badlogic.gdx.utils.Align;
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
    private Texture pingTexture;
    private static final String LOGO_PATH       = "PacketGuardAssets/Logo & Assets/PacketGuard Logo.png";
    private static final String PING_PATH       = "PacketGuardAssets/Logo & Assets/Ping the PacketBot.png";
    private static final String FONT_TITLE_PATH = "PacketGuardAssets/PacketGuard Fonts/AGENCYR.TTF";
    private static final String FONT_UI_PATH    = "PacketGuardAssets/PacketGuard Fonts/BAHNSCHRIFT.TTF";
    private boolean hasTitleTtf = false;
    private boolean hasUiTtf    = false;

    private float elapsed = 0f;
    private int currentStep = 0; // 0..3
    private int selectedNodeCard = 0;
    private float stepTransition = 0f;
    private final Vector2 mousePos = new Vector2();

    // Attacker Simulation State
    private boolean simRunning = true;
    private float simProgress = 0.0f;
    private float threatIntegrity = 100f;
    private float coreIntegrity = 100f;
    private float towerPulse = 0f;
    private String simStatus = "ACTIVE ATTACK : MALWARE INBOUND";

    private static final float[] PACKET_OFFSETS = { 0.00f, 0.22f, 0.40f, 0.60f };

    // Interactive bounds
    private final Rectangle backToCmdBounds = new Rectangle();
    private final Rectangle[] tabBounds = new Rectangle[4];
    private final Rectangle[] nodeCardBounds = new Rectangle[2];
    private final Rectangle prevBtnBounds = new Rectangle();
    private final Rectangle nextBtnBounds = new Rectangle();
    private final Rectangle archiveBtnBounds = new Rectangle();
    private final Rectangle runPacketBtnBounds = new Rectangle();
    private final Rectangle resetBtnBounds = new Rectangle();

    // Hybrid Cybersecurity Palette
    private static final Color BG_LEFT      = new Color(0.018f, 0.044f, 0.078f, 1f);
    private static final Color BG_RIGHT     = new Color(0.050f, 0.165f, 0.235f, 1f);
    private static final Color PANEL_DARK   = new Color(0.034f, 0.088f, 0.138f, 0.92f);
    private static final Color PANEL_HEADER = new Color(0.048f, 0.155f, 0.225f, 0.96f);
    private static final Color PANEL_HOVER  = new Color(0.10f, 0.34f, 0.46f, 0.95f);
    private static final Color CYAN_BRIGHT  = new Color(0.32f, 0.85f, 1f, 1f);
    private static final Color CYAN_GLOW    = new Color(0.20f, 0.70f, 0.88f, 1f);
    private static final Color EMERALD_OK   = new Color(0.18f, 0.90f, 0.64f, 1f);
    private static final Color AMBER_WARN   = new Color(1.00f, 0.78f, 0.18f, 1f);
    private static final Color ORANGE_ROUTE = new Color(1.00f, 0.48f, 0.22f, 1f);
    private static final Color RED_ALERT    = new Color(0.95f, 0.28f, 0.34f, 1f);
    private static final Color RED_SHELL    = new Color(0.38f, 0.07f, 0.09f, 1f);
    private static final Color PURPLE_NODE  = new Color(0.72f, 0.44f, 0.98f, 1f);
    private static final Color WHITE_PURE   = new Color(0.95f, 0.98f, 1f, 1f);
    private static final Color TEXT_MUTED   = new Color(0.68f, 0.80f, 0.88f, 1f);
    private static final Color TEXT_DIM     = new Color(0.45f, 0.58f, 0.68f, 1f);

    // Clean ASCII-safe Reference Copy (no missing glyph boxes!)
    private static final String[] TAB_LABELS = {
        "TARGET DEFENSE", "NODE DEPLOYMENT", "REROUTE & COMBAT", "ALGO VISUALIZER"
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
        "Accepted nodes increase traversal cost. Full-wall placements preserve bandwidth.",
        "A longer route is useful only when it keeps packets exposed to slowing effects.",
        "Compare open-list size, explored vertices, path cost, and path length first."
    };
    private static final String[] PING_BUBBLE_LINES = {
        "Hi Cadet! Active attack inbound - follow the orange route to the Server Core!",
        "Tip: A Firewall raises edge weight, pushing threats onto the longer path!",
        "Overlap Antivirus & Encryption ranges to drain Malware before it breaches!",
        "Yellow tiles show the A* frontier - expanding the lowest F = g + h cost first!"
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

        // Generate all TTFs at 2x resolution with mipmaps so text is razor-sharp (never pixelated)
        if (hasTitleTtf) {
            FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_TITLE_PATH));
            fontHeader     = makeCrispTtf(titleGen, 52, WHITE_PURE);
            fontPanelTitle = makeCrispTtf(titleGen, 40, WHITE_PURE);
            fontBtn        = makeCrispTtf(titleGen, 30, WHITE_PURE);
            titleGen.dispose();
        } else {
            fontHeader     = createFallbackFont(WHITE_PURE);
            fontPanelTitle = createFallbackFont(WHITE_PURE);
            fontBtn        = createFallbackFont(WHITE_PURE);
        }

        if (hasUiTtf) {
            FreeTypeFontGenerator uiGen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_UI_PATH));
            fontStepTitle = makeCrispTtf(uiGen, 30, WHITE_PURE);
            fontBody      = makeCrispTtf(uiGen, 24, TEXT_MUTED);
            fontSmall     = makeCrispTtf(uiGen, 22, WHITE_PURE);
            fontMicro     = makeCrispTtf(uiGen, 20, TEXT_MUTED);
            fontCode      = makeCrispTtf(uiGen, 19, CYAN_GLOW);
            uiGen.dispose();
        } else {
            fontStepTitle = createFallbackFont(WHITE_PURE);
            fontBody      = createFallbackFont(TEXT_MUTED);
            fontSmall     = createFallbackFont(WHITE_PURE);
            fontMicro     = createFallbackFont(TEXT_MUTED);
            fontCode      = createFallbackFont(CYAN_GLOW);
        }

        if (Gdx.files.internal(LOGO_PATH).exists()) {
            logoTexture = new Texture(Gdx.files.internal(LOGO_PATH), true);
            logoTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        }

        if (Gdx.files.internal(PING_PATH).exists()) {
            pingTexture = new Texture(Gdx.files.internal(PING_PATH), true);
            pingTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        }
    }

    private BitmapFont makeCrispTtf(FreeTypeFontGenerator gen, int hiResSize, Color color) {
        FreeTypeFontParameter p = new FreeTypeFontParameter();
        p.size = hiResSize;
        p.color = color;
        p.genMipMaps = true;
        p.minFilter = TextureFilter.MipMapLinearLinear;
        p.magFilter = TextureFilter.Linear;
        p.hinting = FreeTypeFontGenerator.Hinting.Full;
        BitmapFont f = gen.generateFont(p);
        f.setUseIntegerPositions(false);
        return f;
    }

    private BitmapFont createFallbackFont(Color color) {
        BitmapFont f = new BitmapFont();
        f.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        f.setColor(color);
        f.setUseIntegerPositions(false);
        return f;
    }

    private void resetSimulation(boolean autoRun) {
        simRunning = autoRun;
        simProgress = 0f;
        threatIntegrity = 100f;
        coreIntegrity = 100f;
        towerPulse = 0f;
        simStatus = autoRun ? "ACTIVE ATTACK : MALWARE INBOUND" : "SIMULATION PAUSED : READY";
    }

    private void selectStep(int step) {
        currentStep = MathUtils.clamp(step, 0, 3);
        selectedNodeCard = 0;
        resetSimulation(true);
        stepTransition = 0f;
    }

    private String getPingDialogue() {
        if (!simRunning && threatIntegrity <= 0f) {
            return "Awesome! Threat neutralized before reaching the Server Core!";
        }
        if (!simRunning) {
            return "Paused! Click RUN TEST PACKET to watch the Malware wave move.";
        }
        if (currentStep >= 1 && towerPulse > 0.2f) {
            return "Zap! Our defense node is locking on and draining Threat Integrity!";
        }
        return PING_BUBBLE_LINES[currentStep];
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        stepTransition = Math.min(1f, stepTransition + delta * 4f);
        if (towerPulse > 0f) towerPulse = Math.max(0f, towerPulse - delta * 2.5f);

        if (simRunning) {
            simProgress = (simProgress + delta * 0.14f) % 1f;
            if (currentStep >= 1) {
                float dps = (currentStep == 1) ? 8f : (currentStep == 2 ? 16f : 12f);
                threatIntegrity = Math.max(0f, threatIntegrity - delta * dps);
                towerPulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 8f);
                simStatus = "ACTIVE ATTACK : DEFENSE INTERCEPTING";
                if (threatIntegrity <= 0f) {
                    threatIntegrity = 100f;
                }
            } else {
                simStatus = "ACTIVE ATTACK : MALWARE INBOUND";
            }
        }

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        if (w <= 0 || h <= 0) return;

        float cx = w / 2f;
        float uiScale = MathUtils.clamp(Math.min(w / 1280f, h / 720f), 0.55f, 1.35f);
        float pulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 3.0f);

        // Downscale 2x hi-res fonts by 0.5f for razor-sharp anti-aliased rendering
        fontHeader.getData().setScale(hasTitleTtf ? 0.50f * uiScale : 1.3f * uiScale);
        fontPanelTitle.getData().setScale(hasTitleTtf ? 0.50f * uiScale : 1.1f * uiScale);
        fontBtn.getData().setScale(hasTitleTtf ? 0.50f * uiScale : 0.82f * uiScale);
        fontStepTitle.getData().setScale(hasUiTtf ? 0.50f * uiScale : 0.88f * uiScale);
        fontBody.getData().setScale(hasUiTtf ? 0.50f * uiScale : 0.74f * uiScale);
        fontSmall.getData().setScale(hasUiTtf ? 0.50f * uiScale : 0.70f * uiScale);
        fontMicro.getData().setScale(hasUiTtf ? 0.50f * uiScale : 0.64f * uiScale);
        fontCode.getData().setScale(hasUiTtf ? 0.50f * uiScale : 0.60f * uiScale);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            goBackToMenu();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) && currentStep < 3) {
            selectStep(currentStep + 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) && currentStep > 0) {
            selectStep(currentStep - 1);
        }

        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);

        ScreenUtils.clear(BG_LEFT);
        camera.update();
        sr.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        drawAtmosphericBackdrop(w, h, uiScale);

        float topBarH = 44f * uiScale;
        float botBarH = 28f * uiScale;

        // 1. Background Grid + Diagonal Cybersecurity Tint
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(BG_RIGHT.r, BG_RIGHT.g, BG_RIGHT.b, 0.38f);
        sr.triangle(w * 0.28f, 0, w, 0, w, h);
        sr.triangle(w * 0.28f, 0, w, h, w * 0.50f, h);

        sr.setColor(0.012f, 0.032f, 0.058f, 0.96f);
        sr.rect(0, h - topBarH, w, topBarH);
        sr.rect(0, 0, w, botBarH);

        float scanY = h - ((elapsed * 85f * uiScale) % (h + 60f)) + 30f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.025f);
        sr.rect(0, scanY - 12f * uiScale, w, 24f * uiScale);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.042f);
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

        // 3. LEFT SIDE: Framed Tactical Circuit Canvas
        float frameX = 48f * uiScale;
        float frameY = botBarH + 92f * uiScale;
        float frameW = Math.min(w * 0.485f, 610f * uiScale);
        float frameH = h - topBarH - frameY - 68f * uiScale;
        drawFramedCircuitScene(frameX, frameY, frameW, frameH, uiScale, pulse);

        // 4. LEFT BOTTOM: Ping the PacketBot + Speech Bubble + Controls
        float botAvatarX = 68f * uiScale;
        float botAvatarY = botBarH + 44f * uiScale + MathUtils.sin(elapsed * 2.5f) * 2.5f * uiScale;
        float bubbleX = 114f * uiScale;
        float bubbleY = botBarH + 18f * uiScale;
        float bubbleW = 248f * uiScale;
        float bubbleH = 54f * uiScale;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.025f, 0.088f, 0.138f, 0.96f);
        drawChamferFill(bubbleX, bubbleY, bubbleW, bubbleH, 8f * uiScale);
        sr.triangle(bubbleX, bubbleY + 14f * uiScale,
                    bubbleX, bubbleY + 28f * uiScale,
                    bubbleX - 14f * uiScale, bubbleY + 20f * uiScale);
        sr.setColor(CYAN_BRIGHT);
        sr.rect(bubbleX, bubbleY, 3.5f * uiScale, bubbleH);

        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.16f + 0.08f * pulse);
        sr.circle(botAvatarX, botAvatarY, 34f * uiScale, 28);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.78f);
        drawChamferRect(bubbleX, bubbleY, bubbleW, bubbleH, 8f * uiScale);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.75f);
        sr.circle(botAvatarX, botAvatarY, 31f * uiScale, 28);
        sr.end();

        // Telemetry & Attacker Controls Panel
        float simBoxW = 286f * uiScale;
        float simBoxH = 68f * uiScale;
        float simBoxX = bubbleX + bubbleW + 14f * uiScale;
        float simBoxY = botBarH + 12f * uiScale;
        runPacketBtnBounds.set(simBoxX + 10f * uiScale, simBoxY + 8f * uiScale, 176f * uiScale, 24f * uiScale);
        resetBtnBounds.set(simBoxX + 194f * uiScale, simBoxY + 8f * uiScale, 82f * uiScale, 24f * uiScale);
        boolean runHover = runPacketBtnBounds.contains(mousePos.x, mousePos.y);
        boolean rstHover = resetBtnBounds.contains(mousePos.x, mousePos.y);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(PANEL_DARK);
        drawChamferFill(simBoxX, simBoxY, simBoxW, simBoxH, 8f * uiScale);

        float mbY = simBoxY + 38f * uiScale;
        float mbW = 74f * uiScale;
        float mbH = 5f * uiScale;
        sr.setColor(0.08f, 0.14f, 0.19f, 1f);
        sr.rect(simBoxX + 104f * uiScale, mbY, mbW, mbH);
        sr.rect(simBoxX + 198f * uiScale, mbY, mbW, mbH);
        sr.setColor(RED_ALERT);
        sr.rect(simBoxX + 104f * uiScale, mbY, mbW * (threatIntegrity / 100f), mbH);
        sr.setColor(EMERALD_OK);
        sr.rect(simBoxX + 198f * uiScale, mbY, mbW * (coreIntegrity / 100f), mbH);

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
        float pW = Math.min(w * 0.40f, 496f * uiScale);
        float pH = 428f * uiScale;
        float pX = w - pW - 28f * uiScale + (1f - stepTransition) * 18f * uiScale;
        float pY = (h - topBarH + botBarH) / 2f - pH / 2f;
        float pCut = 14f * uiScale;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(PANEL_DARK);
        drawChamferFill(pX, pY, pW, pH, pCut);
        sr.setColor(PANEL_HEADER);
        drawChamferFill(pX, pY + pH - 44f * uiScale, pW, 44f * uiScale, pCut);
        sr.setColor(AMBER_WARN);
        sr.rect(pX, pY + pH - 44f * uiScale, 4f * uiScale, 44f * uiScale);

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

        float descBoxX = pX + 12f * uiScale;
        float descBoxY = tabY - 144f * uiScale;
        float descBoxW = pW - 24f * uiScale;
        float descBoxH = 134f * uiScale;
        sr.setColor(0.018f, 0.055f, 0.090f, 0.88f);
        drawChamferFill(descBoxX, descBoxY, descBoxW, descBoxH, 8f * uiScale);

        // Crisp cyan square bullet markers (replaces missing '•' glyph boxes)
        sr.setColor(CYAN_BRIGHT);
        for (int i = 0; i < STEP_BULLETS[currentStep].length; i++) {
            float by = descBoxY + descBoxH - 98f * uiScale - i * 16f * uiScale;
            sr.rect(descBoxX + 15f * uiScale, by, 4f * uiScale, 4f * uiScale);
        }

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

        float tipY = cardY - 40f * uiScale;
        float tipH = 30f * uiScale;
        sr.setColor(0.018f, 0.055f, 0.090f, 0.92f);
        drawChamferFill(descBoxX, tipY, descBoxW, tipH, 6f * uiScale);
        sr.setColor(EMERALD_OK);
        sr.rect(descBoxX, tipY, 3f * uiScale, tipH);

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
        sr.line(descBoxX, descBoxY + descBoxH - 50f * uiScale, descBoxX + descBoxW, descBoxY + descBoxH - 50f * uiScale);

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

        // 6. TEXT & SPRITE LAYER
        batch.begin();

        if (logoTexture != null) {
            float ls = 28f * uiScale;
            batch.draw(logoTexture, 18f * uiScale, h - topBarH / 2f - ls / 2f, ls, ls);
        }
        fontHeader.setColor(WHITE_PURE);
        fontHeader.draw(batch, "PACKETGUARD", 52f * uiScale, h - 11f * uiScale);
        fontMicro.setColor(CYAN_BRIGHT);
        fontMicro.draw(batch, "LEVEL 1", cx - trapWBot / 2f + 14f * uiScale, h - 18f * uiScale);
        fontPanelTitle.setColor(WHITE_PURE);
        drawCentered(fontPanelTitle, "INITIAL THREAT BRIEFING", cx, h - 15f * uiScale);
        fontMicro.setColor(backHover ? WHITE_PURE : CYAN_BRIGHT);
        drawCentered(fontMicro, "<- BACK TO COMMAND", backToCmdBounds.x + backToCmdBounds.width / 2f, backToCmdBounds.y + 18f * uiScale);

        fontCode.setColor(CYAN_BRIGHT);
        fontCode.draw(batch, "DSA INFORMATION TRACKER  //  Graphs & Adjacency Lists   |   A* Shortest Path   |   Min-Heap / Priority Queue",
                14f * uiScale, 17f * uiScale);
        fontMicro.setColor(EMERALD_OK);
        drawRightAligned(fontMicro, "NETWORK ONLINE", w - 18f * uiScale, 17f * uiScale);

        drawFramedCircuitLabels(frameX, frameY, frameW, frameH, uiScale);

        if (pingTexture != null) {
            float ps = 66f * uiScale;
            batch.draw(pingTexture, botAvatarX - ps / 2f, botAvatarY - ps / 2f, ps, ps);
        }

        fontCode.setColor(AMBER_WARN);
        fontCode.draw(batch, "PING // BOT:", bubbleX + 10f * uiScale, bubbleY + bubbleH - 8f * uiScale);
        fontSmall.setColor(WHITE_PURE);
        fontSmall.draw(batch, getPingDialogue(),
                bubbleX + 10f * uiScale, bubbleY + bubbleH - 22f * uiScale,
                bubbleW - 18f * uiScale, Align.left, true);

        fontCode.setColor(CYAN_BRIGHT);
        fontCode.draw(batch, "BANDWIDTH: 160 / 160", simBoxX + 10f * uiScale, simBoxY + simBoxH - 9f * uiScale);
        fontCode.setColor(RED_ALERT);
        fontCode.draw(batch, "THREAT: " + Math.round(threatIntegrity) + "%", simBoxX + 104f * uiScale, simBoxY + simBoxH - 9f * uiScale);
        fontCode.setColor(EMERALD_OK);
        fontCode.draw(batch, "CORE: " + Math.round(coreIntegrity) + "%", simBoxX + 198f * uiScale, simBoxY + simBoxH - 9f * uiScale);

        fontCode.setColor(WHITE_PURE);
        drawCentered(fontCode, simRunning ? "PAUSE ATTACKER" : "RUN TEST PACKET",
                runPacketBtnBounds.x + runPacketBtnBounds.width / 2f, runPacketBtnBounds.y + 15f * uiScale);
        drawCentered(fontCode, "RESET",
                resetBtnBounds.x + resetBtnBounds.width / 2f, resetBtnBounds.y + 15f * uiScale);

        fontPanelTitle.setColor(WHITE_PURE);
        fontPanelTitle.draw(batch, PANEL_TITLES[currentStep], pX + 16f * uiScale, pY + pH - 14f * uiScale);

        for (int i = 0; i < 4; i++) {
            Rectangle b = tabBounds[i];
            fontCode.setColor(i == currentStep ? WHITE_PURE : (i < currentStep ? EMERALD_OK : TEXT_DIM));
            String prefix = (i < currentStep) ? "OK " : String.format("%02d ", i + 1);
            drawCentered(fontCode, prefix + TAB_LABELS[i], b.x + b.width / 2f, b.y + 18f * uiScale);
        }

        fontCode.setColor(AMBER_WARN);
        fontCode.draw(batch, STEP_KICKERS[currentStep], descBoxX + 12f * uiScale, descBoxY + descBoxH - 11f * uiScale);
        fontStepTitle.setColor(WHITE_PURE);
        fontStepTitle.draw(batch, STEP_HEADLINES[currentStep], descBoxX + 12f * uiScale, descBoxY + descBoxH - 29f * uiScale);
        fontBody.setColor(TEXT_MUTED);
        // Wrapped properly inside descBoxW so it never clips the right border
        fontBody.draw(batch, STEP_DESCS[currentStep],
                descBoxX + 12f * uiScale, descBoxY + descBoxH - 59f * uiScale,
                descBoxW - 24f * uiScale, Align.left, true);

        for (int i = 0; i < STEP_BULLETS[currentStep].length; i++) {
            fontSmall.setColor(WHITE_PURE);
            fontSmall.draw(batch, STEP_BULLETS[currentStep][i], descBoxX + 26f * uiScale, descBoxY + descBoxH - 91f * uiScale - i * 16f * uiScale);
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
                selectStep(currentStep - 1);
            } else if (nextBtnBounds.contains(mousePos.x, mousePos.y)) {
                if (currentStep < 3) {
                    selectStep(currentStep + 1);
                } else {
                    goBackToMenu();
                }
            } else if (runPacketBtnBounds.contains(mousePos.x, mousePos.y)) {
                simRunning = !simRunning;
            } else if (resetBtnBounds.contains(mousePos.x, mousePos.y)) {
                resetSimulation(false);
            } else {
                for (int i = 0; i < 4; i++) {
                    if (tabBounds[i].contains(mousePos.x, mousePos.y)) {
                        selectStep(i);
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

    private void drawFramedCircuitScene(float fx, float fy, float fw, float fh, float s, float pulse) {
        float coreX  = fx + fw * 0.13f;
        float coreY  = fy + fh * 0.48f;
        float gLeft  = fx + fw * 0.34f;
        float gRight = fx + fw * 0.60f;
        float gTop   = fy + fh * 0.72f;
        float gMid   = fy + fh * 0.48f;
        float gBot   = fy + fh * 0.16f;
        float ingX   = fx + fw * 0.87f;
        float ingY   = fy + fh * 0.48f;
        float fwX    = (gLeft + gRight) / 2f;
        float fwY    = gMid;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.012f, 0.036f, 0.060f, 0.78f);
        sr.rect(fx, fy, fw, fh);
        float scanX = fx + ((elapsed * 92f * s) % fw);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.035f);
        sr.rect(scanX - 18f * s, fy, 36f * s, fh);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.24f);
        sr.rect(scanX, fy, 1.5f * s, fh);

        float banW = 248f * s;
        float banH = 26f * s;
        float banX = (gLeft + gRight) / 2f - banW / 2f;
        float banY = fy + fh - 40f * s;
        sr.setColor(0.24f, 0.08f, 0.08f, 0.90f);
        drawChamferFill(banX, banY, banW, banH, 5f * s);

        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.06f + 0.04f * pulse);
        sr.circle(coreX, coreY, 58f * s, 28);
        sr.setColor(RED_ALERT.r, RED_ALERT.g, RED_ALERT.b, 0.07f + 0.04f * pulse);
        sr.circle(ingX, ingY, 30f * s, 20);
        if (currentStep >= 2) {
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.07f + 0.04f * pulse);
            sr.circle(fwX, fwY, 64f * s, 32);
        }
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.28f);
        sr.rect(fx, fy, fw, fh);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.06f);
        for (int i = 1; i < 6; i++) sr.line(fx + (fw / 6f) * i, fy, fx + (fw / 6f) * i, fy + fh);
        for (int j = 1; j < 5; j++) sr.line(fx, fy + (fh / 5f) * j, fx + fw, fy + (fh / 5f) * j);

        sr.setColor(ORANGE_ROUTE.r, ORANGE_ROUTE.g, ORANGE_ROUTE.b, 0.78f);
        drawChamferRect(banX, banY, banW, banH, 5f * s);

        Gdx.gl.glLineWidth(2.6f);
        sr.setColor(ORANGE_ROUTE.r, ORANGE_ROUTE.g, ORANGE_ROUTE.b, 0.85f + 0.15f * pulse);
        drawEdge(coreX + 40f * s, coreY, gLeft, gMid, true);
        drawEdge(gLeft, gMid, gLeft, gTop, true);
        drawEdge(gLeft, gTop, gRight, gTop, true);
        drawEdge(gRight, gTop, gRight, gMid, true);
        drawEdge(gRight, gMid, ingX - 22f * s, ingY, true);

        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.65f);
        drawEdge(gLeft, gMid, gLeft, gBot, true);
        drawEdge(gLeft, gBot, gRight, gBot, true);
        drawEdge(gRight, gBot, gRight, gMid, true);
        Gdx.gl.glLineWidth(1f);

        sr.setColor(CYAN_BRIGHT);
        drawOutlineDiamond(coreX, coreY, 40f * s);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.35f);
        drawOutlineDiamond(coreX, coreY, 48f * s);
        sr.setColor(WHITE_PURE);
        sr.rect(coreX - 8f * s, coreY - 8f * s, 16f * s, 16f * s);

        float[][] verts = {
            { gLeft, gTop }, { gRight, gTop },
            { gLeft, gMid }, { gRight, gMid },
            { gLeft, gBot }, { gRight, gBot }
        };
        for (float[] v : verts) {
            sr.setColor(CYAN_BRIGHT);
            drawOutlineDiamond(v[0], v[1], 18f * s);
        }

        sr.setColor(RED_ALERT);
        sr.rect(ingX - 20f * s, ingY - 20f * s, 40f * s, 40f * s);

        if (currentStep >= 2) {
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.35f);
            sr.circle(fwX, fwY, 64f * s, 32);
        }
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (float[] v : verts) {
            sr.setColor(CYAN_BRIGHT);
            sr.circle(v[0], v[1], 3.2f * s, 12);
        }

        if (currentStep >= 1) {
            sr.setColor(currentStep == 1 ? EMERALD_OK : CYAN_BRIGHT);
            sr.circle(fwX, fwY, (13f + towerPulse * 3f) * s, 6);
            sr.setColor(WHITE_PURE);
            sr.circle(fwX, fwY, 4.5f * s, 6);
        }

        for (float offset : PACKET_OFFSETS) {
            float t = (simProgress + offset) % 1f;
            Vector2 atk = getAttackerPos(t, coreX + 32f * s, coreY, gLeft, gRight, gTop, gMid, ingX - 18f * s, ingY);
            if (currentStep >= 1 && towerPulse > 0.2f && t > 0.30f && t < 0.70f) {
                sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.72f * towerPulse);
                sr.rectLine(fwX, fwY, atk.x, atk.y, 2.2f * s);
            }
            drawMalwareEnemy(atk.x, atk.y, s, offset * 10f);
        }
        sr.end();
    }

    private void drawMalwareEnemy(float x, float y, float s, float phase) {
        float wiggle = MathUtils.sin(elapsed * 9f + phase) * 1.4f * s;

        sr.setColor(ORANGE_ROUTE.r, ORANGE_ROUTE.g, ORANGE_ROUTE.b, 0.22f);
        sr.circle(x, y, 16f * s, 16);
        for (int i = 0; i < 3; i++) {
            float angle = elapsed * 3.2f + phase + i * MathUtils.PI2 / 3f;
            float orbit = (12f + 2f * MathUtils.sin(elapsed * 4f + i)) * s;
            sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.65f - i * 0.14f);
            sr.circle(x + MathUtils.cos(angle) * orbit, y + MathUtils.sin(angle) * orbit, 1.8f * s, 8);
        }

        sr.setColor(ORANGE_ROUTE);
        float[][] leftLegs = {
            { -6f,  4f, -15f,  9f },
            { -7f,  1f, -16f,  2f },
            { -7f, -2f, -15f, -5f },
            { -5f, -5f, -12f, -10f }
        };
        for (int i = 0; i < leftLegs.length; i++) {
            float[] l = leftLegs[i];
            float dy = (i % 2 == 0) ? wiggle : -wiggle;
            sr.rectLine(x + l[0] * s, y + l[1] * s, x + l[2] * s, y + l[3] * s + dy, 1.8f * s);
            sr.rectLine(x - l[0] * s, y + l[1] * s, x - l[2] * s, y + l[3] * s - dy, 1.8f * s);
        }

        sr.setColor(RED_ALERT);
        sr.ellipse(x - 8.5f * s, y - 6.8f * s, 17f * s, 13.6f * s, 16);
        sr.setColor(RED_SHELL);
        sr.ellipse(x - 6.2f * s, y - 4.8f * s, 12.4f * s, 9.6f * s, 16);

        sr.setColor(AMBER_WARN);
        sr.triangle(x - 4.6f * s, y + 2.4f * s, x - 1.2f * s, y + 0.6f * s, x - 4.2f * s, y - 0.6f * s);
        sr.triangle(x + 4.6f * s, y + 2.4f * s, x + 1.2f * s, y + 0.6f * s, x + 4.2f * s, y - 0.6f * s);

        sr.setColor(ORANGE_ROUTE);
        sr.rect(x - 2.6f * s, y - 3.0f * s, 5.2f * s, 1.2f * s);

        float bw = 24f * s;
        float bh = 2.6f * s;
        sr.setColor(0.18f, 0.05f, 0.05f, 0.90f);
        sr.rect(x - bw / 2f, y - 12f * s, bw, bh);
        sr.setColor(ORANGE_ROUTE);
        sr.rect(x - bw / 2f, y - 12f * s, bw * (threatIntegrity / 100f), bh);
    }

    private void drawFramedCircuitLabels(float fx, float fy, float fw, float fh, float s) {
        float coreX  = fx + fw * 0.13f;
        float coreY  = fy + fh * 0.48f;
        float gLeft  = fx + fw * 0.34f;
        float gRight = fx + fw * 0.60f;
        float gTop   = fy + fh * 0.72f;
        float gMid   = fy + fh * 0.48f;
        float ingX   = fx + fw * 0.87f;
        float ingY   = fy + fh * 0.48f;

        fontMicro.setColor(AMBER_WARN);
        drawCentered(fontMicro, simStatus, (gLeft + gRight) / 2f, fy + fh - 22f * s);

        fontCode.setColor(CYAN_BRIGHT);
        drawCentered(fontCode, "SERVER CORE", coreX, coreY - 52f * s);
        fontCode.setColor(RED_ALERT);
        drawCentered(fontCode, "MALWARE", ingX, ingY - 26f * s);
        drawCentered(fontCode, "INGRESS", ingX, ingY - 36f * s);

        fontCode.setColor(AMBER_WARN);
        for (float offset : PACKET_OFFSETS) {
            float t = (simProgress + offset) % 1f;
            Vector2 atk = getAttackerPos(t, coreX + 32f * s, coreY, gLeft, gRight, gTop, gMid, ingX - 18f * s, ingY);
            drawCentered(fontCode, "MALWARE", atk.x, atk.y + 22f * s);
        }

        if (currentStep >= 1) {
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, currentStep == 1 ? "PLACEMENT VALID" : "ATTACK RANGE", (gLeft + gRight) / 2f, gMid - 20f * s);
        }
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
        int segs = Math.max(4, (int) (dist / 12f));
        for (int i = 0; i < segs; i += 2) {
            float t1 = i / (float) segs;
            float t2 = Math.min(1f, (i + 1) / (float) segs);
            sr.line(MathUtils.lerp(x1, x2, t1), MathUtils.lerp(y1, y2, t1),
                    MathUtils.lerp(x1, x2, t2), MathUtils.lerp(y1, y2, t2));
        }
    }

    private void goBackToMenu() {
        game.setScreen(new MenuScreen(game));
        dispose();
    }

    private void drawAtmosphericBackdrop(float w, float h, float s) {
        sr.begin(ShapeRenderer.ShapeType.Filled);
        int bands = 40;
        for (int i = 0; i < bands; i++) {
            float t = i / (float) (bands - 1);
            sr.setColor(
                    MathUtils.lerp(0.014f, 0.032f, t),
                    MathUtils.lerp(0.040f, 0.105f, t),
                    MathUtils.lerp(0.080f, 0.180f, t),
                    1f);
            float x = w * i / bands;
            sr.rect(x, 0f, w / bands + 1f, h);
        }

        drawBackdropGlow(w * 0.78f, h * 0.62f + MathUtils.sin(elapsed * 0.20f) * 12f * s,
                340f * s, CYAN_BRIGHT, 0.18f);
        drawBackdropGlow(w * 0.18f + MathUtils.cos(elapsed * 0.17f) * 12f * s,
                h * 0.40f, 250f * s, PURPLE_NODE, 0.10f);
        drawBackdropGlow(w * 0.56f, h * 0.10f, 260f * s, ORANGE_ROUTE, 0.065f);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        float traceAlpha = 0.12f + 0.025f * MathUtils.sin(elapsed * 1.5f);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, traceAlpha);
        drawBackdropTrace(w * 0.015f, h * 0.30f, 46f * s, 0.11f * h, 0.06f * w);
        drawBackdropTrace(w * 0.985f, h * 0.76f, -44f * s, -0.12f * h, -0.06f * w);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, traceAlpha * 0.72f);
        drawBackdropTrace(w * 0.90f, h * 0.06f, 34f * s, 0.09f * h, 0.055f * w);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
        float pulse = 3f * s + MathUtils.sin(elapsed * 2f) * 1.2f * s;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.30f);
        sr.circle(w * 0.015f + 46f * s, h * 0.30f, pulse, 12);
        sr.circle(w * 0.985f - 44f * s, h * 0.76f - 0.12f * h, pulse, 12);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.26f);
        sr.circle(w * 0.90f + 34f * s, h * 0.06f + 0.09f * h, pulse, 12);
        sr.end();
    }

    private void drawBackdropGlow(float x, float y, float radius, Color color, float intensity) {
        for (int i = 9; i >= 1; i--) {
            float t = i / 9f;
            sr.setColor(color.r, color.g, color.b, intensity * (1.02f - t) * 0.40f);
            sr.circle(x, y, radius * t, 28);
        }
    }

    private void drawBackdropTrace(float x, float y, float elbow, float rise, float run) {
        sr.line(x, y, x + elbow, y);
        sr.line(x + elbow, y, x + elbow, y + rise);
        sr.line(x + elbow, y + rise, x + elbow + run, y + rise);
        sr.line(x + elbow + run, y + rise, x + elbow + run, y + rise + 18f);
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
        if (pingTexture != null) pingTexture.dispose();
    }
}
