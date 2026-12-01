package treeviz.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import treeviz.trace.NodeSnapshot;

/**
 * Cây tổng quát (mỗi nút có bao nhiêu con cũng được), lưu bằng các {@link GeneralTreeNode}
 * theo kiểu con trái nhất – em kế cận phải.
 * <p>
 * Lớp cho phép dựng cây (đặt gốc, thêm con), tìm nút theo nhãn/id, tính độ sâu và chiều cao của một nút.
 * Nhãn có thể trùng nhau (ví dụ cây biểu thức có hai lá {@code a}); khi tìm theo nhãn
 * thì lấy nút gặp đầu tiên theo thứ tự trước.
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa lớp trừu tượng, ghi đè, hợp thành (cây sở hữu các nút),
 * lớp tổng quát, đệ quy trên cấu trúc liên kết.
 *
 * @param <T> kiểu nhãn
 */
public class GeneralTree<T> extends AbstractTree<T> {

    private GeneralTreeNode<T> root;

    /** Tạo cây rỗng. */
    public GeneralTree() {
        root = null;
    }

    /**
     * Tạo cây chỉ có gốc.
     *
     * @param rootLabel nhãn của gốc
     */
    public GeneralTree(T rootLabel) {
        setRoot(rootLabel);
    }

    /** @return gốc, hoặc {@code null} nếu cây rỗng */
    public GeneralTreeNode<T> getRoot() {
        return root;
    }

    /**
     * Bỏ cây cũ, tạo cây mới chỉ có gốc.
     *
     * @param label nhãn của gốc
     * @return nút gốc mới
     */
    public GeneralTreeNode<T> setRoot(T label) {
        root = new GeneralTreeNode<T>(label);
        setSize(1);
        return root;
    }

    /**
     * Thêm một con mới vào cuối danh sách con của {@code parent}.
     *
     * @param parent nút cha (phải thuộc cây này)
     * @param label  nhãn của con mới
     * @return nút con vừa tạo
     */
    public GeneralTreeNode<T> addChild(GeneralTreeNode<T> parent, T label) {
        GeneralTreeNode<T> child = new GeneralTreeNode<T>(label);
        parent.addChild(child);
        setSize(size() + 1);
        return child;
    }

    /**
     * Tìm nút đầu tiên (theo thứ tự trước) có nhãn bằng {@code label} (so sánh bằng {@code equals}).
     *
     * @param label nhãn cần tìm
     * @return nút tìm được, hoặc {@code null}
     */
    public GeneralTreeNode<T> findByLabel(T label) {
        return findByLabel(root, label);
    }

    /**
     * Tìm nút theo id (dùng khi người dùng nhấp vào một nút trên hình).
     *
     * @param id id của nút
     * @return nút tìm được, hoặc {@code null}
     */
    public GeneralTreeNode<T> findById(int id) {
        return findById(root, id);
    }

    /** @return {@code true} nếu {@code node} là gốc */
    public boolean isRoot(GeneralTreeNode<T> node) {
        return node == root;
    }

    /**
     * Độ sâu của nút: số nút trên đường đi từ gốc tới nó (gốc có độ sâu 1).
     *
     * @param node nút đang xét
     * @return độ sâu
     */
    public int getDepth(GeneralTreeNode<T> node) {
        int depth = 1;
        GeneralTreeNode<T> p = node.getParent();
        while (p != null) {
            depth++;
            p = p.getParent();
        }
        return depth;
    }

    /**
     * Chiều cao của nút: lá có chiều cao 1; nút khác = 1 + chiều cao lớn nhất của các con.
     *
     * @param node nút đang xét
     * @return chiều cao
     */
    public int getHeight(GeneralTreeNode<T> node) {
        int maxChild = 0;
        GeneralTreeNode<T> c = node.getLeftmostChild();
        while (c != null) {
            maxChild = Math.max(maxChild, getHeight(c));
            c = c.getRightSibling();
        }
        return maxChild + 1;
    }

    @Override
    public int height() {
        if (root == null) {
            return 0;
        }
        return getHeight(root);
    }

    @Override
    public void clear() {
        root = null;
        setSize(0);
    }

    @Override
    protected void collectNodes(Map<Integer, NodeSnapshot> nodes) {
        if (root != null) {
            collectNodes(root, nodes);
        }
    }

    @Override
    protected int getRootId() {
        if (root == null) {
            return NodeSnapshot.NO_NODE;
        }
        return root.getId();
    }

    @Override
    protected boolean isBinary() {
        return false;
    }

    // ----- Các phương thức phụ trợ (private) -----

    /** Ghi ảnh chụp của {@code node} rồi đệ quy xuống các con (thứ tự trước). */
    private void collectNodes(GeneralTreeNode<T> node, Map<Integer, NodeSnapshot> nodes) {
        List<Integer> childIds = new ArrayList<Integer>();
        for (GeneralTreeNode<T> c : node.getChildren()) {
            childIds.add(c.getId());
        }
        int parentId = NodeSnapshot.NO_NODE;
        if (node.getParent() != null) {
            parentId = node.getParent().getId();
        }
        nodes.put(node.getId(), new NodeSnapshot(node.getId(), String.valueOf(node.getLabel()),
                parentId, childIds));
        for (GeneralTreeNode<T> c : node.getChildren()) {
            collectNodes(c, nodes);
        }
    }

    private GeneralTreeNode<T> findByLabel(GeneralTreeNode<T> node, T label) {
        if (node == null) {
            return null;
        }
        if (node.getLabel().equals(label)) {
            return node;
        }
        GeneralTreeNode<T> c = node.getLeftmostChild();
        while (c != null) {
            GeneralTreeNode<T> found = findByLabel(c, label);
            if (found != null) {
                return found;
            }
            c = c.getRightSibling();
        }
        return null;
    }

    private GeneralTreeNode<T> findById(GeneralTreeNode<T> node, int id) {
        if (node == null) {
            return null;
        }
        if (node.getId() == id) {
            return node;
        }
        GeneralTreeNode<T> c = node.getLeftmostChild();
        while (c != null) {
            GeneralTreeNode<T> found = findById(c, id);
            if (found != null) {
                return found;
            }
            c = c.getRightSibling();
        }
        return null;
    }

}
