package treeviz.model;

import java.util.LinkedHashMap;
import java.util.Map;

import treeviz.trace.NodeSnapshot;
import treeviz.trace.TreeSnapshot;

/**
 * Phần cài đặt dùng chung của các cây: giữ số nút, cài {@link #isEmpty()} và
 * <b>khung</b> của {@link #snapshot()}.
 * <p>
 * {@code snapshot()} là <i>template method</i>: các bước chung (tạo bảng, gọi thu thập nút,
 * đóng gói {@link TreeSnapshot}) viết một lần ở đây; phần khác nhau giữa các loại cây
 * (đi qua nút thế nào, nút có mấy con) để lớp con cài trong {@link #collectNodes(Map)}.
 * <p>
 * Kỹ thuật OOP minh hoạ: lớp trừu tượng thực thi giao diện, phương thức trừu tượng,
 * {@code protected}, phương thức {@code final}, mẫu Template Method.
 *
 * @param <T> kiểu nhãn của nút
 */
public abstract class AbstractTree<T> implements Tree<T> {

    private int size;

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Cập nhật số nút. {@code protected} vì chỉ lớp con (biết khi nào thêm/xoá nút) mới được đổi.
     *
     * @param size số nút mới
     */
    protected void setSize(int size) {
        this.size = size;
    }

    /**
     * Template method: {@code final} để lớp con không thay đổi được trình tự các bước.
     */
    @Override
    public final TreeSnapshot snapshot() {
        Map<Integer, NodeSnapshot> nodes = new LinkedHashMap<Integer, NodeSnapshot>();
        collectNodes(nodes);
        return new TreeSnapshot(getRootId(), nodes, isBinary());
    }

    /**
     * Thêm ảnh chụp của mọi nút vào bảng {@code nodes} (thường theo thứ tự trước).
     *
     * @param nodes bảng {@code id → NodeSnapshot} cần điền
     */
    protected abstract void collectNodes(Map<Integer, NodeSnapshot> nodes);

    /** @return id của gốc, hoặc {@link NodeSnapshot#NO_NODE} nếu cây rỗng */
    protected abstract int getRootId();

    /** @return {@code true} nếu là cây nhị phân */
    protected abstract boolean isBinary();
}
