package treeviz.trace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Ảnh chụp bất biến của toàn bộ cây gồm id gốc, bảng nút và kiểu cây.
public class TreeSnapshot extends Snapshot {

    // Mã định danh của nút gốc hoặc NO_NODE nếu cây rỗng.
    private final int rootId;
    // Bảng chỉ đọc ánh xạ từ id nút sang ảnh chụp nút theo thứ tự thêm.
    private final Map<Integer, NodeSnapshot> nodes;
    // Cờ cho biết đây là cây nhị phân hay cây tổng quát.
    private final boolean binary;

    // Tạo ảnh chụp cây với id gốc, bảng nút sao chép phòng thủ và cờ nhị phân.
    // rootId: id nút gốc (NO_NODE nếu rỗng); nodes: bảng ánh xạ id -> NodeSnapshot; binary: true nếu là cây nhị phân.
    public TreeSnapshot(int rootId, Map<Integer, NodeSnapshot> nodes, boolean binary) {
        // Gán id gốc, sao chép bảng nút giữ thứ tự và lưu cờ kiểu cây.
        this.rootId = rootId;
        this.nodes = Collections.unmodifiableMap(new LinkedHashMap<Integer, NodeSnapshot>(nodes));
        this.binary = binary;
    }

    // Lấy mã định danh của nút gốc.
    public int getRootId() {
        // Trả về id gốc đã lưu.
        return rootId;
    }

    // Kiểm tra ảnh chụp có thuộc loại cây nhị phân hay không.
    public boolean isBinary() {
        // Trả về cờ nhị phân.
        return binary;
    }

    // Tra cứu ảnh chụp của một nút theo id.
    public NodeSnapshot getNode(int id) {
        // Lấy nút từ bảng ánh xạ, trả về null nếu không tồn tại.
        return nodes.get(id);
    }

    // Lấy ảnh chụp của nút gốc hoặc null nếu cây rỗng.
    public NodeSnapshot getRoot() {
        // Tra cứu nút gốc theo rootId trong bảng nút.
        return nodes.get(rootId);
    }

    // Lấy danh sách id các nút theo đúng thứ tự đã ghi.
    public List<Integer> getNodeIds() {
        // Tạo bản sao danh sách khoá từ bảng nút.
        return new ArrayList<Integer>(nodes.keySet());
    }

    // Đếm tổng số nút trong ảnh chụp kể cả nút NIL nếu có.
    public int size() {
        // Trả về số phần tử của bảng nút.
        return nodes.size();
    }

    // Kiểm tra ảnh chụp cây có đang rỗng hay không.
    public boolean isEmpty() {
        // Trả về true khi bảng nút không có phần tử nào.
        return nodes.isEmpty();
    }

    // Tìm id của nút thực đầu tiên khớp nhãn cho trước.
    public int findIdByLabel(String label) {
        // node: từng ảnh chụp nút đang xét trong bảng nodes.
        // Duyệt tuần tự các nút, bỏ qua nút NIL rồi so sánh nhãn.
        for (NodeSnapshot node : nodes.values()) {
            if (!node.isNil() && node.getLabel().equals(label)) {
                return node.getId();
            }
        }
        // Không có nút nào khớp nhãn thì trả về NO_NODE.
        return NodeSnapshot.NO_NODE;
    }

    // Tạo chuỗi mô tả ngắn loại cây, số lượng nút và nhãn gốc.
    @Override
    public String describe() {
        // kind: tên tiếng Việt của loại cây dựa trên cờ binary.
        String kind = binary ? "Cây nhị phân" : "Cây tổng quát";
        // Cây rỗng thì trả về mô tả rỗng ngay.
        if (isEmpty()) {
            return kind + " rỗng";
        }
        // Cây có nút thì ghép số lượng nút và nhãn gốc.
        return kind + " " + nodes.size() + " nút, gốc " + getRoot().getLabel();
    }
}
