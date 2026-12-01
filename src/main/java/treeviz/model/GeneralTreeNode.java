package treeviz.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Nút của cây tổng quát, lưu theo cách <b>con trái nhất – em kế cận phải</b>:
 * mỗi nút chỉ giữ con đầu tiên ({@code leftmostChild}) và em liền kề bên phải
 * ({@code rightSibling}); muốn có mọi con thì đi từ con trái nhất theo chuỗi em kế cận phải.
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa ({@code extends TreeNode<T>}), {@code super(...)},
 * ghi đè phương thức trừu tượng, kết hợp (nút tham chiếu tới nút khác).
 *
 * @param <T> kiểu nhãn
 */
public class GeneralTreeNode<T> extends TreeNode<T> {

    private GeneralTreeNode<T> leftmostChild;
    private GeneralTreeNode<T> rightSibling;
    private GeneralTreeNode<T> parent;

    /**
     * @param label nhãn của nút
     */
    public GeneralTreeNode(T label) {
        super(label);
    }

    public GeneralTreeNode<T> getLeftmostChild() {
        return leftmostChild;
    }

    public GeneralTreeNode<T> getRightSibling() {
        return rightSibling;
    }

    public GeneralTreeNode<T> getParent() {
        return parent;
    }

    /**
     * Thêm {@code child} vào <b>cuối</b> danh sách con: nếu chưa có con thì nó thành con trái nhất,
     * ngược lại đi tới em cuối cùng rồi nối vào sau.
     *
     * @param child nút con mới (chưa thuộc cây nào)
     */
    public void addChild(GeneralTreeNode<T> child) {
        child.parent = this;
        child.rightSibling = null;
        if (leftmostChild == null) {
            leftmostChild = child;
            return;
        }
        GeneralTreeNode<T> last = leftmostChild;
        while (last.rightSibling != null) {
            last = last.rightSibling;
        }
        last.rightSibling = child;
    }

    /**
     * Gỡ {@code child} khỏi danh sách con (cả cây con của nó đi theo).
     *
     * @param child nút con cần gỡ
     * @return {@code true} nếu gỡ được, {@code false} nếu {@code child} không phải con của nút này
     */
    public boolean removeChild(GeneralTreeNode<T> child) {
        if (leftmostChild == null) {
            return false;
        }
        if (leftmostChild == child) {
            leftmostChild = child.rightSibling;
        } else {
            GeneralTreeNode<T> prev = leftmostChild;
            while (prev.rightSibling != null && prev.rightSibling != child) {
                prev = prev.rightSibling;
            }
            if (prev.rightSibling == null) {
                return false;
            }
            prev.rightSibling = child.rightSibling;
        }
        child.parent = null;
        child.rightSibling = null;
        return true;
    }

    /**
     * Danh sách các con từ trái sang phải, tính bằng cách đi theo chuỗi em kế cận phải.
     *
     * @return danh sách mới (sửa danh sách này không làm thay đổi cây)
     */
    public List<GeneralTreeNode<T>> getChildren() {
        List<GeneralTreeNode<T>> children = new ArrayList<GeneralTreeNode<T>>();
        GeneralTreeNode<T> c = leftmostChild;
        while (c != null) {
            children.add(c);
            c = c.rightSibling;
        }
        return children;
    }

    @Override
    public boolean isLeaf() {
        return leftmostChild == null;
    }
}
