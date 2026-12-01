package treeviz.model;

import treeviz.trace.TreeSnapshot;

// Quy định các thao tác chung mà mọi loại cây phải cung cấp.
public interface Tree<T> {

    // Đếm số nút đang có trong cây.
    int size();

    // Kiểm tra cây có rỗng hay không.
    boolean isEmpty();

    // Tính chiều cao của cây theo số nút trên đường dài nhất từ gốc.
    int height();

    // Xoá toàn bộ nút của cây.
    void clear();

    // Chụp trạng thái hiện tại để giao diện vẽ lại cây.
    TreeSnapshot snapshot();
}
