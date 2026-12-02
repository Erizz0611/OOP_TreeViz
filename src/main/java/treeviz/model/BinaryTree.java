package treeviz.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import treeviz.exception.InvalidTreeStructureException;
import treeviz.trace.NodeSnapshot;

// Quản lý cây nhị phân, hỗ trợ dựng cây, tìm nút và chụp trạng thái.
public class BinaryTree<T> extends AbstractTree<T> {

    // Nút gốc hiện tại của cây.
    private BinaryNode<T> root;

    // Tạo cây nhị phân rỗng.
    public BinaryTree() {
        // Ban đầu cây chưa có gốc.
        root = null;
    }

    // Lấy nút gốc của cây.
    public BinaryNode<T> getRoot() {
        // Trả về gốc hiện tại, có thể là null.
        return root;
    }

    // Thay gốc và bỏ liên kết tới cha của gốc mới.
    protected void setRoot(BinaryNode<T> newRoot) {
        // Cập nhật nút đứng đầu cây.
        root = newRoot;
        // Gốc mới có thật thì xoá liên kết cha cũ.
        if (newRoot != null) {
            newRoot.setParent(null);
        }
    }

    // Kiểm tra vị trí đang xét có trống hay không.
    protected boolean isNil(BinaryNode<T> node) {
        // Cây nhị phân thường dùng null cho vị trí trống.
        return node == null;
    }

    // Tạo nút nhị phân mang khoá cho trước.
    protected BinaryNode<T> createNode(T key) {
        // Khởi tạo nút mới để thêm vào cây.
        return new BinaryNode<T>(key);
    }

    // Dựng lại cây chỉ với một nút gốc.
    public BinaryNode<T> createRoot(T label) {
        // Tạo gốc mới và đặt số nút về 1.
        setRoot(createNode(label));
        setSize(1);
        return root;
    }

    // Thêm một con trái vào vị trí còn trống.
    public BinaryNode<T> addLeft(BinaryNode<T> parent, T label) throws InvalidTreeStructureException {
        // Báo lỗi nếu cha đã có con trái.
        if (parent.hasLeft()) {
            throw new InvalidTreeStructureException("Nút " + parent.getLabel() + " đã có con trái");
        }
        // child: nút con trái mới tạo để gắn vào parent.
        BinaryNode<T> child = createNode(label);
        parent.setLeft(child);
        setSize(size() + 1);
        return child;
    }

    // Thêm một con phải vào vị trí còn trống.
    public BinaryNode<T> addRight(BinaryNode<T> parent, T label) throws InvalidTreeStructureException {
        // Báo lỗi nếu cha đã có con phải.
        if (parent.hasRight()) {
            throw new InvalidTreeStructureException("Nút " + parent.getLabel() + " đã có con phải");
        }
        // child: nút con phải mới tạo để gắn vào parent.
        BinaryNode<T> child = createNode(label);
        parent.setRight(child);
        setSize(size() + 1);
        return child;
    }

    // Tìm nút có mã cho trước trong toàn cây.
    public BinaryNode<T> findById(int id) {
        // Bắt đầu tìm từ gốc.
        return findById(root, id);
    }

    // Tính chiều cao của cây con bắt đầu tại nút đã cho.
    public int getHeight(BinaryNode<T> node) {
        // Cây con rỗng có chiều cao 0.
        if (isNil(node)) {
            return 0;
        }
        // Tính cả nút hiện tại trên nhánh con cao hơn.
        return 1 + Math.max(getHeight(node.getLeft()), getHeight(node.getRight()));
    }

    // Lấy chiều cao của toàn cây.
    @Override
    public int height() {
        // Tính chiều cao từ nút gốc.
        return getHeight(root);
    }

    // Xoá toàn bộ cây.
    @Override
    public void clear() {
        // Bỏ gốc và đặt số nút về 0.
        root = null;
        setSize(0);
    }

    // Thu thập bản chụp của các nút trong toàn cây.
    @Override
    protected void collectNodes(Map<Integer, NodeSnapshot> nodes) {
        // Khởi đầu việc thu thập tại gốc.
        collectNodes(root, nodes);
    }

    // Lấy mã gốc để ghi vào bản chụp.
    @Override
    protected int getRootId() {
        // Chuyển cả gốc rỗng sang mã tương ứng.
        return idOf(root);
    }

    // Cho biết cây dùng cấu trúc nhị phân.
    @Override
    protected boolean isBinary() {
        // Đánh dấu bản chụp có hai vị trí con cho mỗi nút.
        return true;
    }

    // Chụp mã, nhãn và liên kết của một nút nhị phân.
    protected NodeSnapshot snapshotOf(BinaryNode<T> node) {
        // childIds: danh sách 2 phần tử lưu mã con trái rồi mã con phải (NO_NODE nếu trống).
        List<Integer> childIds = new ArrayList<Integer>();
        childIds.add(idOf(node.getLeft()));
        childIds.add(idOf(node.getRight()));
        // Ghép thông tin nút, cha và hai con thành một bản chụp.
        return new NodeSnapshot(node.getId(), String.valueOf(node.getLabel()),
                idOf(node.getParent()), childIds);
    }


    // Thu thập các nút trong một cây con.
    private void collectNodes(BinaryNode<T> node, Map<Integer, NodeSnapshot> nodes) {
        // Dừng đệ quy tại vị trí trống.
        if (isNil(node)) {
            return;
        }
        // Lưu nút hiện tại rồi duyệt tiếp cây con trái và phải.
        nodes.put(node.getId(), snapshotOf(node));
        collectNodes(node.getLeft(), nodes);
        collectNodes(node.getRight(), nodes);
    }

    // Tìm theo mã trong một cây con, ưu tiên nhánh trái.
    private BinaryNode<T> findById(BinaryNode<T> node, int id) {
        // Hết nhánh thì trả về null.
        if (isNil(node)) {
            return null;
        }
        // Trả ngay nút hiện tại khi mã khớp.
        if (node.getId() == id) {
            return node;
        }
        // found: kết quả tìm thấy ở cây con trái (khác null thì trả về ngay).
        BinaryNode<T> found = findById(node.getLeft(), id);
        if (found != null) {
            return found;
        }
        // Chỉ tìm bên phải khi bên trái chưa có kết quả.
        return findById(node.getRight(), id);
    }

    // Đổi một liên kết nút thành mã dùng trong bản chụp.
    private int idOf(BinaryNode<T> node) {
        // Dùng NO_NODE để biểu diễn vị trí trống.
        if (isNil(node)) {
            return NodeSnapshot.NO_NODE;
        }
        // Lấy mã thật khi nút tồn tại.
        return node.getId();
    }
}
