package treeviz.trace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Ảnh chụp bất biến trạng thái của một nút tại một bước mô phỏng.
public class NodeSnapshot {

    // Giá trị đại diện cho việc không có nút cha hoặc con.
    public static final int NO_NODE = -1;

    // Mã định danh duy nhất của nút.
    private final int id;
    // Nhãn văn bản hiển thị trên nút.
    private final String label;
    // Tên màu của nút đỏ-đen hoặc null với các loại cây khác.
    private final String color;
    // Mã định danh của nút cha hoặc NO_NODE nếu là gốc.
    private final int parentId;
    // Danh sách chỉ đọc chứa mã định danh các nút con.
    private final List<Integer> childIds;
    // Cờ đánh dấu nút lính canh NIL của cây đỏ-đen.
    private final boolean nil;

    // Tạo ảnh chụp đầy đủ cho một nút kèm màu sắc và cờ NIL.
    // parentId: id nút cha (hoặc NO_NODE nếu là gốc); childIds: danh sách id các con; nil: true nếu là nút NIL.
    public NodeSnapshot(int id, String label, String color, int parentId,
                        List<Integer> childIds, boolean nil) {
        // Gán các thuộc tính cơ bản của nút.
        this.id = id;
        this.label = label;
        this.color = color;
        this.parentId = parentId;
        // Sao chép phòng thủ và khoá chỉ đọc danh sách id con.
        this.childIds = Collections.unmodifiableList(new ArrayList<Integer>(childIds));
        this.nil = nil;
    }

    // Tạo ảnh chụp rút gọn cho nút thường không có màu và không phải NIL.
    public NodeSnapshot(int id, String label, int parentId, List<Integer> childIds) {
        // Uỷ quyền cho constructor đầy đủ với màu null và cờ nil là false.
        this(id, label, null, parentId, childIds, false);
    }

    // Lấy mã định danh của nút.
    public int getId() {
        // Trả về id của nút.
        return id;
    }

    // Lấy nhãn hiển thị của nút.
    public String getLabel() {
        // Trả về chuỗi nhãn của nút.
        return label;
    }

    // Lấy tên màu của nút hoặc null nếu không dùng màu.
    public String getColor() {
        // Trả về tên màu đã lưu.
        return color;
    }

    // Lấy mã định danh của nút cha.
    public int getParentId() {
        // Trả về id của cha hoặc NO_NODE.
        return parentId;
    }

    // Lấy danh sách chỉ đọc chứa mã định danh các nút con.
    public List<Integer> getChildIds() {
        // Trả về danh sách id con bất biến.
        return childIds;
    }

    // Kiểm tra nút có phải nút lính canh NIL hay không.
    public boolean isNil() {
        // Trả về cờ đánh dấu NIL.
        return nil;
    }

    // Trả về chuỗi mô tả ngắn gồm id và nhãn nút.
    @Override
    public String toString() {
        // Ghép mã nút và nhãn để tiện theo dõi khi gỡ lỗi.
        return "Nút #" + id + " (" + label + ")";
    }
}
