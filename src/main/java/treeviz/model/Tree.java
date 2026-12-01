package treeviz.model;

import treeviz.trace.TreeSnapshot;

/**
 * Các thao tác chung mà mọi loại cây trong TreeViz đều có.
 * <p>
 * Kỹ thuật OOP minh hoạ: giao diện (interface), lập trình tổng quát {@code <T>}, trừu tượng hoá.
 *
 * @param <T> kiểu nhãn của nút
 */
public interface Tree<T> {

    /** @return số nút trong cây */
    int size();

    /** @return {@code true} nếu cây không có nút nào */
    boolean isEmpty();

    /**
     * Chiều cao của cây theo quy ước: cây rỗng = 0, cây chỉ có gốc = 1
     * (chiều cao của lá = 1).
     *
     * @return chiều cao
     */
    int height();

    /** Xoá toàn bộ cây. */
    void clear();

    /** @return ảnh chụp bất biến của cây hiện tại (để vẽ và để ghi bước) */
    TreeSnapshot snapshot();
}
