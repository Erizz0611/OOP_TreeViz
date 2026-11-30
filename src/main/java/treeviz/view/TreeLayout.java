package treeviz.view;

import java.util.Map;

import javafx.geometry.Point2D;
import treeviz.trace.TreeSnapshot;

/**
 * Cách đặt toạ độ cho các nút của một ảnh chụp cây. Toạ độ tính bằng pixel, gốc toạ độ (0, 0) là
 * vị trí trái nhất của mức trên cùng; {@link TreeCanvasView} tự cộng thêm lề.
 * <p>
 * Kỹ thuật OOP minh hoạ: giao diện (interface), đa hình – {@link TreeCanvasView} chỉ biết giao diện này
 * và chọn {@link BinaryTreeLayout} hay {@link GeneralTreeLayout} tuỳ loại cây (mẫu Strategy).
 */
public interface TreeLayout {

    /**
     * Tính toạ độ tâm của mọi nút.
     *
     * @param snapshot ảnh chụp cây (không rỗng)
     * @return bảng id nút → toạ độ tâm
     */
    Map<Integer, Point2D> layout(TreeSnapshot snapshot);
}
