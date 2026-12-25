package io.github.Fanatic_Four_PacketGuard.screens;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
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
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.Fanatic_Four_PacketGuard.components.CyberSecurityData;
import io.github.Fanatic_Four_PacketGuard.components.CyberSecurityData.Topic;
import io.github.Fanatic_Four_PacketGuard.components.CyberSecurityData.VisualType;

public class LessonNotebookScreen implements Screen {
    private final Game game;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer sr;
    private GlyphLayout layout;

    private BitmapFont fontHeader, fontTitle, fontSubTitle, fontBody, fontSmall, fontCode, fontTab;
    private Texture logoTexture;
    private Texture pingTexture;

    private static final String LOGO_PATH = "PacketGuardAssets/Logo & Assets/PacketGuard Logo.png";
    private static final String PING_PATH = "PacketGuardAssets/Logo & Assets/Ping the PacketBot.png";
    private static final String FONT_TITLE_PATH = "PacketGuardAssets/PacketGuard Fonts/AGENCYR.TTF";
    private static final String FONT_UI_PATH = "PacketGuardAssets/PacketGuard Fonts/BAHNSCHRIFT.TTF";
    private boolean hasTitleTtf;
    private boolean hasUiTtf;

    private final List<Topic> allTopics;
    private final List<Topic> filteredTopics = new ArrayList<>();
    private int selectedTopicIdx = 0;
    private int activeMode = 0;

    private String searchQuery = "";
    private boolean searchFocused = false;

    private float elapsed = 0f;
    private float simProgress = 0f;
    private boolean simPlaying = true;
    private float contentTransition = 0f;
    private float contentScroll = 0f;
    private float targetContentScroll = 0f;
    private float sidebarScroll = 0f;
    private final Vector2 mousePos = new Vector2();

    private final Rectangle closeBtn = new Rectangle();
    private final Rectangle searchBox = new Rectangle();
    private final Rectangle playBtn = new Rectangle();
    private final Rectangle resetBtn = new Rectangle();
    private final Rectangle prevBtn = new Rectangle();
    private final Rectangle nextBtn = new Rectangle();
    private final Rectangle[] modeTabs = new Rectangle[4];
    private final List<Rectangle> topicRects = new ArrayList<>();

    private static final Color BG_DEEP      = new Color(0.015f, 0.036f, 0.068f, 1f);
    private static final Color BG_SIDEBAR   = new Color(0.019f, 0.052f, 0.088f, 0.98f);
    private static final Color PANEL_DARK   = new Color(0.030f, 0.078f, 0.122f, 0.94f);
    private static final Color PANEL_ALT    = new Color(0.022f, 0.060f, 0.100f, 0.96f);
    private static final Color PANEL_HOVER  = new Color(0.10f, 0.34f, 0.46f, 0.95f);
    private static final Color CALLOUT_BG   = new Color(0.052f, 0.058f, 0.028f, 0.96f);
    private static final Color CYAN_BRIGHT  = new Color(0.24f, 0.88f, 1f, 1f);
    private static final Color CYAN_DIM     = new Color(0.14f, 0.44f, 0.58f, 0.78f);
    private static final Color EMERALD_OK   = new Color(0.16f, 0.92f, 0.64f, 1f);
    private static final Color AMBER_WARN   = new Color(1.00f, 0.78f, 0.18f, 1f);
    private static final Color ORANGE_ROUTE = new Color(1.00f, 0.46f, 0.20f, 1f);
    private static final Color RED_ALERT    = new Color(0.96f, 0.28f, 0.34f, 1f);
    private static final Color RED_SHELL    = new Color(0.62f, 0.10f, 0.18f, 1f);
    private static final Color PURPLE_MITM  = new Color(0.68f, 0.32f, 0.92f, 1f);
    private static final Color WHITE_PURE   = new Color(0.95f, 0.98f, 1f, 1f);
    private static final Color TEXT_MUTED   = new Color(0.68f, 0.81f, 0.89f, 1f);
    private static final Color TEXT_DIM     = new Color(0.45f, 0.58f, 0.68f, 1f);

    private static final String[] MODE_CODES = { "10+", "CS", "EDU", "ST" };
    private static final String[] MODE_LABELS = {
        "YOUNG LEARNER", "CS / IT STUDENT", "TEACHER", "STRATEGY PLAYER"
    };
    private static final String[] MODE_SUBS = {
        "Visual explanations", "Theory & implementation", "Live demonstration", "Tactical application"
    };
    private static final float[] VISUAL_PACKET_OFFSETS = { 0f, 0.22f, 0.40f, 0.60f };

    private static final String[] LENS_LEFT_HEADERS = {
        "REMEMBER THIS", "COMPLEXITY / PERFORMANCE", "LEARNING OUTCOME", "BEST USE"
    };
    private static final String[] LENS_RIGHT_HEADERS = {
        "EVERYDAY CONNECTION", "REAL-WORLD CONNECTION", "DISCUSSION PROMPT", "COUNTERPLAY"
    };
    private static final String[] LENS_BANNER_HEADERS = {
        "MINI MISSION", "LAB EXERCISE", "CLASSROOM ACTIVITY", "MISSION CHALLENGE"
    };
    private static final String[][] LENS_COL_HEADERS = {
        { "SEE IT", "DEFEND IT", "TRY IT" },
        { "HOW IT WORKS", "HOW TO DEFEND", "APPLY IN THE GAME" },
        { "EXPLAIN", "ASK", "DEMONSTRATE" },
        { "READ THE BOARD", "COUNTER THE THREAT", "DEPLOY & VERIFY" }
    };

    public LessonNotebookScreen(Game game) {
        this.game = game;
        this.allTopics = CyberSecurityData.getTopics();
        this.filteredTopics.addAll(allTopics);
        for (int i = 0; i < 4; i++) {
            modeTabs[i] = new Rectangle();
        }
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
        hasUiTtf = Gdx.files.internal(FONT_UI_PATH).exists();
        if (hasTitleTtf) {
            FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_TITLE_PATH));
            fontHeader = makeCrispTtf(titleGen, 30, WHITE_PURE);
            fontTitle = makeCrispTtf(titleGen, 30, WHITE_PURE);
            fontSubTitle = makeCrispTtf(titleGen, 30, WHITE_PURE);
            titleGen.dispose();
        } else {
            fontHeader = makeFont(WHITE_PURE);
            fontTitle = makeFont(WHITE_PURE);
            fontSubTitle = makeFont(WHITE_PURE);
        }
        if (hasUiTtf) {
            FreeTypeFontGenerator uiGen = new FreeTypeFontGenerator(Gdx.files.internal(FONT_UI_PATH));
            fontTab = makeCrispTtf(uiGen, 30, WHITE_PURE);
            fontBody = makeCrispTtf(uiGen, 30, TEXT_MUTED);
            fontSmall = makeCrispTtf(uiGen, 30, WHITE_PURE);
            fontCode = makeCrispTtf(uiGen, 30, CYAN_BRIGHT);
            uiGen.dispose();
        } else {
            fontTab = makeFont(WHITE_PURE);
            fontBody = makeFont(TEXT_MUTED);
            fontSmall = makeFont(WHITE_PURE);
            fontCode = makeFont(CYAN_BRIGHT);
        }

        if (Gdx.files.internal(LOGO_PATH).exists()) {
            logoTexture = new Texture(Gdx.files.internal(LOGO_PATH), true);
            logoTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        }
        if (Gdx.files.internal(PING_PATH).exists()) {
            pingTexture = new Texture(Gdx.files.internal(PING_PATH), true);
            pingTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        }

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                float w = Gdx.graphics.getWidth();
                if (mousePos.x < w * 0.22f) {
                    sidebarScroll = MathUtils.clamp(sidebarScroll + amountY * 34f, 0f, 520f);
                } else {
                    targetContentScroll = MathUtils.clamp(targetContentScroll + amountY * 54f, 0f, 780f);
                }
                return true;
            }

            @Override
            public boolean keyTyped(char character) {
                if (!searchFocused) return false;
                if (character == '\b') {
                    if (!searchQuery.isEmpty()) {
                        searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                        rebuildFilter();
                    }
                    return true;
                }
                if (character >= 32 && character < 127 && searchQuery.length() < 26) {
                    searchQuery += character;
                    rebuildFilter();
                    return true;
                }
                return false;
            }
        });
    }

    private BitmapFont makeFont(Color color) {
        BitmapFont f = new BitmapFont();
        f.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        f.setColor(color);
        f.setUseIntegerPositions(false);
        return f;
    }

    private BitmapFont makeCrispTtf(FreeTypeFontGenerator generator, int size, Color color) {
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = size;
        parameter.color = color;
        parameter.genMipMaps = true;
        parameter.minFilter = TextureFilter.MipMapLinearLinear;
        parameter.magFilter = TextureFilter.Linear;
        parameter.hinting = FreeTypeFontGenerator.Hinting.Full;
        BitmapFont font = generator.generateFont(parameter);
        font.setUseIntegerPositions(false);
        return font;
    }

    private void rebuildFilter() {
        filteredTopics.clear();
        String q = searchQuery.trim().toLowerCase();
        for (Topic t : allTopics) {
            if (q.isEmpty() || t.title.toLowerCase().contains(q) || t.kicker.toLowerCase().contains(q)) {
                filteredTopics.add(t);
            }
        }
        selectedTopicIdx = 0;
        contentScroll = 0f;
        targetContentScroll = 0f;
        sidebarScroll = 0f;
        contentTransition = 0f;
    }

    private String getLensLeftBody(Topic topic) {
        if (activeMode == 0) {
            return "You do not need to memorize symbols. " + topic.studentHeadline;
        }
        if (activeMode == 1) {
            return topic.conceptHeadline + "  |  " + topic.visualFormula;
        }
        if (activeMode == 2) {
            return topic.teacherHeadline;
        }
        return topic.strategyHeadline;
    }

    private String getLensRightBody(Topic topic) {
        if (activeMode == 0 || activeMode == 1) {
            return topic.conceptDesc;
        }
        if (activeMode == 2) {
            return topic.teacherDesc;
        }
        return topic.strategyDesc;
    }

    private String getLensBannerBody(Topic topic) {
        if (activeMode == 0) {
            return topic.calloutStudent;
        }
        if (activeMode == 1) {
            return topic.calloutConcept;
        }
        if (activeMode == 2) {
            return topic.calloutTeacher;
        }
        return topic.calloutStrategy;
    }

    private String[][] getLensColumns(Topic topic) {
        if (activeMode == 0) {
            return new String[][] {
                {
                    "Find the colored path or highlighted node.",
                    "Watch one decision happen.",
                    "Pause if the board moves too quickly."
                },
                topic.step2Bullets,
                topic.step3Bullets
            };
        }
        if (activeMode == 1) {
            return new String[][] {
                topic.step1Bullets,
                topic.step2Bullets,
                topic.step3Bullets
            };
        }
        if (activeMode == 2) {
            return new String[][] {
                topic.step1Bullets,
                {
                    "What should happen next, and why?",
                    "Which value or visual clue supports that answer?",
                    "How would the result change under a different algorithm?"
                },
                {
                    "Open Freeplay and reproduce the starting condition.",
                    "Pause before the decision and let learners vote.",
                    "Reveal the next frame and discuss the result."
                }
            };
        }
        return new String[][] {
            {
                "Identify the active route and Priority 1 threat.",
                "Check remaining bandwidth and Core integrity.",
                "Find the junction affecting the most packets."
            },
            topic.step2Bullets,
            topic.step3Bullets
        };
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        contentScroll = MathUtils.lerp(contentScroll, targetContentScroll, Math.min(1f, delta * 12f));
        if (simPlaying) {
            simProgress = (simProgress + delta * 0.26f) % 1f;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            goBack();
            return;
        }

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        if (w <= 0 || h <= 0) return;

        float s = MathUtils.clamp(Math.min(w / 1280f, h / 720f), 0.55f, 1.35f);
        float pulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 3.8f);
        float slowPulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 1.9f);
        contentTransition = Math.min(1f, contentTransition + delta * 3.4f);
        float contentOffset = (1f - contentTransition) * 14f * s;

        fontHeader.getData().setScale((hasTitleTtf ? 0.5f : 1f) * 1.15f * s);
        fontTitle.getData().setScale((hasTitleTtf ? 0.5f : 1f) * 2.15f * s);
        fontTab.getData().setScale((hasUiTtf ? 0.5f : 1f) * 0.72f * s);
        fontSubTitle.getData().setScale((hasTitleTtf ? 0.5f : 1f) * 0.95f * s);
        fontBody.getData().setScale((hasUiTtf ? 0.5f : 1f) * 0.76f * s);
        fontSmall.getData().setScale((hasUiTtf ? 0.5f : 1f) * 0.69f * s);
        fontCode.getData().setScale((hasUiTtf ? 0.5f : 1f) * 0.62f * s);

        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);

        ScreenUtils.clear(BG_DEEP);
        camera.update();
        sr.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        drawAtmosphericBackdrop(w, h, s);

        float topBarH = 44f * s;
        float tabBarH = 54f * s;
        float sideW   = Math.min(254f * s, w * 0.21f);
        float contentX = sideW + 24f * s + contentOffset;
        float contentW = w - sideW - 48f * s - contentOffset;
        float topY = h - topBarH - tabBarH;

        Topic topic = filteredTopics.isEmpty() ? allTopics.get(0) : filteredTopics.get(selectedTopicIdx);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        float scanY = h - ((elapsed * 72f * s) % (h + 80f)) + 40f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.028f);
        sr.rect(sideW, scanY - 20f * s, w - sideW, 40f * s);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.032f);
        float gs = 42f * s;
        for (float x = sideW; x <= w; x += gs) sr.line(x, 0, x, h);
        for (float y = 0; y <= h; y += gs) sr.line(sideW, y, w, y);
        sr.end();

        float introTopY = topY - 12f * s + contentScroll;
        float lensRowH = 74f * s;
        float lensRowY = introTopY - 80f * s - lensRowH;
        float bannerH = 52f * s;
        float bannerY = lensRowY - 10f * s - bannerH;
        float flowRowH = 28f * s;
        float flowRowY = bannerY - 8f * s - flowRowH;
        float visualHeaderH = 34f * s;
        float visualFooterH = 28f * s;
        float visualH = Math.min(282f * s, h * 0.40f);
        float visualHeaderY = flowRowY - 8f * s - visualHeaderH;
        float visualY = visualHeaderY - visualH;
        float curY = visualY - 10f * s;
        float detailListH = 64f * s;
        float detailListY = curY - 10f * s - detailListH;
        float implementationH = 34f * s;
        float implementationY = detailListY - 8f * s - implementationH;
        float detailCardsH = 82f * s;
        float detailCardsY = implementationY - 10f * s - detailCardsH;
        float halfGap = 12f * s;
        float halfW = (contentW - halfGap) / 2f;
        float deepCardY = detailCardsY - 14f * s;
        float deepHeaderH = 68f * s;
        float keysH = 186f * s;
        float keysY = deepCardY - deepHeaderH - keysH - 12f * s;
        float deepCardH = (deepCardY - keysY) + 14f * s;
        float simBarH = 34f * s;
        float simBarY = keysY - 26f * s - simBarH;
        float tipBarH = 32f * s;
        float tipBarY = simBarY - 8f * s - tipBarH;
        float navBarH = 42f * s;
        float navBarY = tipBarY - 14f * s - navBarH;

        float colGap = 14f * s;
        float colW = (contentW - 32f * s - 2f * colGap) / 3f;
        float colStartX = contentX + 16f * s;

        float indexCardH = 66f * s;
        float indexCardY = 14f * s;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(PANEL_ALT);
        drawChamferFill(contentX, visualY, contentW, visualH + visualHeaderH, 7f * s);
        sr.setColor(0.012f, 0.032f, 0.054f, 0.98f);
        sr.rect(contentX + 2f * s, visualY + visualFooterH, contentW - 4f * s, visualH - visualFooterH - 2f * s);
        sr.setColor(PANEL_DARK);
        sr.rect(contentX + 2f * s, visualHeaderY, contentW - 4f * s, visualHeaderH);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.84f);
        sr.rect(contentX, visualHeaderY, 3f * s, visualHeaderH);
        sr.setColor(0.014f, 0.042f, 0.068f, 0.98f);
        sr.rect(contentX + 2f * s, visualY, contentW - 4f * s, visualFooterH);

        playBtn.set(contentX + contentW - 136f * s, visualHeaderY + 6f * s, 66f * s, 22f * s);
        resetBtn.set(contentX + contentW - 64f * s, visualHeaderY + 6f * s, 56f * s, 22f * s);
        sr.setColor(playBtn.contains(mousePos.x, mousePos.y) ? PANEL_HOVER : new Color(0.03f, 0.12f, 0.18f, 0.96f));
        drawChamferFill(playBtn.x, playBtn.y, playBtn.width, playBtn.height, 4f * s);
        sr.setColor(resetBtn.contains(mousePos.x, mousePos.y) ? PANEL_HOVER : new Color(0.03f, 0.12f, 0.18f, 0.96f));
        drawChamferFill(resetBtn.x, resetBtn.y, resetBtn.width, resetBtn.height, 4f * s);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_DIM);
        drawChamferRect(contentX, visualY, contentW, visualH + visualHeaderH, 7f * s);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.44f);
        drawChamferRect(playBtn.x, playBtn.y, playBtn.width, playBtn.height, 4f * s);
        sr.setColor(TEXT_DIM);
        drawChamferRect(resetBtn.x, resetBtn.y, resetBtn.width, resetBtn.height, 4f * s);
        sr.end();

        drawTopicVisualization(topic, contentX + 4f * s, visualY + visualFooterH + 2f * s,
                contentW - 8f * s, visualH - visualFooterH - 4f * s, s, pulse);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.20f);
        sr.rect(contentX + 8f * s, flowRowY + 13f * s, contentW - 16f * s, 1f * s);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.68f);
        sr.circle(contentX + 8f * s + (contentW - 16f * s) * simProgress, flowRowY + 13.5f * s, 2.5f * s, 10);
        for (int i = 0; i < topic.step1Bullets.length; i++) {
            float bulletY = detailListY + detailListH - 14f * s - i * 18f * s;
            sr.setColor(i == 0 ? CYAN_BRIGHT : (i == 1 ? AMBER_WARN : EMERALD_OK));
            sr.rect(contentX + 4f * s, bulletY - 3f * s, 4f * s, 4f * s);
        }
        sr.setColor(PANEL_DARK);
        drawChamferFill(contentX, implementationY, contentW, implementationH, 5f * s);
        float detailGap = 10f * s;
        float detailCardW = (contentW - 2f * detailGap) / 3f;
        for (int i = 0; i < 3; i++) {
            float detailX = contentX + i * (detailCardW + detailGap);
            sr.setColor(PANEL_DARK);
            drawChamferFill(detailX, detailCardsY, detailCardW, detailCardsH, 5f * s);
        }
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_DIM);
        drawChamferRect(contentX, implementationY, contentW, implementationH, 5f * s);
        for (int i = 0; i < 3; i++) {
            float detailX = contentX + i * (detailCardW + detailGap);
            sr.setColor(i == 2 ? AMBER_WARN : CYAN_DIM);
            drawChamferRect(detailX, detailCardsY, detailCardW, detailCardsH, 5f * s);
        }
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(PANEL_DARK);
        drawChamferFill(contentX, lensRowY, halfW, lensRowH, 7f * s);
        drawChamferFill(contentX + halfW + halfGap, lensRowY, halfW, lensRowH, 7f * s);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.80f);
        sr.rect(contentX, lensRowY, 3f * s, lensRowH);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.80f);
        sr.rect(contentX + halfW + halfGap, lensRowY, 3f * s, lensRowH);

        sr.setColor(CALLOUT_BG);
        drawChamferFill(contentX, bannerY, contentW, bannerH, 6f * s);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.85f);
        sr.rect(contentX, bannerY, 3.5f * s, bannerH);

        sr.setColor(PANEL_ALT);
        drawChamferFill(contentX, deepCardY - deepCardH, contentW, deepCardH, 8f * s);

        String[][] colBullets = getLensColumns(topic);
        for (int i = 0; i < 3; i++) {
            float cx = colStartX + i * (colW + colGap);
            Color dc = i == 0 ? CYAN_BRIGHT : (i == 1 ? ORANGE_ROUTE : EMERALD_OK);
            sr.setColor(PANEL_DARK);
            drawChamferFill(cx, keysY, colW, keysH, 6f * s);
            sr.setColor(dc.r, dc.g, dc.b, 0.18f + 0.10f * pulse);
            drawDiamondFilled(cx + 18f * s, keysY + keysH - 20f * s, 11f * s);
            for (int b = 0; b < 3; b++) {
                float by = keysY + keysH - 82f * s - b * 44f * s;
                sr.setColor(0.012f, 0.038f, 0.064f, 0.96f);
                sr.rect(cx + 10f * s, by, colW - 20f * s, 34f * s);
                sr.setColor(dc.r, dc.g, dc.b, 0.82f);
                sr.rect(cx + 10f * s, by, 2.5f * s, 34f * s);
            }
        }

        sr.setColor(0.020f, 0.062f, 0.098f, 0.95f);
        sr.rect(contentX, simBarY, contentW, simBarH);
        sr.setColor(AMBER_WARN);
        sr.rect(contentX, simBarY, 3.5f * s, simBarH);

        sr.setColor(0.018f, 0.048f, 0.078f, 0.95f);
        sr.rect(contentX, tipBarY, contentW, tipBarH);
        sr.setColor(EMERALD_OK);
        sr.rect(contentX, tipBarY, 3.5f * s, tipBarH);

        prevBtn.set(contentX, navBarY + 6f * s, 112f * s, 30f * s);
        nextBtn.set(contentX + contentW - 112f * s, navBarY + 6f * s, 112f * s, 30f * s);
        sr.setColor(prevBtn.contains(mousePos.x, mousePos.y) ? new Color(0.08f, 0.24f, 0.36f, 0.95f) : PANEL_DARK);
        drawChamferFill(prevBtn.x, prevBtn.y, prevBtn.width, prevBtn.height, 4f * s);
        sr.setColor(nextBtn.contains(mousePos.x, mousePos.y) ? new Color(0.08f, 0.28f, 0.40f, 0.95f) : PANEL_DARK);
        drawChamferFill(nextBtn.x, nextBtn.y, nextBtn.width, nextBtn.height, 4f * s);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_DIM);
        drawChamferRect(contentX, lensRowY, halfW, lensRowH, 7f * s);
        drawChamferRect(contentX + halfW + halfGap, lensRowY, halfW, lensRowH, 7f * s);
        drawChamferRect(contentX, deepCardY - deepCardH, contentW, deepCardH, 8f * s);
        drawHudBrackets(contentX, deepCardY - deepCardH, contentW, deepCardH, 10f * s, CYAN_BRIGHT);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.72f);
        drawChamferRect(contentX, bannerY, contentW, bannerH, 6f * s);

        for (int i = 0; i < 3; i++) {
            float cx = colStartX + i * (colW + colGap);
            Color dc = i == 0 ? CYAN_BRIGHT : (i == 1 ? ORANGE_ROUTE : EMERALD_OK);
            sr.setColor(CYAN_DIM);
            drawChamferRect(cx, keysY, colW, keysH, 6f * s);
            sr.setColor(dc);
            drawDiamondLine(cx + 18f * s, keysY + keysH - 20f * s, 11f * s);
        }
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.50f);
        sr.rect(contentX, simBarY, contentW, simBarH);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.45f);
        sr.rect(contentX, tipBarY, contentW, tipBarH);
        sr.setColor(CYAN_DIM);
        drawChamferRect(prevBtn.x, prevBtn.y, prevBtn.width, prevBtn.height, 4f * s);
        sr.setColor(CYAN_BRIGHT);
        drawChamferRect(nextBtn.x, nextBtn.y, nextBtn.width, nextBtn.height, 4f * s);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(BG_SIDEBAR);
        sr.rect(0, 0, sideW, topY);

        searchBox.set(14f * s, topY - 82f * s, sideW - 28f * s, 28f * s);
        sr.setColor(0.010f, 0.028f, 0.050f, 0.99f);
        drawChamferFill(searchBox.x, searchBox.y, searchBox.width, searchBox.height, 4f * s);

        topicRects.clear();
        float itemY = searchBox.y - 44f * s + sidebarScroll;
        float itemH = 38f * s;
        for (int i = 0; i < filteredTopics.size(); i++) {
            Rectangle r = new Rectangle(12f * s, itemY - i * (itemH + 2f * s), sideW - 24f * s, itemH);
            topicRects.add(r);
            if (r.y + r.height < indexCardY + indexCardH + 6f * s || r.y > searchBox.y - 4f * s) continue;
            boolean sel = (i == selectedTopicIdx);
            boolean hov = r.contains(mousePos.x, mousePos.y);
            if (sel) {
                sr.setColor(0.05f, 0.20f, 0.32f, 0.96f);
                drawChamferFill(r.x, r.y, r.width, r.height, 4f * s);
                sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.70f + 0.30f * pulse);
                sr.rect(r.x, r.y, 3.5f * s, r.height);
            } else if (hov) {
                sr.setColor(0.035f, 0.11f, 0.18f, 0.86f);
                sr.rect(r.x, r.y, r.width, r.height);
            }
        }

        sr.setColor(0.012f, 0.038f, 0.066f, 0.99f);
        drawChamferFill(12f * s, indexCardY, sideW - 24f * s, indexCardH, 5f * s);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.75f + 0.25f * slowPulse);
        sr.rect(12f * s, indexCardY + indexCardH - 2.5f * s, sideW - 24f * s, 2.5f * s);

        sr.setColor(0.010f, 0.026f, 0.046f, 0.99f);
        sr.rect(0, h - topBarH, w, topBarH);
        sr.setColor(0.014f, 0.038f, 0.066f, 0.99f);
        sr.rect(0, topY, w, tabBarH);

        float tabAreaX = sideW + 14f * s;
        float tabW = (w - tabAreaX - 16f * s) / 4f;
        for (int i = 0; i < 4; i++) {
            float tx = tabAreaX + i * tabW;
            float ty = topY + 7f * s;
            modeTabs[i].set(tx + 4f * s, ty, tabW - 8f * s, tabBarH - 14f * s);
            if (i == activeMode) {
                sr.setColor(0.055f, 0.22f, 0.34f, 0.96f);
                drawChamferFill(modeTabs[i].x, modeTabs[i].y, modeTabs[i].width, modeTabs[i].height, 5f * s);
                sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.90f);
                sr.rect(modeTabs[i].x, modeTabs[i].y, modeTabs[i].width, 2.5f * s);
            } else {
                sr.setColor(0.018f, 0.050f, 0.084f, 0.88f);
                drawChamferFill(modeTabs[i].x, modeTabs[i].y, modeTabs[i].width, modeTabs[i].height, 5f * s);
            }
        }

        closeBtn.set(w - 148f * s, h - topBarH / 2f - 13f * s, 130f * s, 26f * s);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_DIM);
        sr.line(sideW, 0, sideW, topY);
        sr.line(0, h - topBarH, w, h - topBarH);
        sr.line(0, topY, w, topY);
        sr.setColor(searchFocused ? CYAN_BRIGHT : CYAN_DIM);
        drawChamferRect(searchBox.x, searchBox.y, searchBox.width, searchBox.height, 4f * s);
        sr.setColor(CYAN_DIM);
        drawChamferRect(12f * s, indexCardY, sideW - 24f * s, indexCardH, 5f * s);
        sr.setColor(TEXT_DIM);
        sr.circle(w - 22f * s, 18f * s, 11f * s, 20);
        for (int i = 0; i < 4; i++) {
            Rectangle r = modeTabs[i];
            sr.setColor(i == activeMode ? CYAN_BRIGHT : new Color(0.14f, 0.28f, 0.38f, 0.65f));
            drawChamferRect(r.x, r.y, r.width, r.height, 5f * s);
            sr.circle(r.x + 19f * s, r.y + r.height / 2f, 11f * s, 18);
        }
        sr.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        Rectangle contentClip = new Rectangle(sideW, 0, w - sideW, topY);
        Rectangle sidebarClip = new Rectangle(0, indexCardY + indexCardH + 4f * s, sideW, (searchBox.y - 4f * s) - (indexCardY + indexCardH + 4f * s));
        Rectangle scissors = new Rectangle();

        batch.begin();

        batch.flush();
        ScissorStack.calculateScissors(camera, batch.getTransformMatrix(), contentClip, scissors);
        if (ScissorStack.pushScissors(scissors)) {
            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, topic.kicker.toUpperCase(), contentX + 2f * s, introTopY - 10f * s);
            fontTitle.getData().setScale((hasTitleTtf ? 0.5f : 1f) * 1.75f * s);
            fontTitle.setColor(WHITE_PURE);
            fontTitle.draw(batch, topic.title, contentX + 2f * s, introTopY - 34f * s);
            fontTitle.getData().setScale((hasTitleTtf ? 0.5f : 1f) * 2.15f * s);
            fontSmall.setColor(TEXT_MUTED);
            fontSmall.draw(batch, topic.subtitle, contentX + 2f * s, introTopY - 58f * s,
                    contentW - 4f * s, Align.left, true);

            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, topic.flowLeft, contentX + contentW * 0.15f, flowRowY + 17f * s);
            fontCode.setColor(TEXT_DIM);
            drawCentered(fontCode, "->", contentX + contentW * 0.33f, flowRowY + 17f * s);
            fontCode.setColor(AMBER_WARN);
            drawCentered(fontCode, topic.flowMid, contentX + contentW * 0.50f, flowRowY + 17f * s);
            fontCode.setColor(TEXT_DIM);
            drawCentered(fontCode, "->", contentX + contentW * 0.67f, flowRowY + 17f * s);
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, topic.flowRight, contentX + contentW * 0.85f, flowRowY + 17f * s);

            fontCode.setColor(TEXT_DIM);
            fontCode.draw(batch, "INTERACTIVE GAME VISUAL", contentX + 12f * s, visualHeaderY + 22f * s);
            fontSmall.setColor(WHITE_PURE);
            fontSmall.draw(batch, topic.visualTitle + " // LIVE LAB", contentX + 12f * s, visualHeaderY + 9f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, simPlaying ? "II PAUSE" : "PLAY", playBtn.x + playBtn.width / 2f, playBtn.y + 14f * s);
            drawCentered(fontCode, "REPLAY", resetBtn.x + resetBtn.width / 2f, resetBtn.y + 14f * s);

            drawVisualLabels(topic, contentX + 4f * s, visualY + visualFooterH + 2f * s,
                    contentW - 8f * s, visualH - visualFooterH - 4f * s, s);
            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, "ACTIVE PATH: 28 TILES", contentX + 12f * s, visualY + 17f * s);
            fontCode.setColor(AMBER_WARN);
            fontCode.draw(batch, "OPEN LIST: 18", contentX + contentW * 0.36f, visualY + 17f * s);
            fontCode.setColor(EMERALD_OK);
            fontCode.draw(batch, "EXPLORED: 42", contentX + contentW * 0.59f, visualY + 17f * s);
            fontCode.setColor(AMBER_WARN);
            drawRightAligned(fontCode, topic.visualFormula, contentX + contentW - 12f * s, visualY + 17f * s);

            for (int i = 0; i < topic.step1Bullets.length; i++) {
                fontSmall.setColor(TEXT_MUTED);
                fontSmall.draw(batch, topic.step1Bullets[i], contentX + 16f * s,
                        detailListY + detailListH - 10f * s - i * 18f * s);
            }

            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, "ENGINE IMPLEMENTATION", contentX + 10f * s, implementationY + 22f * s);
            fontCode.setColor(WHITE_PURE);
            String implementation = "01".equals(topic.id) ? "CircuitGraph<Vertex, WeightedEdge>" : topic.visualFormula;
            fontCode.draw(batch, implementation, contentX + 176f * s, implementationY + 22f * s);

            String[] detailTitles = { "COMPLEXITY / PERFORMANCE", "REAL-WORLD CONNECTION", "LAB EXERCISE" };
            String[] detailBodies = {
                topic.conceptHeadline,
                getLensRightBody(topic),
                topic.step3Bullets.length == 0 ? topic.simExample : topic.step3Bullets[0]
            };
            for (int i = 0; i < 3; i++) {
                float detailX = contentX + i * (detailCardW + detailGap);
                fontCode.setColor(i == 0 ? CYAN_BRIGHT : (i == 1 ? EMERALD_OK : AMBER_WARN));
                fontCode.draw(batch, detailTitles[i], detailX + 10f * s, detailCardsY + detailCardsH - 12f * s);
                fontSmall.setColor(TEXT_MUTED);
                fontSmall.draw(batch, detailBodies[i], detailX + 10f * s, detailCardsY + detailCardsH - 30f * s,
                        detailCardW - 20f * s, Align.left, true);
            }

            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, LENS_LEFT_HEADERS[activeMode], contentX + 14f * s, lensRowY + lensRowH - 12f * s);
            fontSmall.setColor(TEXT_MUTED);
            fontSmall.draw(batch, getLensLeftBody(topic), contentX + 14f * s, lensRowY + lensRowH - 30f * s, halfW - 28f * s, Align.left, true);

            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, LENS_RIGHT_HEADERS[activeMode], contentX + halfW + halfGap + 14f * s, lensRowY + lensRowH - 12f * s);
            fontSmall.setColor(TEXT_MUTED);
            fontSmall.draw(batch, getLensRightBody(topic), contentX + halfW + halfGap + 14f * s, lensRowY + lensRowH - 30f * s, halfW - 28f * s, Align.left, true);

            fontCode.setColor(AMBER_WARN);
            fontCode.draw(batch, LENS_BANNER_HEADERS[activeMode], contentX + 16f * s, bannerY + bannerH - 11f * s);
            fontSmall.setColor(TEXT_MUTED);
            fontSmall.draw(batch, getLensBannerBody(topic), contentX + 16f * s, bannerY + bannerH - 28f * s, contentW - 32f * s, Align.left, true);

            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, "TACTICAL DEEP DIVE", contentX + 16f * s, deepCardY - 14f * s);
            fontTitle.getData().setScale(1.25f * s);
            fontTitle.setColor(WHITE_PURE);
            fontTitle.draw(batch, "Learn it. Defend it. Apply it.", contentX + 16f * s, deepCardY - 34f * s);
            fontTitle.getData().setScale(2.15f * s);

            fontCode.setColor(TEXT_DIM);
            int displayIndex = filteredTopics.isEmpty() ? 1 : selectedTopicIdx + 1;
            String counter = String.format("FIELD GUIDE %02d / %02d", displayIndex, filteredTopics.isEmpty() ? allTopics.size() : filteredTopics.size());
            drawRightAligned(fontCode, counter, contentX + contentW - 16f * s, deepCardY - 16f * s);

            String[] colHeaders = LENS_COL_HEADERS[activeMode];
            for (int i = 0; i < 3; i++) {
                float cx = colStartX + i * (colW + colGap);
                fontCode.setColor(i == 0 ? CYAN_BRIGHT : (i == 1 ? ORANGE_ROUTE : EMERALD_OK));
                fontCode.draw(batch, colHeaders[i], cx + 10f * s, keysY + keysH - 46f * s);
                fontSmall.setColor(TEXT_MUTED);
                for (int b = 0; b < 3; b++) {
                    float by = keysY + keysH - 82f * s - b * 44f * s;
                    String text = b < colBullets[i].length ? colBullets[i][b] : "";
                    fontSmall.draw(batch, text, cx + 18f * s, by + 24f * s, colW - 34f * s, Align.left, true);
                }
            }

            fontCode.setColor(AMBER_WARN);
            fontCode.draw(batch, "SIMULATION EXAMPLE", contentX + 12f * s, simBarY + 21f * s);
            fontSmall.setColor(WHITE_PURE);
            fontSmall.draw(batch, topic.simExample, contentX + 150f * s, simBarY + 21f * s, contentW - 166f * s, Align.left, true);

            fontCode.setColor(EMERALD_OK);
            fontCode.draw(batch, "PACKETBOT NOTE", contentX + 12f * s, tipBarY + 20f * s);
            fontSmall.setColor(TEXT_MUTED);
            fontSmall.draw(batch, topic.readerTip, contentX + 128f * s, tipBarY + 20f * s, contentW - 142f * s, Align.left, true);

            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "<- PREVIOUS", prevBtn.x + prevBtn.width / 2f, prevBtn.y + 19f * s);
            drawCentered(fontCode, "NEXT ->", nextBtn.x + nextBtn.width / 2f, nextBtn.y + 19f * s);
            fontCode.setColor(TEXT_DIM);
            drawCentered(fontCode, "DOUBLY LINKED LIST NAVIGATION", contentX + contentW / 2f, navBarY + 25f * s);

            batch.flush();
            ScissorStack.popScissors();
        }

        fontCode.setColor(CYAN_BRIGHT);
        fontCode.draw(batch, "TRIE / HASHMAP INDEX", 14f * s, topY - 14f * s);
        fontSubTitle.setColor(WHITE_PURE);
        fontSubTitle.draw(batch, "LESSON NOTEBOOK", 14f * s, topY - 32f * s);
        fontSmall.setColor(searchQuery.isEmpty() ? TEXT_DIM : WHITE_PURE);
        boolean blink = ((int) (elapsed * 2.5f) % 2) == 0;
        String dispQuery = searchQuery.isEmpty() ? "Search a keyword..." : searchQuery + (searchFocused && blink ? "_" : "");
        fontSmall.draw(batch, dispQuery, searchBox.x + 10f * s, searchBox.y + 18f * s);

        batch.flush();
        ScissorStack.calculateScissors(camera, batch.getTransformMatrix(), sidebarClip, scissors);
        if (ScissorStack.pushScissors(scissors)) {
            for (int i = 0; i < filteredTopics.size(); i++) {
                Rectangle r = topicRects.get(i);
                Topic t = filteredTopics.get(i);
                fontCode.setColor(i == selectedTopicIdx ? CYAN_BRIGHT : TEXT_DIM);
                fontCode.draw(batch, String.format("%02d", i + 1), r.x + 10f * s, r.y + r.height - 9f * s);
                fontSmall.setColor(i == selectedTopicIdx ? WHITE_PURE : TEXT_MUTED);
                fontSmall.draw(batch, t.title, r.x + 30f * s, r.y + r.height - 8f * s);
                fontCode.setColor(TEXT_DIM);
                fontCode.draw(batch, t.kicker, r.x + 30f * s, r.y + 13f * s);
            }
            batch.flush();
            ScissorStack.popScissors();
        }

        fontCode.setColor(AMBER_WARN);
        fontCode.draw(batch, "INDEX STRUCTURE", 20f * s, indexCardY + indexCardH - 12f * s);
        fontCode.setColor(TEXT_MUTED);
        fontCode.draw(batch, "Trie  ->  O(L) lookup", 20f * s, indexCardY + 34f * s);
        fontCode.draw(batch, "HashMap  ->  O(1) access", 20f * s, indexCardY + 18f * s);
        if (pingTexture != null) {
            float mascotSize = 26f * s;
            batch.draw(pingTexture, sideW - 42f * s, indexCardY + 4f * s, mascotSize, mascotSize);
        }

        if (logoTexture != null) {
            float ls = 26f * s;
            batch.draw(logoTexture, 16f * s, h - topBarH / 2f - ls / 2f, ls, ls);
        }
        fontHeader.setColor(WHITE_PURE);
        fontHeader.draw(batch, "PACKETGUARD", 48f * s, h - 11f * s);
        fontCode.setColor(TEXT_MUTED);
        drawCentered(fontCode, "<- CLOSE NOTEBOOK", closeBtn.x + closeBtn.width / 2f, closeBtn.y + 17f * s);

        fontCode.setColor(CYAN_BRIGHT);
        fontCode.draw(batch, "CHOOSE YOUR LEARNING LENS", 14f * s, topY + tabBarH - 13f * s);
        fontCode.setColor(TEXT_DIM);
        fontCode.draw(batch, "Content adapts to your experience and goal.", 14f * s, topY + 18f * s);

        for (int i = 0; i < 4; i++) {
            Rectangle r = modeTabs[i];
            fontCode.setColor(i == activeMode ? CYAN_BRIGHT : TEXT_DIM);
            drawCentered(fontCode, MODE_CODES[i], r.x + 19f * s, r.y + r.height / 2f + 4f * s);
            fontTab.setColor(i == activeMode ? WHITE_PURE : TEXT_MUTED);
            fontTab.draw(batch, MODE_LABELS[i], r.x + 36f * s, r.y + r.height - 9f * s);
            fontCode.setColor(TEXT_DIM);
            fontCode.draw(batch, MODE_SUBS[i], r.x + 36f * s, r.y + 13f * s);
        }

        fontSmall.setColor(TEXT_MUTED);
        drawCentered(fontSmall, "?", w - 22f * s, 23f * s);

        batch.end();

        if (Gdx.input.justTouched()) {
            if (closeBtn.contains(mousePos.x, mousePos.y)) {
                goBack();
                return;
            }
            searchFocused = searchBox.contains(mousePos.x, mousePos.y);
            if (playBtn.contains(mousePos.x, mousePos.y)) {
                simPlaying = !simPlaying;
            } else if (resetBtn.contains(mousePos.x, mousePos.y)) {
                simProgress = 0f;
            } else if (prevBtn.contains(mousePos.x, mousePos.y) && !filteredTopics.isEmpty()) {
                selectedTopicIdx = (selectedTopicIdx - 1 + filteredTopics.size()) % filteredTopics.size();
                targetContentScroll = 0f;
                simProgress = 0f;
                contentTransition = 0f;
            } else if (nextBtn.contains(mousePos.x, mousePos.y) && !filteredTopics.isEmpty()) {
                selectedTopicIdx = (selectedTopicIdx + 1) % filteredTopics.size();
                targetContentScroll = 0f;
                simProgress = 0f;
                contentTransition = 0f;
            } else {
                for (int i = 0; i < 4; i++) {
                    if (modeTabs[i].contains(mousePos.x, mousePos.y) && activeMode != i) {
                        activeMode = i;
                        contentTransition = 0f;
                    }
                }
                for (int i = 0; i < topicRects.size(); i++) {
                    Rectangle r = topicRects.get(i);
                    if (r.y + r.height >= indexCardY + indexCardH + 6f * s && r.y <= searchBox.y - 4f * s && r.contains(mousePos.x, mousePos.y)) {
                        selectedTopicIdx = i;
                        targetContentScroll = 0f;
                        simProgress = 0f;
                        contentTransition = 0f;
                    }
                }
            }
        }
    }

    private void drawTopicVisualization(Topic topic, float x, float y, float w, float h, float s, float pulse) {
        VisualType type = topic.visualType;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.018f, 0.050f, 0.082f, 0.98f);
        sr.rect(x, y, w, h);
        float gridStep = 34f * s;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.075f);
        for (float gx = x + gridStep; gx < x + w; gx += gridStep) {
            sr.rect(gx, y, Math.max(0.7f, 0.8f * s), h);
        }
        for (float gy = y + gridStep; gy < y + h; gy += gridStep) {
            sr.rect(x, gy, w, Math.max(0.7f, 0.8f * s));
        }
        sr.end();

        drawTopicConnections(type, x, y, w, h, s, pulse);

        sr.begin(ShapeRenderer.ShapeType.Filled);

        float cy = y + h / 2f;

        if (type == VisualType.COMPLEXITY_CHART) {
            float[] heights = { 0.22f, 0.36f, 0.54f, 0.72f, 0.86f };
            float bw = Math.min(72f * s, (w - 140f * s) / 5f);
            float gap = (w - 80f * s - bw * 5f) / 4f;
            float baseX = x + 40f * s;
            float baseY = y + 32f * s;
            float maxH = h - 62f * s;
            for (int i = 0; i < 5; i++) {
                float bh = maxH * heights[i] * (0.85f + 0.15f * MathUtils.sin(elapsed * 2.2f + i * 0.4f));
                Color c = (i == 4) ? ORANGE_ROUTE : new Color(0.14f + i * 0.04f, 0.62f + i * 0.06f, 0.88f, 1f);
                sr.setColor(c);
                sr.rect(baseX + i * (bw + gap), baseY, bw, bh);
            }
        } else if (type == VisualType.SYSTEM_LAYERS) {
            float bw = (w - 130f * s) / 4f;
            float bh = 54f * s;
            float by = cy - 6f * s;
            for (int i = 0; i < 4; i++) {
                float bx = x + 28f * s + i * (bw + 24f * s);
                sr.setColor(0.025f, 0.088f, 0.140f, 0.95f);
                sr.rect(bx, by, bw, bh);
            }
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.12f);
            sr.rect(x + 28f * s, y + 26f * s, w - 56f * s, 20f * s);
        } else if (type == VisualType.BANDWIDTH_INVARIANTS) {
            float nodeX = x + w * 0.14f;
            float nodeY = cy + 6f * s;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.18f + 0.10f * pulse);
            sr.circle(nodeX, nodeY, (24f + 5f * pulse) * s, 20);
            sr.setColor(CYAN_BRIGHT);
            sr.circle(nodeX, nodeY, 12f * s, 16);

            float scanW = w * 0.28f;
            float scanH = 44f * s;
            float scanX = x + w * 0.36f;
            float scanY = nodeY - scanH / 2f;
            sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.10f);
            sr.rect(scanX, scanY, scanW, scanH);
            float sweepX = scanX + ((elapsed * 60f * s) % scanW);
            sr.setColor(AMBER_WARN);
            sr.rect(sweepX, scanY, 2.5f * s, scanH);

            float valX = x + w * 0.74f;
            float valW = w * 0.18f;
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.14f);
            sr.rect(valX, nodeY - 18f * s, valW, 36f * s);
        } else if (type == VisualType.RANSOMWARE || type == VisualType.DDOS_FLOOD || type == VisualType.MITM) {
            float laneY = cy - 4f * s;
            float laneL = x + w * 0.12f;
            float laneR = x + w * 0.80f;

            float blueX = x + w * 0.26f;
            float blueY = laneY - 38f * s;
            float greenX = x + w * 0.60f;
            float greenY = laneY + 42f * s;
            float coreX = x + w * 0.90f;

            Color lowColor = (type == VisualType.MITM) ? AMBER_WARN : CYAN_BRIGHT;
            sr.setColor(lowColor.r, lowColor.g, lowColor.b, 0.18f + 0.10f * pulse);
            sr.circle(blueX, blueY, (22f + 4f * pulse) * s, 18);
            sr.setColor(lowColor);
            drawDiamondFilled(blueX, blueY, 10f * s);

            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.16f + 0.10f * pulse);
            sr.circle(greenX, greenY, (28f + 6f * pulse) * s, 20);
            sr.setColor(EMERALD_OK);
            sr.circle(greenX, greenY, 10f * s, 14);

            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.18f + 0.10f * pulse);
            sr.circle(coreX, laneY, (24f + 5f * pulse) * s, 20);
            sr.setColor(CYAN_BRIGHT);
            drawShield(coreX, laneY, 14f * s);

            if (type == VisualType.RANSOMWARE) {
                float lockX = x + w * 0.44f;
                sr.setColor(RED_ALERT.r, RED_ALERT.g, RED_ALERT.b, 0.25f + 0.15f * pulse);
                sr.rect(lockX - 18f * s, laneY - 12f * s, 36f * s, 36f * s);
                sr.setColor(RED_ALERT);
                sr.rect(lockX - 10f * s, laneY - 4f * s, 20f * s, 20f * s);
            } else if (type == VisualType.MITM) {
                float mx = x + w * 0.44f;
                sr.setColor(PURPLE_MITM.r, PURPLE_MITM.g, PURPLE_MITM.b, 0.28f + 0.12f * pulse);
                sr.rect(mx - 36f * s, laneY - 14f * s, 72f * s, 28f * s);
            } else {
                sr.setColor(RED_ALERT);
                for (int i = 0; i < 14; i++) {
                    float px = laneL + (((elapsed * 140f + i * 57f) * s) % (laneR - laneL));
                    float py = laneY + MathUtils.sin(elapsed * 5f + i * 1.3f) * 38f * s;
                    sr.circle(px, py, 2.8f * s, 8);
                }
            }

            int malwareCount = type == VisualType.DDOS_FLOOD ? 3 : 1;
            for (int i = 0; i < malwareCount; i++) {
                float progress = (simProgress + i * 0.34f) % 1f;
                float malwareX = MathUtils.lerp(laneL, laneR, progress);
                float malwareY = type == VisualType.DDOS_FLOOD
                        ? laneY + MathUtils.sin(elapsed * 5f + i * 1.3f) * 38f * s
                        : laneY;
                drawNotebookMalware(malwareX, malwareY, s, i * 2f);
            }

            sr.setColor(0.28f, 0.08f, 0.08f, 0.95f);
            sr.rect(x + w - 146f * s, y + 18f * s, 132f * s, 20f * s);
        } else if (type == VisualType.DOUBLY_LINKED) {
            int count = 5;
            float bw = Math.min(92f * s, (w - 110f * s) / count);
            float bh = 46f * s;
            float gap = 14f * s;
            float startX = x + (w - (count * bw + (count - 1) * gap)) / 2f;
            int active = 2;
            for (int i = 0; i < count; i++) {
                float bx = startX + i * (bw + gap);
                float by = cy - bh / 2f + 6f * s;
                sr.setColor(i == active ? new Color(0.16f, 0.13f, 0.04f, 0.95f) : new Color(0.025f, 0.075f, 0.120f, 0.95f));
                sr.rect(bx, by, bw, bh);
            }
        } else if (type == VisualType.NARY_TREE) {
            float rx = x + w / 2f;
            float ry = y + h * 0.78f;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.18f + 0.10f * pulse);
            sr.circle(rx, ry, 24f * s, 20);
            sr.setColor(0.03f, 0.14f, 0.22f, 0.96f);
            sr.rect(rx - 28f * s, ry - 20f * s, 56f * s, 40f * s);
            sr.setColor(CYAN_BRIGHT);
            drawShield(rx, ry + 4f * s, 11f * s);

            float[] mx = { x + w * 0.20f, x + w * 0.50f, x + w * 0.80f };
            float my = y + h * 0.46f;
            for (float m : mx) {
                sr.setColor(0.025f, 0.09f, 0.14f, 0.95f);
                sr.rect(m - 52f * s, my - 13f * s, 104f * s, 26f * s);
            }

            float ly = y + h * 0.18f;
            float lw = 78f * s;
            for (int i = 0; i < 6; i++) {
                float lx = x + w * (0.12f + i * 0.152f);
                sr.setColor(0.04f, 0.20f, 0.12f, 0.92f);
                sr.rect(lx - lw / 2f, ly - 11f * s, lw, 22f * s);
            }
        } else if (type == VisualType.TRIE_SEARCH) {
            float rx = x + w / 2f;
            float ry = y + h * 0.80f;
            sr.setColor(0.03f, 0.16f, 0.26f, 0.96f);
            sr.circle(rx, ry, 18f * s, 20);
            sr.circle(x + w * 0.30f, y + h * 0.50f, 15f * s, 20);
            sr.circle(x + w * 0.70f, y + h * 0.50f, 15f * s, 20);
            sr.circle(x + w * 0.18f, y + h * 0.22f, 14f * s, 20);
            sr.circle(x + w * 0.42f, y + h * 0.22f, 14f * s, 20);
            sr.circle(x + w * 0.60f, y + h * 0.22f, 14f * s, 20);
            sr.circle(x + w * 0.82f, y + h * 0.22f, 14f * s, 20);
        } else if (type == VisualType.MIN_HEAP) {
            float rx = x + w / 2f, ry = y + h * 0.76f;
            float l1 = x + w * 0.32f, r1 = x + w * 0.68f, y1 = y + h * 0.46f, y2 = y + h * 0.20f;
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.22f + 0.16f * pulse);
            drawDiamondFilled(rx, ry, (20f + 5f * pulse) * s);
            sr.setColor(EMERALD_OK);
            drawDiamondFilled(rx, ry, 13f * s);
            sr.setColor(CYAN_BRIGHT);
            drawDiamondFilled(l1, y1, 12f * s);
            drawDiamondFilled(r1, y1, 12f * s);
            sr.setColor(AMBER_WARN);
            drawDiamondFilled(x + w * 0.20f, y2, 10f * s);
            drawDiamondFilled(x + w * 0.42f, y2, 10f * s);
            drawDiamondFilled(x + w * 0.58f, y2, 10f * s);
            drawDiamondFilled(x + w * 0.80f, y2, 10f * s);
        } else if (type == VisualType.CRYPTO_HASHING) {
            float inX = x + w * 0.14f;
            float midX = x + w * 0.46f;
            float outX = x + w * 0.80f;
            float rowTop = cy + 28f * s;
            float rowBot = cy - 28f * s;

            sr.setColor(0.025f, 0.088f, 0.140f, 0.95f);
            sr.rect(inX - 48f * s, rowTop - 16f * s, 96f * s, 32f * s);
            sr.rect(inX - 48f * s, rowBot - 16f * s, 96f * s, 32f * s);

            sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.18f + 0.10f * pulse);
            sr.rect(midX - 44f * s, cy - 24f * s, 88f * s, 48f * s);

            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.18f);
            sr.rect(outX - 78f * s, rowTop - 16f * s, 156f * s, 32f * s);
            sr.setColor(RED_ALERT.r, RED_ALERT.g, RED_ALERT.b, 0.22f + 0.10f * pulse);
            sr.rect(outX - 78f * s, rowBot - 16f * s, 156f * s, 32f * s);
        } else {
            float cellW = w / 10f;
            float cellH = h / 4f;
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.08f);
            sr.rect(x + cellW * 2f, y + cellH * 1f, cellW * 2f, cellH * 2f);
            sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.08f + 0.04f * pulse);
            sr.rect(x + cellW * 4f, y + cellH * 1f, cellW, cellH);

            float[] pxPts = {
                x + cellW * 0.5f, x + cellW * 2.5f, x + cellW * 2.5f,
                x + cellW * 4.5f, x + cellW * 4.5f, x + cellW * 6.5f,
                x + cellW * 6.5f, x + cellW * 8.5f, x + cellW * 9.5f
            };
            float[] pyPts = {
                y + cellH * 2.5f, y + cellH * 2.5f, y + cellH * 0.8f,
                y + cellH * 0.8f, y + cellH * 2.2f, y + cellH * 2.2f,
                y + cellH * 0.6f, y + cellH * 0.6f, y + cellH * 1.5f
            };

            int segCount = pxPts.length - 1;
            for (float offset : VISUAL_PACKET_OFFSETS) {
                float packetProgress = (simProgress + offset) % 1f;
                float totalSeg = packetProgress * segCount;
                int activeSeg = MathUtils.clamp((int) totalSeg, 0, segCount - 1);
                float localT = totalSeg - activeSeg;
                float ppx = MathUtils.lerp(pxPts[activeSeg], pxPts[activeSeg + 1], localT);
                float ppy = MathUtils.lerp(pyPts[activeSeg], pyPts[activeSeg + 1], localT);

                sr.setColor(ORANGE_ROUTE.r, ORANGE_ROUTE.g, ORANGE_ROUTE.b, 0.22f);
                sr.circle(ppx, ppy, 16f * s, 16);
                drawNotebookMalware(ppx, ppy, s, offset * 10f);
            }

            sr.setColor(CYAN_BRIGHT);
            drawDiamondFilled(x + cellW * 2.9f, y + cellH * 1.15f, 10f * s);
            sr.setColor(ORANGE_ROUTE);
            sr.circle(x + cellW * 4.6f, y + cellH * 1.55f, 12f * s, 16);
            sr.setColor(EMERALD_OK);
            sr.circle(x + cellW * 5.45f, y + cellH * 2.85f, 9f * s, 14);
            sr.setColor(CYAN_BRIGHT);
            drawShield(x + cellW * 9.15f, y + cellH * 1.55f, 15f * s);
        }
        sr.end();
    }

    private void drawNotebookMalware(float x, float y, float s, float phase) {
        float wiggle = MathUtils.sin(elapsed * 9f + phase) * 1.4f * s;
        float[][] legs = {
            { -6f, 4f, -15f, 9f },
            { -7f, 1f, -16f, 2f },
            { -7f, -2f, -15f, -5f },
            { -5f, -5f, -12f, -10f }
        };

        sr.setColor(ORANGE_ROUTE);
        for (int i = 0; i < legs.length; i++) {
            float[] leg = legs[i];
            float offset = (i % 2 == 0) ? wiggle : -wiggle;
            sr.rectLine(x + leg[0] * s, y + leg[1] * s, x + leg[2] * s, y + leg[3] * s + offset, 1.8f * s);
            sr.rectLine(x - leg[0] * s, y + leg[1] * s, x - leg[2] * s, y + leg[3] * s - offset, 1.8f * s);
        }

        sr.setColor(RED_ALERT);
        sr.ellipse(x - 8.5f * s, y - 6.8f * s, 17f * s, 13.6f * s, 16);
        sr.setColor(RED_SHELL);
        sr.ellipse(x - 6.2f * s, y - 4.8f * s, 12.4f * s, 9.6f * s, 16);

        sr.setColor(AMBER_WARN);
        sr.triangle(x - 4.6f * s, y + 2.4f * s, x - 1.2f * s, y + 0.6f * s, x - 4.2f * s, y - 0.6f * s);
        sr.triangle(x + 4.6f * s, y + 2.4f * s, x + 1.2f * s, y + 0.6f * s, x + 4.2f * s, y - 0.6f * s);
        sr.setColor(ORANGE_ROUTE);
        sr.rect(x - 2.6f * s, y - 3f * s, 5.2f * s, 1.2f * s);
    }

    private void drawTopicConnections(VisualType type, float x, float y, float w, float h, float s, float pulse) {
        float cy = y + h / 2f;
        float cellW = w / 10f;
        float cellH = h / 4f;
        sr.begin(ShapeRenderer.ShapeType.Line);
        Gdx.gl.glLineWidth(Math.max(1f, 1.8f * s));

        if (type == VisualType.MIN_HEAP) {
            float rx = x + w / 2f;
            float ry = y + h * 0.76f;
            float left = x + w * 0.32f;
            float right = x + w * 0.68f;
            float midY = y + h * 0.46f;
            float lowY = y + h * 0.20f;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.72f);
            sr.line(rx, ry - 14f * s, left, midY + 12f * s);
            sr.line(rx, ry - 14f * s, right, midY + 12f * s);
            sr.line(left, midY - 12f * s, x + w * 0.20f, lowY + 10f * s);
            sr.line(left, midY - 12f * s, x + w * 0.42f, lowY + 10f * s);
            sr.line(right, midY - 12f * s, x + w * 0.58f, lowY + 10f * s);
            sr.line(right, midY - 12f * s, x + w * 0.80f, lowY + 10f * s);
        } else if (type == VisualType.NARY_TREE) {
            float rootX = x + w / 2f;
            float rootY = y + h * 0.78f;
            float middleY = y + h * 0.46f;
            float leafY = y + h * 0.18f;
            float[] middleX = { x + w * 0.20f, x + w * 0.50f, x + w * 0.80f };
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.68f);
            for (float nodeX : middleX) {
                sr.line(rootX, rootY - 20f * s, nodeX, middleY + 14f * s);
            }
            for (int i = 0; i < 6; i++) {
                float leafX = x + w * (0.12f + i * 0.152f);
                float parentX = middleX[i / 2];
                sr.line(parentX, middleY - 14f * s, leafX, leafY + 12f * s);
            }
        } else if (type == VisualType.TRIE_SEARCH) {
            float rootX = x + w / 2f;
            float rootY = y + h * 0.80f;
            float leftX = x + w * 0.30f;
            float rightX = x + w * 0.70f;
            float middleY = y + h * 0.50f;
            float leafY = y + h * 0.22f;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.68f);
            sr.line(rootX, rootY - 18f * s, leftX, middleY + 15f * s);
            sr.line(rootX, rootY - 18f * s, rightX, middleY + 15f * s);
            sr.line(leftX, middleY - 15f * s, x + w * 0.18f, leafY + 14f * s);
            sr.line(leftX, middleY - 15f * s, x + w * 0.42f, leafY + 14f * s);
            sr.line(rightX, middleY - 15f * s, x + w * 0.60f, leafY + 14f * s);
            sr.line(rightX, middleY - 15f * s, x + w * 0.82f, leafY + 14f * s);
        } else if (type == VisualType.DOUBLY_LINKED) {
            int count = 5;
            float bw = Math.min(92f * s, (w - 110f * s) / count);
            float gap = 14f * s;
            float startX = x + (w - (count * bw + (count - 1) * gap)) / 2f;
            float nodeY = cy + 6f * s;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.68f);
            for (int i = 0; i < count - 1; i++) {
                float rightEdge = startX + i * (bw + gap) + bw;
                float nextLeft = startX + (i + 1) * (bw + gap);
                sr.line(rightEdge, nodeY, nextLeft, nodeY);
            }
        } else if (type == VisualType.SYSTEM_LAYERS) {
            float bw = (w - 130f * s) / 4f;
            float bh = 54f * s;
            float by = cy - 6f * s;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.68f);
            for (int i = 0; i < 3; i++) {
                float rightEdge = x + 28f * s + i * (bw + 24f * s) + bw;
                float nextLeft = x + 28f * s + (i + 1) * (bw + 24f * s);
                sr.line(rightEdge, by + bh / 2f, nextLeft, by + bh / 2f);
            }
        } else if (type == VisualType.CRYPTO_HASHING) {
            float inX = x + w * 0.14f;
            float midX = x + w * 0.46f;
            float outX = x + w * 0.80f;
            float rowTop = cy + 28f * s;
            float rowBot = cy - 28f * s;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.68f);
            sr.line(inX + 48f * s, rowTop, midX - 44f * s, cy + 10f * s);
            sr.line(inX + 48f * s, rowBot, midX - 44f * s, cy - 10f * s);
            sr.line(midX + 44f * s, cy + 10f * s, outX - 78f * s, rowTop);
            sr.line(midX + 44f * s, cy - 10f * s, outX - 78f * s, rowBot);
        } else if (type == VisualType.BANDWIDTH_INVARIANTS) {
            float nodeX = x + w * 0.14f;
            float nodeY = cy + 6f * s;
            float scanX = x + w * 0.36f;
            float scanW = w * 0.28f;
            float valueX = x + w * 0.74f;
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.72f);
            sr.line(nodeX + 12f * s, nodeY, scanX, nodeY);
            sr.line(scanX + scanW, nodeY, valueX, nodeY);
        } else if (type == VisualType.RANSOMWARE || type == VisualType.DDOS_FLOOD || type == VisualType.MITM) {
            float laneY = cy - 4f * s;
            float blueX = x + w * 0.26f;
            float greenX = x + w * 0.60f;
            float coreX = x + w * 0.90f;
            sr.setColor(ORANGE_ROUTE.r, ORANGE_ROUTE.g, ORANGE_ROUTE.b, 0.78f + 0.12f * pulse);
            drawDashedLine(x + w * 0.08f, laneY, blueX, laneY, 8f * s, 5f * s);
            drawDashedLine(blueX, laneY, greenX, laneY, 8f * s, 5f * s);
            drawDashedLine(greenX, laneY, coreX, laneY, 8f * s, 5f * s);
        } else if (type != VisualType.COMPLEXITY_CHART) {
            float[] px = {
                x + cellW * 0.5f, x + cellW * 2.5f, x + cellW * 2.5f,
                x + cellW * 4.5f, x + cellW * 4.5f, x + cellW * 6.5f,
                x + cellW * 6.5f, x + cellW * 8.5f, x + cellW * 9.5f
            };
            float[] py = {
                y + cellH * 2.5f, y + cellH * 2.5f, y + cellH * 0.8f,
                y + cellH * 0.8f, y + cellH * 2.2f, y + cellH * 2.2f,
                y + cellH * 0.6f, y + cellH * 0.6f, y + cellH * 1.5f
            };

            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.42f);
            drawDashedLine(x + cellW * 2.5f, y + cellH * 2.5f, x + cellW * 4.5f, y + cellH * 2.5f, 7f * s, 6f * s);
            drawDashedLine(x + cellW * 4.5f, y + cellH * 2.5f, x + cellW * 6.5f, y + cellH * 2.5f, 7f * s, 6f * s);
            drawDashedLine(x + cellW * 6.5f, y + cellH * 2.5f, x + cellW * 8.5f, y + cellH * 2.5f, 7f * s, 6f * s);
            drawDashedLine(x + cellW * 8.5f, y + cellH * 2.5f, x + cellW * 8.5f, y + cellH * 1.5f, 7f * s, 6f * s);

            sr.setColor(ORANGE_ROUTE.r, ORANGE_ROUTE.g, ORANGE_ROUTE.b, 0.18f);
            for (int i = 0; i < px.length - 1; i++) {
                sr.line(px[i], py[i], px[i + 1], py[i + 1]);
            }
            sr.setColor(ORANGE_ROUTE.r, ORANGE_ROUTE.g, ORANGE_ROUTE.b, 0.92f);
            for (int i = 0; i < px.length - 1; i++) {
                drawDashedLine(px[i], py[i], px[i + 1], py[i + 1], 10f * s, 5f * s);
            }
        }

        sr.end();
        Gdx.gl.glLineWidth(1f);
    }

    private void drawHudBrackets(float x, float y, float w, float h, float len, Color color) {
        sr.setColor(color);
        sr.line(x, y + h, x + len, y + h);
        sr.line(x, y + h, x, y + h - len);
        sr.line(x + w, y + h, x + w - len, y + h);
        sr.line(x + w, y + h, x + w, y + h - len);
        sr.line(x, y, x + len, y);
        sr.line(x, y, x, y + len);
        sr.line(x + w, y, x + w - len, y);
        sr.line(x + w, y, x + w, y + len);
    }

    private void drawDashedLine(float x1, float y1, float x2, float y2, float dash, float gap) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len <= 0f) return;
        float step = dash + gap;
        float ux = dx / len;
        float uy = dy / len;
        for (float d = 0f; d < len; d += step) {
            float end = Math.min(d + dash, len);
            sr.line(x1 + ux * d, y1 + uy * d, x1 + ux * end, y1 + uy * end);
        }
    }

    private void drawVisualLabels(Topic topic, float x, float y, float w, float h, float s) {
        VisualType type = topic.visualType;
        float cy = y + h / 2f;
        if (type == VisualType.COMPLEXITY_CHART) {
            String[] labels = { "O(1)", "O(log n)", "O(n)", "O(n log n)", "O(n^2)" };
            float bw = Math.min(72f * s, (w - 140f * s) / 5f);
            float gap = (w - 80f * s - bw * 5f) / 4f;
            float baseX = x + 40f * s;
            fontCode.setColor(TEXT_MUTED);
            for (int i = 0; i < 5; i++) {
                drawCentered(fontCode, labels[i], baseX + i * (bw + gap) + bw / 2f, y + 20f * s);
            }
            fontCode.setColor(AMBER_WARN);
            drawRightAligned(fontCode, "GROWTH COMPARISON", x + w - 12f * s, y + 16f * s);
        } else if (type == VisualType.SYSTEM_LAYERS) {
            String[] names = { "PRESENTATION", "CORE DSA ENGINE", "SECURITY", "PERSISTENCE" };
            float bw = (w - 130f * s) / 4f;
            fontCode.setColor(WHITE_PURE);
            for (int i = 0; i < 4; i++) {
                float bx = x + 28f * s + i * (bw + 24f * s);
                drawCentered(fontCode, names[i], bx + bw / 2f, cy + 26f * s);
            }
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "TRUST BOUNDARY", x + w / 2f, y + 40f * s);
        } else if (type == VisualType.BANDWIDTH_INVARIANTS) {
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "BANDWIDTH: 250 - 150 = 100 Mbps VALID", x + w / 2f, y + h - 10f * s);
            fontCode.setColor(AMBER_WARN);
            drawCentered(fontCode, "BFS REACHABILITY SCAN", x + w * 0.50f, cy + 10f * s);
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "VALID PATH WITH LANE", x + w * 0.83f, cy + 10f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "INGRESS", x + w * 0.14f, cy + 32f * s);
            fontCode.setColor(WHITE_PURE);
            drawCentered(fontCode, "CAPACITY CHECK", x + w * 0.50f, cy - 30f * s);
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "EGRESS", x + w * 0.83f, cy - 30f * s);
        } else if (type == VisualType.RANSOMWARE) {
            fontCode.setColor(RED_ALERT);
            drawCentered(fontCode, "ENCRYPTION", x + w * 0.44f, cy - 28f * s);
            drawCentered(fontCode, "ENCRYPTION BLOCKED", x + w - 80f * s, y + 32f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "CORE", x + w * 0.90f, cy - 30f * s);
            drawCentered(fontCode, "EDGE ROUTER", x + w * 0.26f, cy - 58f * s);
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "FIREWALL", x + w * 0.60f, cy - 58f * s);
            fontCode.setColor(ORANGE_ROUTE);
            drawCentered(fontCode, "MALWARE", x + w * (0.12f + simProgress * 0.68f), cy + 18f * s);
        } else if (type == VisualType.MITM) {
            fontCode.setColor(WHITE_PURE);
            drawCentered(fontCode, "FALSE RELAY", x + w * 0.44f, cy);
            fontCode.setColor(RED_ALERT);
            drawCentered(fontCode, "SIGNATURE MISMATCH", x + w - 80f * s, y + 32f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "CORE", x + w * 0.90f, cy - 30f * s);
            drawCentered(fontCode, "CLIENT", x + w * 0.26f, cy - 58f * s);
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "SERVER", x + w * 0.60f, cy - 58f * s);
            fontCode.setColor(ORANGE_ROUTE);
            drawCentered(fontCode, "MALWARE", x + w * (0.12f + simProgress * 0.68f), cy + 18f * s);
        } else if (type == VisualType.DDOS_FLOOD) {
            fontCode.setColor(RED_ALERT);
            drawCentered(fontCode, "8 FPS -> 3 FPS", x + w - 80f * s, y + 32f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "CORE", x + w * 0.90f, cy - 30f * s);
            drawCentered(fontCode, "BOTNET", x + w * 0.26f, cy - 58f * s);
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "RATE LIMITER", x + w * 0.60f, cy - 58f * s);
            fontCode.setColor(ORANGE_ROUTE);
            for (int i = 0; i < 3; i++) {
                float progress = (simProgress + i * 0.34f) % 1f;
                float malwareY = cy + MathUtils.sin(elapsed * 5f + i * 1.3f) * 38f * s + 18f * s;
                drawCentered(fontCode, "MALWARE", x + w * (0.12f + progress * 0.68f), malwareY);
            }
        } else if (type == VisualType.DOUBLY_LINKED) {
            int count = 5;
            float bw = Math.min(92f * s, (w - 110f * s) / count);
            float gap = 14f * s;
            float startX = x + (w - (count * bw + (count - 1) * gap)) / 2f;
            float nodeY = cy + 6f * s;
            String[] values = { "12", "24", "31", "42", "58" };
            fontCode.setColor(WHITE_PURE);
            for (int i = 0; i < count; i++) {
                float centerX = startX + i * (bw + gap) + bw / 2f;
                drawCentered(fontCode, values[i], centerX, nodeY + 4f * s);
                fontCode.setColor(i == 0 ? EMERALD_OK : (i == count - 1 ? AMBER_WARN : CYAN_BRIGHT));
                drawCentered(fontCode, i == 0 ? "HEAD" : (i == 2 ? "CURRENT" : (i == count - 1 ? "TAIL" : "NODE")),
                        centerX, nodeY + 35f * s);
                fontCode.setColor(WHITE_PURE);
                drawCentered(fontCode, String.valueOf(i), centerX, nodeY - 25f * s);
            }
            fontCode.setColor(TEXT_MUTED);
            drawCentered(fontCode, "PREV <- DATA -> NEXT  //  O(1) NAVIGATION", x + w / 2f, y + 24f * s);
        } else if (type == VisualType.NARY_TREE) {
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "FIREWALL", x + w / 2f, y + h * 0.78f - 12f * s);
            String[] mids = { "REINFORCED", "ADAPTIVE", "REFLECTIVE" };
            float[] mx = { x + w * 0.20f, x + w * 0.50f, x + w * 0.80f };
            for (int i = 0; i < 3; i++) drawCentered(fontCode, mids[i], mx[i], y + h * 0.46f + 4f * s);
            fontCode.setColor(TEXT_MUTED);
            drawCentered(fontCode, "LEVEL 0", x + w / 2f, y + h - 10f * s);
            String[] leaves = { "IDS", "WAF", "IPS", "ACL", "VPN", "EDR" };
            fontCode.setColor(EMERALD_OK);
            float leafY = y + h * 0.18f;
            for (int i = 0; i < leaves.length; i++) {
                float leafX = x + w * (0.12f + i * 0.152f);
                drawCentered(fontCode, leaves[i], leafX, leafY + 4f * s);
            }
            fontCode.setColor(TEXT_MUTED);
            drawCentered(fontCode, "LEVEL 2: SPECIALIZED DEFENSES", x + w / 2f, y + 8f * s);
        } else if (type == VisualType.TRIE_SEARCH) {
            fontCode.setColor(WHITE_PURE);
            drawCentered(fontCode, "ROOT", x + w / 2f, y + h * 0.80f + 4f * s);
            drawCentered(fontCode, "P", x + w * 0.30f, y + h * 0.50f + 4f * s);
            drawCentered(fontCode, "A", x + w * 0.70f, y + h * 0.50f + 4f * s);
            drawCentered(fontCode, "T", x + w * 0.18f, y + h * 0.22f + 4f * s);
            drawCentered(fontCode, "N", x + w * 0.42f, y + h * 0.22f + 4f * s);
            drawCentered(fontCode, "C", x + w * 0.60f, y + h * 0.22f + 4f * s);
            drawCentered(fontCode, "K", x + w * 0.82f, y + h * 0.22f + 4f * s);
        } else if (type == VisualType.MIN_HEAP) {
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "MIN ROOT [4]", x + w / 2f, y + h * 0.76f + 22f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "CHILD [9]", x + w * 0.32f, y + h * 0.46f + 20f * s);
            drawCentered(fontCode, "CHILD [11]", x + w * 0.68f, y + h * 0.46f + 20f * s);
            fontCode.setColor(BG_DEEP);
            String[] leafValues = { "13", "17", "18", "21" };
            float[] leafXs = { x + w * 0.20f, x + w * 0.42f, x + w * 0.58f, x + w * 0.80f };
            float leafY = y + h * 0.20f;
            for (int i = 0; i < leafValues.length; i++) {
                drawCentered(fontCode, leafValues[i], leafXs[i], leafY + 4f * s);
            }
        } else if (type == VisualType.CRYPTO_HASHING) {
            float inX = x + w * 0.14f;
            float midX = x + w * 0.46f;
            float outX = x + w * 0.80f;
            float rowTop = cy + 28f * s;
            float rowBot = cy - 28f * s;

            fontCode.setColor(WHITE_PURE);
            drawCentered(fontCode, "COST: 150", inX, rowTop + 4f * s);
            fontCode.setColor(ORANGE_ROUTE);
            drawCentered(fontCode, "COST: -150", inX, rowBot + 4f * s);
            fontCode.setColor(AMBER_WARN);
            drawCentered(fontCode, "SHA-256", midX, cy + 4f * s);
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "a94f...c81e  VALID", outX, rowTop + 4f * s);
            fontCode.setColor(RED_ALERT);
            drawCentered(fontCode, "3b1c...7f02  TAMPER", outX, rowBot + 4f * s);
        } else {
            float cellW = w / 10f;
            float cellH = h / 4f;
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "START", x + cellW * 0.5f, y + cellH * 2.5f + 18f * s);
            drawCentered(fontCode, "RELAY", x + cellW * 2.9f, y + cellH * 1.15f + 18f * s);
            drawCentered(fontCode, "GATEWAY", x + cellW * 4.6f, y + cellH * 1.55f + 20f * s);
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "INSPECTOR", x + cellW * 5.45f, y + cellH * 2.85f + 18f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "CORE", x + cellW * 9.15f, y + cellH * 1.55f + 22f * s);

            fontCode.setColor(AMBER_WARN);
            if (type == VisualType.ASTAR_FRONTIER) {
                drawCentered(fontCode, "G=6 H=8", x + cellW * 4.2f, y + cellH * 0.45f);
                drawCentered(fontCode, "F=18", x + cellW * 6.5f, y + cellH * 2.75f);
            } else if (type == VisualType.WEIGHTED_GRAPH) {
                drawCentered(fontCode, "EDGE w=4", x + cellW * 3.5f, y + cellH * 2.5f + 8f * s);
                drawCentered(fontCode, "EDGE w=2", x + cellW * 6.5f, y + cellH * 2.2f + 8f * s);
            } else if (type == VisualType.DIJKSTRA_VS_BFS) {
                drawCentered(fontCode, "DIST=11", x + cellW * 4.2f, y + cellH * 0.45f);
                drawCentered(fontCode, "HOPS=4", x + cellW * 6.5f, y + cellH * 2.75f);
            } else if (type == VisualType.MALICIOUS_PACKETS) {
                drawCentered(fontCode, "14 PACKETS", x + cellW * 4.2f, y + cellH * 0.45f);
                drawCentered(fontCode, "3 DROPPED", x + cellW * 6.5f, y + cellH * 2.75f);
            } else if (type == VisualType.SECURITY_GUARDS) {
                drawCentered(fontCode, "GUARD 01", x + cellW * 4.2f, y + cellH * 0.45f);
                drawCentered(fontCode, "GUARD 02", x + cellW * 6.5f, y + cellH * 2.75f);
            } else if (type == VisualType.ADJACENCY_LIST) {
                drawCentered(fontCode, "2 -> 4", x + cellW * 4.2f, y + cellH * 0.45f);
                drawCentered(fontCode, "2 -> 7", x + cellW * 6.5f, y + cellH * 2.75f);
            } else if (type == VisualType.FIFO_QUEUE) {
                drawCentered(fontCode, "QUEUE ITEM 01", x + cellW * 4.2f, y + cellH * 0.45f);
                drawCentered(fontCode, "QUEUE ITEM 02", x + cellW * 6.5f, y + cellH * 2.75f);
            }

            fontCode.setColor(EMERALD_OK);
            if (type == VisualType.FIFO_QUEUE) {
                drawCentered(fontCode, "FRONT", x + cellW * 0.5f, y + cellH * 2.5f - 18f * s);
                drawCentered(fontCode, "REAR", x + cellW * 9.15f, y + cellH * 1.55f - 18f * s);
            }

            String annotation = "PATH COST: 150";
            if (type == VisualType.ASTAR_FRONTIER) {
                annotation = "OPEN SET: F = G + H";
            } else if (type == VisualType.DIJKSTRA_VS_BFS) {
                annotation = "DIJKSTRA: COSTS  |  BFS: HOPS";
            } else if (type == VisualType.MALICIOUS_PACKETS) {
                annotation = "MALICIOUS PACKET FLOW";
            } else if (type == VisualType.SECURITY_GUARDS) {
                annotation = "BFS CHECKPOINTS: 4";
            } else if (type == VisualType.ADJACENCY_LIST) {
                annotation = "ADJ[2] -> [4, 7]";
            } else if (type == VisualType.FIFO_QUEUE) {
                annotation = "FRONT: DEQUEUE  |  REAR: ENQUEUE";
            }
            fontCode.setColor(AMBER_WARN);
            drawCentered(fontCode, annotation, x + w / 2f, y + 8f * s);

            if (type == VisualType.WEIGHTED_GRAPH || type == VisualType.ASTAR_FRONTIER
                    || type == VisualType.DIJKSTRA_VS_BFS || type == VisualType.MALICIOUS_PACKETS
                    || type == VisualType.SECURITY_GUARDS || type == VisualType.ADJACENCY_LIST
                    || type == VisualType.FIFO_QUEUE) {
                float[] px = {
                    x + cellW * 0.5f, x + cellW * 2.5f, x + cellW * 2.5f,
                    x + cellW * 4.5f, x + cellW * 4.5f, x + cellW * 6.5f,
                    x + cellW * 6.5f, x + cellW * 8.5f, x + cellW * 9.5f
                };
                float[] py = {
                    y + cellH * 2.5f, y + cellH * 2.5f, y + cellH * 0.8f,
                    y + cellH * 0.8f, y + cellH * 2.2f, y + cellH * 2.2f,
                    y + cellH * 0.6f, y + cellH * 0.6f, y + cellH * 1.5f
                };
                fontCode.setColor(ORANGE_ROUTE);
                for (int i = 0; i < VISUAL_PACKET_OFFSETS.length; i++) {
                    float progress = (simProgress + VISUAL_PACKET_OFFSETS[i]) % 1f;
                    float totalSeg = progress * (px.length - 1);
                    int segment = MathUtils.clamp((int) totalSeg, 0, px.length - 2);
                    float localT = totalSeg - segment;
                    float malwareX = MathUtils.lerp(px[segment], px[segment + 1], localT);
                    float malwareY = MathUtils.lerp(py[segment], py[segment + 1], localT);
                    drawCentered(fontCode, "MALWARE", malwareX, malwareY + 18f * s);
                }
            }
        }
    }

    private void drawDiamondFilled(float cx, float cy, float r) {
        sr.triangle(cx, cy + r, cx + r, cy, cx, cy - r);
        sr.triangle(cx, cy + r, cx, cy - r, cx - r, cy);
    }

    private void drawDiamondLine(float cx, float cy, float r) {
        sr.line(cx, cy + r, cx + r, cy);
        sr.line(cx + r, cy, cx, cy - r);
        sr.line(cx, cy - r, cx - r, cy);
        sr.line(cx - r, cy, cx, cy + r);
    }

    private void drawShield(float cx, float cy, float r) {
        sr.rect(cx - r * 0.6f, cy - r * 0.2f, r * 1.2f, r * 0.85f);
        sr.triangle(cx - r * 0.6f, cy - r * 0.2f, cx + r * 0.6f, cy - r * 0.2f, cx, cy - r);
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

        drawBackdropGlow(w * 0.78f + MathUtils.sin(elapsed * 0.22f) * 16f * s,
                h * 0.66f, 340f * s, CYAN_BRIGHT, 0.18f);
        drawBackdropGlow(w * 0.18f, h * 0.34f + MathUtils.cos(elapsed * 0.18f) * 10f * s,
                250f * s, PURPLE_MITM, 0.10f);
        drawBackdropGlow(w * 0.52f, h * 0.08f, 280f * s, EMERALD_OK, 0.075f);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        float traceAlpha = 0.10f + 0.025f * MathUtils.sin(elapsed * 1.4f);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, traceAlpha);
        drawCircuitTrace(w * 0.018f, h * 0.34f, 42f * s, 0.12f * h, 0.055f * w);
        drawCircuitTrace(w * 0.982f, h * 0.72f, -38f * s, -0.10f * h, -0.06f * w);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, traceAlpha * 0.72f);
        drawCircuitTrace(w * 0.91f, h * 0.04f, 32f * s, 0.08f * h, 0.05f * w);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Filled);
        float pulse = 3f * s + MathUtils.sin(elapsed * 2.2f) * 1.2f * s;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.28f);
        sr.circle(w * 0.018f + 42f * s, h * 0.34f, pulse, 12);
        sr.circle(w * 0.982f - 38f * s, h * 0.72f - 0.10f * h, pulse, 12);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.24f);
        sr.circle(w * 0.91f + 32f * s, h * 0.04f + 0.08f * h, pulse, 12);
        sr.end();
    }

    private void drawCircuitTrace(float x, float y, float elbow, float rise, float run) {
        sr.line(x, y, x + elbow, y);
        sr.line(x + elbow, y, x + elbow, y + rise);
        sr.line(x + elbow, y + rise, x + elbow + run, y + rise);
        sr.line(x + elbow + run, y + rise, x + elbow + run, y + rise + 18f);
    }

    private void drawBackdropGlow(float x, float y, float radius, Color color, float intensity) {
        for (int i = 9; i >= 1; i--) {
            float t = i / 9f;
            sr.setColor(color.r, color.g, color.b, intensity * (1.02f - t) * 0.40f);
            sr.circle(x, y, radius * t, 28);
        }
    }

    private void goBack() {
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
        Gdx.input.setInputProcessor(null);
        batch.dispose();
        sr.dispose();
        fontHeader.dispose();
        fontTitle.dispose();
        fontSubTitle.dispose();
        fontBody.dispose();
        fontSmall.dispose();
        fontCode.dispose();
        fontTab.dispose();
        if (logoTexture != null) logoTexture.dispose();
        if (pingTexture != null) pingTexture.dispose();e
    }
}
