package treeviz.trace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Ảnh chụp bất biến của MỘT nút: id, nhãn, màu, id của cha và danh sách id các con.
 * <p>
 * Với cây nhị phân, {@code childIds} luôn có đúng 2 phần tử: [con trái, con phải];
 * con rỗng ghi bằng {@link #NO_NODE}. Với cây tổng quát, {@code childIds} liệt kê các con
 * từ trái sang phải.
 * <p>
 * Kỹ thuật OOP minh hoạ: đối tượng bất biến (thuộc tính {@code final}), constructor nạp chồng,
 * {@code this(...)}, ghi đè {@code equals}/{@code hashCode}, so sánh {@code ==} với {@code equals}.
 */
public class NodeSnapshot {

    /** Giá trị id dùng để nói "không có nút" (không có cha, con rỗng). */
    public static final int NO_NODE = -1;

    private final int id;
    private final String label;
    /** Tên màu ("RED"/"BLACK") của nút cây đỏ‑đen; {@code null} với các cây khác. */
    private final String color;
    private final int parentId;
    private final List<Integer> childIds;
    private final boolean nil;

    /**
     * Constructor đầy đủ.
     *
     * @param id       id của nút
     * @param label    nhãn hiển thị
     * @param color    tên màu hoặc {@code null}
     * @param parentId id của cha, hoặc {@link #NO_NODE} nếu là gốc
     * @param childIds id các con (được sao chép, nên sửa danh sách gốc sau đó không ảnh hưởng)
     * @param nil      {@code true} nếu là nút lính canh NIL của cây đỏ‑đen
     */
    public NodeSnapshot(int id, String label, String color, int parentId,
                        List<Integer> childIds, boolean nil) {
        this.id = id;
        this.label = label;
        this.color = color;
        this.parentId = parentId;
        // Sao chép phòng thủ rồi bọc "chỉ đọc": bên ngoài không sửa được ảnh chụp.
        this.childIds = Collections.unmodifiableList(new ArrayList<Integer>(childIds));
        this.nil = nil;
    }

    /**
     * Constructor rút gọn cho nút không có màu và không phải NIL.
     * Gọi lại constructor đầy đủ bằng {@code this(...)}.
     */
    public NodeSnapshot(int id, String label, int parentId, List<Integer> childIds) {
        this(id, label, null, parentId, childIds, false);
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getColor() {
        return color;
    }

    public int getParentId() {
        return parentId;
    }

    /** @return danh sách id các con (chỉ đọc) */
    public List<Integer> getChildIds() {
        return childIds;
    }

    public boolean isNil() {
        return nil;
    }

    /** @return {@code true} nếu nút không có con thật nào */
    public boolean isLeaf() {
        for (int childId : childIds) {
            if (childId != NO_NODE) {
                return false;
            }
        }
        return true;
    }

    /**
     * Hai ảnh chụp bằng nhau khi mọi thuộc tính bằng nhau (so sánh nội dung),
     * khác với {@code ==} chỉ so sánh hai tham chiếu có trỏ cùng một đối tượng hay không.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        NodeSnapshot that = (NodeSnapshot) other;
        return id == that.id
                && parentId == that.parentId
                && nil == that.nil
                && Objects.equals(label, that.label)
                && Objects.equals(color, that.color)
                && childIds.equals(that.childIds);
    }

    /** Ghi đè cùng với {@code equals}: hai đối tượng bằng nhau phải có cùng mã băm. */
    @Override
    public int hashCode() {
        return Objects.hash(id, label, color, parentId, childIds, nil);
    }

    @Override
    public String toString() {
        return "Nút #" + id + " (" + label + ")";
    }
}
