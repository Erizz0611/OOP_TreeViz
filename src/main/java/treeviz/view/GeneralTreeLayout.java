package treeviz.view;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javafx.geometry.Point2D;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.TreeSnapshot;

// Tính toạ độ các nút cây tổng quát bằng cách xếp lá và căn giữa cha.
public class GeneralTreeLayout implements TreeLayout {

    // Khoảng cách ngang giữa hai lá liên tiếp.
    private final double gapX;
    // Khoảng cách dọc giữa hai mức liên tiếp.
    private final double gapY;
    // Số lượng lá đã đặt trong một lần bố cục.
    private int nextLeaf;

    // Tạo bộ bố cục với khoảng cách mặc định.
    public GeneralTreeLayout() {
        // Dùng khoảng cách ngang và dọc chuẩn trong Theme.
        this(Theme.NODE_GAP_X, Theme.LEVEL_GAP_Y);
    }

    // Tạo bộ bố cục với khoảng cách ngang và dọc tuỳ chọn.
    public GeneralTreeLayout(double gapX, double gapY) {
        // Lưu khoảng cách ngang và dọc.
        this.gapX = gapX;
        this.gapY = gapY;
    }

    // Tính bản đồ toạ độ cho toàn bộ nút trong ảnh chụp cây.
    @Override
    public Map<Integer, Point2D> layout(TreeSnapshot snapshot) {
        // result: bảng lưu toạ độ (x, y) theo mã từng nút; đặt lại bộ đếm lá về 0.
        Map<Integer, Point2D> result = new LinkedHashMap<Integer, Point2D>();
        nextLeaf = 0;
        // Đặt đệ quy từ nút gốc ở mức 0 rồi trả về kết quả.
        place(snapshot, snapshot.getRootId(), 0, result);
        return result;
    }

    // Đặt cây con rồi trả về hoành độ của nút gốc cây con đó.
    // s: ảnh chụp cây; id: mã nút đang đặt; level: độ sâu (mức) của nút; result: bảng kết quả.
    private double place(TreeSnapshot s, int id, int level, Map<Integer, Point2D> result) {
        // node: thông tin nút ứng với mã id; children: danh sách mã các nút con; x: hoành độ nút hiện tại.
        NodeSnapshot node = s.getNode(id);
        List<Integer> children = node.getChildIds();
        double x;
        // Nút lá nhận vị trí cột lá kế tiếp từ trái sang phải.
        if (children.isEmpty()) {
            x = nextLeaf * gapX;
            nextLeaf++;
        } else {
            // first, last: hoành độ của nút con đầu tiên và con cuối cùng để căn giữa nút cha.
            double first = 0;
            double last = 0;
            for (int i = 0; i < children.size(); i++) {
                // childX: hoành độ tính được cho nút con thứ i.
                double childX = place(s, children.get(i), level + 1, result);
                if (i == 0) {
                    first = childX;
                }
                last = childX;
            }
            x = (first + last) / 2;
        }
        // Lưu toạ độ nút hiện tại và trả về hoành độ cho nút cha dùng.
        result.put(id, new Point2D(x, level * gapY));
        return x;
    }
}
