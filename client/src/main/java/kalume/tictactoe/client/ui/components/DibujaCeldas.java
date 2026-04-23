package kalume.tictactoe.client.ui.components;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.StrokeLineCap;

public class DibujaCeldas extends Pane {
    private char token = ' '; // ' ', 'X', 'O'

    public DibujaCeldas() {
        // We leave background transparent as GameController handles it
        this.setStyle("-fx-background-color: transparent;");
        
        // Ensure redraw on resize
        this.widthProperty().addListener(e -> redraw());
        this.heightProperty().addListener(e -> redraw());
    }

    public char getToken() {
        return token;
    }

    public void setToken(char c) {
        token = c;
        redraw();
    }

    private void redraw() {
        this.getChildren().clear();
        if (token == 'X') {
            dibujaX();
        } else if (token == 'O') {
            dibujaO();
        }
    }

    private void dibujaX() {
        double w = this.getWidth();
        double h = this.getHeight();
        if (w <= 0 || h <= 0) return;

        double offset = w * 0.2;
        
        Line line1 = new Line(offset, offset, w - offset, h - offset);
        line1.setStroke(Color.valueOf("#e94560"));
        line1.setStrokeWidth(w * 0.1);
        line1.setStrokeLineCap(StrokeLineCap.ROUND);
        
        Line line2 = new Line(offset, h - offset, w - offset, offset);
        line2.setStroke(Color.valueOf("#e94560"));
        line2.setStrokeWidth(w * 0.1);
        line2.setStrokeLineCap(StrokeLineCap.ROUND);
        
        this.getChildren().addAll(line1, line2);
    }

    private void dibujaO() {
        double w = this.getWidth();
        double h = this.getHeight();
        if (w <= 0 || h <= 0) return;

        double radius = (w / 2) * 0.7;
        
        Ellipse ellipse = new Ellipse(w / 2, h / 2, radius, radius);
        ellipse.setStroke(Color.valueOf("#00d2ff"));
        ellipse.setStrokeWidth(w * 0.1);
        ellipse.setFill(Color.TRANSPARENT);
        
        this.getChildren().add(ellipse);
    }
}
