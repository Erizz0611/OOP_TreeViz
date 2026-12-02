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

// Thanh điều khiển phát lại các bước thuật toán ở đáy vùng vẽ.
public class ControlBar implements StepPlayerListener {

    // Kích thước cơ sở của biểu tượng vẽ bằng hình.
    private static final double ICON = 10;

    // Bộ phát bước được thanh này điều khiển và lắng nghe.
    private final StepPlayer player;
    // Khung ngang gốc chứa toàn bộ điều khiển.
    private final HBox root = new HBox(8);
    // Nút quay về bước đầu tiên.
    private final Button firstButton = new Button();
    // Nút lùi một bước.
    private final Button previousButton = new Button();
    // Nút chạy hoặc tạm dừng tự phát.
    private final Button playButton = new Button();
    // Nút tiến một bước.
    private final Button nextButton = new Button();
    // Nút nhảy tới bước cuối cùng.
    private final Button lastButton = new Button();
    // Thanh trượt chỉnh tốc độ phát lại.
    private final Slider speedSlider = new Slider(StepPlayer.MIN_SPEED, StepPlayer.MAX_SPEED, 1);
    // Nhãn hiển thị hệ số tốc độ hiện tại.
    private final Label speedLabel = Theme.label("1×", Theme.SIZE_SMALL, false, Theme.MUTED);
    // Nhãn hiển thị vị trí bước hiện tại trên tổng số bước.
    private final Label stepLabel = Theme.label("Bước 0 / 0", Theme.SIZE_BODY, false, Theme.MUTED);

    // Tạo thanh điều khiển và gắn vào bộ phát bước.
    public ControlBar(StepPlayer player) {
        // Lưu bộ phát và đăng ký lắng nghe thay đổi bước, trạng thái phát.
        this.player = player;
        player.addListener(this);
        // Dựng nhóm nút phát lại và cụm chỉnh tốc độ.
        buildButtons();
        buildSpeed();
        // spacer: vùng trống tự giãn để đẩy nhãn số bước sang mép phải.
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        // speedTitle: nhãn tiêu đề "Tốc độ"; đặt độ rộng tối thiểu để tránh cắt chữ.
        Label speedTitle = Theme.label("Tốc độ", Theme.SIZE_BODY, false, Theme.MUTED);
        speedTitle.setMinWidth(Label.USE_PREF_SIZE);
        speedLabel.setMinWidth(30);
        stepLabel.setMinWidth(Label.USE_PREF_SIZE);
        // Thêm toàn bộ thành phần vào thanh ngang và áp dụng giao diện.
        root.getChildren().addAll(firstButton, previousButton, playButton, nextButton, lastButton,
                gap(14), speedTitle, speedSlider, speedLabel, spacer, stepLabel);
        root.setAlignment(Pos.CENTER_LEFT);
        Theme.stylePanel(root);
        root.setStyle(root.getStyle() + "-fx-padding: 8 14 8 12;");
        // Đồng bộ trạng thái bật/tắt ban đầu của các nút.
        refresh();
    }

    // Trả về nút gốc của thanh điều khiển.
    public Node getRoot() {
        // Trả về HBox chứa toàn bộ thanh.
        return root;
    }

    // Khởi tạo biểu tượng, kiểu dáng và sự kiện cho năm nút phát lại.
    private void buildButtons() {
        // Tạo bốn nút điều hướng phụ kèm chú thích khi rê chuột.
        setup(firstButton, iconFirst(), "Về bước đầu");
        setup(previousButton, triangle(false), "Lùi một bước");
        setup(nextButton, iconNext(), "Tiến một bước");
        setup(lastButton, iconLast(), "Tới bước cuối");
        // Tạo nút chạy/dừng nổi bật ở giữa.
        playButton.setGraphic(triangle(true, Theme.WHITE));
        Theme.stylePrimary(playButton);
        playButton.setPrefWidth(44);
        playButton.setTooltip(new Tooltip("Tự chạy / dừng"));

        // Gắn sự kiện bật hoặc tắt chế độ tự phát.
        playButton.setOnAction(new EventHandler<ActionEvent>() {
            // Đảo trạng thái chạy/dừng của bộ phát.
            @Override
            public void handle(ActionEvent event) {
                // Chuyển đổi giữa đang phát và tạm dừng.
                player.togglePlay();
            }
        });
        // Gắn sự kiện dừng tự phát rồi về bước đầu.
        firstButton.setOnAction(new EventHandler<ActionEvent>() {
            // Tạm dừng và nhảy về bước đầu tiên.
            @Override
            public void handle(ActionEvent event) {
                // Dừng phát tự động trước khi về đầu.
                player.pause();
                player.first();
            }
        });
        // Gắn sự kiện dừng tự phát rồi lùi một bước.
        previousButton.setOnAction(new EventHandler<ActionEvent>() {
            // Tạm dừng và lùi lại bước trước.
            @Override
            public void handle(ActionEvent event) {
                // Dừng phát tự động trước khi lùi bước.
                player.pause();
                player.previous();
            }
        });
        // Gắn sự kiện dừng tự phát rồi tiến một bước.
        nextButton.setOnAction(new EventHandler<ActionEvent>() {
            // Tạm dừng và tiến tới bước kế tiếp.
            @Override
            public void handle(ActionEvent event) {
                // Dừng phát tự động trước khi tiến bước.
                player.pause();
                player.next();
            }
        });
        // Gắn sự kiện dừng tự phát rồi tới bước cuối.
        lastButton.setOnAction(new EventHandler<ActionEvent>() {
            // Tạm dừng và nhảy tới bước cuối cùng.
            @Override
            public void handle(ActionEvent event) {
                // Dừng phát tự động trước khi tới cuối.
                player.pause();
                player.last();
            }
        });
    }

    // Cấu hình thanh trượt tốc độ và lắng nghe thay đổi giá trị.
    private void buildSpeed() {
        // Đặt độ rộng và màu rãnh cho thanh trượt.
        speedSlider.setPrefWidth(120);
        speedSlider.setStyle("-fx-control-inner-background: " + Theme.css(Theme.RULE) + ";");
        // Cập nhật tốc độ bộ phát và nhãn mỗi khi kéo thanh trượt.
        speedSlider.valueProperty().addListener(new ChangeListener<Number>() {
            // Áp dụng tốc độ đã làm tròn khi giá trị thanh trượt thay đổi.
            @Override
            public void changed(ObservableValue<? extends Number> obs, Number oldValue, Number newValue) {
                // speed: tốc độ phát sau khi làm tròn theo bội số 0.25.
                double speed = roundSpeed(newValue.doubleValue());
                player.setSpeed(speed);
                speedLabel.setText(formatSpeed(speed));
            }
        });
    }

    // Cập nhật thanh điều khiển khi bộ phát đổi bước hiện tại.
    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        // Làm mới nhãn số bước và trạng thái các nút.
        refresh();
    }

    // Đổi biểu tượng nút chạy/dừng khi trạng thái phát thay đổi.
    @Override
    public void playingChanged(boolean playing) {
        // Hiện biểu tượng tạm dừng khi đang phát, tam giác khi đang dừng.
        playButton.setGraphic(playing ? pauseIcon() : triangle(true, Theme.WHITE));
        refresh();
    }

    // Cập nhật nhãn số bước và bật/tắt các nút theo vị trí hiện tại.
    private void refresh() {
        // n: tổng số bước; k: số thứ tự bước đang hiện (từ 1 đến n, bằng 0 nếu rỗng).
        int n = player.size();
        int k = n == 0 ? 0 : player.getIndex() + 1;
        stepLabel.setText("Bước " + k + " / " + n);
        // atStart, atEnd: cờ báo đang ở bước đầu hay bước cuối để khoá nút điều hướng tương ứng.
        boolean atStart = k <= 1;
        boolean atEnd = k >= n;
        firstButton.setDisable(atStart);
        previousButton.setDisable(atStart);
        nextButton.setDisable(atEnd);
        lastButton.setDisable(atEnd);
        playButton.setDisable(n < 2);
    }

    // Làm tròn giá trị tốc độ về bội số của 0.25.
    private static double roundSpeed(double value) {
        // Nhân 4, làm tròn số nguyên rồi chia lại cho 4.
        return Math.round(value * 4) / 4.0;
    }

    // Định dạng tốc độ kèm ký hiệu nhân, bỏ phần thập phân nếu nguyên.
    private static String formatSpeed(double speed) {
        // Hiển thị dạng số nguyên khi không có phần lẻ.
        if (speed == Math.floor(speed)) {
            return (int) speed + "×";
        }
        return speed + "×";
    }

    // Cấu hình biểu tượng, kiểu phụ, độ rộng và tooltip cho một nút.
    private static void setup(Button button, Node icon, String tip) {
        // Gắn hình vẽ, kiểu nút phụ, độ rộng cố định và chú thích.
        button.setGraphic(icon);
        Theme.styleSecondary(button);
        button.setPrefWidth(36);
        button.setTooltip(new Tooltip(tip));
    }

    // Tạo khoảng trống ngang cố định giữa các nhóm điều khiển.
    private static Region gap(double width) {
        // r: vùng đệm rỗng có chiều rộng tối thiểu bằng width.
        Region r = new Region();
        r.setMinWidth(width);
        return r;
    }

    // Tạo hình tam giác màu mực hướng sang phải hoặc trái.
    private static Polygon triangle(boolean right) {
        // Gọi bản đầy đủ với màu chữ mặc định.
        return triangle(right, Theme.INK);
    }

    // Tạo hình tam giác hướng sang phải hoặc trái với màu chỉ định.
    private static Polygon triangle(boolean right, Color color) {
        // p: đa giác tam giác mũi tên hướng phải hoặc trái theo tham số right.
        Polygon p = right
                ? new Polygon(0, 0, ICON, ICON / 2, 0, ICON)
                : new Polygon(ICON, 0, 0, ICON / 2, ICON, ICON);
        p.setFill(color);
        return p;
    }

    // Vẽ biểu tượng về đầu gồm vạch dọc trái và tam giác hướng trái.
    private static Node iconFirst() {
        // bar: vạch đứng bên trái; t: tam giác hướng trái dịch sang phải 3px.
        Rectangle bar = new Rectangle(0, 0, 2, ICON);
        bar.setFill(Theme.INK);
        Polygon t = triangle(false);
        t.setTranslateX(3);
        return new Group(bar, t);
    }

    // Vẽ biểu tượng tiến một bước gồm tam giác phải và vạch dọc.
    private static Node iconNext() {
        // t: tam giác hướng phải; bar: vạch đứng đặt ở mép phải.
        Polygon t = triangle(true);
        Rectangle bar = new Rectangle(ICON + 1, 0, 2, ICON);
        bar.setFill(Theme.INK);
        return new Group(t, bar);
    }

    // Vẽ biểu tượng tới cuối gồm hai tam giác chồng và vạch dọc.
    private static Node iconLast() {
        // t, t2: hai tam giác hướng phải đặt lệch nhau; bar: vạch đứng ở cuối.
        Polygon t = triangle(true);
        Polygon t2 = triangle(true);
        t2.setTranslateX(6);
        Rectangle bar = new Rectangle(ICON + 7, 0, 2, ICON);
        bar.setFill(Theme.INK);
        return new Group(t, t2, bar);
    }

    // Vẽ biểu tượng tạm dừng gồm hai thanh dọc song song màu trắng.
    private static Node pauseIcon() {
        // a, b: hai thanh chữ nhật đứng song song tô màu trắng.
        Rectangle a = new Rectangle(0, 0, 3, ICON);
        Rectangle b = new Rectangle(6, 0, 3, ICON);
        a.setFill(Theme.WHITE);
        b.setFill(Theme.WHITE);
        return new Group(a, b);
    }
}
