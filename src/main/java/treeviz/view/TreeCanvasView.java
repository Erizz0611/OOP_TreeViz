package treeviz.view;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

// Vùng vẽ ảnh chụp cây bằng các hình cơ bản JavaFX kèm hiệu ứng đổi màu.
public class TreeCanvasView {

    // Khoảng cách ngang tối thiểu để hai nút tròn không chạm nhau.
    private static final double MIN_GAP_X = 2 * Theme.NODE_RADIUS + 6;
    // Thời lượng hiệu ứng chuyển màu nền nút khi đổi bước.
    private static final Duration FADE = Duration.millis(150);
    // Độ dài cạnh ô vuông biểu diễn nút NIL.
    private static final double NIL_SIZE = 12;
    // Chiều rộng chừa bên trái để đặt nhãn mức.
    private static final double LEVEL_LABEL_WIDTH = 80;

    // Pane JavaFX chứa toàn bộ hình vẽ cây.
    private final Pane pane = new Pane();
    // Chiều rộng vùng nhìn thấy dùng để căn giữa cây.
    private double availableWidth;
    // Đối tượng nhận sự kiện khi người dùng nhấp vào nút.
    private NodeClickListener clickListener;
    // Cờ bật hoặc tắt vẽ các ô NIL của cây đỏ-đen.
    private boolean showNil;
    // Cờ bật hoặc tắt hiển thị nhãn mức bên trái.
    private boolean showLevels;
    // Ảnh chụp cây vẽ gần nhất để vẽ lại khi đổi kích thước.
    private TreeSnapshot lastSnapshot;
    // Trạng thái tô màu gần nhất tương ứng với ảnh chụp cuối.
    private Map<Integer, NodeState> lastStates = new HashMap<Integer, NodeState>();
    // Màu nền của từng nút ở lần vẽ trước để tạo hiệu ứng chuyển mượt.
    private Map<Integer, Color> lastFills = new HashMap<Integer, Color>();

    // Trả về Pane chứa hình vẽ cây.
    public Pane getPane() {
        // Trả về vùng vẽ chính.
        return pane;
    }

    // Cập nhật chiều rộng vùng nhìn thấy để căn giữa hình vẽ.
    public void setAvailableWidth(double width) {
        // Lưu chiều rộng mới.
        this.availableWidth = width;
    }

    // Xoá toàn bộ hình vẽ hiện tại và đặt kích thước về 0.
    public void clear() {
        // Dọn sạch các hình con và đặt lại kích thước ưu tiên.
        pane.getChildren().clear();
        pane.setPrefSize(0, 0);
    }

    // Gán listener nhận sự kiện nhấp chuột vào nút cây.
    public void setNodeClickListener(NodeClickListener listener) {
        // Lưu listener mới.
        this.clickListener = listener;
    }

    // Bật hoặc tắt vẽ ô NIL rồi vẽ lại ngay.
    public void setShowNil(boolean showNil) {
        // Cập nhật cờ hiển thị NIL và vẽ lại cây hiện tại.
        this.showNil = showNil;
        redraw();
    }

    // Bật hoặc tắt hiển thị nhãn mức ở lề trái.
    public void setShowLevels(boolean showLevels) {
        // Lưu cờ hiển thị nhãn mức.
        this.showLevels = showLevels;
    }

    // Vẽ trạng thái cây tại bước thứ index của dãy bước.
    public void showStep(AlgorithmTrace trace, int index) {
        // Lấy ảnh chụp của bước và tính bảng trạng thái tô màu rồi vẽ.
        draw(trace.getStep(index).getSnapshot(), StepHighlighter.compute(trace, index));
    }

    // Vẽ lại ảnh chụp gần nhất khi vùng nhìn hoặc tuỳ chọn thay đổi.
    public void redraw() {
        // Chỉ vẽ lại khi đã có ảnh chụp cây trước đó.
        if (lastSnapshot != null) {
            draw(lastSnapshot, lastStates);
        }
    }

    // Tính lề trái để hình vẽ nằm giữa vùng nhìn, không nhỏ hơn lề chuẩn.
    private double centeredLeft(double contentWidth) {
        // left: toạ độ x bắt đầu để khối rộng contentWidth nằm giữa vùng nhìn availableWidth.
        double left = (availableWidth - contentWidth) / 2;
        return Math.max(Theme.CANVAS_MARGIN, left);
    }

    // Hiển thị một dòng thông báo thay cho hình vẽ cây.
    private void showMessage(String message) {
        // Xoá hình cũ rồi đặt dòng chữ thông báo ở góc trên trái.
        clear();
        // text: đối tượng chữ JavaFX hiển thị thông báo trên vùng vẽ.
        Text text = new Text(message);
        text.setFont(Theme.font(Theme.SIZE_BODY));
        text.setFill(Theme.MUTED);
        text.setX(Theme.CANVAS_MARGIN);
        text.setY(Theme.CANVAS_MARGIN);
        pane.getChildren().add(text);
    }

    // Kiểm tra ảnh chụp hợp lệ rồi chuyển sang bước dựng hình chi tiết.
    private void draw(Snapshot snapshot, Map<Integer, NodeState> states) {
        // Không phải ảnh chụp cây thì xoá cache và báo chưa có cây.
        if (!(snapshot instanceof TreeSnapshot)) {
            lastSnapshot = null;
            showMessage("Chưa có cây để vẽ.");
            return;
        }
        // tree: ảnh chụp cây sau khi ép kiểu từ snapshot; lưu cache để redraw khi đổi kích thước.
        TreeSnapshot tree = (TreeSnapshot) snapshot;
        lastSnapshot = tree;
        lastStates = states;
        if (tree.isEmpty()) {
            showMessage("Cây rỗng.");
            return;
        }
        // Vẽ cây không rỗng.
        render(tree, states);
    }

    // Tính bố cục toạ độ và vẽ lần lượt cạnh, ô NIL, nhãn mức và các nút.
    private void render(TreeSnapshot tree, Map<Integer, NodeState> states) {
        // Xoá hình cũ và chọn thuật toán bố cục theo loại cây nhị phân hay cây thường.
        clear();
        // gapX: khoảng cách ngang giữa hai cột nút liền kề; layout: bộ tính toạ độ phù hợp loại cây.
        double gapX = chooseGap(tree);
        TreeLayout layout = tree.isBinary()
                ? new BinaryTreeLayout(gapX, Theme.LEVEL_GAP_Y)
                : new GeneralTreeLayout(gapX, Theme.LEVEL_GAP_Y);
        // raw: bảng toạ độ thô (id nút -> Point2D) trước khi dịch lề và căn giữa.
        Map<Integer, Point2D> raw = layout.layout(tree);
        // width, height: chiều rộng và chiều cao lớn nhất của khung bao cây theo toạ độ thô.
        double width = 0;
        double height = 0;
        // p: toạ độ thô của từng nút khi quét tìm khung bao.
        for (Point2D p : raw.values()) {
            width = Math.max(width, p.getX());
            height = Math.max(height, p.getY());
        }
        // reserve: phần bề ngang chừa bên trái cho nhãn mức (0 nếu tắt nhãn mức).
        // left, top: độ dịch sang phải và xuống dưới để căn giữa cây và chừa lề khung vẽ.
        double reserve = showLevels ? LEVEL_LABEL_WIDTH : 0;
        double left = centeredLeft(width + reserve) + reserve;
        double top = Theme.CANVAS_MARGIN;
        // pos: bảng toạ độ vẽ cuối cùng (id nút -> Point2D) sau khi cộng độ dịch (left, top).
        Map<Integer, Point2D> pos = new LinkedHashMap<Integer, Point2D>();
        for (Integer id : raw.keySet()) {
            pos.put(id, raw.get(id).add(left, top));
        }
        // Vẽ cạnh trước để nút nằm đè lên đầu cạnh, vẽ thêm NIL và nhãn mức nếu bật.
        drawEdges(tree, pos, states);
        if (showNil) {
            drawNils(tree, pos, gapX);
        }
        if (showLevels) {
            drawLevelLabels(height, top, left - reserve);
        }
        // fills: bảng lưu màu nền đích của từng nút ở bước này để tạo hiệu ứng chuyển mượt bước sau.
        Map<Integer, Color> fills = new HashMap<Integer, Color>();
        for (Integer id : pos.keySet()) {
            drawNode(tree.getNode(id), pos.get(id), states.get(id), fills);
        }
        lastFills = fills;
        // Chừa thêm khoảng trống phía dưới cho thanh chú thích ở góc.
        pane.setPrefSize(left + width + Theme.CANVAS_MARGIN, top + height + Theme.NODE_RADIUS + 44);
    }

    // Chọn khoảng cách ngang phù hợp theo độ dài nhãn và độ rộng vùng nhìn.
    private double chooseGap(TreeSnapshot tree) {
        // longest: độ dài lớn nhất trong các nhãn nút; columns: số cột ngang cần xếp trên cây.
        int longest = 1;
        int columns = 0;
        for (Integer id : tree.getNodeIds()) {
            // node: ảnh chụp nút ứng với mã id đang quét.
            NodeSnapshot node = tree.getNode(id);
            longest = Math.max(longest, node.getLabel().length());
            if (tree.isBinary() || node.getChildIds().isEmpty()) {
                columns++;
            }
        }
        // gap: khoảng cách ngang dự kiến; available: chiều rộng khả dụng sau khi trừ lề và nhãn mức.
        double gap = Math.max(Theme.NODE_GAP_X, longest * 9 + 22);
        double available = availableWidth - 2 * Theme.CANVAS_MARGIN - (showLevels ? LEVEL_LABEL_WIDTH : 0);
        if (available > 0 && columns > 1 && (columns - 1) * gap > available) {
            gap = Math.max(Math.max(MIN_GAP_X, longest * 9 + 10), available / (columns - 1));
        }
        return gap;
    }

    // Vẽ các cạnh nối cha-con và tô nổi những cạnh nằm trên đường đang xét.
    private void drawEdges(TreeSnapshot tree, Map<Integer, Point2D> pos, Map<Integer, NodeState> states) {
        // id: mã nút cha; childId: mã từng nút con của id.
        for (Integer id : pos.keySet()) {
            for (Integer childId : tree.getNode(id).getChildIds()) {
                // child: toạ độ tâm của nút con (null nếu là nhánh rỗng NO_NODE).
                Point2D child = pos.get(childId);
                if (child == null) {
                    continue;
                }
                // parent: toạ độ tâm nút cha; line: đoạn thẳng nối cha-con; onPath: cạnh thuộc đường đang xét.
                Point2D parent = pos.get(id);
                Line line = new Line(parent.getX(), parent.getY(), child.getX(), child.getY());
                boolean onPath = isOnPath(states.get(id)) && isOnPath(states.get(childId));
                line.setStroke(onPath ? Theme.SUN_DEEP : Theme.BARK);
                line.setStrokeWidth(onPath ? 3 : 2);
                pane.getChildren().add(line);
            }
        }
    }

    // Kiểm tra trạng thái nút có thuộc đường đi đang xét không.
    private static boolean isOnPath(NodeState state) {
        // Đường đang xét gồm nút đã đi qua và nút đang xét.
        return state == NodeState.PASSED || state == NodeState.CURRENT || state == NodeState.DONE;
    }

    // Vẽ ô vuông đen NIL dưới các nhánh con rỗng của nút cây đỏ-đen.
    private void drawNils(TreeSnapshot tree, Map<Integer, Point2D> pos, double gapX) {
        // Duyệt mọi nút có thuộc tính màu đỏ/đen.
        for (Integer id : pos.keySet()) {
            // node: ảnh chụp nút hiện tại trên cây đỏ-đen.
            NodeSnapshot node = tree.getNode(id);
            if (node.getColor() == null) {
                continue;
            }
            // children: danh sách id con trái (i=0) và con phải (i=1) của nút.
            List<Integer> children = node.getChildIds();
            for (int i = 0; i < children.size(); i++) {
                if (children.get(i) != NodeSnapshot.NO_NODE) {
                    continue;
                }
                // p: tâm nút cha; x, y: tâm ô NIL lệch trái/phải phía dưới nút cha.
                Point2D p = pos.get(id);
                double x = p.getX() + (i == 0 ? -1 : 1) * gapX * 0.32;
                double y = p.getY() + Theme.LEVEL_GAP_Y * 0.55;
                // stem: đoạn nối ngắn tới NIL; nil: hình vuông đen biểu diễn lá NIL.
                Line stem = new Line(p.getX(), p.getY(), x, y);
                stem.setStroke(Theme.BARK);
                stem.setStrokeWidth(1);
                Rectangle nil = new Rectangle(x - NIL_SIZE / 2, y - NIL_SIZE / 2, NIL_SIZE, NIL_SIZE);
                nil.setFill(Theme.RB_BLACK);
                pane.getChildren().addAll(stem, nil);
            }
        }
    }

    // Vẽ các nhãn "Mức 1", "Mức 2"... dọc theo lề trái vùng vẽ.
    private void drawLevelLabels(double height, double top, double x) {
        // levels: tổng số mức suy ra từ chiều cao cây; k: số thứ tự mức (bắt đầu từ 1).
        int levels = (int) Math.round(height / Theme.LEVEL_GAP_Y) + 1;
        for (int k = 1; k <= levels; k++) {
            // text: nhãn "Mức k" đặt thẳng hàng ở lề trái theo độ cao mức k.
            Text text = new Text(x, top + (k - 1) * Theme.LEVEL_GAP_Y + 4, "Mức " + k);
            text.setFont(Theme.font(Theme.SIZE_SMALL));
            text.setFill(Theme.FAINT);
            pane.getChildren().add(text);
        }
    }

    // Vẽ một nút gồm vòng nhấn mạnh, hình tròn, nhãn và gắn sự kiện nhấp chuột.
    private void drawNode(NodeSnapshot node, Point2D p, NodeState state, Map<Integer, Color> fills) {
        // Mặc định trạng thái bình thường nếu nút không có trong bảng trạng thái.
        if (state == null) {
            state = NodeState.NORMAL;
        }
        // group: nhóm hình của một nút để gắn chung sự kiện chuột; text: nhãn chữ trong nút.
        Group group = new Group();
        Text text = new Text(node.getLabel());
        text.setFont(node.getLabel().length() > 3 ? Theme.font(Theme.SIZE_SMALL, true) : Theme.nodeFont());
        // radius: bán kính hình tròn nút, tự nới rộng nếu nhãn chữ dài hơn chuẩn.
        double radius = Math.max(Theme.NODE_RADIUS, text.getLayoutBounds().getWidth() / 2 + 6);
        // Nếu là nút đang xét thì vẽ thêm vòng tròn nổi bên ngoài.
        if (state == NodeState.CURRENT) {
            // ring: vòng viền vàng bao ngoài để làm nổi nút đang xét.
            Circle ring = new Circle(p.getX(), p.getY(), radius + 4.5);
            ring.setFill(Color.TRANSPARENT);
            ring.setStroke(Theme.SUN);
            ring.setStrokeWidth(3);
            group.getChildren().add(ring);
        }
        // circle: hình tròn chính của nút; textColor: màu chữ tương phản với nền nút.
        Circle circle = new Circle(p.getX(), p.getY(), radius);
        Color textColor = paint(circle, state, node.getColor());
        text.setFill(textColor);
        text.setX(p.getX() - text.getLayoutBounds().getWidth() / 2);
        text.setTextOrigin(VPos.CENTER);
        text.setY(p.getY());
        // Lưu màu đích trước khi hiệu ứng tạm đặt lại màu cũ.
        fills.put(node.getId(), (Color) circle.getFill());
        animateFill(node.getId(), circle);
        // Gom hình tròn, nhãn vào nhóm, gắn sự kiện nhấp chuột rồi đưa lên Pane.
        group.getChildren().addAll(circle, text);
        attachClick(group, node.getId());
        pane.getChildren().add(group);
    }

    // Chạy hiệu ứng chuyển màu nền mượt nếu màu nút thay đổi so với bước trước.
    private void animateFill(int id, Circle circle) {
        // oldFill: màu nền của nút id ở lần vẽ trước; newFill: màu nền đích ở bước hiện tại.
        Color oldFill = lastFills.get(id);
        Color newFill = (Color) circle.getFill();
        // Khác màu thì bắt đầu từ màu cũ và chuyển dần sang màu mới.
        if (oldFill != null && !oldFill.equals(newFill)) {
            circle.setFill(oldFill);
            // fade: hiệu ứng chuyển dần màu nền từ oldFill sang newFill trong thời lượng FADE.
            FillTransition fade = new FillTransition(FADE, circle, oldFill, newFill);
            fade.play();
        }
    }

    // Gắn con trỏ bàn tay và sự kiện nhấp chuột cho nhóm hình của một nút.
    private void attachClick(Group group, final int id) {
        // Đặt con trỏ tay và đăng ký bộ lắng nghe chuột.
        group.setCursor(Cursor.HAND);
        group.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            // Chuyển id nút vừa nhấp tới clickListener nếu đã đăng ký.
            @Override
            public void handle(MouseEvent event) {
                if (clickListener != null) {
                    clickListener.nodeClicked(id);
                }
            }
        });
    }

    // Tô nền, viền cho hình tròn nút theo trạng thái hoặc màu đỏ-đen và trả màu chữ.
    static Color paint(Circle circle, NodeState state, String rbColor) {
        // Đặt lại kiểu viền liền và độ dày chuẩn.
        circle.getStrokeDashArray().clear();
        circle.setStrokeWidth(2);
        // Nếu là nút cây đỏ-đen thì luôn giữ đúng màu đỏ hoặc đen với chữ trắng.
        if (rbColor != null) {
            // fill: màu nền đỏ hoặc đen tương ứng với thuộc tính rbColor của nút.
            Color fill = "RED".equals(rbColor) ? Theme.RB_RED : Theme.RB_BLACK;
            circle.setFill(fill);
            circle.setStroke(fill);
            return Theme.WHITE;
        }
        // Với các cây khác, chọn bảng màu nền, viền và chữ theo trạng thái nút.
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
