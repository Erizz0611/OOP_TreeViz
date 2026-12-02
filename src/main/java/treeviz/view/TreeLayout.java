package treeviz.view;

import java.util.Map;

import javafx.geometry.Point2D;
import treeviz.trace.TreeSnapshot;

// Giao diện chiến lược tính toạ độ tâm các nút của một ảnh chụp cây.
public interface TreeLayout {

    // Tính bảng ánh xạ từ id nút sang toạ độ tâm theo pixel.
    Map<Integer, Point2D> layout(TreeSnapshot snapshot);
}
