package treeviz.trace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ảnh chụp bất biến của cả một cây: id của gốc và bảng tra {@code id → NodeSnapshot}.
 * <p>
 * Cờ {@code binary} cho phần vẽ biết đây là cây nhị phân (mỗi nút có đúng 2 ô con
 * trái/phải) hay cây tổng quát.
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa ({@code extends Snapshot}), ghi đè phương thức trừu tượng,
 * hợp thành (chứa các {@link NodeSnapshot}), Collections ({@code Map}, {@code List}).
 */
public class TreeSnapshot extends Snapshot {

    private final int rootId;
    private final Map<Integer, NodeSnapshot> nodes;
    private final boolean binary;

    /**
     * @param rootId id của gốc, hoặc {@link NodeSnapshot#NO_NODE} nếu cây rỗng
     * @param nodes  các nút (được sao chép; giữ nguyên thứ tự thêm vào)
     * @param binary {@code true} nếu là cây nhị phân
     */
    public TreeSnapshot(int rootId, Map<Integer, NodeSnapshot> nodes, boolean binary) {
        this.rootId = rootId;
        this.nodes = Collections.unmodifiableMap(new LinkedHashMap<Integer, NodeSnapshot>(nodes));
        this.binary = binary;
    }

    public int getRootId() {
        return rootId;
    }

    public boolean isBinary() {
        return binary;
    }

    /**
     * Tra cứu một nút theo id.
     *
     * @param id id của nút
     * @return ảnh chụp nút, hoặc {@code null} nếu không có
     */
    public NodeSnapshot getNode(int id) {
        return nodes.get(id);
    }

    /** @return ảnh chụp của gốc, hoặc {@code null} nếu cây rỗng */
    public NodeSnapshot getRoot() {
        return nodes.get(rootId);
    }

    /** @return danh sách id các nút theo thứ tự đã ghi (thường là thứ tự trước) */
    public List<Integer> getNodeIds() {
        return new ArrayList<Integer>(nodes.keySet());
    }

    /** @return số nút (kể cả nút NIL nếu có) */
    public int size() {
        return nodes.size();
    }

    public boolean isEmpty() {
        return nodes.isEmpty();
    }

    /**
     * Tìm id của nút đầu tiên (theo thứ tự đã ghi) có nhãn cho trước.
     *
     * @param label nhãn cần tìm
     * @return id của nút, hoặc {@link NodeSnapshot#NO_NODE} nếu không có
     */
    public int findIdByLabel(String label) {
        for (NodeSnapshot node : nodes.values()) {
            if (!node.isNil() && node.getLabel().equals(label)) {
                return node.getId();
            }
        }
        return NodeSnapshot.NO_NODE;
    }

    @Override
    public String describe() {
        String kind = binary ? "Cây nhị phân" : "Cây tổng quát";
        if (isEmpty()) {
            return kind + " rỗng";
        }
        return kind + " " + nodes.size() + " nút, gốc " + getRoot().getLabel();
    }
}
