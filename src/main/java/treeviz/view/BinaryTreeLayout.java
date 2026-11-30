package treeviz.view;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Point2D;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.TreeSnapshot;

/**
 * Đặt nút cây nhị phân: hoành độ = thứ tự của nút trong duyệt giữa × khoảng cách ngang,
 * tung độ = (độ sâu − 1) × khoảng cách mức. Nhờ vậy con trái luôn nằm bên trái cha, con phải bên phải,
 * và với cây nhị phân tìm kiếm các khoá tăng dần từ trái sang phải.
 * <p>
 * Kỹ thuật OOP minh hoạ: thực thi giao diện ({@code implements TreeLayout}), ghi đè, đệ quy,
 * đóng gói trạng thái tạm (bộ đếm thứ tự) trong thuộc tính {@code private}.
 */
public class BinaryTreeLayout implements TreeLayout {

    private final double gapX;
    private final double gapY;
    /** Thứ tự duyệt giữa của nút kế tiếp; chỉ dùng trong một lần gọi {@link #layout}. */
    private int nextColumn;

    /** Dùng khoảng cách mặc định trong {@link Theme}. */
    public BinaryTreeLayout() {
        this(Theme.NODE_GAP_X, Theme.LEVEL_GAP_Y);
    }

    /**
     * @param gapX khoảng cách ngang giữa hai nút liền nhau trong duyệt giữa
     * @param gapY khoảng cách giữa hai mức
     */
    public BinaryTreeLayout(double gapX, double gapY) {
        this.gapX = gapX;
        this.gapY = gapY;
    }

    @Override
    public Map<Integer, Point2D> layout(TreeSnapshot snapshot) {
        Map<Integer, Point2D> result = new LinkedHashMap<Integer, Point2D>();
        nextColumn = 0;
        place(snapshot, snapshot.getRootId(), 0, result);
        return result;
    }

    /** Duyệt giữa: đặt cây con trái, rồi nút, rồi cây con phải. */
    private void place(TreeSnapshot s, int id, int level, Map<Integer, Point2D> result) {
        NodeSnapshot node = s.getNode(id);
        if (node == null) {
            return;
        }
        List<Integer> children = node.getChildIds();
        if (children.size() > 0) {
            place(s, children.get(0), level + 1, result);
        }
        result.put(id, new Point2D(nextColumn * gapX, level * gapY));
        nextColumn++;
        if (children.size() > 1) {
            place(s, children.get(1), level + 1, result);
        }
    }
}
