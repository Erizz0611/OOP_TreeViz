package treeviz.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import treeviz.trace.NodeSnapshot;

// Biểu diễn cây thường, trong đó mỗi nút có thể có nhiều con.
public class GeneralTree<T> extends AbstractTree<T> {

    // Nút gốc của cây thường.
    private GeneralTreeNode<T> root;

    // Tạo cây thường rỗng.
    public GeneralTree() {
        // Khởi đầu với gốc trống.
        root = null;
    }

    // Dựng cây thường có một nút gốc.
    public GeneralTree(T rootLabel) {
        // Dùng nhãn được truyền vào để tạo gốc.
        setRoot(rootLabel);
    }

    // Lấy gốc cây thường.
    public GeneralTreeNode<T> getRoot() {
        // Trả về nút gốc hiện tại.
        return root;
    }

    // Thay cây hiện tại bằng một gốc mới.
    public GeneralTreeNode<T> setRoot(T label) {
        // Tạo gốc từ nhãn và đặt số nút về 1.
        root = new GeneralTreeNode<T>(label);
        setSize(1);
        return root;
    }

    // Thêm con mới vào cuối danh sách con của cha.
    public GeneralTreeNode<T> addChild(GeneralTreeNode<T> parent, T label) {
        // child: nút con mới tạo để gắn vào cuối danh sách con của parent.
        GeneralTreeNode<T> child = new GeneralTreeNode<T>(label);
        parent.addChild(child);
        setSize(size() + 1);
        return child;
    }

    // Tìm nút đầu tiên có nhãn cần tìm.
    public GeneralTreeNode<T> findByLabel(T label) {
        // Bắt đầu tìm theo nhãn từ gốc.
        return findByLabel(root, label);
    }

    // Tìm nút có mã định danh cho trước.
    public GeneralTreeNode<T> findById(int id) {
        // Bắt đầu tìm theo mã từ gốc.
        return findById(root, id);
    }

    // Kiểm tra nút được truyền vào có phải gốc cây.
    public boolean isRoot(GeneralTreeNode<T> node) {
        // So sánh trực tiếp với liên kết gốc.
        return node == root;
    }

    // Tính độ sâu của nút, quy ước gốc có độ sâu 1.
    public int getDepth(GeneralTreeNode<T> node) {
        // depth: bộ đếm độ sâu (gốc = 1); p: con trỏ đi ngược lên từng nút cha.
        int depth = 1;
        GeneralTreeNode<T> p = node.getParent();
        // Mỗi lần đi lên một cha, tăng độ sâu thêm 1.
        while (p != null) {
            depth++;
            p = p.getParent();
        }
        // Trả về số mức đã đếm.
        return depth;
    }

    // Tính chiều cao của cây con có gốc tại nút đã cho.
    public int getHeight(GeneralTreeNode<T> node) {
        // maxChild: chiều cao lớn nhất trong các cây con; c: con trỏ duyệt từng con từ trái sang phải.
        int maxChild = 0;
        GeneralTreeNode<T> c = node.getLeftmostChild();
        // Duyệt các con từ trái sang phải, giữ chiều cao lớn nhất.
        while (c != null) {
            maxChild = Math.max(maxChild, getHeight(c));
            c = c.getRightSibling();
        }
        // Cộng thêm một mức cho nút hiện tại.
        return maxChild + 1;
    }

    // Tính chiều cao của toàn cây.
    @Override
    public int height() {
        // Trả về 0 khi cây chưa có gốc.
        if (root == null) {
            return 0;
        }
        // Tính chiều cao từ gốc nếu cây có nút.
        return getHeight(root);
    }

    // Xoá toàn bộ cây thường.
    @Override
    public void clear() {
        // Bỏ gốc và đặt lại số nút.
        root = null;
        setSize(0);
    }

    // Thu thập bản chụp cho toàn bộ cây thường.
    @Override
    protected void collectNodes(Map<Integer, NodeSnapshot> nodes) {
        // Chỉ bắt đầu duyệt nếu cây có gốc.
        if (root != null) {
            collectNodes(root, nodes);
        }
    }

    // Lấy mã gốc cho bản chụp cây.
    @Override
    protected int getRootId() {
        // Dùng NO_NODE khi cây rỗng.
        if (root == null) {
            return NodeSnapshot.NO_NODE;
        }
        // Lấy mã nút đang làm gốc.
        return root.getId();
    }

    // Xác định đây là cây thường khi tạo bản chụp.
    @Override
    protected boolean isBinary() {
        // Báo rằng số con của mỗi nút có thể thay đổi.
        return false;
    }


    // Chụp nút hiện tại và các cây con bên dưới.
    private void collectNodes(GeneralTreeNode<T> node, Map<Integer, NodeSnapshot> nodes) {
        // childIds: danh sách mã các con của node; c: từng nút con đang xét.
        List<Integer> childIds = new ArrayList<Integer>();
        for (GeneralTreeNode<T> c : node.getChildren()) {
            childIds.add(c.getId());
        }
        // parentId: mã nút cha (hoặc NO_NODE nếu node là gốc).
        int parentId = NodeSnapshot.NO_NODE;
        if (node.getParent() != null) {
            parentId = node.getParent().getId();
        }
        // Lưu nhãn và các liên kết của nút vào bảng bản chụp.
        nodes.put(node.getId(), new NodeSnapshot(node.getId(), String.valueOf(node.getLabel()),
                parentId, childIds));
        // Chụp tiếp từng cây con.
        for (GeneralTreeNode<T> c : node.getChildren()) {
            collectNodes(c, nodes);
        }
    }

    // Tìm theo nhãn trong một cây con theo thứ tự trước.
    private GeneralTreeNode<T> findByLabel(GeneralTreeNode<T> node, T label) {
        // Dừng tìm khi gặp vị trí trống.
        if (node == null) {
            return null;
        }
        // Trả về nút ngay khi nhãn khớp.
        if (node.getLabel().equals(label)) {
            return node;
        }
        // c: con trỏ duyệt từng con từ trái sang phải; found: nút tìm thấy trong cây con của c.
        GeneralTreeNode<T> c = node.getLeftmostChild();
        while (c != null) {
            GeneralTreeNode<T> found = findByLabel(c, label);
            // Dừng ở cây con đầu tiên có kết quả.
            if (found != null) {
                return found;
            }
            // Chuyển sang nút anh em bên phải để tìm tiếp.
            c = c.getRightSibling();
        }
        // Trả về null sau khi đã xét hết con.
        return null;
    }

    // Tìm theo mã trong một cây con theo thứ tự trước.
    private GeneralTreeNode<T> findById(GeneralTreeNode<T> node, int id) {
        // Dừng tìm khi gặp vị trí trống.
        if (node == null) {
            return null;
        }
        // Trả về nút ngay khi mã khớp.
        if (node.getId() == id) {
            return node;
        }
        // c: con trỏ duyệt từng con từ trái sang phải; found: nút tìm thấy trong cây con của c.
        GeneralTreeNode<T> c = node.getLeftmostChild();
        while (c != null) {
            GeneralTreeNode<T> found = findById(c, id);
            // Dừng ở cây con đầu tiên có kết quả.
            if (found != null) {
                return found;
            }
            // Chuyển sang nút anh em bên phải để tìm tiếp.
            c = c.getRightSibling();
        }
        // Trả về null sau khi đã xét hết con.
        return null;
    }

}
