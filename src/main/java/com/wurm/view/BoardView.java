package com.wurm.view;

import com.wurm.model.Game;
import com.wurm.model.Player;
import com.wurm.model.SegmentPattern;
import com.wurm.model.Track;
import com.wurm.model.Worm;
import com.wurm.model.WormSegment;
import javafx.animation.AnimationTimer;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The race track view: lanes under a solid soil lid with cut-out viewing
 * windows and a finish opening. Worms are built from colored rectangular
 * segment nodes; a new segment slides into place with a TranslateTransition.
 */
public class BoardView extends StackPane {
    public static final double WIDTH = 960;
    public static final double HEIGHT = 420;
    private static final double START_X = 120;
    private static final double END_X = 900;
    private static final double LANE_HEIGHT = 66;
    private static final double LANE_GAP = 14;
    private static final double TOP_OFFSET = 66;
    private static final double WINDOW_HALF_WIDTH = 20;
    private static final double LID_INSET = 8;

    private static final Color[] CONFETTI_COLORS = {
            Color.web("#E53935"), Color.web("#FDD835"), Color.web("#1E88E5"),
            Color.web("#43A047"), Color.web("#EC407A"), Color.web("#FB8C00"),
            Color.web("#FFFFFF")
    };
    private static final double[] GRASS_FLOWER_X = {60, 190, 330, 470, 610, 750, 890};

    private final Game game;
    private final Track track;
    private final double unit;
    private final double lanesStartY;
    private final Map<Player, WormNode> wormNodes = new HashMap<>();
    private final Pane wormsLayer = new Pane();
    private final Canvas trackCanvas = new Canvas(WIDTH, HEIGHT);
    private final Canvas decorCanvas = new Canvas(WIDTH, HEIGHT);
    private final Canvas fxCanvas = new Canvas(WIDTH, HEIGHT);
    private final List<Confetti> confetti = new ArrayList<>();
    private final Random random = new Random();

    private Shape lid;
    private boolean fxDirty;
    private long lastNanos;

    private final Font labelFont = Font.font("Segoe UI", FontWeight.BOLD, 12);
    private final Font smallFont = Font.font("Segoe UI", FontWeight.NORMAL, 11);
    private final Font windowFont = Font.font("Segoe UI", FontWeight.BOLD, 12);

    public BoardView(Game game) {
        this.game = game;
        this.track = game.getTrack();
        this.unit = (END_X - START_X) / track.getFinishLine();

        int playerCount = game.getPlayers().size();
        double totalHeight = playerCount * LANE_HEIGHT + (playerCount - 1) * LANE_GAP;
        this.lanesStartY = TOP_OFFSET
                + Math.max(0, (HEIGHT - TOP_OFFSET - 20 - totalHeight) / 2.0);

        setPrefSize(WIDTH, HEIGHT);
        setMinSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);

        trackCanvas.setMouseTransparent(true);
        decorCanvas.setMouseTransparent(true);
        fxCanvas.setMouseTransparent(true);
        wormsLayer.setMouseTransparent(true);
        wormsLayer.setPrefSize(WIDTH, HEIGHT);

        Pane underPane = new Pane(trackCanvas, wormsLayer);
        underPane.setPrefSize(WIDTH, HEIGHT);
        underPane.setMinSize(WIDTH, HEIGHT);
        underPane.setMaxSize(WIDTH, HEIGHT);

        drawTrack();
        buildWorms();
        lid = buildLid();
        drawDecor();

        getChildren().addAll(underPane, lid, decorCanvas, fxCanvas);

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double dt = lastNanos == 0 ? 0 : (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;
                updateConfetti(Math.min(dt, 0.05));
            }
        };
        timer.start();
    }

    /**
     * Rebuilds the player's worm with the newly added segment and animates
     * that segment (plus the head) sliding forward into place.
     */
    public void animatePush(Player player, Runnable onFinished) {
        WormNode node = wormNodes.get(player);
        if (node == null) {
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }
        node.rebuild(true, onFinished);
    }

    /**
     * Rebuilds every worm node from the model without animation (used after
     * bet reward blocks are added to worms).
     */
    public void syncWorms() {
        for (WormNode node : wormNodes.values()) {
            node.rebuild(false, null);
        }
    }

    /**
     * Fades the soil lid out (peek) or back in.
     */
    public void setPeek(boolean peek) {
        AnimationHelper.fadeLid(lid, peek);
    }

    /**
     * Redraws labels on top of the soil lid (e.g. after bonus points change).
     */
    public void refreshDecor() {
        drawDecor();
    }

    /**
     * Spawns a burst of falling confetti above the board.
     */
    public void celebrate() {
        for (int i = 0; i < 160; i++) {
            Confetti c = new Confetti();
            c.x = random.nextDouble() * WIDTH;
            c.y = -20 - random.nextDouble() * HEIGHT * 0.8;
            c.vx = (random.nextDouble() - 0.5) * 120;
            c.vy = 90 + random.nextDouble() * 160;
            c.rot = random.nextDouble() * 360;
            c.vr = (random.nextDouble() - 0.5) * 540;
            c.size = 5 + random.nextDouble() * 7;
            c.color = CONFETTI_COLORS[random.nextInt(CONFETTI_COLORS.length)];
            confetti.add(c);
        }
        fxDirty = true;
    }

    private void updateConfetti(double dt) {
        if (confetti.isEmpty() && !fxDirty) {
            return;
        }
        Iterator<Confetti> it = confetti.iterator();
        while (it.hasNext()) {
            Confetti c = it.next();
            c.x += c.vx * dt;
            c.y += c.vy * dt;
            c.rot += c.vr * dt;
            if (c.y > HEIGHT + 30) {
                it.remove();
            }
        }
        GraphicsContext g = fxCanvas.getGraphicsContext2D();
        g.clearRect(0, 0, WIDTH, HEIGHT);
        for (Confetti c : confetti) {
            g.save();
            g.translate(c.x, c.y);
            g.rotate(c.rot);
            g.setFill(c.color);
            g.fillRect(-c.size / 2, -c.size / 3, c.size, c.size * 0.66);
            g.restore();
        }
        if (confetti.isEmpty()) {
            fxDirty = false;
        }
    }

    private double lanesBottom() {
        int n = game.getPlayers().size();
        return lanesStartY + n * LANE_HEIGHT + (n - 1) * LANE_GAP;
    }

    private void drawTrack() {
        GraphicsContext g = trackCanvas.getGraphicsContext2D();
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#6D4C41")), new Stop(1, Color.web("#4E342E"))));
        g.fillRoundRect(0, 0, WIDTH, HEIGHT, 28, 28);

        int finishLine = track.getFinishLine();
        int playerCount = game.getPlayers().size();
        for (int i = 0; i < playerCount; i++) {
            double laneY = lanesStartY + i * (LANE_HEIGHT + LANE_GAP);
            double centerY = laneY + LANE_HEIGHT / 2;

            g.setFill(Color.web("#A9744F"));
            g.fillRoundRect(14, laneY, WIDTH - 28, LANE_HEIGHT, 24, 24);
            g.setStroke(Color.web("#7B4F2E"));
            g.setLineWidth(2.5);
            g.strokeRoundRect(14, laneY, WIDTH - 28, LANE_HEIGHT, 24, 24);

            g.setFill(Color.rgb(255, 255, 255, 0.08));
            for (int k = 0; k < 28; k++) {
                double dx = 30 + ((k * 97) % (int) (WIDTH - 60));
                double dy = laneY + 10 + ((k * 53) % (int) (LANE_HEIGHT - 20));
                g.fillOval(dx, dy, 3, 3);
            }

            // subtle bands marking where the viewing windows are
            for (int w = 0; w < track.getWindowCount(); w++) {
                double wx = START_X + track.getWindowPosition(w) * unit;
                g.setFill(Color.rgb(255, 255, 255, 0.10));
                g.fillRect(wx - WINDOW_HALF_WIDTH, laneY + 2,
                        WINDOW_HALF_WIDTH * 2, LANE_HEIGHT - 4);
            }

            g.setFill(Color.rgb(255, 255, 255, 0.30));
            for (int pos = 0; pos <= finishLine; pos++) {
                double x = START_X + pos * unit;
                g.fillOval(x - 2, centerY - 2, 4, 4);
            }

            g.setStroke(Color.rgb(255, 255, 255, 0.45));
            g.setLineWidth(2);
            g.setLineDashes(4, 4);
            g.strokeLine(START_X, laneY + 10, START_X, laneY + LANE_HEIGHT - 10);

            g.setStroke(Color.rgb(255, 255, 255, 0.8));
            g.setLineWidth(3);
            g.setLineDashes(6, 4);
            g.strokeLine(END_X, laneY + 8, END_X, laneY + LANE_HEIGHT - 8);
            g.setLineDashes();

            drawFinishFlower(g, END_X + 30, centerY);
        }
    }

    private void buildWorms() {
        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            double laneY = lanesStartY + i * (LANE_HEIGHT + LANE_GAP);
            WormNode node = new WormNode(player);
            node.relocate(START_X, laneY + LANE_HEIGHT / 2);
            node.rebuild(false, null);
            wormNodes.put(player, node);
            wormsLayer.getChildren().add(node);
        }
    }

    private Shape buildLid() {
        double lidX = LID_INSET;
        double lidY = LID_INSET;
        double lidW = WIDTH - 2 * LID_INSET;
        double lidH = HEIGHT - 2 * LID_INSET;
        Shape shape = new Rectangle(lidX, lidY, lidW, lidH);

        double lanesTop = lanesStartY - 8;
        double lanesBottom = lanesBottom() + 8;

        for (int i = 0; i < track.getWindowCount(); i++) {
            double cx = START_X + track.getWindowPosition(i) * unit;
            double holeX = Math.max(lidX + 4, cx - WINDOW_HALF_WIDTH);
            double holeW = Math.min(WINDOW_HALF_WIDTH * 2, lidX + lidW - 4 - holeX);
            Rectangle hole = new Rectangle(holeX, lanesTop, holeW, lanesBottom - lanesTop);
            shape = Shape.subtract(shape, hole);
        }

        double finishHoleX = END_X - 10;
        Rectangle finishHole = new Rectangle(finishHoleX, lanesTop,
                lidX + lidW - 4 - finishHoleX, lanesBottom - lanesTop);
        shape = Shape.subtract(shape, finishHole);

        shape.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#A1887F")),
                new Stop(1, Color.web("#795548"))));
        shape.setStroke(Color.web("#5D4037"));
        shape.setStrokeWidth(3);
        return shape;
    }

    private void drawDecor() {
        GraphicsContext g = decorCanvas.getGraphicsContext2D();
        g.clearRect(0, 0, WIDTH, HEIGHT);

        // grass strip on the top of the lid
        double lidX = LID_INSET;
        double lidW = WIDTH - 2 * LID_INSET;
        g.setFill(Color.web("#7CB342"));
        g.fillRoundRect(lidX, LID_INSET, lidW, 46, 22, 22);
        g.fillRect(lidX, 26, lidW, 24);
        g.setFill(Color.web("#689F38"));
        g.fillRect(lidX, 44, lidW, 5);
        for (int i = 0; i < GRASS_FLOWER_X.length; i++) {
            drawMiniFlower(g, GRASS_FLOWER_X[i], 24,
                    i % 2 == 0 ? Color.web("#FFFFFF") : Color.web("#FFEB3B"));
        }

        double lanesTop = lanesStartY - 8;
        double lanesBottom = lanesBottom() + 8;

        // viewing window frames and labels
        for (int i = 0; i < track.getWindowCount(); i++) {
            double cx = START_X + track.getWindowPosition(i) * unit;
            double holeX = Math.max(LID_INSET + 4, cx - WINDOW_HALF_WIDTH);
            double holeW = Math.min(WINDOW_HALF_WIDTH * 2, WIDTH - LID_INSET - 4 - holeX);
            g.setStroke(Color.web("#FFF3E0"));
            g.setLineWidth(2.5);
            g.strokeRoundRect(holeX, lanesTop, holeW, lanesBottom - lanesTop, 10, 10);
            g.setFill(Color.web("#FFF8E1"));
            g.setFont(windowFont);
            g.setTextAlign(TextAlignment.CENTER);
            g.setTextBaseline(VPos.BOTTOM);
            g.fillText("Window " + (i + 1) + " - " + track.getWindowPosition(i),
                    cx, lanesTop - 5);
        }

        // finish opening frame and label
        double finishHoleX = END_X - 10;
        double finishHoleW = (WIDTH - LID_INSET - 4) - finishHoleX;
        g.setStroke(Color.web("#FFF3E0"));
        g.setLineWidth(2.5);
        g.strokeRoundRect(finishHoleX, lanesTop, finishHoleW, lanesBottom - lanesTop, 10, 10);
        g.setFill(Color.web("#FFF8E1"));
        g.setFont(windowFont);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.BOTTOM);
        g.fillText("Finish " + track.getFinishLine(),
                finishHoleX + finishHoleW / 2, lanesTop - 5);

        // compost / start marker
        g.setStroke(Color.rgb(255, 248, 225, 0.55));
        g.setLineWidth(2);
        g.setLineDashes(4, 4);
        g.strokeLine(START_X, lanesTop, START_X, lanesBottom);
        g.setLineDashes();
        g.setFill(Color.web("#FFF8E1"));
        g.setFont(smallFont);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.BOTTOM);
        g.fillText("Start 0", START_X, lanesTop - 5);

        // player lane labels
        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            double laneY = lanesStartY + i * (LANE_HEIGHT + LANE_GAP);
            double centerY = laneY + LANE_HEIGHT / 2;

            g.setFill(UiColors.player(i));
            g.fillOval(20, centerY - 20, 14, 14);
            g.setStroke(UiColors.playerDark(i));
            g.setLineWidth(1.5);
            g.strokeOval(20, centerY - 20, 14, 14);

            g.setFill(Color.web("#FFF8E1"));
            g.setFont(labelFont);
            g.setTextAlign(TextAlignment.LEFT);
            g.setTextBaseline(VPos.CENTER);
            g.fillText(truncate(player.getName(), 9), 40, centerY - 10);

            g.setFill(Color.rgb(255, 248, 225, 0.85));
            g.setFont(smallFont);
            g.fillText("Bonus " + player.getBonusPoints(), 40, centerY + 9);
        }
    }

    private void drawMiniFlower(GraphicsContext g, double cx, double cy, Color petal) {
        g.setFill(petal);
        for (int k = 0; k < 5; k++) {
            double angle = Math.toRadians(k * 72 - 90);
            double px = cx + Math.cos(angle) * 5;
            double py = cy + Math.sin(angle) * 5;
            g.fillOval(px - 4, py - 4, 8, 8);
        }
        g.setFill(Color.web("#FBC02D"));
        g.fillOval(cx - 3, cy - 3, 6, 6);
    }

    private void drawFinishFlower(GraphicsContext g, double cx, double cy) {
        Color petal = Color.web("#FF80AB");
        Color petalDark = Color.web("#F06292");
        double orbit = 9;
        for (int k = 0; k < 6; k++) {
            double angle = Math.toRadians(k * 60);
            double px = cx + Math.cos(angle) * orbit;
            double py = cy + Math.sin(angle) * orbit;
            g.setFill(k % 2 == 0 ? petal : petalDark);
            g.fillOval(px - 7, py - 7, 14, 14);
        }
        g.setFill(Color.web("#FFD54F"));
        g.fillOval(cx - 6, cy - 6, 12, 12);
        g.setStroke(Color.web("#F9A825"));
        g.setLineWidth(1.5);
        g.strokeOval(cx - 6, cy - 6, 12, 12);
    }

    private static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 1) + "~";
    }

    /**
     * Node representing one player's worm: colored rectangular segments laid
     * out tail to head, plus a head at the front.
     */
    private final class WormNode extends Pane {
        private static final double BODY_HEIGHT = 22;
        private static final double HEAD_RADIUS = 12;

        private final Player player;

        WormNode(Player player) {
            this.player = player;
            setManaged(false);
            setMouseTransparent(true);
        }

        void rebuild(boolean animateNewest, Runnable onFinished) {
            getChildren().clear();
            Worm worm = player.getWorm();
            List<WormSegment> segments = worm.getSegments();
            int finishLine = track.getFinishLine();
            int cumulative = 0;

            int clampedHead = Math.min(worm.getHeadPosition(), finishLine);
            Group headGroup = createHead(clampedHead * unit);

            Group pushGroup = null;
            double pushPixels = 0;

            for (int i = 0; i < segments.size(); i++) {
                WormSegment segment = segments.get(i);
                int startUnits = Math.min(cumulative, finishLine);
                int endUnits = Math.min(cumulative + segment.getLength(), finishLine);
                cumulative += segment.getLength();
                if (endUnits <= startUnits) {
                    continue; // segment lies completely beyond the finish line
                }

                double x = startUnits * unit;
                double width = (endUnits - startUnits) * unit;
                Node segmentNode = createSegmentNode(segment, x, width);
                boolean isNewest = i == 0; // segments are stored newest first (at the back)
                if (animateNewest && isNewest) {
                    // The new block stays at the back; previous blocks + head slide forward.
                    getChildren().add(segmentNode);
                    pushPixels = width;
                    pushGroup = new Group();
                } else if (pushGroup != null) {
                    pushGroup.getChildren().add(segmentNode);
                } else {
                    getChildren().add(segmentNode);
                }
            }

            if (pushGroup != null) {
                pushGroup.getChildren().add(headGroup);
                pushGroup.setTranslateX(-pushPixels);
                getChildren().add(pushGroup);
                AnimationHelper.pushWorm(pushGroup, pushPixels, onFinished);
            } else {
                getChildren().add(headGroup);
                if (onFinished != null) {
                    onFinished.run();
                }
            }
        }

        private Node createSegmentNode(WormSegment segment, double x, double width) {
            boolean special = segment.isSpecial();
            Rectangle rect = new Rectangle(x + 1, -BODY_HEIGHT / 2,
                    Math.max(4, width - 2), BODY_HEIGHT);
            rect.setArcWidth(10);
            rect.setArcHeight(10);
            if (special) {
                rect.setFill(Color.WHITE);
                rect.setStroke(Color.web("#8D6E63"));
            } else {
                rect.setFill(UiColors.worm(segment.getColor()));
                rect.setStroke(UiColors.wormDark(segment.getColor()));
            }
            rect.setStrokeWidth(1.5);

            Group group = new Group(rect);
            if (special) {
                double canvasWidth = Math.max(4, width - 2);
                Canvas pattern = new Canvas(canvasWidth, BODY_HEIGHT);
                pattern.setLayoutX(x + 1);
                pattern.setLayoutY(-BODY_HEIGHT / 2);
                drawPattern(pattern.getGraphicsContext2D(), segment.getPattern(),
                        canvasWidth, BODY_HEIGHT);
                group.getChildren().add(pattern);
            } else {
                Text lengthText = new Text(String.valueOf(segment.getLength()));
                lengthText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                lengthText.setFill(UiColors.contrastText(segment.getColor()));
                lengthText.setLayoutX(x + width / 2 - lengthText.getLayoutBounds().getWidth() / 2);
                lengthText.setLayoutY(4);
                group.getChildren().add(lengthText);
            }
            return group;
        }

        private void drawPattern(GraphicsContext g, SegmentPattern pattern,
                                 double width, double height) {
            double cx = width / 2;
            double cy = height / 2;
            double scale = Math.min(1.3, Math.max(0.8, Math.min(width, height) / 16.0));

            if (pattern == SegmentPattern.DAISY) {
                double orbit = 4.2 * scale;
                double petalRadius = 3.0 * scale;
                g.setFill(Color.web("#FFD54F"));
                g.setStroke(Color.web("#F9A825"));
                g.setLineWidth(1.1);
                for (int k = 0; k < 5; k++) {
                    double angle = Math.toRadians(k * 72 - 90);
                    double px = cx + Math.cos(angle) * orbit;
                    double py = cy + Math.sin(angle) * orbit;
                    g.fillOval(px - petalRadius, py - petalRadius,
                            petalRadius * 2, petalRadius * 2);
                    g.strokeOval(px - petalRadius, py - petalRadius,
                            petalRadius * 2, petalRadius * 2);
                }
                double centerRadius = 2.6 * scale;
                g.setFill(Color.web("#FB8C00"));
                g.fillOval(cx - centerRadius, cy - centerRadius,
                        centerRadius * 2, centerRadius * 2);
            } else if (pattern == SegmentPattern.STRAWBERRY) {
                // green leaves
                g.setFill(Color.web("#43A047"));
                g.fillOval(cx - 5 * scale, cy - 7.5 * scale, 10 * scale, 4.5 * scale);
                g.fillOval(cx - 2.2 * scale, cy - 9 * scale, 4.4 * scale, 4.5 * scale);
                // red berry
                g.setFill(Color.web("#E53935"));
                g.setStroke(Color.web("#B71C1C"));
                g.setLineWidth(1.0);
                g.fillOval(cx - 4.5 * scale, cy - 3.5 * scale, 9 * scale, 10 * scale);
                g.strokeOval(cx - 4.5 * scale, cy - 3.5 * scale, 9 * scale, 10 * scale);
                // yellow seeds
                g.setFill(Color.web("#FFEB3B"));
                double seed = 1.5 * scale;
                g.fillOval(cx - 2 * scale, cy, seed, seed);
                g.fillOval(cx + 0.8 * scale, cy + 1.8 * scale, seed, seed);
                g.fillOval(cx - 1 * scale, cy + 3.4 * scale, seed, seed);
            }
        }

        private Group createHead(double x) {
            Circle head = new Circle(x, 0, HEAD_RADIUS);
            head.setFill(Color.web("#FFCCBC"));
            head.setStroke(Color.web("#8D6E63"));
            head.setStrokeWidth(2);

            Circle eyeWhiteLeft = new Circle(x + 0.5, -4, 3.2);
            Circle eyeWhiteRight = new Circle(x + 6.5, -4, 3.2);
            eyeWhiteLeft.setFill(Color.WHITE);
            eyeWhiteRight.setFill(Color.WHITE);

            Circle pupilLeft = new Circle(x + 2, -4, 1.5);
            Circle pupilRight = new Circle(x + 8, -4, 1.5);
            pupilLeft.setFill(Color.web("#3E2723"));
            pupilRight.setFill(Color.web("#3E2723"));

            Arc smile = new Arc(x + 4, -1, 4.5, 3.5, 200, 140);
            smile.setType(ArcType.OPEN);
            smile.setFill(null);
            smile.setStroke(Color.web("#8D6E63"));
            smile.setStrokeWidth(1.5);

            return new Group(head, eyeWhiteLeft, eyeWhiteRight, pupilLeft, pupilRight, smile);
        }
    }

    private static final class Confetti {
        double x;
        double y;
        double vx;
        double vy;
        double rot;
        double vr;
        double size;
        Color color;
    }
}
