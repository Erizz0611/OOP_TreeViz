package treeviz.model;

import java.util.ArrayList;
import java.util.List;

// Lưu các con bằng liên kết tới con đầu tiên và anh em bên phải.
public class GeneralTreeNode<T> extends TreeNode<T> {

    // Con đầu tiên của nút.
    private GeneralTreeNode<T> leftmostChild;
    // Nút cùng cha nằm ngay bên phải.
    private GeneralTreeNode<T> rightSibling;
    // Nút cha trong cây thường.
    private GeneralTreeNode<T> parent;

    // Tạo nút cây thường mang nhãn cho trước.
    public GeneralTreeNode(T label) {
        // Giao việc cấp mã và lưu nhãn cho lớp cha.
        super(label);
    }

    // Lấy con đầu tiên của nút.
    public GeneralTreeNode<T> getLeftmostChild() {
        // Trả về liên kết tới con ngoài cùng bên trái.
        return leftmostChild;
    }

    // Lấy nút anh em ngay bên phải.
    public GeneralTreeNode<T> getRightSibling() {
        // Trả về liên kết kế tiếp trong danh sách con.
        return rightSibling;
    }

    // Lấy cha của nút.
    public GeneralTreeNode<T> getParent() {
        // Trả về nút đang giữ vai trò cha.
        return parent;
    }

    // Thêm nút mới vào cuối danh sách con.
    public void addChild(GeneralTreeNode<T> child) {
        // Gán cha cho con mới và đánh dấu cuối danh sách.
        child.parent = this;
        child.rightSibling = null;
        // Nếu chưa có con, dùng nút mới làm con đầu tiên.
        if (leftmostChild == null) {
            leftmostChild = child;
            return;
        }
        // last: con trỏ duyệt từ con đầu sang phải để tìm người con cuối cùng.
        GeneralTreeNode<T> last = leftmostChild;
        while (last.rightSibling != null) {
            last = last.rightSibling;
        }
        // Nối con mới vào sau con cuối.
        last.rightSibling = child;
    }

    // Gỡ một nút khỏi danh sách con.
    public boolean removeChild(GeneralTreeNode<T> child) {
        // Trả về false nếu danh sách con rỗng.
        if (leftmostChild == null) {
            return false;
        }
        // Khi gỡ con đầu, chuyển đầu danh sách sang người con kế tiếp.
        if (leftmostChild == child) {
            leftmostChild = child.rightSibling;
        } else {
            // prev: nút đứng ngay trước child trong danh sách anh em để nối lại liên kết.
            GeneralTreeNode<T> prev = leftmostChild;
            while (prev.rightSibling != null && prev.rightSibling != child) {
                prev = prev.rightSibling;
            }
            // Hết danh sách mà chưa thấy thì báo gỡ thất bại.
            if (prev.rightSibling == null) {
                return false;
            }
            // Nối nút đứng trước với nút ngay sau con cần gỡ.
            prev.rightSibling = child.rightSibling;
        }
        // Xoá liên kết cha và anh em của nút vừa tách.
        child.parent = null;
        child.rightSibling = null;
        return true;
    }

    // Lấy danh sách con theo thứ tự trái sang phải.
    public List<GeneralTreeNode<T>> getChildren() {
        // children: danh sách kết quả; c: con trỏ duyệt từng con từ trái sang phải.
        List<GeneralTreeNode<T>> children = new ArrayList<GeneralTreeNode<T>>();
        GeneralTreeNode<T> c = leftmostChild;
        // Lần theo các liên kết anh em để thêm từng con.
        while (c != null) {
            children.add(c);
            c = c.rightSibling;
        }
        // Trả về danh sách vừa thu thập.
        return children;
    }

    // Kiểm tra nút cây thường có phải lá.
    @Override
    public boolean isLeaf() {
        // Nút là lá khi chưa có con đầu tiên.
        return leftmostChild == null;
    }
}
