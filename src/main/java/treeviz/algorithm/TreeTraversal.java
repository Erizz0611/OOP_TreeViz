package treeviz.algorithm;

import java.util.List;

import treeviz.model.BinaryTree;
import treeviz.model.GeneralTree;
import treeviz.trace.StepRecorder;

/**
 * Hợp đồng chung của mọi cách duyệt cây: duyệt được cả cây tổng quát lẫn cây nhị phân,
 * trả về dãy nhãn theo thứ tự đưa ra và ghi từng bước vào bộ ghi.
 * <p>
 * Giao diện người dùng giữ một {@code List<TreeTraversal>} và gọi {@code traverse(...)}
 * mà không cần biết đối tượng thật là duyệt trước, giữa hay sau.
 */
public interface TreeTraversal {

    /** @return tên tiếng Việt của cách duyệt (hiện trên giao diện) */
    String getName();

    /**
     * @param binary {@code true} nếu đang duyệt cây nhị phân
     * @return khoá tra giả mã tương ứng (ví dụ {@code "PREORDER_GENERAL"}),
     *         hoặc {@code null} nếu cách duyệt không có giả mã
     */
    String getPseudocodeKey(boolean binary);

    /** Duyệt cây tổng quát và trả về dãy nhãn theo thứ tự đưa ra. */
    List<String> traverse(GeneralTree<?> tree, StepRecorder r);

    /** Duyệt cây nhị phân và trả về dãy nhãn theo thứ tự đưa ra. */
    List<String> traverse(BinaryTree<?> tree, StepRecorder r);
}