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

    private static final String LOGO_PATH = "PacketGuardAssets/Logo & Assets/PacketGuard Logo.png";

    private final List<Topic> allTopics;
    private final List<Topic> filteredTopics = new ArrayList<>();
    private int selectedTopicIdx = 0;
    private int activeMode = 1;

    private String searchQuery = "";
    private boolean searchFocused = false;

    private float elapsed = 0f;
    private float simProgress = 0f;
    private boolean simPlaying = true;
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

    private static final Color BG_DEEP      = new Color(0.015f, 0.036f, 0.062f, 1f);
    private static final Color BG_SIDEBAR   = new Color(0.018f, 0.048f, 0.082f, 0.98f);
    private static final Color PANEL_DARK   = new Color(0.024f, 0.066f, 0.106f, 0.95f);
    private static final Color PANEL_ALT    = new Color(0.016f, 0.046f, 0.078f, 0.96f);
    private static final Color CALLOUT_BG   = new Color(0.075f, 0.055f, 0.022f, 0.95f);
    private static final Color CYAN_BRIGHT  = new Color(0.32f, 0.85f, 1f, 1f);
    private static final Color CYAN_DIM     = new Color(0.18f, 0.48f, 0.64f, 0.72f);
    private static final Color EMERALD_OK   = new Color(0.18f, 0.90f, 0.64f, 1f);
    private static final Color AMBER_WARN   = new Color(1.00f, 0.78f, 0.18f, 1f);
    private static final Color ORANGE_ROUTE = new Color(1.00f, 0.48f, 0.22f, 1f);
    private static final Color RED_ALERT    = new Color(0.95f, 0.28f, 0.34f, 1f);
    private static final Color PURPLE_MITM  = new Color(0.68f, 0.32f, 0.92f, 1f);
    private static final Color WHITE_PURE   = new Color(0.95f, 0.98f, 1f, 1f);
    private static final Color TEXT_MUTED   = new Color(0.68f, 0.80f, 0.88f, 1f);
    private static final Color TEXT_DIM     = new Color(0.46f, 0.58f, 0.68f, 1f);

    private static final String[] MODE_CODES = { "10+", "CS", "EDU", "ST" };
    private static final String[] MODE_LABELS = {
        "YOUNG LEARNER", "CS / IT STUDENT", "EDUCATOR", "STRATEGY GAMER"
    };
    private static final String[] MODE_SUBS = {
        "Ages 10+ visual play", "Graphs, heaps & hashing", "Live lectures & step mode", "Replayability & detours"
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
                    sidebarScroll = MathUtils.clamp(sidebarScroll + amountY * 34f, 0f, 520f);
                } else {
                    targetContentScroll = MathUtils.clamp(targetContentScroll + amountY * 52f, 0f, 760f);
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
        targetContentScroll = 0f;
        sidebarScroll = 0f;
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

        fontHeader.getData().setScale(1.18f * s);
        fontTitle.getData().setScale(2.35f * s);
        fontTab.getData().setScale(0.72f * s);
        fontSubTitle.getData().setScale(0.95f * s);
        fontBody.getData().setScale(0.78f * s);
        fontSmall.getData().setScale(0.70f * s);
        fontCode.getData().setScale(0.62f * s);

        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);

        ScreenUtils.clear(BG_DEEP);
        camera.update();
        sr.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        float topBarH = 44f * s;
        float tabBarH = 52f * s;
        float sideW   = Math.min(258f * s, w * 0.215f);
        float contentX = sideW + 30f * s;
        float contentW = Math.min(w - sideW - 60f * s, 960f * s);
        float topY = h - topBarH - tabBarH;

        Topic topic = filteredTopics.isEmpty() ? allTopics.get(0) : filteredTopics.get(selectedTopicIdx);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        float scanY = h - ((elapsed * 78f * s) % (h + 80f)) + 40f;
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.025f);
        sr.rect(sideW, scanY - 22f * s, w - sideW, 44f * s);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.026f);
        float gs = 44f * s;
        for (float x = sideW; x <= w; x += gs) sr.line(x, 0, x, h);
        for (float y = 0; y <= h; y += gs) sr.line(sideW, y, w, y);
        sr.end();

        float curY = topY - 20f * s + contentScroll;
        float headerBlockH = 98f * s;
        float modeCardH = 88f * s;
        float modeCardY = curY - headerBlockH - modeCardH;
        float flowCardH = 66f * s;
        float flowCardY = modeCardY - 12f * s - flowCardH;
        float visualH = 236f * s;
        float visualY = flowCardY - 12f * s - visualH;
        float infoRowH = 74f * s;
        float infoRowY = visualY - 12f * s - infoRowH;
        float calloutH = 44f * s;
        float calloutY = infoRowY - 12f * s - calloutH;
        float footRowH = 66f * s;
        float footRowY = calloutY - 12f * s - footRowH;
        float tacHeaderY = footRowY - 26f * s;
        float keysH = 162f * s;
        float keysY = tacHeaderY - 18f * s - keysH;
        float simBarH = 34f * s;
        float simBarY = keysY - 12f * s - simBarH;
        float tipBarH = 32f * s;
        float tipBarY = simBarY - 8f * s - tipBarH;
        float navBarH = 42f * s;
        float navBarY = tipBarY - 14f * s - navBarH;

        float bxW = 92f * s;
        float bxH = 32f * s;
        float flowGap = 28f * s;
        float totalFlowW = bxW * 3f + flowGap * 2f;
        float flowX = contentX + (contentW - totalFlowW) / 2f;
        float flowY = flowCardY + (flowCardH - bxH) / 2f;

        float halfGap = 12f * s;
        float halfW = (contentW - halfGap) / 2f;
        float colGap = 12f * s;
        float colW = (contentW - 2f * colGap) / 3f;

        float indexCardH = 66f * s;
        float indexCardY = 14f * s;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(PANEL_DARK);
        drawChamferFill(contentX, modeCardY, contentW, modeCardH, 6f * s);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.70f + 0.30f * pulse);
        sr.rect(contentX, modeCardY, 3f * s, modeCardH);

        sr.setColor(PANEL_ALT);
        drawChamferFill(contentX, flowCardY, contentW, flowCardH, 6f * s);
        sr.setColor(0.20f, 0.08f, 0.08f, 0.96f);
        sr.rect(flowX, flowY, bxW, bxH);
        sr.setColor(0.20f, 0.14f, 0.04f, 0.96f);
        sr.rect(flowX + bxW + flowGap, flowY, bxW, bxH);
        sr.setColor(0.04f, 0.18f, 0.24f, 0.96f);
        sr.rect(flowX + 2f * (bxW + flowGap), flowY, bxW, bxH);

        float flowDot1 = flowX + bxW + ((elapsed * 52f * s) % flowGap);
        float flowDot2 = flowX + 2f * bxW + flowGap + ((elapsed * 52f * s) % flowGap);
        sr.setColor(AMBER_WARN);
        sr.circle(flowDot1, flowY + bxH / 2f, 2.8f * s, 10);
        sr.setColor(CYAN_BRIGHT);
        sr.circle(flowDot2, flowY + bxH / 2f, 2.8f * s, 10);

        sr.setColor(PANEL_ALT);
        drawChamferFill(contentX, visualY, contentW, visualH, 6f * s);
        playBtn.set(contentX + contentW - 146f * s, visualY + visualH - 36f * s, 68f * s, 24f * s);
        resetBtn.set(contentX + contentW - 72f * s, visualY + visualH - 36f * s, 58f * s, 24f * s);
        sr.setColor(simPlaying ? new Color(0.10f, 0.36f, 0.48f, 0.95f) : new Color(0.05f, 0.16f, 0.24f, 0.95f));
        sr.rect(playBtn.x, playBtn.y, playBtn.width, playBtn.height);
        sr.setColor(new Color(0.05f, 0.14f, 0.20f, 0.95f));
        sr.rect(resetBtn.x, resetBtn.y, resetBtn.width, resetBtn.height);

        sr.setColor(PANEL_DARK);
        sr.rect(contentX, infoRowY, halfW, infoRowH);
        sr.rect(contentX + halfW + halfGap, infoRowY, halfW, infoRowH);
        sr.setColor(CYAN_BRIGHT);
        sr.rect(contentX, infoRowY, 3f * s, infoRowH);
        sr.setColor(EMERALD_OK);
        sr.rect(contentX + halfW + halfGap, infoRowY, 3f * s, infoRowH);

        sr.setColor(CALLOUT_BG);
        sr.rect(contentX, calloutY, contentW, calloutH);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.75f + 0.25f * pulse);
        sr.rect(contentX, calloutY, 3.5f * s, calloutH);

        sr.setColor(PANEL_DARK);
        sr.rect(contentX, footRowY, halfW, footRowH);
        sr.rect(contentX + halfW + halfGap, footRowY, halfW, footRowH);

        for (int i = 0; i < 3; i++) {
            float cx = contentX + i * (colW + colGap);
            sr.setColor(PANEL_DARK);
            sr.rect(cx, keysY, colW, keysH);
            Color dc = i == 0 ? CYAN_BRIGHT : (i == 1 ? AMBER_WARN : EMERALD_OK);
            sr.setColor(dc);
            sr.rect(cx, keysY + keysH - 2.5f * s, colW, 2.5f * s);
            sr.setColor(dc.r, dc.g, dc.b, 0.20f + 0.14f * pulse);
            drawDiamondFilled(cx + 18f * s, keysY + keysH - 18f * s, 9f * s);
            for (int b = 0; b < 3; b++) {
                float by = keysY + keysH - 68f * s - b * 36f * s;
                sr.setColor(0.014f, 0.042f, 0.070f, 0.95f);
                sr.rect(cx + 10f * s, by, colW - 20f * s, 28f * s);
                sr.setColor(dc.r, dc.g, dc.b, 0.75f);
                sr.rect(cx + 10f * s, by, 2.5f * s, 28f * s);
            }
        }

        sr.setColor(0.020f, 0.062f, 0.098f, 0.94f);
        sr.rect(contentX, simBarY, contentW, simBarH);
        sr.setColor(AMBER_WARN);
        sr.rect(contentX, simBarY, 3.5f * s, simBarH);

        sr.setColor(0.018f, 0.048f, 0.078f, 0.94f);
        sr.rect(contentX, tipBarY, contentW, tipBarH);
        sr.setColor(EMERALD_OK);
        sr.rect(contentX, tipBarY, 3.5f * s, tipBarH);

        prevBtn.set(contentX, navBarY + 6f * s, 112f * s, 30f * s);
        nextBtn.set(contentX + contentW - 112f * s, navBarY + 6f * s, 112f * s, 30f * s);
        sr.setColor(prevBtn.contains(mousePos.x, mousePos.y) ? new Color(0.08f, 0.24f, 0.36f, 0.95f) : PANEL_DARK);
        sr.rect(prevBtn.x, prevBtn.y, prevBtn.width, prevBtn.height);
        sr.setColor(nextBtn.contains(mousePos.x, mousePos.y) ? new Color(0.08f, 0.28f, 0.40f, 0.95f) : PANEL_DARK);
        sr.rect(nextBtn.x, nextBtn.y, nextBtn.width, nextBtn.height);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_DIM);
        drawChamferRect(contentX, modeCardY, contentW, modeCardH, 6f * s);
        drawChamferRect(contentX, flowCardY, contentW, flowCardH, 6f * s);
        drawChamferRect(contentX, visualY, contentW, visualH, 6f * s);
        sr.rect(contentX, infoRowY, halfW, infoRowH);
        sr.rect(contentX + halfW + halfGap, infoRowY, halfW, infoRowH);
        sr.rect(contentX, footRowY, halfW, footRowH);
        sr.rect(contentX + halfW + halfGap, footRowY, halfW, footRowH);

        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.65f);
        sr.rect(contentX, calloutY, contentW, calloutH);

        sr.setColor(RED_ALERT);
        sr.rect(flowX, flowY, bxW, bxH);
        sr.setColor(AMBER_WARN);
        sr.rect(flowX + bxW + flowGap, flowY, bxW, bxH);
        sr.setColor(CYAN_BRIGHT);
        sr.rect(flowX + 2f * (bxW + flowGap), flowY, bxW, bxH);
        sr.setColor(TEXT_DIM);
        sr.line(flowX + bxW + 4f * s, flowY + bxH / 2f, flowX + bxW + flowGap - 4f * s, flowY + bxH / 2f);
        sr.line(flowX + 2f * bxW + flowGap + 4f * s, flowY + bxH / 2f, flowX + 2f * (bxW + flowGap) - 4f * s, flowY + bxH / 2f);

        sr.setColor(CYAN_BRIGHT);
        sr.rect(playBtn.x, playBtn.y, playBtn.width, playBtn.height);
        sr.setColor(TEXT_DIM);
        sr.rect(resetBtn.x, resetBtn.y, resetBtn.width, resetBtn.height);

        for (int i = 0; i < 3; i++) {
            float cx = contentX + i * (colW + colGap);
            Color dc = i == 0 ? CYAN_BRIGHT : (i == 1 ? AMBER_WARN : EMERALD_OK);
            sr.setColor(CYAN_DIM);
            sr.rect(cx, keysY, colW, keysH);
            sr.setColor(dc);
            drawDiamondLine(cx + 18f * s, keysY + keysH - 18f * s, 9f * s);
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.16f);
            for (int b = 0; b < 3; b++) {
                float by = keysY + keysH - 68f * s - b * 36f * s;
                sr.rect(cx + 10f * s, by, colW - 20f * s, 28f * s);
            }
        }
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.45f);
        sr.rect(contentX, simBarY, contentW, simBarH);
        sr.setColor(EMERALD_OK.r, EMERALD_OK.g, EMERALD_OK.b, 0.40f);
        sr.rect(contentX, tipBarY, contentW, tipBarH);
        sr.setColor(CYAN_DIM);
        sr.rect(prevBtn.x, prevBtn.y, prevBtn.width, prevBtn.height);
        sr.setColor(CYAN_BRIGHT);
        sr.rect(nextBtn.x, nextBtn.y, nextBtn.width, nextBtn.height);
        sr.end();

        drawTopicVisualization(topic, contentX + 16f * s, visualY + 14f * s, contentW - 32f * s, visualH - 56f * s, s, pulse);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(BG_SIDEBAR);
        sr.rect(0, 0, sideW, topY);

        searchBox.set(14f * s, topY - 82f * s, sideW - 28f * s, 28f * s);
        sr.setColor(0.012f, 0.032f, 0.056f, 0.98f);
        sr.rect(searchBox.x, searchBox.y, searchBox.width, searchBox.height);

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
                sr.setColor(0.06f, 0.20f, 0.32f, 0.95f);
                sr.rect(r.x, r.y, r.width, r.height);
                sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.65f + 0.35f * pulse);
                sr.rect(r.x, r.y, 3.5f * s, r.height);
            } else if (hov) {
                sr.setColor(0.04f, 0.12f, 0.19f, 0.85f);
                sr.rect(r.x, r.y, r.width, r.height);
            }
        }

        sr.setColor(0.014f, 0.042f, 0.072f, 0.98f);
        sr.rect(12f * s, indexCardY, sideW - 24f * s, indexCardH);
        sr.setColor(AMBER_WARN.r, AMBER_WARN.g, AMBER_WARN.b, 0.70f + 0.30f * slowPulse);
        sr.rect(12f * s, indexCardY + indexCardH - 2.5f * s, sideW - 24f * s, 2.5f * s);

        sr.setColor(0.012f, 0.030f, 0.052f, 0.98f);
        sr.rect(0, h - topBarH, w, topBarH);
        sr.setColor(0.016f, 0.042f, 0.072f, 0.98f);
        sr.rect(0, topY, w, tabBarH);

        float tabAreaX = sideW + 16f * s;
        float tabW = (w - tabAreaX - 18f * s) / 4f;
        for (int i = 0; i < 4; i++) {
            float tx = tabAreaX + i * tabW;
            float ty = topY + 7f * s;
            modeTabs[i].set(tx + 4f * s, ty, tabW - 8f * s, tabBarH - 14f * s);
            if (i == activeMode) {
                sr.setColor(0.06f, 0.22f, 0.34f, 0.95f);
                sr.rect(modeTabs[i].x, modeTabs[i].y, modeTabs[i].width, modeTabs[i].height);
                sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.70f + 0.30f * pulse);
                sr.rect(modeTabs[i].x, modeTabs[i].y, modeTabs[i].width, 2f * s);
            } else {
                sr.setColor(0.02f, 0.055f, 0.09f, 0.85f);
                sr.rect(modeTabs[i].x, modeTabs[i].y, modeTabs[i].width, modeTabs[i].height);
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
        sr.rect(searchBox.x, searchBox.y, searchBox.width, searchBox.height);
        sr.setColor(CYAN_DIM);
        sr.rect(12f * s, indexCardY, sideW - 24f * s, indexCardH);
        sr.setColor(TEXT_DIM);
        sr.circle(w - 22f * s, 18f * s, 11f * s, 20);
        for (int i = 0; i < 4; i++) {
            Rectangle r = modeTabs[i];
            sr.setColor(i == activeMode ? CYAN_BRIGHT : new Color(0.14f, 0.28f, 0.38f, 0.65f));
            sr.rect(r.x, r.y, r.width, r.height);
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
            fontCode.draw(batch, "-  " + topic.kicker, contentX, curY);
            fontCode.setColor(TEXT_DIM);
            int displayIndex = filteredTopics.isEmpty() ? 1 : selectedTopicIdx + 1;
            String counter = String.format("PAGE %02d / %02d", displayIndex, filteredTopics.isEmpty() ? allTopics.size() : filteredTopics.size());
            drawRightAligned(fontCode, counter, contentX + contentW, curY);

            fontTitle.setColor(WHITE_PURE);
            fontTitle.draw(batch, topic.title, contentX, curY - 16f * s);
            fontBody.setColor(TEXT_MUTED);
            fontBody.draw(batch, topic.subtitle, contentX, curY - 64f * s, contentW * 0.88f, Align.left, true);

            String modeKicker = activeMode == 0
                ? "YOUNG LEARNER (10+) MODE"
                : activeMode == 1
                    ? "CS / IT STUDY MODE"
                    : activeMode == 2
                        ? "EDUCATOR (EDU) MODE"
                        : "STRATEGY GAMER (ST) MODE";
            String modeHead = activeMode == 0 ? topic.studentHeadline : activeMode == 1 ? topic.conceptHeadline : activeMode == 2 ? topic.teacherHeadline : topic.strategyHeadline;
            String modeBody = activeMode == 0 ? topic.studentDesc : activeMode == 1 ? topic.conceptDesc : activeMode == 2 ? topic.teacherDesc : topic.strategyDesc;

            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, modeKicker, contentX + 16f * s, modeCardY + modeCardH - 12f * s);
            fontSubTitle.setColor(WHITE_PURE);
            fontSubTitle.draw(batch, modeHead, contentX + 16f * s, modeCardY + modeCardH - 30f * s, halfW - 24f * s, Align.left, true);
            fontCode.setColor(EMERALD_OK);
            fontCode.draw(batch, "Exam focus: " + topic.visualFormula, contentX + 16f * s, modeCardY + 18f * s);
            fontBody.setColor(TEXT_MUTED);
            fontBody.draw(batch, modeBody, contentX + halfW + 10f * s, modeCardY + modeCardH - 22f * s, halfW - 26f * s, Align.left, true);

            fontCode.setColor(RED_ALERT);
            drawCentered(fontCode, topic.flowLeft, flowX + bxW / 2f, flowY + 20f * s);
            fontCode.setColor(AMBER_WARN);
            drawCentered(fontCode, topic.flowMid, flowX + bxW + flowGap + bxW / 2f, flowY + 20f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, topic.flowRight, flowX + 2f * (bxW + flowGap) + bxW / 2f, flowY + 20f * s);

            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, "INTERACTIVE GAME VISUAL", contentX + 16f * s, visualY + visualH - 9f * s);
            fontSmall.setColor(WHITE_PURE);
            fontSmall.draw(batch, topic.visualTitle, contentX + 16f * s, visualY + visualH - 23f * s);
            fontCode.setColor(WHITE_PURE);
            drawCentered(fontCode, simPlaying ? "|| PAUSE" : "> PLAY", playBtn.x + playBtn.width / 2f, playBtn.y + 16f * s);
            drawCentered(fontCode, "REPLAY", resetBtn.x + resetBtn.width / 2f, resetBtn.y + 16f * s);

            drawVisualLabels(topic, contentX + 16f * s, visualY + 14f * s, contentW - 32f * s, visualH - 56f * s, s);

            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, topic.cardLeftTitle.toUpperCase(), contentX + 14f * s, infoRowY + infoRowH - 12f * s);
            fontSmall.setColor(TEXT_MUTED);
            fontSmall.draw(batch, topic.cardLeftBody, contentX + 14f * s, infoRowY + infoRowH - 30f * s, halfW - 28f * s, Align.left, true);

            fontCode.setColor(EMERALD_OK);
            fontCode.draw(batch, topic.cardRightTitle.toUpperCase(), contentX + halfW + halfGap + 14f * s, infoRowY + infoRowH - 12f * s);
            fontSmall.setColor(TEXT_MUTED);
            fontSmall.draw(batch, topic.cardRightBody, contentX + halfW + halfGap + 14f * s, infoRowY + infoRowH - 30f * s, halfW - 28f * s, Align.left, true);

            String calloutText = activeMode == 0 ? topic.calloutStudent : activeMode == 1 ? topic.calloutConcept : activeMode == 2 ? topic.calloutTeacher : topic.calloutStrategy;
            fontSmall.setColor(AMBER_WARN);
            fontSmall.draw(batch, calloutText, contentX + 16f * s, calloutY + calloutH - 14f * s, contentW - 32f * s, Align.left, true);

            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, topic.footLeftTitle.toUpperCase(), contentX + 14f * s, footRowY + footRowH - 12f * s);
            fontSmall.setColor(TEXT_MUTED);
            fontSmall.draw(batch, topic.footLeftBody, contentX + 14f * s, footRowY + footRowH - 30f * s, halfW - 28f * s, Align.left, true);

            fontCode.setColor(EMERALD_OK);
            fontCode.draw(batch, topic.footRightTitle.toUpperCase(), contentX + halfW + halfGap + 14f * s, footRowY + footRowH - 12f * s);
            fontSmall.setColor(TEXT_MUTED);
            fontSmall.draw(batch, topic.footRightBody, contentX + halfW + halfGap + 14f * s, footRowY + footRowH - 30f * s, halfW - 28f * s, Align.left, true);

            fontCode.setColor(CYAN_BRIGHT);
            fontCode.draw(batch, "TACTICAL DEEP DIVE", contentX, tacHeaderY);
            fontSubTitle.setColor(WHITE_PURE);
            fontSubTitle.draw(batch, "Learn it. Defend it. Apply it.", contentX + 138f * s, tacHeaderY + 2f * s);

            String[] colHeaders = { "HOW IT WORKS", "HOW TO DEFEND", "APPLY IN THE GAME" };
            String[][] colBullets = { topic.step1Bullets, topic.step2Bullets, topic.step3Bullets };
            for (int i = 0; i < 3; i++) {
                float cx = contentX + i * (colW + colGap);
                fontCode.setColor(i == 0 ? CYAN_BRIGHT : (i == 1 ? AMBER_WARN : EMERALD_OK));
                fontCode.draw(batch, colHeaders[i], cx + 32f * s, keysY + keysH - 12f * s);
                fontSmall.setColor(TEXT_MUTED);
                for (int b = 0; b < colBullets[i].length; b++) {
                    float by = keysY + keysH - 68f * s - b * 36f * s;
                    fontSmall.draw(batch, colBullets[i][b], cx + 18f * s, by + 20f * s, colW - 34f * s, Align.left, true);
                }
            }

            fontCode.setColor(AMBER_WARN);
            fontCode.draw(batch, "SIMULATION EXAMPLE: ", contentX + 12f * s, simBarY + 21f * s);
            fontSmall.setColor(WHITE_PURE);
            fontSmall.draw(batch, topic.simExample, contentX + 150f * s, simBarY + 21f * s, contentW - 166f * s, Align.left, true);

            fontCode.setColor(EMERALD_OK);
            fontCode.draw(batch, "PACKETBOT NOTE: ", contentX + 12f * s, tipBarY + 20f * s);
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
            } else if (nextBtn.contains(mousePos.x, mousePos.y) && !filteredTopics.isEmpty()) {
                selectedTopicIdx = (selectedTopicIdx + 1) % filteredTopics.size();
                targetContentScroll = 0f;
                simProgress = 0f;
            } else {
                for (int i = 0; i < 4; i++) {
                    if (modeTabs[i].contains(mousePos.x, mousePos.y)) activeMode = i;
                }
                for (int i = 0; i < topicRects.size(); i++) {
                    Rectangle r = topicRects.get(i);
                    if (r.y + r.height >= indexCardY + indexCardH + 6f * s && r.y <= searchBox.y - 4f * s && r.contains(mousePos.x, mousePos.y)) {
                        selectedTopicIdx = i;
                        targetContentScroll = 0f;
                        simProgress = 0f;
                    }
                }
            }
        }
    }

    private void drawTopicVisualization(Topic topic, float x, float y, float w, float h, float s, float pulse) {
        VisualType type = topic.visualType;
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.010f, 0.028f, 0.048f, 0.96f);
        sr.rect(x, y, w, h);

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
            float totalSeg = simProgress * segCount;
            int activeSeg = MathUtils.clamp((int) totalSeg, 0, segCount - 1);
            float localT = totalSeg - activeSeg;
            float ppx = MathUtils.lerp(pxPts[activeSeg], pxPts[activeSeg + 1], localT);
            float ppy = MathUtils.lerp(pyPts[activeSeg], pyPts[activeSeg + 1], localT);

            sr.setColor(ORANGE_ROUTE.r, ORANGE_ROUTE.g, ORANGE_ROUTE.b, 0.30f);
            sr.circle(ppx, ppy, 11f * s, 14);
            sr.setColor(ORANGE_ROUTE);
            sr.circle(ppx, ppy, 5.5f * s, 12);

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

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.05f);
        float cellW = w / 10f;
        float cellH = h / 4f;
        for (float gx = x; gx <= x + w + 1f; gx += cellW) sr.line(gx, y, gx, y + h);
        for (float gy = y; gy <= y + h + 1f; gy += cellH) sr.line(x, gy, x + w, gy);

        sr.setColor(CYAN_DIM);
        sr.rect(x, y, w, h);

        if (type == VisualType.COMPLEXITY_CHART) {
            float baseY = y + 32f * s;
            sr.setColor(CYAN_BRIGHT.r, CYAN_BRIGHT.g, CYAN_BRIGHT.b, 0.14f);
            for (int i = 0; i < 4; i++) {
                float gy = baseY + i * ((h - 62f * s) / 3f);
                sr.line(x + 24f * s, gy, x + w - 24f * s, gy);
            }
        } else if (type == VisualType.SYSTEM_LAYERS) {
            float bw = (w - 130f * s) / 4f;
            float bh = 54f * s;
            float by = cy - 6f * s;
            sr.setColor(CYAN_BRIGHT);
            for (int i = 0; i < 4; i++) {
                float bx = x + 28f * s + i * (bw + 24f * s);
                sr.rect(bx, by, bw, bh);
                if (i < 3) sr.line(bx + bw + 4f * s, by + bh / 2f, bx + bw + 20f * s, by + bh / 2f);
            }
            sr.setColor(EMERALD_OK);
            drawDashedLine(x + 28f * s, y + 36f * s, x + w - 28f * s, y + 36f * s, 6f * s, 4f * s);
        } else if (type == VisualType.BANDWIDTH_INVARIANTS) {
            float nodeY = cy + 6f * s;
            sr.setColor(AMBER_WARN);
            sr.rect(x + w * 0.36f, nodeY - 22f * s, w * 0.28f, 44f * s);
            sr.setColor(EMERALD_OK);
            sr.rect(x + w * 0.74f, nodeY - 18f * s, w * 0.18f, 36f * s);
        } else if (type == VisualType.RANSOMWARE || type == VisualType.DDOS_FLOOD || type == VisualType.MITM) {
            float laneY = cy - 4f * s;
            float laneL = x + w * 0.12f;
            float laneM = x + w * 0.46f;
            float laneR = x + w * 0.80f;
            sr.setColor(RED_ALERT);
            sr.line(laneL, laneY, laneM, laneY);
            sr.setColor(CYAN_BRIGHT);
            sr.line(laneM, laneY, laneR, laneY);
            for (int i = 0; i < 4; i++) {
                float dx = MathUtils.lerp(laneL, laneR, i / 3f);
                sr.setColor(i < 2 ? ORANGE_ROUTE : CYAN_BRIGHT);
                drawDiamondLine(dx, laneY, 6f * s);
            }
            if (type == VisualType.MITM) {
                sr.setColor(PURPLE_MITM);
                sr.rect(x + w * 0.44f - 36f * s, laneY - 14f * s, 72f * s, 28f * s);
            }
            sr.setColor(RED_ALERT);
            sr.rect(x + w - 146f * s, y + 18f * s, 132f * s, 20f * s);
        } else if (type == VisualType.DOUBLY_LINKED) {
            int count = 5;
            float bw = Math.min(92f * s, (w - 110f * s) / count);
            float bh = 46f * s;
            float gap = 14f * s;
            float startX = x + (w - (count * bw + (count - 1) * gap)) / 2f;
            for (int i = 0; i < count; i++) {
                float bx = startX + i * (bw + gap);
                float by = cy - bh / 2f + 6f * s;
                sr.setColor(i == 2 ? AMBER_WARN : CYAN_DIM);
                sr.rect(bx, by, bw, bh);
                if (i < count - 1) sr.line(bx + bw + 2f * s, by + bh / 2f, bx + bw + gap - 2f * s, by + bh / 2f);
            }
        } else if (type == VisualType.NARY_TREE) {
            float rx = x + w / 2f;
            float ry = y + h * 0.78f;
            float[] mx = { x + w * 0.20f, x + w * 0.50f, x + w * 0.80f };
            float my = y + h * 0.46f;
            float ly = y + h * 0.18f;
            sr.setColor(CYAN_BRIGHT);
            sr.rect(rx - 28f * s, ry - 20f * s, 56f * s, 40f * s);
            for (int i = 0; i < 3; i++) {
                drawDashedLine(rx, ry - 20f * s, mx[i], my + 13f * s, 6f * s, 4f * s);
                sr.rect(mx[i] - 52f * s, my - 13f * s, 104f * s, 26f * s);
                drawDashedLine(mx[i], my - 13f * s, x + w * (0.12f + (i * 2) * 0.152f), ly + 11f * s, 5f * s, 4f * s);
                drawDashedLine(mx[i], my - 13f * s, x + w * (0.12f + (i * 2 + 1) * 0.152f), ly + 11f * s, 5f * s, 4f * s);
            }
            sr.setColor(EMERALD_OK);
            float lw = 78f * s;
            for (int i = 0; i < 6; i++) {
                float lx = x + w * (0.12f + i * 0.152f);
                sr.rect(lx - lw / 2f, ly - 11f * s, lw, 22f * s);
            }
        } else if (type == VisualType.TRIE_SEARCH) {
            float rx = x + w / 2f, ry = y + h * 0.80f;
            sr.setColor(CYAN_BRIGHT);
            sr.circle(rx, ry, 18f * s, 20);
            sr.line(rx, ry - 18f * s, x + w * 0.30f, y + h * 0.50f + 15f * s);
            sr.line(rx, ry - 18f * s, x + w * 0.70f, y + h * 0.50f + 15f * s);
            sr.setColor(AMBER_WARN);
            sr.circle(x + w * 0.30f, y + h * 0.50f, 15f * s, 20);
            sr.circle(x + w * 0.70f, y + h * 0.50f, 15f * s, 20);
            sr.circle(x + w * 0.18f, y + h * 0.22f, 14f * s, 20);
            sr.circle(x + w * 0.42f, y + h * 0.22f, 14f * s, 20);
            sr.circle(x + w * 0.60f, y + h * 0.22f, 14f * s, 20);
            sr.circle(x + w * 0.82f, y + h * 0.22f, 14f * s, 20);
        } else if (type == VisualType.MIN_HEAP) {
            float rx = x + w / 2f, ry = y + h * 0.76f;
            float l1 = x + w * 0.32f, r1 = x + w * 0.68f, y1 = y + h * 0.46f, y2 = y + h * 0.20f;
            sr.setColor(CYAN_BRIGHT);
            sr.line(rx, ry, l1, y1);
            sr.line(rx, ry, r1, y1);
            sr.line(l1, y1, x + w * 0.20f, y2);
            sr.line(l1, y1, x + w * 0.42f, y2);
            sr.line(r1, y1, x + w * 0.58f, y2);
            sr.line(r1, y1, x + w * 0.80f, y2);
        } else if (type == VisualType.CRYPTO_HASHING) {
            float inX = x + w * 0.14f;
            float midX = x + w * 0.46f;
            float outX = x + w * 0.80f;
            float rowTop = cy + 28f * s;
            float rowBot = cy - 28f * s;

            sr.setColor(CYAN_BRIGHT);
            sr.rect(inX - 48f * s, rowTop - 16f * s, 96f * s, 32f * s);
            sr.line(inX + 48f * s, rowTop, midX - 44f * s, cy + 6f * s);
            sr.setColor(ORANGE_ROUTE);
            sr.rect(inX - 48f * s, rowBot - 16f * s, 96f * s, 32f * s);
            sr.line(inX + 48f * s, rowBot, midX - 44f * s, cy - 6f * s);
            sr.setColor(AMBER_WARN);
            sr.rect(midX - 44f * s, cy - 24f * s, 88f * s, 48f * s);
            sr.setColor(EMERALD_OK);
            sr.line(midX + 44f * s, cy + 6f * s, outX - 78f * s, rowTop);
            sr.rect(outX - 78f * s, rowTop - 16f * s, 156f * s, 32f * s);
            sr.setColor(RED_ALERT);
            sr.line(midX + 44f * s, cy - 6f * s, outX - 78f * s, rowBot);
            sr.rect(outX - 78f * s, rowBot - 16f * s, 156f * s, 32f * s);
        } else {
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
            sr.setColor(ORANGE_ROUTE);
            for (int i = 0; i < pxPts.length - 1; i++) {
                drawDashedLine(pxPts[i], pyPts[i], pxPts[i + 1], pyPts[i + 1], 8f * s, 5f * s);
            }
            float bx = x + cellW * 4.6f, by = y + cellH * 1.55f;
            sr.setColor(WHITE_PURE);
            sr.line(bx - 7f * s, by - 7f * s, bx + 7f * s, by + 7f * s);
            sr.line(bx - 7f * s, by + 7f * s, bx + 7f * s, by - 7f * s);
        }
        sr.end();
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
        } else if (type == VisualType.RANSOMWARE) {
            fontCode.setColor(RED_ALERT);
            drawCentered(fontCode, "ENCRYPTION", x + w * 0.44f, cy - 28f * s);
            drawCentered(fontCode, "ENCRYPTION BLOCKED", x + w - 80f * s, y + 32f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "CORE", x + w * 0.90f, cy - 30f * s);
        } else if (type == VisualType.MITM) {
            fontCode.setColor(WHITE_PURE);
            drawCentered(fontCode, "FALSE RELAY", x + w * 0.44f, cy);
            fontCode.setColor(RED_ALERT);
            drawCentered(fontCode, "SIGNATURE MISMATCH", x + w - 80f * s, y + 32f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "CORE", x + w * 0.90f, cy - 30f * s);
        } else if (type == VisualType.DDOS_FLOOD) {
            fontCode.setColor(RED_ALERT);
            drawCentered(fontCode, "8 FPS -> 3 FPS", x + w - 80f * s, y + 32f * s);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "CORE", x + w * 0.90f, cy - 30f * s);
        } else if (type == VisualType.DOUBLY_LINKED) {
            fontCode.setColor(TEXT_MUTED);
            drawCentered(fontCode, "prev <- CURRENT -> next  //  O(1) NAVIGATION", x + w / 2f, y + 28f * s);
        } else if (type == VisualType.NARY_TREE) {
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "FIREWALL", x + w / 2f, y + h * 0.78f - 12f * s);
            String[] mids = { "REINFORCED", "ADAPTIVE", "REFLECTIVE" };
            float[] mx = { x + w * 0.20f, x + w * 0.50f, x + w * 0.80f };
            for (int i = 0; i < 3; i++) drawCentered(fontCode, mids[i], mx[i], y + h * 0.46f + 4f * s);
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
            fontCode.setColor(AMBER_WARN);
            drawCentered(fontCode, "F=14", x + cellW * 4.2f, y + cellH * 0.45f);
            drawCentered(fontCode, "F=18", x + cellW * 6.5f, y + cellH * 2.75f);
            fontCode.setColor(CYAN_BRIGHT);
            drawCentered(fontCode, "CORE", x + cellW * 9.15f, y + cellH * 0.52f);
            fontCode.setColor(EMERALD_OK);
            drawCentered(fontCode, "RELAY", x + cellW * 2.9f, y + cellH * 0.48f);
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
    }
}