package treeviz.model;

import java.util.LinkedHashMap;
import java.util.Map;

import treeviz.trace.NodeSnapshot;
import treeviz.trace.TreeSnapshot;

// Chia sẻ cách đếm nút và chụp trạng thái cho các loại cây.
public abstract class AbstractTree<T> implements Tree<T> {

    // Số nút hiện có trong cây.
    private int size;

    // Trả về số nút hiện có.
    @Override
    public int size() {
        // Đọc bộ đếm nút của cây.
        return size;
    }

    // Kiểm tra cây rỗng.
    @Override
    public boolean isEmpty() {
        // Cây rỗng khi số nút bằng 0.
        return size == 0;
    }

    // Cập nhật số nút sau khi cấu trúc cây thay đổi.
    protected void setSize(int size) {
        // Gán giá trị mới cho bộ đếm.
        this.size = size;
    }

    // Chụp trạng thái cây để giao diện có thể vẽ lại.
    @Override
    public final TreeSnapshot snapshot() {
        // nodes: bảng ánh xạ mã định danh nút sang bản chụp trạng thái của nút đó.
        Map<Integer, NodeSnapshot> nodes = new LinkedHashMap<Integer, NodeSnapshot>();
        collectNodes(nodes);
        // Gói mã gốc, danh sách nút và kiểu cây vào một bản chụp.
        return new TreeSnapshot(getRootId(), nodes, isBinary());
    }

    // Yêu cầu lớp con đưa ảnh từng nút vào bảng theo mã.
    protected abstract void collectNodes(Map<Integer, NodeSnapshot> nodes);

    // Lấy mã nút gốc dùng trong bản chụp.
    protected abstract int getRootId();

    // Cho biết bản chụp cần thể hiện cây nhị phân hay cây thường.
    protected abstract boolean isBinary();
}
