package treeviz.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import treeviz.exception.DuplicateKeyException;
import treeviz.exception.EmptyTreeException;
import treeviz.exception.KeyNotFoundException;
import treeviz.trace.NoOpStepRecorder;
import treeviz.trace.Step;
import treeviz.trace.StepRecorder;
import treeviz.trace.StepType;

/**
 * Cây nhị phân tìm kiếm hỗ trợ tìm, thêm, xoá và lấy khoá kế cận.
 * Kỹ thuật OOP minh hoạ: kế thừa BinaryTree và thực thi Iterable.
 */
public class BinarySearchTree<K extends Comparable<K>> extends BinaryTree<K> implements Iterable<K> {

    /** Khoá giả mã của từng thao tác (giao diện dùng để hiện đúng giả mã). */
    public static final String PSEUDO_SEARCH = "BST_SEARCH";
    public static final String PSEUDO_MIN_MAX = "BST_MIN_MAX";
    public static final String PSEUDO_SUCCESSOR = "BST_SUCCESSOR";
    public static final String PSEUDO_PREDECESSOR = "BST_PREDECESSOR";
    public static final String PSEUDO_INSERT = "BST_INSERT";
    public static final String PSEUDO_DELETE = "BST_DELETE";
    public static final String PSEUDO_INORDER = "INORDER_BINARY";

    // Số dòng giả mã "search" (dòng 1: "TreeNode* search(TreeNode* nodePtr, float target) {").
    private static final int S_CHECK = 2;
    private static final int S_LEFT = 4;
    private static final int S_RIGHT = 7;
    private static final int S_RETURN = 10;
    // Giả mã "find_min / find_max" (dòng 1: "TreeNode* find_min(TreeNode* T) {").
    private static final int MIN_FOUND = 3;
    private static final int MIN_LEFT = 4;
    private static final int MAX_RIGHT = 9;
    private static final int MAX_RETURN = 10;
    // Giả mã "successor" / "predecessor" (dòng 1: chữ ký hàm).
    private static final int N_CALL = 1;
    private static final int N_CHILD = 3;
    private static final int N_PARENT = 4;
    private static final int N_UP = 7;
    private static final int N_RETURN = 9;
    // Giả mã "insert" (dòng 1: "TreeNode* insert(TreeNode* nodePtr, float item) {").
    private static final int I_MAKE = 3;
    private static final int I_LEFT = 6;
    private static final int I_RIGHT = 9;
    private static final int I_RETURN = 11;
    // Giả mã "delete" (dòng 1: "TreeNode* delete(TreeNode* T, float x) {").
    private static final int X_NOT_FOUND = 3;
    private static final int X_LEFT = 5;
    private static final int X_RIGHT = 7;
    private static final int X_TWO = 9;
    private static final int X_MIN = 11;
    private static final int X_COPY = 12;
    private static final int X_TAKE_RIGHT = 18;
    private static final int X_TAKE_LEFT = 20;
    private static final int X_RETURN = 23;

    /** Tạo BST rỗng, so sánh khoá bằng {@code compareTo} (thứ tự tự nhiên). */
    public BinarySearchTree() {
        super();
    }

    /**
     * So sánh hai khoá. {@code protected} để lớp con dùng lại (cây đỏ‑đen).
     *
     * @return số âm nếu {@code a < b}, 0 nếu bằng, số dương nếu {@code a > b}
     */
    protected int compare(K a, K b) {
        return a.compareTo(b);
    }

    // ===================== Tìm kiếm =====================

    /** Tìm nút có khoá {@code key}; trả {@code null} nếu không có. */
    public BinaryNode<K> search(K key) {
        return search(key, NoOpStepRecorder.INSTANCE);
    }

    /**
     * Tìm nút có khoá {@code key}, ghi từng bước so sánh.
     *
     * @param key khoá cần tìm
     * @param r   bộ ghi bước
     * @return nút tìm được, hoặc {@code null}
     */
    public BinaryNode<K> search(K key, StepRecorder r) {
        BinaryNode<K> found = searchRec(getRoot(), key, r);
        if (isNil(found)) {
            record(r, StepType.NOT_FOUND, "Không tìm thấy khoá " + key + " → trả về NULL", S_RETURN, null);
            return null;
        }
        record(r, StepType.FOUND, "Tìm thấy khoá " + key, S_RETURN, found);
        return found;
    }

    /** Đúng giả mã {@code search}: nhỏ hơn → sang trái, lớn hơn → sang phải, bằng → dừng. */
    private BinaryNode<K> searchRec(BinaryNode<K> nodePtr, K target, StepRecorder r) {
        if (isNil(nodePtr)) {
            record(r, StepType.INFO, "nodePtr = NULL: đã đi hết nhánh", S_CHECK, null);
            return nodePtr;
        }
        K key = nodePtr.getLabel();
        if (compare(target, key) < 0) {
            record(r, StepType.MOVE_LEFT, target + " < " + key + " → tìm tiếp ở cây con trái", S_LEFT, nodePtr);
            nodePtr = searchRec(nodePtr.getLeft(), target, r);
        } else if (compare(target, key) > 0) {
            record(r, StepType.MOVE_RIGHT, target + " > " + key + " → tìm tiếp ở cây con phải", S_RIGHT, nodePtr);
            nodePtr = searchRec(nodePtr.getRight(), target, r);
        }
        return nodePtr;
    }

    // ===================== Min, max =====================

    /** @return nút có khoá nhỏ nhất @throws EmptyTreeException nếu cây rỗng */
    public BinaryNode<K> findMin() throws EmptyTreeException {
        return findMin(NoOpStepRecorder.INSTANCE);
    }

    /**
     * Nút có khoá nhỏ nhất: luôn đi theo con trái.
     *
     * @param r bộ ghi bước
     * @return nút nhỏ nhất
     * @throws EmptyTreeException nếu cây rỗng
     */
    public BinaryNode<K> findMin(StepRecorder r) throws EmptyTreeException {
        requireNotEmpty("tìm khoá nhỏ nhất");
        BinaryNode<K> min = walkToMin(getRoot(), r, MIN_LEFT);
        record(r, StepType.FOUND, "Nút " + min.getLabel() + " không có con trái → khoá nhỏ nhất là "
                + min.getLabel(), MIN_FOUND, min);
        return min;
    }

    /** @return nút có khoá lớn nhất @throws EmptyTreeException nếu cây rỗng */
    public BinaryNode<K> findMax() throws EmptyTreeException {
        return findMax(NoOpStepRecorder.INSTANCE);
    }

    /**
     * Nút có khoá lớn nhất: luôn đi theo con phải.
     *
     * @param r bộ ghi bước
     * @return nút lớn nhất
     * @throws EmptyTreeException nếu cây rỗng
     */
    public BinaryNode<K> findMax(StepRecorder r) throws EmptyTreeException {
        requireNotEmpty("tìm khoá lớn nhất");
        BinaryNode<K> max = walkToMax(getRoot(), r, MAX_RIGHT);
        record(r, StepType.FOUND, "Nút " + max.getLabel() + " không có con phải → khoá lớn nhất là "
                + max.getLabel(), MAX_RETURN, max);
        return max;
    }

    /** Đi theo con trái tới hết (đúng {@code find_min}); mỗi bước ghi ở dòng {@code line}. */
    private BinaryNode<K> walkToMin(BinaryNode<K> t, StepRecorder r, int line) {
        while (!isNil(t.getLeft())) {
            record(r, StepType.MOVE_LEFT, "Nút " + t.getLabel() + " có con trái → đi sang con trái", line, t);
            t = t.getLeft();
        }
        return t;
    }

    /** Đi theo con phải tới hết (đúng {@code find_max}); mỗi bước ghi ở dòng {@code line}. */
    private BinaryNode<K> walkToMax(BinaryNode<K> t, StepRecorder r, int line) {
        while (!isNil(t.getRight())) {
            record(r, StepType.MOVE_RIGHT, "Nút " + t.getLabel() + " có con phải → đi sang con phải", line, t);
            t = t.getRight();
        }
        return t;
    }

    // ===================== Kế cận sau, kế cận trước =====================

    /** Kế cận sau của khoá {@code key}; {@code null} nếu {@code key} lớn nhất. */
    public BinaryNode<K> successor(K key) throws KeyNotFoundException {
        return successor(key, NoOpStepRecorder.INSTANCE);
    }

    /**
     * Kế cận sau (khoá nhỏ nhất còn lớn hơn {@code key}), tìm không cần so sánh khoá:
     * có con phải → min của cây con phải; không có → đi lên tới tổ tiên đầu tiên mà ta đi lên từ bên trái.
     *
     * @param key khoá đã có trong cây
     * @param r   bộ ghi bước
     * @return nút kế cận sau, hoặc {@code null} nếu không có
     * @throws KeyNotFoundException nếu {@code key} không có trong cây
     */
    public BinaryNode<K> successor(K key, StepRecorder r) throws KeyNotFoundException {
        BinaryNode<K> x = requireNode(key);
        record(r, StepType.VISIT, "Tìm kế cận sau của " + key, N_CALL, x);
        BinaryNode<K> y;
        if (!isNil(x.getRight())) {
            record(r, StepType.MOVE_RIGHT, key + " có con phải → kế cận sau là nút nhỏ nhất của cây con phải",
                    N_CHILD, x.getRight());
            y = walkToMin(x.getRight(), r, N_CHILD);
        } else {
            y = x.getParent();
            record(r, StepType.MOVE_UP, key + " không có con phải → y = cha của x", N_PARENT, y);
            // x == y.getRight(): so sánh THAM CHIẾU – hỏi "x có đúng là con phải của y không".
            while (!isNil(y) && x == y.getRight()) {
                x = y;
                y = y.getParent();
                record(r, StepType.MOVE_UP, "x là con phải của cha → đi lên tiếp", N_UP, y);
            }
        }
        return finishNeighbor(r, y, "Kế cận sau của " + key, key + " là khoá lớn nhất, không có kế cận sau");
    }

    /** Kế cận trước của khoá {@code key}; {@code null} nếu {@code key} nhỏ nhất. */
    public BinaryNode<K> predecessor(K key) throws KeyNotFoundException {
        return predecessor(key, NoOpStepRecorder.INSTANCE);
    }

    /**
     * Kế cận trước – đối xứng với {@link #successor(Comparable, StepRecorder)}.
     *
     * @param key khoá đã có trong cây
     * @param r   bộ ghi bước
     * @return nút kế cận trước, hoặc {@code null} nếu không có
     * @throws KeyNotFoundException nếu {@code key} không có trong cây
     */
    public BinaryNode<K> predecessor(K key, StepRecorder r) throws KeyNotFoundException {
        BinaryNode<K> x = requireNode(key);
        record(r, StepType.VISIT, "Tìm kế cận trước của " + key, N_CALL, x);
        BinaryNode<K> y;
        if (!isNil(x.getLeft())) {
            record(r, StepType.MOVE_LEFT, key + " có con trái → kế cận trước là nút lớn nhất của cây con trái",
                    N_CHILD, x.getLeft());
            y = walkToMax(x.getLeft(), r, N_CHILD);
        } else {
            y = x.getParent();
            record(r, StepType.MOVE_UP, key + " không có con trái → y = cha của x", N_PARENT, y);
            while (!isNil(y) && x == y.getLeft()) {
                x = y;
                y = y.getParent();
                record(r, StepType.MOVE_UP, "x là con trái của cha → đi lên tiếp", N_UP, y);
            }
        }
        return finishNeighbor(r, y, "Kế cận trước của " + key, key + " là khoá nhỏ nhất, không có kế cận trước");
    }

    /** Ghi bước kết quả của kế cận sau/trước và đổi ô rỗng thành {@code null}. */
    private BinaryNode<K> finishNeighbor(StepRecorder r, BinaryNode<K> y, String foundText, String noneText) {
        if (isNil(y)) {
            record(r, StepType.NOT_FOUND, noneText, N_RETURN, null);
            return null;
        }
        record(r, StepType.FOUND, foundText + " là " + y.getLabel(), N_RETURN, y);
        return y;
    }

    // ===================== Chèn =====================

    /** Chèn khoá; trả nút mới. @throws DuplicateKeyException nếu khoá đã có */
    public BinaryNode<K> insert(K key) throws DuplicateKeyException {
        return insert(key, NoOpStepRecorder.INSTANCE);
    }

    /**
     * Chèn khoá theo giả mã {@code insert} (đệ quy, gắn lại con trái/phải bằng kết quả trả về).
     * Lớp con (cây đỏ‑đen) ghi đè để thêm bước sửa cây sau khi chèn.
     *
     * @param key khoá mới
     * @param r   bộ ghi bước
     * @return nút vừa chèn
     * @throws DuplicateKeyException nếu khoá đã có (cây không đổi)
     */
    public BinaryNode<K> insert(K key, StepRecorder r) throws DuplicateKeyException {
        setRoot(insertRec(getRoot(), key, r));
        setSize(size() + 1);
        BinaryNode<K> node = search(key);
        record(r, StepType.INSERT, "Đã chèn " + key, I_RETURN, node);
        return node;
    }

    private BinaryNode<K> insertRec(BinaryNode<K> nodePtr, K item, StepRecorder r) throws DuplicateKeyException {
        if (isNil(nodePtr)) {
            record(r, StepType.INFO, "Gặp ô rỗng → tạo nút mới " + item + " tại đây", I_MAKE, null);
            nodePtr = createNode(item);
        } else if (compare(item, nodePtr.getLabel()) < 0) {
            record(r, StepType.MOVE_LEFT, item + " < " + nodePtr.getLabel() + " → chèn vào cây con trái",
                    I_LEFT, nodePtr);
            nodePtr.setLeft(insertRec(nodePtr.getLeft(), item, r));
        } else if (compare(item, nodePtr.getLabel()) > 0) {
            record(r, StepType.MOVE_RIGHT, item + " > " + nodePtr.getLabel() + " → chèn vào cây con phải",
                    I_RIGHT, nodePtr);
            nodePtr.setRight(insertRec(nodePtr.getRight(), item, r));
        } else {
            // Giả mã bỏ qua khoá bằng nhau; ở đây báo lỗi. Cây chưa bị sửa vì việc gắn nút
            // chỉ xảy ra khi các lời gọi đệ quy trả về.
            throw new DuplicateKeyException("Khoá " + item + " đã có trong cây");
        }
        return nodePtr;
    }

    /**
     * Chèn lần lượt nhiều khoá: {@code insertAll(50, 30, 70)}.
     * Dừng ở khoá trùng đầu tiên (các khoá trước đó đã được chèn).
     *
     * @param keys các khoá
     * @throws DuplicateKeyException nếu gặp khoá trùng
     */
    // [Cú pháp nâng cao] @SafeVarargs: báo trình biên dịch rằng tham số varargs kiểu tổng quát K...
    // được dùng an toàn (chỉ đọc), để không hiện cảnh báo "heap pollution". Chú thích này chỉ đặt
    // được trên phương thức final/static/private. Có thể bỏ nó đi: code vẫn chạy, chỉ thêm cảnh báo.
    @SafeVarargs
    public final void insertAll(K... keys) throws DuplicateKeyException {
        for (K key : keys) {
            insert(key);
        }
    }

    // ===================== Xoá =====================

    /** Xoá khoá. @throws KeyNotFoundException nếu khoá không có */
    public void delete(K key) throws KeyNotFoundException {
        delete(key, NoOpStepRecorder.INSTANCE);
    }

    /**
     * Xoá khoá theo giả mã {@code delete} với 4 tình huống: lá; chỉ có con trái; chỉ có con phải;
     * có 2 con (chép khoá của kế cận sau vào nút rồi xoá kế cận sau trong cây con phải).
     *
     * @param key khoá cần xoá
     * @param r   bộ ghi bước
     * @throws KeyNotFoundException nếu khoá không có (cây không đổi)
     */
    public void delete(K key, StepRecorder r) throws KeyNotFoundException {
        setRoot(deleteRec(getRoot(), key, r));
        setSize(size() - 1);
        record(r, StepType.DELETE, "Đã xoá khoá " + key, X_RETURN, null);
    }

    private BinaryNode<K> deleteRec(BinaryNode<K> t, K x, StepRecorder r) throws KeyNotFoundException {
        if (isNil(t)) {
            throw new KeyNotFoundException("Cây không có khoá " + x);
        }
        K key = t.getLabel();
        if (compare(x, key) < 0) {
            record(r, StepType.MOVE_LEFT, x + " < " + key + " → xoá trong cây con trái", X_LEFT, t);
            t.setLeft(deleteRec(t.getLeft(), x, r));
        } else if (compare(x, key) > 0) {
            record(r, StepType.MOVE_RIGHT, x + " > " + key + " → xoá trong cây con phải", X_RIGHT, t);
            t.setRight(deleteRec(t.getRight(), x, r));
        } else if (!isNil(t.getLeft()) && !isNil(t.getRight())) {
            record(r, StepType.CASE, "Tình huống 4: " + key + " có 2 con → thay bằng kế cận sau"
                    + " (khoá nhỏ nhất của cây con phải)", X_TWO, t);
            BinaryNode<K> tmp = walkToMin(t.getRight(), r, X_MIN);
            record(r, StepType.REPLACE, "Chép khoá " + tmp.getLabel() + " của kế cận sau vào nút " + key,
                    X_COPY, t, tmp);
            t.setLabel(tmp.getLabel());
            t.setRight(deleteRec(t.getRight(), t.getLabel(), r));
        } else {
            t = removeNode(t, r);
        }
        return t;
    }

    /** Nút có không quá 1 con (tình huống 1–3): trả về con thay thế nó (có thể rỗng). */
    private BinaryNode<K> removeNode(BinaryNode<K> t, StepRecorder r) {
        K key = t.getLabel();
        if (isNil(t.getLeft()) && isNil(t.getRight())) {
            record(r, StepType.CASE, "Tình huống 1: " + key + " là lá → cha trỏ tới rỗng", X_TAKE_RIGHT, t);
            return t.getRight();
        }
        if (isNil(t.getLeft())) {
            record(r, StepType.CASE, "Tình huống 3: " + key + " chỉ có con phải → gắn cây con phải vào cha",
                    X_TAKE_RIGHT, t, t.getRight());
            return t.getRight();
        }
        record(r, StepType.CASE, "Tình huống 2: " + key + " chỉ có con trái → gắn cây con trái vào cha",
                X_TAKE_LEFT, t, t.getLeft());
        return t.getLeft();
    }

    // ===================== Duyệt giữa =====================

    /** @return các khoá theo thứ tự tăng dần (dùng {@link InorderIterator}) */
    public List<K> inorderKeys() {
        List<K> keys = new ArrayList<K>();
        for (K key : this) {
            keys.add(key);
        }
        return keys;
    }

    /** Cho phép viết {@code for (K k : bst)}: duyệt các khoá theo thứ tự tăng dần. */
    @Override
    public Iterator<K> iterator() {
        return new InorderIterator<K>(this);
    }

    // ===================== Phụ trợ =====================

    /**
     * Tìm nút có khoá {@code key}, không có thì ném ngoại lệ.
     *
     * @throws KeyNotFoundException nếu không có
     */
    protected BinaryNode<K> requireNode(K key) throws KeyNotFoundException {
        BinaryNode<K> node = search(key);
        if (node == null) {
            throw new KeyNotFoundException("Cây không có khoá " + key);
        }
        return node;
    }

    private void requireNotEmpty(String action) throws EmptyTreeException {
        if (isEmpty()) {
            throw new EmptyTreeException("Cây rỗng, không thể " + action);
        }
    }

    /**
     * Ghi một bước kèm ảnh chụp cây hiện tại, tô sáng nút {@code node} (nếu khác rỗng).
     * Khi không cần ghi ({@link NoOpStepRecorder}) thì bỏ qua luôn để khỏi tốn công chụp ảnh.
     */
    protected final void record(StepRecorder r, StepType type, String message, int line, BinaryNode<K> node) {
        record(r, type, message, line, node, null);
    }

    /** Như trên nhưng tô sáng hai nút (ví dụ nút bị xoá và nút thế chỗ). */
    protected final void record(StepRecorder r, StepType type, String message, int line,
                                BinaryNode<K> first, BinaryNode<K> second) {
        if (r == NoOpStepRecorder.INSTANCE) {
            return;
        }
        List<Integer> ids = new ArrayList<Integer>();
        if (!isNil(first)) {
            ids.add(first.getId());
        }
        if (!isNil(second)) {
            ids.add(second.getId());
        }
        r.record(new Step(type, message, line, ids, snapshot()));
    }
}
