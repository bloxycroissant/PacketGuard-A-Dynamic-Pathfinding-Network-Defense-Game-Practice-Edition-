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
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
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

    private static final String LOGO_PATH = "PacketGuardAssets/Logo & Assets/PacketGuard Logo.png";

    private final List<Topic> allTopics;
    private final List<Topic> filteredTopics = new ArrayList<>();
    private int selectedTopicIdx = 0;
    private int activeMode = 0;

    private String searchQuery = "";
    private boolean searchFocused = false;

    private float elapsed = 0f;
    private float simProgress = 0f;
    private boolean simPlaying = true;
    private float contentScroll = 0f;
    private float sidebarScroll = 0f;
    private final Vector2 mousePos = new Vector2();

    private final Rectangle closeBtn = new Rectangle();
    private final Rectangle searchBox = new Rectangle();
    private final Rectangle playBtn = new Rectangle();
    private final Rectangle resetBtn = new Rectangle();
    private final Rectangle[] modeTabs = new Rectangle[4];
    private final List<Rectangle> topicRects = new ArrayList<>();

    private static final Color BG_DEEP      = new Color(0.015f, 0.036f, 0.062f, 1f);
    private static final Color BG_SIDEBAR   = new Color(0.018f, 0.048f, 0.082f, 0.98f);
    private static final Color PANEL_DARK   = new Color(0.026f, 0.072f, 0.114f, 0.95f);
    private static final Color PANEL_ALT    = new Color(0.020f, 0.056f, 0.092f, 0.96f);
    private static final Color CYAN_BRIGHT  = new Color(0.32f, 0.85f, 1f, 1f);
    private static final Color CYAN_DIM     = new Color(0.18f, 0.48f, 0.64f, 0.72f);
    private static final Color EMERALD_OK   = new Color(0.18f, 0.90f, 0.64f, 1f);
    private static final Color AMBER_WARN   = new Color(1.00f, 0.78f, 0.18f, 1f);
    private static final Color ORANGE_ROUTE = new Color(1.00f, 0.48f, 0.22f, 1f);
    private static final Color RED_ALERT    = new Color(0.95f, 0.28f, 0.34f, 1f);
    private static final Color WHITE_PURE   = new Color(0.95f, 0.98f, 1f, 1f);
    private static final Color TEXT_MUTED   = new Color(0.68f, 0.80f, 0.88f, 1f);
    private static final Color TEXT_DIM     = new Color(0.46f, 0.58f, 0.68f, 1f);

    private static final String[] MODE_LABELS = {
        "01 STUDENT GUIDE", "02 CS / IT CONCEPT", "03 TEACHER", "04 STRATEGY PLAYBOOK"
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

        fontHeader   = makeFont(WHITE_PURE);
        fontTitle    = makeFont(WHITE_PURE);
        fontTab      = makeFont(WHITE_PURE);
        fontSubTitle = makeFont(WHITE_PURE);
        fontBody     = makeFont(TEXT_MUTED);
        fontSmall    = makeFont(WHITE_PURE);
        fontCode     = makeFont(CYAN_BRIGHT);

        if (Gdx.files.internal(LOGO_PATH).exists()) {
            logoTexture = new Texture(Gdx.files.internal(LOGO_PATH), true);
            logoTexture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        }

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                float w = Gdx.graphics.getWidth();
                if (mousePos.x < w * 0.22f) {
                    sidebarScroll = MathUtils.clamp(sidebarScroll + amountY * 32f, 0f, 340f);
                } else {
                    contentScroll = MathUtils.clamp(contentScroll + amountY * 42f, 0f, 380f);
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
        sidebarScroll = 0f;
    }

    @Override
    public void render(float delta) {
        elapsed += delta;
        if (simPlaying) {
            simProgress = (simProgress + delta * 0.28f) % 1f;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            goBack();
            return;
        }

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        if (w <= 0 || h <= 0) return;

        float s = MathUtils.clamp(Math.min(w / 1280f, h / 720f), 0.55f, 1.35f);
        float pulse = 0.5f + 0.5f * MathUtils.sin(elapsed * 3.5f);

        fontHeader.getData().setScale(1.20f * s);
        fontTitle.getData().setScale(1.75f * s);
        fontTab.getData().setScale(0.80f * s);
        fontSubTitle.getData().setScale(0.95f * s);
        fontBody.getData().setScale(0.80f * s);
        fontSmall.getData().setScale(0.74f * s);
        fontCode.getData().setScale(0.68f * s);

        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);

        ScreenUtils.clear(BG_DEEP);
        camera.update();
        sr.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        float topBarH = 44f * s;
        float tabBarH = 38f * s;
        float sideW   = Math.min(256f * s, w * 0.215f);
        float contentX = sideW + 24f * s;
        float contentW = w - sideW - 48f * s;
        float topY = h - topBarH - tabBarH;

        Topic topic = filteredTopics.isEmpty() ? allTopics.get(0) : filteredTopics.get(selectedTopicIdx);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        float scanY = h - ((elapsed * 70f * s) % (h + 60f)) + 30f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.03f);
        sr.rect(sideW, scanY - 18f * s, w - sideW, 36f * s);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.032f);
        float gs = 44f * s;
        for (float x = sideW; x <= w; x += gs) sr.line(x, 0, x, h);
        for (float y = 0; y <= h; y += gs) sr.line(sideW, y, w, y);
        sr.end();

        float curY = topY - 18f * s + contentScroll;
        float headerBlockH = 92f * s;
        float modeCardH = 118f * s;
        float modeCardY = curY - headerBlockH - modeCardH;
        float visualH = 224f * s;
        float visualY = modeCardY - 16f * s - visualH;
        float keysH = 136f * s;
        float keysY = visualY - 18f * s - keysH;
        float simBarH = 34f * s;
        float simBarY = keysY - 12f * s - simBarH;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(PANEL_DARK);
        drawChamferFill(contentX, modeCardY, contentW, modeCardH, 10f * s);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.75f + 0.25f * pulse);
        sr.rect(contentX, modeCardY, 4f * s, modeCardH);

        float flowW = 290f * s;
        float flowH = 32f * s;
        float flowX = contentX + contentW - flowW - 18f * s;
        float flowY = modeCardY + modeCardH / 2f - flowH / 2f;
        float bxW = 84f * s;
        sr.setColor(0.18f, 0.07f, 0.08f, 0.95f);
        drawChamferFill(flowX, flowY, bxW, flowH, 5f * s);
        sr.setColor(0.20f, 0.14f, 0.04f, 0.95f);
        drawChamferFill(flowX + 103f * s, flowY, bxW, flowH, 5f * s);
        sr.setColor(0.04f, 0.18f, 0.24f, 0.95f);
        drawChamferFill(flowX + 206f * s, flowY, bxW, flowH, 5f * s);

        float flowDotX = flowX + bxW + ((elapsed * 90f * s) % (206f * s - bxW));
        sr.setColor(CYAN_BRIGHT);
        sr.circle(flowDotX, flowY + flowH / 2f, 3.2f * s, 10);

        sr.setColor(PANEL_ALT);
        drawChamferFill(contentX, visualY, contentW, visualH, 10f * s);
        playBtn.set(contentX + contentW - 146f * s, visualY + visualH - 36f * s, 68f * s, 24f * s);
        resetBtn.set(contentX + contentW - 72f * s, visualY + visualH - 36f * s, 58f * s, 24f * s);
        sr.setColor(simPlaying ? new Color(0.10f, 0.36f, 0.48f, 0.95f) : new Color(0.05f, 0.16f, 0.24f, 0.95f));
        drawChamferFill(playBtn.x, playBtn.y, playBtn.width, playBtn.height, 4f * s);
        sr.setColor(new Color(0.05f, 0.14f, 0.20f, 0.95f));
        drawChamferFill(resetBtn.x, resetBtn.y, resetBtn.width, resetBtn.height, 4f * s);

        float colGap = 12f * s;
        float colW = (contentW - 2 * colGap) / 3f;
        for (int i = 0; i < 3; i++) {
            float cx = contentX + i * (colW + colGap);
            sr.setColor(PANEL_DARK);
            drawChamferFill(cx, keysY, colW, keysH, 8f * s);
            sr.setColor(i == 0 ? CYAN_BRIGHT : (i == 1 ? AMBER_WARN : EMERALD_OK));
            sr.rect(cx, keysY + keysH - 3f * s, colW, 3f * s);
        }

        sr.setColor(0.020f, 0.062f, 0.098f, 0.94f);
        drawChamferFill(contentX, simBarY, contentW, simBarH, 6f * s);
        sr.setColor(EMERALD_OK);
        sr.rect(contentX, simBarY, 3.5f * s, simBarH);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_DIM);
        drawChamferRect(contentX, modeCardY, contentW, modeCardH, 10f * s);
        drawChamferRect(contentX, visualY, contentW, visualH, 10f * s);
        sr.setColor(RED_ALERT);
        drawChamferRect(flowX, flowY, bxW, flowH, 5f * s);
        sr.setColor(AMBER_WARN);
        drawChamferRect(flowX + 103f * s, flowY, bxW, flowH, 5f * s);
        sr.setColor(CYAN_BRIGHT);
        drawChamferRect(flowX + 206f * s, flowY, bxW, flowH, 5f * s);
        sr.line(flowX + bxW, flowY + flowH / 2f, flowX + 103f * s, flowY + flowH / 2f);
        sr.line(flowX + 103f * s + bxW, flowY + flowH / 2f, flowX + 206f * s, flowY + flowH / 2f);

        drawChamferRect(playBtn.x, playBtn.y, playBtn.width, playBtn.height, 4f * s);
        sr.setColor(TEXT_DIM);
        drawChamferRect(resetBtn.x, resetBtn.y, resetBtn.width, resetBtn.height, 4f * s);

        for (int i = 0; i < 3; i++) {
            float cx = contentX + i * (colW + colGap);
            sr.setColor(CYAN_DIM);
            drawChamferRect(cx, keysY, colW, keysH, 8f * s);
        }
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.45f);
        drawChamferRect(contentX, simBarY, contentW, simBarH, 6f * s);
        sr.end();

        drawTopicVisualization(topic, contentX + 16f * s, visualY + 14f * s, contentW - 32f * s, visualH - 58f * s, s, pulse);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(BG_SIDEBAR);
        sr.rect(0, 0, sideW, h - topBarH - tabBarH);

        searchBox.set(14f * s, topY - 82f * s, sideW - 28f * s, 28f * s);
        sr.setColor(0.012f, 0.032f, 0.056f, 0.98f);
        drawChamferFill(searchBox.x, searchBox.y, searchBox.width, searchBox.height, 5f * s);

        topicRects.clear();
        float itemY = searchBox.y - 38f * s + sidebarScroll;
        float itemH = 30f * s;
        for (int i = 0; i < filteredTopics.size(); i++) {
            Rectangle r = new Rectangle(12f * s, itemY - i * (itemH + 4f * s), sideW - 24f * s, itemH);
            topicRects.add(r);
            if (r.y + r.height < 0 || r.y > searchBox.y - 4f * s) continue;
            boolean sel = (i == selectedTopicIdx);
            boolean hov = r.contains(mousePos.x, mousePos.y);
            if (sel) {
                sr.setColor(0.06f, 0.22f, 0.34f, 0.95f);
                drawChamferFill(r.x, r.y, r.width, r.height, 5f * s);
                sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.7f + 0.3f * pulse);
                sr.rect(r.x, r.y, 3.5f * s, r.height);
            } else if (hov) {
                sr.setColor(0.04f, 0.12f, 0.19f, 0.85f);
                drawChamferFill(r.x, r.y, r.width, r.height, 5f * s);
            }
        }

        sr.setColor(0.012f, 0.030f, 0.052f, 0.98f);
        sr.rect(0, h - topBarH, w, topBarH);
        sr.setColor(0.016f, 0.042f, 0.072f, 0.98f);
        sr.rect(0, h - topBarH - tabBarH, w, tabBarH);

        float tabW = (w - 36f * s) / 4f;
        for (int i = 0; i < 4; i++) {
            float tx = 18f * s + i * tabW;
            float ty = h - topBarH - tabBarH + 5f * s;
            modeTabs[i].set(tx + 4f * s, ty, tabW - 8f * s, tabBarH - 10f * s);
            if (i == activeMode) {
                sr.setColor(0.08f, 0.26f, 0.38f, 0.95f);
                drawChamferFill(modeTabs[i].x, modeTabs[i].y, modeTabs[i].width, modeTabs[i].height, 5f * s);
                sr.setColor(CYAN_BRIGHT);
                sr.rect(modeTabs[i].x, modeTabs[i].y, modeTabs[i].width, 2.5f * s);
            }
        }

        closeBtn.set(w - 148f * s, h - topBarH / 2f - 13f * s, 130f * s, 26f * s);
        sr.setColor(closeBtn.contains(mousePos.x, mousePos.y) ? new Color(0.10f, 0.30f, 0.42f, 0.95f) : PANEL_DARK);
        drawChamferFill(closeBtn.x, closeBtn.y, closeBtn.width, closeBtn.height, 5f * s);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_DIM);
        sr.line(sideW, 0, sideW, h - topBarH - tabBarH);
        sr.line(0, h - topBarH, w, h - topBarH);
        sr.line(0, h - topBarH - tabBarH, w, h - topBarH - tabBarH);
        sr.setColor(searchFocused ? CYAN_BRIGHT : CYAN_DIM);
        drawChamferRect(searchBox.x, searchBox.y, searchBox.width, searchBox.height, 5f * s);
        sr.setColor(CYAN_BRIGHT);
        drawChamferRect(closeBtn.x, closeBtn.y, closeBtn.width, closeBtn.height, 5f * s);
        for (int i = 0; i < 4; i++) {
            sr.setColor(i == activeMode ? CYAN_BRIGHT : new Color(0.14f, 0.28f, 0.38f, 0.65f));
            drawChamferRect(modeTabs[i].x, modeTabs[i].y, modeTabs[i].width, modeTabs[i].height, 5f * s);
        }
        sr.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();

        fontCode.setColor(AMBER_WARN);
        fontCode.draw(batch, topic.kicker, contentX, curY);
        fontTitle.setColor(WHITE_PURE);
        fontTitle.draw(batch, topic.title, contentX, curY - 16f * s);
        fontBody.setColor(TEXT_MUTED);
        fontBody.draw(batch, topic.subtitle, contentX, curY - 58f * s, contentW * 0.72f, Align.left, true);

        String modeKicker = activeMode == 0 ? "PLAIN-LANGUAGE BRIEF" : activeMode == 1 ? "CS / IT CONCEPT" : activeMode == 2 ? "INSTRUCTOR GUIDE" : "STRATEGY PLAYBOOK";
        String modeHead = activeMode == 0 ? topic.studentHeadline : activeMode == 1 ? topic.conceptHeadline : activeMode == 2 ? topic.teacherHeadline : topic.strategyHeadline;
        String modeBody = activeMode == 0 ? topic.studentDesc : activeMode == 1 ? topic.conceptDesc : activeMode == 2 ? topic.teacherDesc : topic.strategyDesc;

        fontCode.setColor(AMBER_WARN);
        fontCode.draw(batch, modeKicker, contentX + 16f * s, modeCardY + modeCardH - 14f * s);
        fontSubTitle.setColor(WHITE_PURE);
        fontSubTitle.draw(batch, modeHead, contentX + 16f * s, modeCardY + modeCardH - 32f * s);
        fontBody.setColor(TEXT_MUTED);
        fontBody.draw(batch, modeBody, contentX + 16f * s, modeCardY + modeCardH - 58f * s, contentW - flowW - 56f * s, Align.left, true);

        fontCode.setColor(RED_ALERT);
        drawCentered(fontCode, topic.flowLeft, flowX + bxW / 2f, flowY + 20f * s);
        fontCode.setColor(AMBER_WARN);
        drawCentered(fontCode, topic.flowMid, flowX + 103f * s + bxW / 2f, flowY + 20f * s);
        fontCode.setColor(CYAN_BRIGHT);
        drawCentered(fontCode, topic.flowRight, flowX + 206f * s + bxW / 2f, flowY + 20f * s);

        fontCode.setColor(CYAN_BRIGHT);
        fontCode.draw(batch, topic.visualTitle, contentX + 16f * s, visualY + visualH - 14f * s);
        fontCode.setColor(TEXT_DIM);
        fontCode.draw(batch, topic.visualFormula, contentX + 240f * s, visualY + visualH - 14f * s);
        fontCode.setColor(WHITE_PURE);
        drawCentered(fontCode, simPlaying ? "PAUSE" : "PLAY", playBtn.x + playBtn.width / 2f, playBtn.y + 16f * s);
        drawCentered(fontCode, "RESET", resetBtn.x + resetBtn.width / 2f, resetBtn.y + 16f * s);

        String[] colHeaders = { "01  READ", "02  WATCH IT", "03  TRY IT" };
        String[][] colBullets = { topic.step1Bullets, topic.step2Bullets, topic.step3Bullets };
        for (int i = 0; i < 3; i++) {
            float cx = contentX + i * (colW + colGap);
            fontCode.setColor(i == 0 ? CYAN_BRIGHT : (i == 1 ? AMBER_WARN : EMERALD_OK));
            fontCode.draw(batch, colHeaders[i], cx + 12f * s, keysY + keysH - 14f * s);
            fontSmall.setColor(TEXT_MUTED);
            for (int b = 0; b < colBullets[i].length; b++) {
                fontSmall.draw(batch, "- " + colBullets[i][b], cx + 12f * s, keysY + keysH - 36f * s - b * 30f * s, colW - 24f * s, Align.left, true);
            }
        }

        fontCode.setColor(EMERALD_OK);
        fontCode.draw(batch, "SIMULATION EXAMPLE: ", contentX + 12f * s, simBarY + 21f * s);
        fontSmall.setColor(WHITE_PURE);
        fontSmall.draw(batch, topic.simExample, contentX + 150f * s, simBarY + 21f * s, contentW - 166f * s, Align.left, true);

        fontCode.setColor(CYAN_BRIGHT);
        fontCode.draw(batch, "CURRICULUM INDEX", 14f * s, topY - 14f * s);
        fontSubTitle.setColor(WHITE_PURE);
        fontSubTitle.draw(batch, "LESSON NOTEBOOK", 14f * s, topY - 32f * s);
        fontSmall.setColor(searchQuery.isEmpty() ? TEXT_DIM : WHITE_PURE);
        boolean blink = ((int) (elapsed * 2.5f) % 2) == 0;
        String dispQuery = searchQuery.isEmpty() ? "Search a keyword..." : searchQuery + (searchFocused && blink ? "_" : "");
        fontSmall.draw(batch, dispQuery, searchBox.x + 10f * s, searchBox.y + 18f * s);

        for (int i = 0; i < filteredTopics.size(); i++) {
            Rectangle r = topicRects.get(i);
            if (r.y + r.height < 0 || r.y > searchBox.y - 4f * s) continue;
            fontSmall.setColor(i == selectedTopicIdx ? WHITE_PURE : TEXT_MUTED);
            fontSmall.draw(batch, filteredTopics.get(i).title, r.x + 12f * s, r.y + 20f * s);
        }

        if (logoTexture != null) {
            float ls = 26f * s;
            batch.draw(logoTexture, 16f * s, h - topBarH / 2f - ls / 2f, ls, ls);
        }
        fontHeader.setColor(WHITE_PURE);
        fontHeader.draw(batch, "PACKETGUARD", 48f * s, h - 11f * s);
        fontCode.setColor(CYAN_BRIGHT);
        drawCentered(fontCode, "<- CLOSE NOTEBOOK", closeBtn.x + closeBtn.width / 2f, closeBtn.y + 17f * s);

        for (int i = 0; i < 4; i++) {
            fontTab.setColor(i == activeMode ? WHITE_PURE : TEXT_DIM);
            drawCentered(fontTab, MODE_LABELS[i], modeTabs[i].x + modeTabs[i].width / 2f, modeTabs[i].y + 19f * s);
        }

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
            } else {
                for (int i = 0; i < 4; i++) {
                    if (modeTabs[i].contains(mousePos.x, mousePos.y)) activeMode = i;
                }
                for (int i = 0; i < topicRects.size(); i++) {
                    Rectangle r = topicRects.get(i);
                    if (r.y + r.height >= 0 && r.y <= searchBox.y - 4f * s && r.contains(mousePos.x, mousePos.y)) {
                        selectedTopicIdx = i;
                        contentScroll = 0f;
                        simProgress = 0f;
                    }
                }
            }
        }
    }

    private void drawTopicVisualization(Topic topic, float x, float y, float w, float h, float s, float pulse) {
        VisualType type = topic.visualType;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.012f, 0.032f, 0.054f, 0.92f);
        sr.rect(x, y, w, h);

        float cy = y + h / 2f;

        if (type == VisualType.WEIGHTED_GRAPH || type == VisualType.ASTAR_FRONTIER || type == VisualType.DIJKSTRA_VS_BFS || type == VisualType.SECURITY_GUARDS) {
            float sx = x + w * 0.14f;
            float m1 = x + w * 0.38f;
            float m2 = x + w * 0.62f;
            float ex = x + w * 0.86f;
            float top = cy + h * 0.28f;
            float bot = cy - h * 0.28f;

            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.10f + 0.10f * pulse);
            sr.circle(sx, cy, (14f + 10f * pulse) * s, 20);
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.10f + 0.10f * pulse);
            sr.circle(ex, cy, (14f + 10f * pulse) * s, 20);

            if (type == VisualType.ASTAR_FRONTIER) {
                sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.16f + 0.12f * pulse);
                sr.circle(m1, top, 24f * s, 16);
                sr.circle(m2, top, 24f * s, 16);
            }

            for (int p = 0; p < 3; p++) {
                float t = (simProgress + p * 0.33f) % 1f;
                float px = t < 0.33f ? MathUtils.lerp(sx, m1, t / 0.33f) : t < 0.66f ? MathUtils.lerp(m1, m2, (t - 0.33f) / 0.33f) : MathUtils.lerp(m2, ex, (t - 0.66f) / 0.34f);
                float py = t < 0.33f ? MathUtils.lerp(cy, top, t / 0.33f) : t < 0.66f ? top : MathUtils.lerp(top, cy, (t - 0.66f) / 0.34f);
                sr.setColor(ORANGE_ROUTE);
                sr.circle(px, py, 6.5f * s, 12);
            }

            sr.setColor(CYAN_BRIGHT);
            sr.circle(sx, cy, 10f * s, 16);
            sr.setColor(EMERALD_OK);
            sr.circle(ex, cy, 10f * s, 16);
            sr.setColor(type == VisualType.SECURITY_GUARDS ? RED_ALERT : AMBER_WARN);
            sr.circle(m1, bot, 9f * s, 12);
            sr.circle(m2, bot, 9f * s, 12);
        } else if (type == VisualType.FIFO_QUEUE || type == VisualType.DOUBLY_LINKED || type == VisualType.DDOS_FLOOD) {
            int count = type == VisualType.DDOS_FLOOD ? 8 : 5;
            float bw = Math.min(72f * s, (w - 80f * s) / count);
            float gap = 12f * s;
            float startX = x + (w - (count * bw + (count - 1) * gap)) / 2f;
            int active = (int) (simProgress * count) % count;
            for (int i = 0; i < count; i++) {
                float lift = (i == active) ? 4f * s * pulse : 0f;
                sr.setColor(i == active ? ORANGE_ROUTE : (type == VisualType.DDOS_FLOOD && i > 4 ? RED_ALERT : CYAN_DIM));
                sr.rect(startX + i * (bw + gap), cy - 18f * s + lift, bw, 36f * s);
            }
        } else if (type == VisualType.MIN_HEAP || type == VisualType.NARY_TREE || type == VisualType.TRIE_SEARCH) {
            float rx = x + w / 2f;
            float ry = y + h * 0.78f;
            float l1 = x + w * 0.28f;
            float r1 = x + w * 0.72f;
            float y1 = y + h * 0.48f;
            float y2 = y + h * 0.20f;
            sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.20f + 0.12f * pulse);
            sr.circle(rx, ry, 20f * s, 16);
            sr.setColor(EMERALD_OK);
            sr.circle(rx, ry, 13f * s, 16);
            sr.setColor(CYAN_BRIGHT);
            sr.circle(l1, y1, 11f * s, 16);
            sr.circle(rx, y1, 11f * s, 16);
            sr.circle(r1, y1, 11f * s, 16);
            sr.setColor(AMBER_WARN);
            sr.circle(x + w * 0.18f, y2, 9f * s, 12);
            sr.circle(x + w * 0.38f, y2, 9f * s, 12);
            sr.circle(x + w * 0.62f, y2, 9f * s, 12);
            sr.circle(x + w * 0.82f, y2, 9f * s, 12);
        } else if (type == VisualType.COMPLEXITY_CHART) {
            float[] heights = { 0.16f, 0.30f, 0.56f, 0.74f, 0.92f };
            Color[] colors = { EMERALD_OK, CYAN_BRIGHT, CYAN_DIM, AMBER_WARN, RED_ALERT };
            float bw = (w - 140f * s) / 5f;
            for (int i = 0; i < 5; i++) {
                float bh = (h - 32f * s) * heights[i] * (0.72f + 0.28f * MathUtils.sin(elapsed * 2.5f + i));
                sr.setColor(colors[i]);
                sr.rect(x + 40f * s + i * (bw + 16f * s), y + 14f * s, bw, bh);
            }
        } else {
            sr.setColor(RED_ALERT);
            sr.rect(x + w * 0.18f, cy - 16f * s, 60f * s, 32f * s);
            sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.75f + 0.25f * pulse);
            sr.rect(x + w * 0.46f, cy - 22f * s, 72f * s, 44f * s);
            sr.setColor(EMERALD_OK);
            sr.rect(x + w * 0.74f, cy - 16f * s, 60f * s, 32f * s);
        }
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_DIM);
        sr.rect(x, y, w, h);

        if (type == VisualType.WEIGHTED_GRAPH || type == VisualType.ASTAR_FRONTIER || type == VisualType.DIJKSTRA_VS_BFS || type == VisualType.SECURITY_GUARDS) {
            float sx = x + w * 0.14f, m1 = x + w * 0.38f, m2 = x + w * 0.62f, ex = x + w * 0.86f;
            float top = cy + h * 0.28f, bot = cy - h * 0.28f;
            sr.setColor(ORANGE_ROUTE);
            sr.line(sx, cy, m1, top);
            sr.line(m1, top, m2, top);
            sr.line(m2, top, ex, cy);
            sr.setColor(CYAN_BRIGHT);
            sr.line(sx, cy, m1, bot);
            sr.line(m1, bot, m2, bot);
            sr.line(m2, bot, ex, cy);
        } else if (type == VisualType.MIN_HEAP || type == VisualType.NARY_TREE || type == VisualType.TRIE_SEARCH) {
            float rx = x + w / 2f, ry = y + h * 0.78f;
            float l1 = x + w * 0.28f, r1 = x + w * 0.72f, y1 = y + h * 0.48f, y2 = y + h * 0.20f;
            sr.setColor(CYAN_BRIGHT);
            sr.line(rx, ry, l1, y1);
            sr.line(rx, ry, rx, y1);
            sr.line(rx, ry, r1, y1);
            sr.line(l1, y1, x + w * 0.18f, y2);
            sr.line(l1, y1, x + w * 0.38f, y2);
            sr.line(r1, y1, x + w * 0.62f, y2);
            sr.line(r1, y1, x + w * 0.82f, y2);
        }
        sr.end();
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
    }
}
