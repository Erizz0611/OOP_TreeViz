package treeviz.view;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import treeviz.trace.AlgorithmTrace;

/**
 * Thanh phát lại ở dưới vùng vẽ: về đầu, lùi, chạy/dừng (nút chính), tiến, tới cuối, thanh trượt tốc độ
 * 0.25×–4× và nhãn “Bước k / n”. Biểu tượng trên nút được vẽ bằng hình ({@code Polygon}, {@code Rectangle})
 * thay vì ký tự đặc biệt để hiển thị giống nhau trên mọi máy.
 * <p>
 * Kỹ thuật OOP minh hoạ: kết tập ({@link StepPlayer}), thực thi giao diện {@link StepPlayerListener}
 * (Observer), xử lý sự kiện bằng lớp vô danh {@code EventHandler<ActionEvent>} và {@code ChangeListener},
 * layout pane {@code HBox}.
 */
public class ControlBar implements StepPlayerListener {

    private static final double ICON = 10;

    private final StepPlayer player;
    private final HBox root = new HBox(8);
    private final Button firstButton = new Button();
    private final Button previousButton = new Button();
    private final Button playButton = new Button();
    private final Button nextButton = new Button();
    private final Button lastButton = new Button();
    private final Slider speedSlider = new Slider(StepPlayer.MIN_SPEED, StepPlayer.MAX_SPEED, 1);
    private final Label speedLabel = Theme.label("1×", Theme.SIZE_SMALL, false, Theme.MUTED);
    private final Label stepLabel = Theme.label("Bước 0 / 0", Theme.SIZE_BODY, false, Theme.MUTED);

    /** @param player bộ phát được điều khiển (thanh này cũng tự đăng ký lắng nghe nó) */
    public ControlBar(StepPlayer player) {
        this.player = player;
        player.addListener(this);
        buildButtons();
        buildSpeed();
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label speedTitle = Theme.label("Tốc độ", Theme.SIZE_BODY, false, Theme.MUTED);
        speedTitle.setMinWidth(Label.USE_PREF_SIZE);
        speedLabel.setMinWidth(30);
        stepLabel.setMinWidth(Label.USE_PREF_SIZE);
        root.getChildren().addAll(firstButton, previousButton, playButton, nextButton, lastButton,
                gap(14), speedTitle, speedSlider, speedLabel, spacer, stepLabel);
        root.setAlignment(Pos.CENTER_LEFT);
        Theme.stylePanel(root);
        root.setStyle(root.getStyle() + "-fx-padding: 8 14 8 12;");
        refresh();
    }

    /** @return nút gốc để đặt vào cửa sổ */
    public Node getRoot() {
        return root;
    }

    private void buildButtons() {
        setup(firstButton, iconFirst(), "Về bước đầu");
        setup(previousButton, triangle(false), "Lùi một bước");
        setup(nextButton, iconNext(), "Tiến một bước");
        setup(lastButton, iconLast(), "Tới bước cuối");
        playButton.setGraphic(triangle(true, Theme.WHITE));
        Theme.stylePrimary(playButton);
        playButton.setPrefWidth(44);
        playButton.setTooltip(new Tooltip("Tự chạy / dừng"));

        // Xử lý sự kiện bằng lớp vô danh – cách viết chuẩn của JavaFX.
        playButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                player.togglePlay();
            }
        });
        firstButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                player.pause();
                player.first();
            }
        });
        previousButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                player.pause();
                player.previous();
            }
        });
        nextButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                player.pause();
                player.next();
            }
        });
        lastButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                player.pause();
                player.last();
            }
        });
    }

    private void buildSpeed() {
        speedSlider.setPrefWidth(120);
        speedSlider.setStyle("-fx-control-inner-background: " + Theme.css(Theme.RULE) + ";");
        speedSlider.valueProperty().addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> obs, Number oldValue, Number newValue) {
                double speed = roundSpeed(newValue.doubleValue());
                player.setSpeed(speed);
                speedLabel.setText(formatSpeed(speed));
            }
        });
    }

    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        refresh();
    }

    @Override
    public void playingChanged(boolean playing) {
        playButton.setGraphic(playing ? pauseIcon() : triangle(true, Theme.WHITE));
        refresh();
    }

    /** Cập nhật nhãn bước và bật/tắt nút theo vị trí hiện tại. */
    private void refresh() {
        int n = player.size();
        int k = n == 0 ? 0 : player.getIndex() + 1;
        stepLabel.setText("Bước " + k + " / " + n);
        boolean atStart = k <= 1;
        boolean atEnd = k >= n;
        firstButton.setDisable(atStart);
        previousButton.setDisable(atStart);
        nextButton.setDisable(atEnd);
        lastButton.setDisable(atEnd);
        playButton.setDisable(n < 2);
    }

    /** Làm tròn tốc độ tới 0.25 cho dễ đọc. */
    private static double roundSpeed(double value) {
        return Math.round(value * 4) / 4.0;
    }

    private static String formatSpeed(double speed) {
        if (speed == Math.floor(speed)) {
            return (int) speed + "×";
        }
        return speed + "×";
    }

    // ----- Biểu tượng vẽ bằng hình -----

    private static void setup(Button button, Node icon, String tip) {
        button.setGraphic(icon);
        Theme.styleSecondary(button);
        button.setPrefWidth(36);
        button.setTooltip(new Tooltip(tip));
    }

    private static Region gap(double width) {
        Region r = new Region();
        r.setMinWidth(width);
        return r;
    }

    private static Polygon triangle(boolean right) {
        return triangle(right, Theme.INK);
    }

    private static Polygon triangle(boolean right, Color color) {
        Polygon p = right
                ? new Polygon(0, 0, ICON, ICON / 2, 0, ICON)
                : new Polygon(ICON, 0, 0, ICON / 2, ICON, ICON);
        p.setFill(color);
        return p;
    }

    private static Node iconFirst() {
        Rectangle bar = new Rectangle(0, 0, 2, ICON);
        bar.setFill(Theme.INK);
        Polygon t = triangle(false);
        t.setTranslateX(3);
        return new Group(bar, t);
    }

    private static Node iconNext() {
        Polygon t = triangle(true);
        Rectangle bar = new Rectangle(ICON + 1, 0, 2, ICON);
        bar.setFill(Theme.INK);
        return new Group(t, bar);
    }

    private static Node iconLast() {
        Polygon t = triangle(true);
        Polygon t2 = triangle(true);
        t2.setTranslateX(6);
        Rectangle bar = new Rectangle(ICON + 7, 0, 2, ICON);
        bar.setFill(Theme.INK);
        return new Group(t, t2, bar);
    }

    private static Node pauseIcon() {
        Rectangle a = new Rectangle(0, 0, 3, ICON);
        Rectangle b = new Rectangle(6, 0, 3, ICON);
        a.setFill(Theme.WHITE);
        b.setFill(Theme.WHITE);
        return new Group(a, b);
    }
}
