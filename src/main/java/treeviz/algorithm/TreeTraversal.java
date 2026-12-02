package treeviz.algorithm;

import java.util.List;

import treeviz.model.BinaryTree;
import treeviz.model.GeneralTree;
import treeviz.trace.StepRecorder;

// Giao diện chung cho các thuật toán duyệt cây tổng quát và cây nhị phân.
public interface TreeTraversal {

    // Lấy tên tiếng Việt của cách duyệt để hiển thị trên giao diện.
    String getName();

    // Lấy khoá tra giả mã tương ứng theo loại cây (hoặc null nếu không có).
    String getPseudocodeKey(boolean binary);

    // Duyệt cây tổng quát, ghi từng bước và trả về dãy nhãn kết quả.
    List<String> traverse(GeneralTree<?> tree, StepRecorder r);

    // Duyệt cây nhị phân, ghi từng bước và trả về dãy nhãn kết quả.
    List<String> traverse(BinaryTree<?> tree, StepRecorder r);
}