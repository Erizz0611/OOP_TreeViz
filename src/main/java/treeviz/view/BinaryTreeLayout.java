package treeviz.view;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Point2D;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.TreeSnapshot;

// Tính toạ độ các nút cây nhị phân theo thứ tự duyệt giữa và độ sâu.
public class BinaryTreeLayout implements TreeLayout {

    // Khoảng cách ngang giữa hai cột liên tiếp.
    private final double gapX;
    // Khoảng cách dọc giữa hai mức liên tiếp.
    private final double gapY;
    // Chỉ số cột kế tiếp trong một lần bố cục duyệt giữa.
    private int nextColumn;

    // Tạo bộ bố cục với khoảng cách mặc định.
    public BinaryTreeLayout() {
        // Dùng khoảng cách ngang và dọc chuẩn trong Theme.
        this(Theme.NODE_GAP_X, Theme.LEVEL_GAP_Y);
    }

    // Tạo bộ bố cục với khoảng cách ngang và dọc tuỳ chọn.
    public BinaryTreeLayout(double gapX, double gapY) {
        // Lưu khoảng cách ngang và dọc.
        this.gapX = gapX;
        this.gapY = gapY;
    }

    // Tính bản đồ toạ độ cho toàn bộ nút trong ảnh chụp cây.
    @Override
    public Map<Integer, Point2D> layout(TreeSnapshot snapshot) {
        // result: bảng lưu toạ độ (x, y) theo mã từng nút; đặt lại bộ đếm cột về 0.
        Map<Integer, Point2D> result = new LinkedHashMap<Integer, Point2D>();
        nextColumn = 0;
        // Đặt đệ quy từ nút gốc ở mức 0 rồi trả về kết quả.
        place(snapshot, snapshot.getRootId(), 0, result);
        return result;
    }

    // Đặt vị trí cây con theo duyệt giữa: trái, nút hiện tại, phải.
    // s: ảnh chụp cây; id: mã nút đang đặt; level: độ sâu (mức) của nút; result: bảng kết quả.
    private void place(TreeSnapshot s, int id, int level, Map<Integer, Point2D> result) {
        // node: thông tin nút ứng với mã id; bỏ qua nếu không tồn tại.
        NodeSnapshot node = s.getNode(id);
        if (node == null) {
            return;
        }
        // children: danh sách mã nút con (vị trí 0 là con trái, 1 là con phải).
        List<Integer> children = node.getChildIds();
        if (children.size() > 0) {
            place(s, children.get(0), level + 1, result);
        }
        // Gán toạ độ cho nút hiện tại rồi tăng chỉ số cột.
        result.put(id, new Point2D(nextColumn * gapX, level * gapY));
        nextColumn++;
        // Đặt cây con phải sau nếu có.
        if (children.size() > 1) {
            place(s, children.get(1), level + 1, result);
        }
    }
}
