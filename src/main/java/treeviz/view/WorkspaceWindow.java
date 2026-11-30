package treeviz.view;

import java.util.ArrayList;
import java.util.List;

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
import treeviz.trace.AlgorithmTrace;

/**
 * Cửa sổ chính, đi theo 4 bước trên một màn hình:
 * <ol>
 *   <li><b>Chọn số nút</b> (1–10).</li>
 *   <li><b>Chọn loại cây</b>: cây thường, cây nhị phân, cây nhị phân tìm kiếm, cây đỏ‑đen.</li>
 *   <li><b>Nhập cây</b> có đúng số nút đã chọn, theo cú pháp của loại đó rồi bấm “Dựng cây”.</li>
 *   <li><b>Chức năng</b>: chỉ hiện sau khi dựng cây thành công, đúng các thao tác của loại cây đã chọn.</li>
 * </ol>
 * Bên dưới là vùng vẽ, dải kết quả, thanh phát lại; cột phải là thẻ bước, giả mã, nhật ký.
 * <p>
 * Kỹ thuật OOP minh hoạ: hợp thành (cửa sổ tạo và sở hữu các panel), đa hình qua {@code List<TreeTool>}
 * (cửa sổ chỉ gọi phương thức của lớp cha), Observer ({@link StepPlayerListener}), lớp vô danh xử lý sự kiện,
 * layout pane ({@code BorderPane}, {@code VBox}, {@code HBox}, {@code StackPane}).
 */
public class WorkspaceWindow implements StepPlayerListener {

    private final BorderPane root = new BorderPane();
    private final StepPlayer player = new StepPlayer();
    private final TreeCanvasView treeView = new TreeCanvasView();
    private final List<TreeTool> tools = new ArrayList<TreeTool>();
    private final List<Button> typeButtons = new ArrayList<Button>();
    private final ComboBox<Integer> countCombo = new ComboBox<Integer>();
    private final Label descriptionLabel = Theme.label("", Theme.SIZE_BODY, false, Theme.MUTED);
    private final Label hintLabel = Theme.label("", Theme.SIZE_SMALL, false, Theme.MUTED);
    private final TextField input = new TextField();
    private final Button exampleButton = new Button("Ví dụ");
    private final Button buildButton = new Button("Dựng cây");
    private final Label functionTitle = Theme.label("", Theme.SIZE_BODY, true, Theme.INK);
    private final HBox functionHolder = new HBox();
    private final ScrollPane scroll = new ScrollPane();
    private final LegendBar legend = new LegendBar();
    private final ResultStrip resultStrip = new ResultStrip();
    private final ControlBar controlBar = new ControlBar(player);
    private final StepCard stepCard = new StepCard();
    private final PseudocodePanel pseudocodePanel = new PseudocodePanel();
    private final LogPanel logPanel = new LogPanel();
    private final VBox rightColumn = new VBox(Theme.GAP);
    private TreeTool current;

    /** Dựng toàn bộ cửa sổ và chọn loại cây đầu tiên. */
    public WorkspaceWindow() {
        // Upcasting: bốn bộ công cụ khác nhau cùng nằm trong danh sách kiểu lớp cha TreeTool.
        tools.add(new GeneralTreeTool(player, treeView));
        tools.add(new BinaryTreeTool(player, treeView));
        tools.add(new SearchTreeTool(player, treeView));
        tools.add(new RedBlackTool(player, treeView));
        player.addListener(this);
        player.addListener(stepCard);
        player.addListener(pseudocodePanel);
        player.addListener(logPanel);
        player.addListener(resultStrip);
        treeView.setNodeClickListener(new NodeClickListener() {
            @Override
            public void nodeClicked(int nodeId) {
                if (current != null) {
                    current.onNodeClicked(nodeId);
                }
            }
        });
        scroll.setContent(treeView.getPane());
        root.setStyle(Theme.groundStyle());
        root.setCenter(buildCenter());
        root.setRight(buildRight());
        selectTool(tools.get(0));
    }

    /** @return gốc của scene graph */
    public Parent getRoot() {
        return root;
    }

    /** Dừng tự chạy (gọi khi đóng ứng dụng). */
    public void shutdown() {
        player.pause();
    }

    /**
     * Chọn loại cây: đổi gợi ý nhập, xoá cây cũ, ẩn chức năng cho tới khi dựng cây mới.
     *
     * @param tool bộ công cụ của loại cây được chọn
     */
    public void selectTool(TreeTool tool) {
        player.pause();
        current = tool;
        for (int i = 0; i < tools.size(); i++) {
            if (tools.get(i) == tool) {
                Theme.stylePrimary(typeButtons.get(i));
            } else {
                Theme.styleSecondary(typeButtons.get(i));
            }
        }
        descriptionLabel.setText(tool.getDescription());
        hintLabel.setText(tool.getInputHint() + " Cây phải có đúng số nút đã chọn ở bước 1.");
        input.setText("");
        updatePrompt();
        tool.setupLegend(legend);
        resultStrip.setTitle(tool.getResultTitle());
        tool.onActivated();
        rebuildRight(tool);
        tool.reset();
        showFunctions(false);
    }

    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        treeView.showStep(trace, index);
    }

    @Override
    public void playingChanged(boolean playing) {
        // Thanh điều khiển tự đổi biểu tượng; cửa sổ không cần làm gì.
    }

    private void updatePrompt() {
        input.setPromptText("Ví dụ: " + current.getExample(countCombo.getValue()));
    }

    /** Hiện/ẩn thanh chức năng (chỉ hiện khi đã có cây). */
    private void showFunctions(boolean visible) {
        if (visible) {
            functionTitle.setText("4. Chức năng của " + current.getTitle().toLowerCase());
            functionHolder.getChildren().setAll(current.getToolbar());
            HBox.setHgrow(current.getToolbar(), Priority.ALWAYS);
        } else {
            functionTitle.setText("4. Chức năng");
            Label wait = Theme.label("Dựng cây xong, các chức năng của " + current.getTitle().toLowerCase()
                    + " sẽ hiện ở đây.", Theme.SIZE_SMALL, false, Theme.FAINT);
            functionHolder.getChildren().setAll(wait);
        }
    }

    /** Cột giữa: panel 4 bước (số nút, loại cây, nhập cây, chức năng), vùng vẽ, dải kết quả, thanh phát. */
    private Node buildCenter() {
        Label appTitle = Theme.label("TreeViz – Mô phỏng cấu trúc cây", Theme.SIZE_TITLE, true, Theme.INK);
        descriptionLabel.setWrapText(true);
        descriptionLabel.setMinHeight(Region.USE_PREF_SIZE);

        HBox firstRow = new HBox(16, buildCountRow(), buildTypeRow());
        firstRow.setAlignment(Pos.CENTER_LEFT);
        VBox setup = new VBox(10, firstRow, buildInputRow(), hintLabel, buildFunctionRow());
        setup.setPadding(new Insets(14));
        Theme.stylePanel(setup);
        setup.setMinHeight(Region.USE_PREF_SIZE);
        hintLabel.setWrapText(true);
        hintLabel.setMinHeight(Region.USE_PREF_SIZE);

        StackPane drawArea = buildDrawArea();
        VBox center = new VBox(12, appTitle, descriptionLabel, setup, drawArea, resultStrip.getRoot(),
                controlBar.getRoot());
        VBox.setVgrow(drawArea, Priority.ALWAYS);
        center.setPadding(new Insets(20, Theme.PAGE_PADDING, 20, Theme.PAGE_PADDING));
        return center;
    }

    /** Hàng “1. Số nút”: ô chọn 1–10; đổi số nút thì mọi bộ công cụ cùng đổi. */
    private Node buildCountRow() {
        for (int i = TreeTool.MIN_NODES; i <= TreeTool.MAX_NODES; i++) {
            countCombo.getItems().add(i);
        }
        countCombo.setValue(7);
        for (TreeTool t : tools) {
            t.setNodeCount(7);
        }
        Theme.styleCombo(countCombo, 70);
        countCombo.setOnAction(new EventHandler<ActionEvent>() {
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
        HBox row = new HBox(8, stepLabel("1. Số nút"), countCombo);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Hàng “2. Loại cây”: mỗi loại một nút, nút đang chọn tô màu chính. */
    private Node buildTypeRow() {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        Label typeLabel = stepLabel("2. Loại cây");
        typeLabel.setMinWidth(Region.USE_PREF_SIZE);
        row.getChildren().add(typeLabel);
        for (final TreeTool tool : tools) {
            Button b = new Button(tool.getTitle());
            Theme.styleSecondary(b);
            b.setMinWidth(Region.USE_PREF_SIZE);
            // Lớp vô danh dùng biến final 'tool' của vòng lặp bên ngoài.
            b.setOnAction(new EventHandler<ActionEvent>() {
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

    /** Hàng “3. Nhập cây”: ô nhập, nút Ví dụ, nút Dựng cây. */
    private Node buildInputRow() {
        Theme.styleField(input, 420);
        HBox.setHgrow(input, Priority.ALWAYS);
        input.setMaxWidth(Double.MAX_VALUE);
        Theme.styleSecondary(exampleButton);
        Theme.stylePrimary(buildButton);
        EventHandler<ActionEvent> handler = new EventHandler<ActionEvent>() {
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
        HBox row = new HBox(8, stepLabel("3. Nhập cây"), input, exampleButton, buildButton);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Hàng “4. Chức năng”: tiêu đề + chỗ đặt thanh công cụ của loại cây. */
    private Node buildFunctionRow() {
        Region rule = new Region();
        rule.setMinHeight(1);
        rule.setPrefHeight(1);
        rule.setStyle("-fx-background-color: " + Theme.css(Theme.RULE) + ";");
        functionHolder.setAlignment(Pos.CENTER_LEFT);
        functionHolder.setMinHeight(Theme.CONTROL_HEIGHT);
        return new VBox(8, rule, functionTitle, functionHolder);
    }

    private static Label stepLabel(String text) {
        Label l = Theme.label(text, Theme.SIZE_BODY, true, Theme.FOREST);
        l.setMinWidth(96);
        return l;
    }

    /** Dựng cây theo loại đang chọn; thành công thì hiện chức năng. */
    private void buildTree() {
        player.pause();
        boolean ok = current.build(input.getText());
        if (ok) {
            showFunctions(true);
        }
    }

    /** Vùng vẽ: panel trắng chứa {@code ScrollPane} và chú thích ở góc. */
    private StackPane buildDrawArea() {
        scroll.setStyle("-fx-background-color: transparent; -fx-background: " + Theme.css(Theme.SURFACE) + ";"
                + "-fx-padding: 0;");
        scroll.viewportBoundsProperty().addListener(new ChangeListener<Bounds>() {
            @Override
            public void changed(ObservableValue<? extends Bounds> obs, Bounds oldValue, Bounds newValue) {
                treeView.setAvailableWidth(newValue.getWidth());
                if (Math.abs(oldValue.getWidth() - newValue.getWidth()) > 1) {
                    treeView.redraw();
                }
            }
        });
        StackPane area = new StackPane(scroll, legend.getRoot());
        StackPane.setAlignment(legend.getRoot(), Pos.BOTTOM_LEFT);
        StackPane.setMargin(legend.getRoot(), new Insets(0, 0, 12, 12));
        Theme.stylePanel(area);
        area.setStyle(area.getStyle() + "-fx-padding: 1;");
        area.setMinHeight(240);
        return area;
    }

    private Node buildRight() {
        rightColumn.setPrefWidth(Theme.RIGHT_WIDTH);
        rightColumn.setMinWidth(Theme.RIGHT_WIDTH);
        rightColumn.setPadding(new Insets(20, 20, 20, 0));
        return rightColumn;
    }

    /** Cột phải: thẻ bước, giả mã (nếu loại cây dùng) và nhật ký. */
    private void rebuildRight(TreeTool tool) {
        rightColumn.getChildren().clear();
        rightColumn.getChildren().add(stepCard.getRoot());
        if (tool.usesPseudocode()) {
            rightColumn.getChildren().add(pseudocodePanel.getRoot());
        }
        rightColumn.getChildren().add(logPanel.getRoot());
        VBox.setVgrow(logPanel.getRoot(), Priority.ALWAYS);
    }
}
