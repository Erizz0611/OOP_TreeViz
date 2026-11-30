package treeviz.view;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javafx.animation.FillTransition;
import javafx.event.EventHandler;
import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;
import treeviz.trace.AlgorithmTrace;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.Snapshot;
import treeviz.trace.TreeSnapshot;

/**
 * Vẽ ảnh chụp cây bằng {@code Circle} (nút = lá cây), {@code Line} (cạnh = cành) và {@code Text},
 * tô màu theo {@link NodeState} đúng bảng trạng thái của {@link Theme}. Nút cây đỏ‑đen luôn giữ màu
 * đỏ/đen thật, nút đang xét có thêm vòng ngoài màu nắng. Khi chuyển bước, màu nút đổi mượt trong 150 ms.
 * <p>
 * Lớp bọc một {@link Pane} (kết tập): cửa sổ đặt {@link #pane} vào {@code ScrollPane}.
 * <p>
 * Kỹ thuật OOP minh hoạ: kết tập ({@code Pane}), đóng gói (trạng thái vẽ gần nhất là {@code private}),
 * {@code instanceof} + ép kiểu xuống ({@code Snapshot → TreeSnapshot}), đa hình qua giao diện
 * {@link TreeLayout}, xử lý sự kiện chuột bằng lớp vô danh {@code EventHandler<MouseEvent>}.
 */
public class TreeCanvasView {

    /** Khoảng cách ngang nhỏ nhất giữa hai nút (để hai hình tròn không chạm nhau). */
    private static final double MIN_GAP_X = 2 * Theme.NODE_RADIUS + 6;
    /** Thời gian đổi màu nút khi chuyển bước. */
    private static final Duration FADE = Duration.millis(150);
    /** Cạnh ô vuông NIL. */
    private static final double NIL_SIZE = 12;
    /** Chỗ chừa bên trái cho nhãn “Mức k”. */
    private static final double LEVEL_LABEL_WIDTH = 56;

    private final Pane pane = new Pane();
    /** Chiều rộng vùng nhìn thấy (để căn giữa hình); 0 = chưa biết. */
    private double availableWidth;
    private NodeClickListener clickListener;
    private boolean showNil;
    private boolean showLevels;
    /** Ảnh chụp và trạng thái vẽ gần nhất (để vẽ lại khi đổi kích thước/bật NIL). */
    private TreeSnapshot lastSnapshot;
    private Map<Integer, NodeState> lastStates = new HashMap<Integer, NodeState>();
    /** Màu nền của từng nút ở lần vẽ trước, để chạy hiệu ứng đổi màu. */
    private Map<Integer, Color> lastFills = new HashMap<Integer, Color>();

    /** @return nút JavaFX chứa hình vẽ (đặt vào {@code ScrollPane} của cửa sổ) */
    public Pane getPane() {
        return pane;
    }

    /**
     * Cập nhật chiều rộng vùng nhìn thấy để căn giữa hình.
     *
     * @param width chiều rộng (px)
     */
    public void setAvailableWidth(double width) {
        this.availableWidth = width;
    }

    /** Xoá sạch hình vẽ. */
    public void clear() {
        pane.getChildren().clear();
        pane.setPrefSize(0, 0);
    }

    /** @param listener nơi nhận sự kiện nhấp vào nút (có thể {@code null}) */
    public void setNodeClickListener(NodeClickListener listener) {
        this.clickListener = listener;
    }

    /** Bật/tắt vẽ ô NIL dưới các nút cây đỏ‑đen. */
    public void setShowNil(boolean showNil) {
        this.showNil = showNil;
        redraw();
    }

    /** Bật/tắt nhãn “Mức k” bên trái mỗi mức. */
    public void setShowLevels(boolean showLevels) {
        this.showLevels = showLevels;
    }

    /**
     * Vẽ một ảnh chụp, các nút trong {@code highlight} tô “đang xét”.
     *
     * @param snapshot  ảnh chụp cần vẽ
     * @param highlight id các nút đang xét
     */
    public void show(Snapshot snapshot, Set<Integer> highlight) {
        Map<Integer, NodeState> states = new HashMap<Integer, NodeState>();
        for (Integer id : highlight) {
            states.put(id, NodeState.CURRENT);
        }
        draw(snapshot, states);
    }

    /**
     * Vẽ bước thứ {@code index}: ảnh chụp của bước + trạng thái mọi nút tính từ các bước trước.
     *
     * @param trace dãy bước
     * @param index chỉ số bước (từ 0)
     */
    public void showStep(AlgorithmTrace trace, int index) {
        draw(trace.getStep(index).getSnapshot(), StepHighlighter.compute(trace, index));
    }

    /** Vẽ lại hình gần nhất (khi cửa sổ đổi kích thước, bật/tắt NIL). */
    public void redraw() {
        if (lastSnapshot != null) {
            draw(lastSnapshot, lastStates);
        }
    }

    /** Lề trái để một hình rộng {@code contentWidth} nằm giữa vùng nhìn thấy (ít nhất bằng lề mặc định). */
    private double centeredLeft(double contentWidth) {
        double left = (availableWidth - contentWidth) / 2;
        return Math.max(Theme.CANVAS_MARGIN, left);
    }

    /** Hiện một dòng chữ thay cho hình (ví dụ “Cây rỗng”). */
    private void showMessage(String message) {
        clear();
        Text text = new Text(message);
        text.setFont(Theme.font(Theme.SIZE_BODY));
        text.setFill(Theme.MUTED);
        text.setX(Theme.CANVAS_MARGIN);
        text.setY(Theme.CANVAS_MARGIN);
        pane.getChildren().add(text);
    }

    /** Chọn và vẽ: chỉ vẽ được ảnh chụp cây. */
    private void draw(Snapshot snapshot, Map<Integer, NodeState> states) {
        // instanceof + ép kiểu xuống: biến kiểu lớp cha Snapshot đang trỏ tới đối tượng TreeSnapshot thì
        // mới được ép sang TreeSnapshot để gọi getNode/getRootId (lớp cha không có các phương thức này).
        if (!(snapshot instanceof TreeSnapshot)) {
            lastSnapshot = null;
            showMessage("Chưa có cây để vẽ.");
            return;
        }
        TreeSnapshot tree = (TreeSnapshot) snapshot;
        lastSnapshot = tree;
        lastStates = states;
        if (tree.isEmpty()) {
            showMessage("Cây rỗng.");
            return;
        }
        render(tree, states);
    }

    /** Tính toạ độ rồi vẽ cạnh, ô NIL, nhãn mức và nút. */
    private void render(TreeSnapshot tree, Map<Integer, NodeState> states) {
        clear();
        double gapX = chooseGap(tree);
        TreeLayout layout = tree.isBinary()
                ? new BinaryTreeLayout(gapX, Theme.LEVEL_GAP_Y)
                : new GeneralTreeLayout(gapX, Theme.LEVEL_GAP_Y);
        Map<Integer, Point2D> raw = layout.layout(tree);
        double width = 0;
        double height = 0;
        for (Point2D p : raw.values()) {
            width = Math.max(width, p.getX());
            height = Math.max(height, p.getY());
        }
        double reserve = showLevels ? LEVEL_LABEL_WIDTH : 0;
        double left = centeredLeft(width + reserve) + reserve;
        double top = Theme.CANVAS_MARGIN;
        Map<Integer, Point2D> pos = new LinkedHashMap<Integer, Point2D>();
        for (Integer id : raw.keySet()) {
            pos.put(id, raw.get(id).add(left, top));
        }
        drawEdges(tree, pos, states);
        if (showNil) {
            drawNils(tree, pos, gapX);
        }
        if (showLevels) {
            drawLevelLabels(height, top, left - reserve);
        }
        Map<Integer, Color> fills = new HashMap<Integer, Color>();
        for (Integer id : pos.keySet()) {
            drawNode(tree.getNode(id), pos.get(id), states.get(id), fills);
        }
        lastFills = fills;
        // Chừa thêm phía dưới cho chú thích ở góc vùng vẽ.
        pane.setPrefSize(left + width + Theme.CANVAS_MARGIN, top + height + Theme.NODE_RADIUS + 44);
    }

    /** Khoảng cách ngang: rộng hơn khi nhãn dài, hẹp lại (không dưới mức tối thiểu) khi cây nhiều nút. */
    private double chooseGap(TreeSnapshot tree) {
        int longest = 1;
        int columns = 0;
        for (Integer id : tree.getNodeIds()) {
            NodeSnapshot node = tree.getNode(id);
            longest = Math.max(longest, node.getLabel().length());
            if (tree.isBinary() || node.getChildIds().isEmpty()) {
                columns++;
            }
        }
        double gap = Math.max(Theme.NODE_GAP_X, longest * 9 + 22);
        double available = availableWidth - 2 * Theme.CANVAS_MARGIN - (showLevels ? LEVEL_LABEL_WIDTH : 0);
        if (available > 0 && columns > 1 && (columns - 1) * gap > available) {
            gap = Math.max(Math.max(MIN_GAP_X, longest * 9 + 10), available / (columns - 1));
        }
        return gap;
    }

    /** Vẽ cạnh: màu cành 2px, cạnh nằm trên đường đang xét màu nắng đậm 3px. */
    private void drawEdges(TreeSnapshot tree, Map<Integer, Point2D> pos, Map<Integer, NodeState> states) {
        for (Integer id : pos.keySet()) {
            for (Integer childId : tree.getNode(id).getChildIds()) {
                Point2D child = pos.get(childId);
                if (child == null) {
                    continue;
                }
                Point2D parent = pos.get(id);
                Line line = new Line(parent.getX(), parent.getY(), child.getX(), child.getY());
                boolean onPath = isOnPath(states.get(id)) && isOnPath(states.get(childId));
                line.setStroke(onPath ? Theme.SUN_DEEP : Theme.BARK);
                line.setStrokeWidth(onPath ? 3 : 2);
                pane.getChildren().add(line);
            }
        }
    }

    private static boolean isOnPath(NodeState state) {
        return state == NodeState.PASSED || state == NodeState.CURRENT;
    }

    /** Vẽ ô NIL (vuông đen nhỏ) dưới mỗi ô con rỗng của nút có màu. */
    private void drawNils(TreeSnapshot tree, Map<Integer, Point2D> pos, double gapX) {
        for (Integer id : pos.keySet()) {
            NodeSnapshot node = tree.getNode(id);
            if (node.getColor() == null) {
                continue;
            }
            List<Integer> children = node.getChildIds();
            for (int i = 0; i < children.size(); i++) {
                if (children.get(i) != NodeSnapshot.NO_NODE) {
                    continue;
                }
                Point2D p = pos.get(id);
                double x = p.getX() + (i == 0 ? -1 : 1) * gapX * 0.32;
                double y = p.getY() + Theme.LEVEL_GAP_Y * 0.55;
                Line stem = new Line(p.getX(), p.getY(), x, y);
                stem.setStroke(Theme.BARK);
                stem.setStrokeWidth(1);
                Rectangle nil = new Rectangle(x - NIL_SIZE / 2, y - NIL_SIZE / 2, NIL_SIZE, NIL_SIZE);
                nil.setFill(Theme.RB_BLACK);
                pane.getChildren().addAll(stem, nil);
            }
        }
    }

    /** Nhãn “Mức 1”, “Mức 2”… ở bên trái mỗi mức. */
    private void drawLevelLabels(double height, double top, double x) {
        int levels = (int) Math.round(height / Theme.LEVEL_GAP_Y) + 1;
        for (int k = 1; k <= levels; k++) {
            Text text = new Text(x - LEVEL_LABEL_WIDTH + 8, top + (k - 1) * Theme.LEVEL_GAP_Y + 4, "Mức " + k);
            text.setFont(Theme.font(Theme.SIZE_SMALL));
            text.setFill(Theme.FAINT);
            pane.getChildren().add(text);
        }
    }

    /** Vẽ một nút (vòng ngoài nếu đang xét, hình tròn, nhãn) và gắn xử lý nhấp chuột. */
    private void drawNode(NodeSnapshot node, Point2D p, NodeState state, Map<Integer, Color> fills) {
        if (state == null) {
            state = NodeState.NORMAL;
        }
        Group group = new Group();
        Text text = new Text(node.getLabel());
        text.setFont(node.getLabel().length() > 3 ? Theme.font(Theme.SIZE_SMALL, true) : Theme.nodeFont());
        double radius = Math.max(Theme.NODE_RADIUS, text.getLayoutBounds().getWidth() / 2 + 6);
        if (state == NodeState.CURRENT) {
            Circle ring = new Circle(p.getX(), p.getY(), radius + 4.5);
            ring.setFill(Color.TRANSPARENT);
            ring.setStroke(Theme.SUN);
            ring.setStrokeWidth(3);
            group.getChildren().add(ring);
        }
        Circle circle = new Circle(p.getX(), p.getY(), radius);
        Color textColor = paint(circle, state, node.getColor());
        text.setFill(textColor);
        text.setX(p.getX() - text.getLayoutBounds().getWidth() / 2);
        text.setTextOrigin(VPos.CENTER);
        text.setY(p.getY());
        // Ghi màu đích trước khi animateFill tạm đặt lại màu cũ cho hiệu ứng.
        fills.put(node.getId(), (Color) circle.getFill());
        animateFill(node.getId(), circle);
        group.getChildren().addAll(circle, text);
        attachClick(group, node.getId());
        pane.getChildren().add(group);
    }

    /** Đổi màu mượt từ màu cũ sang màu mới nếu nút đã có ở lần vẽ trước. */
    private void animateFill(int id, Circle circle) {
        Color oldFill = lastFills.get(id);
        Color newFill = (Color) circle.getFill();
        if (oldFill != null && !oldFill.equals(newFill)) {
            circle.setFill(oldFill);
            FillTransition fade = new FillTransition(FADE, circle, oldFill, newFill);
            fade.play();
        }
    }

    /** Gắn xử lý nhấp chuột cho một nút (lớp vô danh như cách viết chuẩn của JavaFX). */
    private void attachClick(Group group, final int id) {
        group.setCursor(Cursor.HAND);
        group.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                if (clickListener != null) {
                    clickListener.nodeClicked(id);
                }
            }
        });
    }

    /**
     * Tô một hình tròn theo trạng thái (dùng chung cho hình vẽ và chú thích).
     *
     * @param circle  hình tròn cần tô
     * @param state   trạng thái nút
     * @param rbColor "RED"/"BLACK" nếu là nút cây đỏ‑đen, ngược lại {@code null}
     * @return màu chữ phù hợp với nền
     */
    static Color paint(Circle circle, NodeState state, String rbColor) {
        circle.getStrokeDashArray().clear();
        circle.setStrokeWidth(2);
        if (rbColor != null) {
            Color fill = "RED".equals(rbColor) ? Theme.RB_RED : Theme.RB_BLACK;
            circle.setFill(fill);
            circle.setStroke(fill);
            return Theme.WHITE;
        }
        switch (state) {
            case PASSED:
                circle.setFill(Theme.SUN_PALE);
                circle.setStroke(Theme.SUN);
                return Theme.INK;
            case CURRENT:
                circle.setFill(Theme.SUN);
                circle.setStroke(Theme.SUN_DEEP);
                return Theme.INK;
            case DONE:
                circle.setFill(Theme.LEAF);
                circle.setStroke(Theme.LEAF);
                return Theme.WHITE;
            case DOOMED:
                circle.setFill(Theme.SURFACE);
                circle.setStroke(Theme.ERROR);
                circle.getStrokeDashArray().addAll(5.0, 4.0);
                return Theme.ERROR;
            default:
                circle.setFill(Theme.LEAF_PALE);
                circle.setStroke(Theme.FOREST);
                return Theme.INK;
        }
    }
}
