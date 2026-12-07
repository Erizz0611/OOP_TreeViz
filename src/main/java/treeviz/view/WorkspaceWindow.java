package treeviz.view;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import treeviz.trace.AlgorithmTrace;

// Cửa sổ chính tổ chức luồng 4 bước, vùng vẽ cây, thanh phát và cột phải.
public class WorkspaceWindow implements StepPlayerListener {

    // Khung bố cục chính của toàn bộ cửa sổ.
    private final BorderPane root = new BorderPane();
    // Bộ phát bước dùng chung cho mọi thành phần.
    private final StepPlayer player = new StepPlayer();
    // Vùng vẽ đồ hoạ cho ảnh chụp cây.
    private final TreeCanvasView treeView = new TreeCanvasView();
    // Danh sách 4 bộ công cụ ứng với 4 loại cây.
    private final List<TreeTool> tools = new ArrayList<TreeTool>();
    // Danh sách nút chọn loại cây tương ứng với tools.
    private final List<Button> typeButtons = new ArrayList<Button>();
    // Ô chọn số nút của cây nhập vào.
    private final ComboBox<Integer> countCombo = new ComboBox<Integer>();
    // Nhãn mô tả loại cây đang chọn.
    private final Label descriptionLabel = Theme.label("", Theme.SIZE_BODY, false, Theme.MUTED);
    // Nhãn gợi ý cú pháp nhập cây.
    private final Label hintLabel = Theme.label("", Theme.SIZE_SMALL, false, Theme.MUTED);
    // Ô nhập chuỗi mô tả cây.
    private final TextField input = new TextField();
    // Nút điền nhanh dữ liệu ví dụ.
    private final Button exampleButton = new Button("Ví dụ");
    // Nút dựng cây từ chuỗi đã nhập.
    private final Button buildButton = new Button("Dựng cây");
    // Nhãn tiêu đề mục 4 hiển thị tên loại cây.
    private final Label functionTitle = Theme.label("", Theme.SIZE_BODY, true, Theme.INK);
    // Vùng chứa thanh công cụ chức năng của loại cây đang chọn.
    private final HBox functionHolder = new HBox();
    // Khung cuộn bọc vùng vẽ cây.
    private final ScrollPane scroll = new ScrollPane();
    // Thanh chú thích màu trạng thái đặt ở góc vùng vẽ.
    private final LegendBar legend = new LegendBar();
    // Dải hiển thị đường đi hoặc kết quả duyệt dưới vùng vẽ.
    private final ResultStrip resultStrip = new ResultStrip();
    // Thanh điều khiển phát, dừng, tua bước và tốc độ.
    private final ControlBar controlBar = new ControlBar(player);
    // Thẻ hiển thị số bước và thông điệp ở cột phải.
    private final StepCard stepCard = new StepCard();
    // Panel hiển thị giả mã và tô sáng dòng đang chạy.
    private final PseudocodePanel pseudocodePanel = new PseudocodePanel();
    // Panel liệt kê nhật ký các bước đã chạy.
    private final LogPanel logPanel = new LogPanel();
    // Cột phải chứa thẻ bước, giả mã và nhật ký.
    private final VBox rightColumn = new VBox(Theme.GAP);
    // Thẻ chú thích hoạt động đang chạy đặt ở góc trên phải vùng vẽ.
    private final HBox runningBadge = new HBox(7);
    // Chấm tròn xanh nhấp nháy nhẹ khi bộ phát đang tự chạy.
    private final Circle runningDot = new Circle(4, Theme.FOREST);
    // Nhãn hiển thị mô tả hoạt động đang diễn ra.
    private final Label runningLabel = Theme.label("", Theme.SIZE_SMALL, true, Theme.FOREST);
    // Hiệu ứng nhấp nháy nhẹ cho chấm trạng thái đang chạy.
    private final FadeTransition runningPulse = new FadeTransition(Duration.millis(650), runningDot);
    // Bộ công cụ của loại cây đang được chọn.
    private TreeTool current;
    // Chuỗi mô tả hoạt động của dãy bước đang nạp.
    private String currentActivity = "";

    // Khởi tạo toàn bộ giao diện cửa sổ và chọn sẵn loại cây đầu tiên.
    public WorkspaceWindow() {
        // Khởi tạo danh sách 4 bộ công cụ cây.
        tools.add(new GeneralTreeTool(player, treeView));
        tools.add(new BinaryTreeTool(player, treeView));
        tools.add(new SearchTreeTool(player, treeView));
        tools.add(new RedBlackTool(player, treeView));
        // Đăng ký các thành phần giao diện lắng nghe thay đổi từ StepPlayer.
        player.addListener(this);
        player.addListener(stepCard);
        player.addListener(pseudocodePanel);
        player.addListener(logPanel);
        player.addListener(resultStrip);
        // Chuyển sự kiện nhấp vào nút cây tới bộ công cụ đang hoạt động.
        treeView.setNodeClickListener(new NodeClickListener() {
            // Chuyển tiếp id nút vừa nhấp cho công cụ hiện tại.
            @Override
            public void nodeClicked(int nodeId) {
                if (current != null) {
                    current.onNodeClicked(nodeId);
                }
            }
        });
        // Gắn vùng vẽ vào khung cuộn, dựng bố cục giữa và phải rồi chọn cây đầu.
        scroll.setContent(treeView.getPane());
        root.setStyle(Theme.groundStyle());
        root.setCenter(buildCenter());
        root.setRight(buildRight());
        selectTool(tools.get(0));
    }

    // Trả về nút gốc của cửa sổ để gắn vào Scene.
    public Parent getRoot() {
        // Trả về BorderPane chính.
        return root;
    }

    // Dừng chế độ tự chạy khi đóng ứng dụng.
    public void shutdown() {
        // Tạm dừng bộ phát bước và dừng hiệu ứng nhấp nháy.
        player.pause();
        runningPulse.stop();
    }

    // Chuyển sang loại cây mới, cập nhật gợi ý, chú thích và ẩn chức năng cũ.
    public void selectTool(TreeTool tool) {
        // Dừng tự chạy cũ và cập nhật bộ công cụ hiện tại.
        player.pause();
        current = tool;
        // Tô nút loại cây đang chọn bằng kiểu chính, các nút khác bằng kiểu phụ.
        for (int i = 0; i < tools.size(); i++) {
            if (tools.get(i) == tool) {
                Theme.stylePrimary(typeButtons.get(i));
            } else {
                Theme.styleSecondary(typeButtons.get(i));
            }
        }
        // Cập nhật mô tả, gợi ý nhập, chú thích màu, tiêu đề kết quả và cột phải.
        descriptionLabel.setText(tool.getDescription());
        hintLabel.setText(tool.getInputHint() + " Cây phải có đúng số nút đã chọn ở bước 1.");
        input.setText("");
        updatePrompt();
        tool.setupLegend(legend);
        resultStrip.setTitle(tool.getResultTitle());
        tool.onActivated();
        rebuildRight(tool);
        // Xoá cây cũ và ẩn thanh chức năng tới khi dựng cây mới thành công.
        tool.reset();
        showFunctions(false);
    }

    // Cập nhật hình vẽ cây và nội dung chú thích khi bộ phát chuyển sang bước mới.
    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        // Yêu cầu vùng vẽ hiển thị bước mới và đồng bộ chú thích hoạt động.
        treeView.showStep(trace, index);
        currentActivity = describeActivity(trace);
        runningLabel.setText(currentActivity);
        updateRunningBadge(player.isPlaying());
    }

    // Hiện hoặc ẩn chú thích hoạt động khi trạng thái tự chạy thay đổi.
    @Override
    public void playingChanged(boolean playing) {
        // Chỉ hiển thị chú thích trong lúc đang tự chạy.
        updateRunningBadge(playing);
    }

    // Cập nhật chữ gợi ý trong ô nhập theo số nút và loại cây hiện tại.
    private void updatePrompt() {
        // Sinh chuỗi ví dụ tương ứng để đặt làm promptText.
        input.setPromptText("Ví dụ: " + current.getExample(countCombo.getValue()));
    }

    // Hiện thanh chức năng khi đã dựng cây hoặc hiện lời nhắc khi chưa có cây.
    private void showFunctions(boolean visible) {
        // Đã có cây thì gắn thanh công cụ riêng của loại cây vào mục 4.
        if (visible) {
            functionTitle.setText("4. Chức năng của " + current.getTitle().toLowerCase());
            functionHolder.getChildren().setAll(current.getToolbar());
            HBox.setHgrow(current.getToolbar(), Priority.ALWAYS);
        // Chưa có cây thì hiện dòng nhắc dựng cây trước.
        } else {
            functionTitle.setText("4. Chức năng");
            // wait: nhãn nhắc tạm thời đặt ở mục 4 khi chưa dựng cây.
            Label wait = Theme.label("Dựng cây xong, các chức năng của " + current.getTitle().toLowerCase()
                    + " sẽ hiện ở đây.", Theme.SIZE_SMALL, false, Theme.FAINT);
            functionHolder.getChildren().setAll(wait);
        }
    }

    // Dựng cột giữa gồm tiêu đề, panel 4 bước, vùng vẽ, dải kết quả và thanh phát.
    private Node buildCenter() {
        // appTitle: nhãn tiêu đề lớn của ứng dụng ở đầu cột giữa.
        Label appTitle = Theme.label("TreeViz – Mô phỏng cấu trúc cây", Theme.SIZE_TITLE, true, Theme.INK);
        descriptionLabel.setWrapText(true);
        descriptionLabel.setMinHeight(Region.USE_PREF_SIZE);

        // firstRow: hàng ngang gom bước 1 (số nút) và bước 2 (loại cây).
        HBox firstRow = new HBox(16, buildCountRow(), buildTypeRow());
        firstRow.setAlignment(Pos.CENTER_LEFT);
        // setup: panel trắng gom toàn bộ 4 bước thiết lập và thanh chức năng.
        VBox setup = new VBox(10, firstRow, buildInputRow(), hintLabel, buildFunctionRow());
        setup.setPadding(new Insets(14));
        Theme.stylePanel(setup);
        setup.setMinHeight(Region.USE_PREF_SIZE);
        hintLabel.setWrapText(true);
        hintLabel.setMinHeight(Region.USE_PREF_SIZE);

        // drawArea: vùng vẽ có khung cuộn và thanh chú thích; center: cột dọc chính giữa cửa sổ.
        StackPane drawArea = buildDrawArea();
        VBox center = new VBox(12, appTitle, descriptionLabel, setup, drawArea, resultStrip.getRoot(),
                controlBar.getRoot());
        VBox.setVgrow(drawArea, Priority.ALWAYS);
        center.setPadding(new Insets(20, Theme.PAGE_PADDING, 20, Theme.PAGE_PADDING));
        return center;
    }

    // Dựng hàng bước 1 chọn số nút và đồng bộ số nút tới mọi công cụ.
    private Node buildCountRow() {
        // Nạp các lựa chọn số nút từ MIN_NODES tới MAX_NODES và đặt mặc định là 7.
        for (int i = TreeTool.MIN_NODES; i <= TreeTool.MAX_NODES; i++) {
            countCombo.getItems().add(i);
        }
        countCombo.setValue(7);
        // t: từng bộ công cụ trong danh sách tools được đồng bộ số nút mặc định.
        for (TreeTool t : tools) {
            t.setNodeCount(7);
        }
        // Định dạng ô chọn và cập nhật mọi công cụ cùng gợi ý khi đổi giá trị.
        Theme.styleCombo(countCombo, 70);
        countCombo.setOnAction(new EventHandler<ActionEvent>() {
            // Đồng bộ số nút mới tới tất cả công cụ và làm mới gợi ý nhập.
            @Override
            public void handle(ActionEvent event) {
                for (TreeTool t : tools) {
                    t.setNodeCount(countCombo.getValue());
                }
                if (current != null) {
                    updatePrompt();
                }
            }
        });
        // row: hàng ngang gồm nhãn bước 1 và ô chọn số nút countCombo.
        HBox row = new HBox(8, stepLabel("1. Số nút"), countCombo);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // Dựng hàng bước 2 gồm các nút chuyển đổi giữa 4 loại cây.
    private Node buildTypeRow() {
        // row: hàng ngang chứa nhãn bước 2 và 4 nút loại cây; typeLabel: nhãn "2. Loại cây".
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        Label typeLabel = stepLabel("2. Loại cây");
        typeLabel.setMinWidth(Region.USE_PREF_SIZE);
        row.getChildren().add(typeLabel);
        // tool: từng bộ công cụ loại cây; b: nút bấm chọn tương ứng với tool đó.
        for (final TreeTool tool : tools) {
            Button b = new Button(tool.getTitle());
            Theme.styleSecondary(b);
            b.setMinWidth(Region.USE_PREF_SIZE);
            b.setOnAction(new EventHandler<ActionEvent>() {
                // Chỉ chuyển công cụ khi người dùng bấm loại cây khác loại hiện tại.
                @Override
                public void handle(ActionEvent event) {
                    if (tool != current) {
                        selectTool(tool);
                    }
                }
            });
            typeButtons.add(b);
            row.getChildren().add(b);
        }
        return row;
    }

    // Dựng hàng bước 3 gồm ô nhập cây, nút điền ví dụ và nút dựng cây.
    private Node buildInputRow() {
        // Định dạng ô nhập giãn ngang cùng hai nút Ví dụ và Dựng cây.
        Theme.styleField(input, 420);
        HBox.setHgrow(input, Priority.ALWAYS);
        input.setMaxWidth(Double.MAX_VALUE);
        Theme.styleSecondary(exampleButton);
        Theme.stylePrimary(buildButton);
        // handler: bộ xử lý sự kiện dùng chung cho nút Ví dụ, nút Dựng cây và phím Enter trong input.
        EventHandler<ActionEvent> handler = new EventHandler<ActionEvent>() {
            // Bấm Ví dụ thì điền mẫu, ngược lại thì dựng cây từ ô nhập.
            @Override
            public void handle(ActionEvent event) {
                if (event.getSource() == exampleButton) {
                    input.setText(current.getExample(countCombo.getValue()));
                } else {
                    buildTree();
                }
            }
        };
        exampleButton.setOnAction(handler);
        buildButton.setOnAction(handler);
        input.setOnAction(handler);
        // row: hàng ngang gồm nhãn bước 3, ô nhập input và hai nút Ví dụ, Dựng cây.
        HBox row = new HBox(8, stepLabel("3. Nhập cây"), input, exampleButton, buildButton);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // Dựng hàng bước 4 gồm đường kẻ ngăn cách, tiêu đề và chỗ đặt thanh công cụ.
    private Node buildFunctionRow() {
        // rule: đường kẻ ngang mảnh 1px ngăn cách phần nhập cây với phần chức năng bước 4.
        Region rule = new Region();
        rule.setMinHeight(1);
        rule.setPrefHeight(1);
        rule.setStyle("-fx-background-color: " + Theme.css(Theme.RULE) + ";");
        // Căn chỉnh vùng chứa thanh chức năng và gom thành cột dọc.
        functionHolder.setAlignment(Pos.CENTER_LEFT);
        functionHolder.setMinHeight(Theme.CONTROL_HEIGHT);
        return new VBox(8, rule, functionTitle, functionHolder);
    }

    // Tạo nhãn đậm màu chủ đạo cho tiêu đề các bước 1, 2, 3.
    private static Label stepLabel(String text) {
        // l: nhãn tiêu đề bước có độ rộng tối thiểu cố định để các bước thẳng hàng nhau.
        Label l = Theme.label(text, Theme.SIZE_BODY, true, Theme.FOREST);
        l.setMinWidth(96);
        return l;
    }

    // Dựng cây từ chuỗi đang nhập và hiện thanh chức năng nếu thành công.
    private void buildTree() {
        // Dừng tự chạy hiện tại, gọi công cụ dựng cây rồi mở khoá mục 4 nếu đạt.
        player.pause();
        // ok: true nếu chuỗi nhập hợp lệ và dựng cây thành công.
        boolean ok = current.build(input.getText());
        if (ok) {
            showFunctions(true);
        }
    }

    // Dựng vùng vẽ gồm khung cuộn chứa cây và thanh chú thích nổi ở góc dưới trái.
    private StackPane buildDrawArea() {
        // Thiết lập nền trắng cho khung cuộn và theo dõi thay đổi độ rộng để căn giữa lại.
        scroll.setStyle("-fx-background-color: transparent; -fx-background: " + Theme.css(Theme.SURFACE) + ";"
                + "-fx-padding: 0;");
        scroll.viewportBoundsProperty().addListener(new ChangeListener<Bounds>() {
            // oldValue, newValue: kích thước khung nhìn ScrollPane trước và sau khi thay đổi.
            @Override
            public void changed(ObservableValue<? extends Bounds> obs, Bounds oldValue, Bounds newValue) {
                treeView.setAvailableWidth(newValue.getWidth());
                if (Math.abs(oldValue.getWidth() - newValue.getWidth()) > 1) {
                    treeView.redraw();
                }
            }
        });
        // area: StackPane chồng thanh chú thích góc dưới trái và thẻ đang chạy ở góc trên phải.
        StackPane area = new StackPane(scroll, legend.getRoot(), buildRunningBadge());
        StackPane.setAlignment(legend.getRoot(), Pos.BOTTOM_LEFT);
        StackPane.setMargin(legend.getRoot(), new Insets(0, 0, 12, 12));
        StackPane.setAlignment(runningBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(runningBadge, new Insets(12, 12, 0, 0));
        Theme.stylePanel(area);
        area.setStyle(area.getStyle() + "-fx-padding: 1;");
        area.setMinHeight(240);
        return area;
    }

    // Dựng thẻ chú thích hoạt động nổi ở góc trên phải vùng vẽ.
    private Node buildRunningBadge() {
        // Cấu hình hiệu ứng nhấp nháy cho chấm tròn trạng thái.
        runningPulse.setFromValue(1.0);
        runningPulse.setToValue(0.28);
        runningPulse.setAutoReverse(true);
        runningPulse.setCycleCount(Animation.INDEFINITE);
        // Khởi tạo thẻ bo tròn cùng bảng màu, ẩn mặc định và cho chuột đi xuyên qua.
        runningBadge.getChildren().setAll(runningDot, runningLabel);
        runningBadge.setAlignment(Pos.CENTER_LEFT);
        runningBadge.setMouseTransparent(true);
        runningBadge.setMaxHeight(HBox.USE_PREF_SIZE);
        runningBadge.setMaxWidth(HBox.USE_PREF_SIZE);
        runningBadge.setVisible(false);
        runningBadge.setStyle("-fx-background-color: " + Theme.css(Theme.LEAF_PALE) + ";"
                + "-fx-border-color: " + Theme.css(Theme.CONTROL) + ";"
                + "-fx-border-width: 1;"
                + "-fx-background-radius: 14;"
                + "-fx-border-radius: 14;"
                + "-fx-padding: 5 11 5 9;");
        return runningBadge;
    }

    // Bật hoặc tắt thẻ chú thích cùng hiệu ứng nhấp nháy theo trạng thái phát.
    private void updateRunningBadge(boolean playing) {
        // show: chỉ hiện khi đang tự chạy và có mô tả hoạt động hợp lệ.
        boolean show = playing && !currentActivity.isEmpty();
        runningBadge.setVisible(show);
        if (show) {
            if (runningPulse.getStatus() != Animation.Status.RUNNING) {
                runningPulse.playFromStart();
            }
        } else {
            runningPulse.stop();
            runningDot.setOpacity(1.0);
        }
    }

    // Chuyển tiêu đề dãy bước thành câu chú thích hoạt động đang diễn ra.
    private static String describeActivity(AlgorithmTrace trace) {
        // Bỏ qua khi chưa có dãy bước hoặc tiêu đề rỗng.
        if (trace == null || trace.getTitle() == null) {
            return "";
        }
        // title: tiêu đề gốc của dãy bước thuật toán sau khi cắt khoảng trắng thừa.
        String title = trace.getTitle().trim();
        if (title.isEmpty()) {
            return "";
        }
        // Chuẩn hoá từng nhóm thao tác sang dạng "Đang ...".
        if (title.startsWith("Dựng cây")) {
            return "Đang dựng cây";
        }
        if (title.startsWith("Tìm khoá ")) {
            return "Đang " + Character.toLowerCase(title.charAt(0)) + title.substring(1);
        }
        if (title.startsWith("Tìm ")) {
            return "Đang tìm nút " + title.substring(4);
        }
        if (title.startsWith("Thêm ")) {
            return "Đang thêm nút " + title.substring(5);
        }
        if (title.startsWith("Xoá ")) {
            return "Đang xoá nút " + title.substring(4);
        }
        if (title.startsWith("Chiều cao của ")) {
            return "Đang tính chiều cao nút " + title.substring("Chiều cao của ".length());
        }
        if (title.startsWith("Độ sâu của ")) {
            return "Đang tính độ sâu nút " + title.substring("Độ sâu của ".length());
        }
        if (title.startsWith("Kế cận sau của ")) {
            return "Đang tìm kế cận sau của " + title.substring("Kế cận sau của ".length());
        }
        if (title.startsWith("Kế cận trước của ")) {
            return "Đang tìm kế cận trước của " + title.substring("Kế cận trước của ".length());
        }
        return "Đang " + Character.toLowerCase(title.charAt(0)) + title.substring(1);
    }

    // Cấu hình kích thước cố định và lề cho cột phải.
    private Node buildRight() {
        // Đặt độ rộng cố định và lề bao quanh cột phải.
        rightColumn.setPrefWidth(Theme.RIGHT_WIDTH);
        rightColumn.setMinWidth(Theme.RIGHT_WIDTH);
        rightColumn.setPadding(new Insets(20, 20, 20, 0));
        return rightColumn;
    }

    // Sắp xếp lại các panel ở cột phải tuỳ theo loại cây có dùng giả mã hay không.
    private void rebuildRight(TreeTool tool) {
        // Xoá cũ, đặt thẻ bước trên cùng, thêm giả mã nếu cần và cho nhật ký giãn phần còn lại.
        rightColumn.getChildren().clear();
        rightColumn.getChildren().add(stepCard.getRoot());
        if (tool.usesPseudocode()) {
            rightColumn.getChildren().add(pseudocodePanel.getRoot());
        }
        rightColumn.getChildren().add(logPanel.getRoot());
        VBox.setVgrow(logPanel.getRoot(), Priority.ALWAYS);
    }
}
