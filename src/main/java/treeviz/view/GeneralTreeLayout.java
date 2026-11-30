package treeviz.view;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Point2D;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.TreeSnapshot;

/**
 * Đặt nút cây tổng quát: các lá được xếp lần lượt từ trái qua phải, mỗi nút trong nằm chính giữa
 * con đầu tiên và con cuối cùng của nó; tung độ = (độ sâu − 1) × khoảng cách mức.
 * <p>
 * Kỹ thuật OOP minh hoạ: thực thi giao diện, ghi đè, đệ quy (tính vị trí con trước rồi mới tới cha –
 * giống duyệt thứ tự sau).
 */
public class GeneralTreeLayout implements TreeLayout {

    private final double gapX;
    private final double gapY;
    /** Số lá đã đặt; chỉ dùng trong một lần gọi {@link #layout}. */
    private int nextLeaf;

    /** Dùng khoảng cách mặc định trong {@link Theme}. */
    public GeneralTreeLayout() {
        this(Theme.NODE_GAP_X, Theme.LEVEL_GAP_Y);
    }

    /**
     * @param gapX khoảng cách ngang giữa hai lá liền nhau
     * @param gapY khoảng cách giữa hai mức
     */
    public GeneralTreeLayout(double gapX, double gapY) {
        this.gapX = gapX;
        this.gapY = gapY;
    }

    @Override
    public Map<Integer, Point2D> layout(TreeSnapshot snapshot) {
        Map<Integer, Point2D> result = new LinkedHashMap<Integer, Point2D>();
        nextLeaf = 0;
        place(snapshot, snapshot.getRootId(), 0, result);
        return result;
    }

    /** Đặt cây con gốc {@code id}; trả về hoành độ của nút đó. */
    private double place(TreeSnapshot s, int id, int level, Map<Integer, Point2D> result) {
        NodeSnapshot node = s.getNode(id);
        List<Integer> children = node.getChildIds();
        double x;
        if (children.isEmpty()) {
            x = nextLeaf * gapX;
            nextLeaf++;
        } else {
            double first = 0;
            double last = 0;
            for (int i = 0; i < children.size(); i++) {
                double childX = place(s, children.get(i), level + 1, result);
                if (i == 0) {
                    first = childX;
                }
                last = childX;
            }
            x = (first + last) / 2;
        }
        result.put(id, new Point2D(x, level * gapY));
        return x;
    }
}
