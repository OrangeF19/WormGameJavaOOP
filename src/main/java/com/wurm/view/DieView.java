package com.wurm.view;

import com.wurm.model.WormColor;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Color die drawn on a canvas. Shows the rolled color and its segment length.
 */
public class DieView extends Canvas {
    private static final double SIZE = 110;

    private final Font numberFont = Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 40);
    private final Font nameFont = Font.font("Segoe UI", FontWeight.BOLD, 12);

    private WormColor displayedColor = WormColor.BLUE;

    public DieView() {
        super(SIZE, SIZE);
        draw();
    }

    public WormColor getDisplayedColor() {
        return displayedColor;
    }

    public void setDisplayedColor(WormColor color) {
        this.displayedColor = color;
        draw();
    }

    private void draw() {
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, SIZE, SIZE);

        double x = 8;
        double y = 8;
        double w = SIZE - 16;
        double h = SIZE - 16;

        // drop shadow
        g.setFill(Color.rgb(0, 0, 0, 0.18));
        g.fillRoundRect(x + 3, y + 5, w, h, 24, 24);

        // die body
        g.setFill(UiColors.worm(displayedColor));
        g.fillRoundRect(x, y, w, h, 22, 22);
        g.setStroke(UiColors.wormDark(displayedColor));
        g.setLineWidth(3);
        g.strokeRoundRect(x, y, w, h, 22, 22);

        // inner highlight
        g.setStroke(Color.rgb(255, 255, 255, 0.55));
        g.setLineWidth(2);
        g.strokeRoundRect(x + 4, y + 4, w - 8, h - 8, 18, 18);

        // color symbol and color name
        g.setFill(UiColors.contrastText(displayedColor));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.setFont(numberFont);
        g.fillText(String.valueOf(displayedColor.getSymbol()), SIZE / 2, SIZE / 2 - 6);
        g.setFont(nameFont);
        g.fillText(displayedColor.getDisplayName(), SIZE / 2, SIZE / 2 + 28);
    }
}
