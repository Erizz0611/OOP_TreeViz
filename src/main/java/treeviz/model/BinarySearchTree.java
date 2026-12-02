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

// Lưu khoá theo quy tắc BST và ghi từng bước tìm, chèn, xoá.
public class BinarySearchTree<K extends Comparable<K>> extends BinaryTree<K> implements Iterable<K> {

    // Mã chọn giả mã tìm kiếm khoá.
    public static final String PSEUDO_SEARCH = "BST_SEARCH";
    // Mã chọn giả mã tìm khoá nhỏ nhất hoặc lớn nhất.
    public static final String PSEUDO_MIN_MAX = "BST_MIN_MAX";
    // Mã chọn giả mã tìm khoá kế cận sau.
    public static final String PSEUDO_SUCCESSOR = "BST_SUCCESSOR";
    // Mã chọn giả mã tìm khoá kế cận trước.
    public static final String PSEUDO_PREDECESSOR = "BST_PREDECESSOR";
    // Mã chọn giả mã chèn khoá.
    public static final String PSEUDO_INSERT = "BST_INSERT";
    // Mã chọn giả mã xoá khoá.
    public static final String PSEUDO_DELETE = "BST_DELETE";
    // Mã chọn giả mã duyệt giữa.
    public static final String PSEUDO_INORDER = "INORDER_BINARY";

    // Dòng giả mã kiểm tra vị trí tìm kiếm.
    private static final int S_CHECK = 2;
    // Dòng giả mã tìm tiếp bên trái.
    private static final int S_LEFT = 4;
    // Dòng giả mã tìm tiếp bên phải.
    private static final int S_RIGHT = 7;
    // Dòng giả mã trả kết quả tìm kiếm.
    private static final int S_RETURN = 10;
    // Dòng giả mã xác nhận nút nhỏ nhất.
    private static final int MIN_FOUND = 3;
    // Dòng giả mã đi sang trái để tìm khoá nhỏ nhất.
    private static final int MIN_LEFT = 4;
    // Dòng giả mã đi sang phải để tìm khoá lớn nhất.
    private static final int MAX_RIGHT = 9;
    // Dòng giả mã trả về khoá lớn nhất.
    private static final int MAX_RETURN = 10;
    // Dòng bắt đầu tìm khoá kế cận.
    private static final int N_CALL = 1;
    // Dòng tìm khoá kế cận trong cây con.
    private static final int N_CHILD = 3;
    // Dòng lấy cha để tìm khoá kế cận.
    private static final int N_PARENT = 4;
    // Dòng tiếp tục đi ngược lên tổ tiên.
    private static final int N_UP = 7;
    // Dòng trả về khoá kế cận.
    private static final int N_RETURN = 9;
    // Dòng tạo nút mới tại vị trí trống.
    private static final int I_MAKE = 3;
    // Dòng chèn vào cây con trái.
    private static final int I_LEFT = 6;
    // Dòng chèn vào cây con phải.
    private static final int I_RIGHT = 9;
    // Dòng trả gốc cây con sau khi chèn.
    private static final int I_RETURN = 11;
    // Dòng giả mã xử lý khoá cần xoá không tồn tại.
    private static final int X_NOT_FOUND = 3;
    // Dòng tìm nút cần xoá bên trái.
    private static final int X_LEFT = 5;
    // Dòng tìm nút cần xoá bên phải.
    private static final int X_RIGHT = 7;
    // Dòng xử lý nút cần xoá có hai con.
    private static final int X_TWO = 9;
    // Dòng tìm nút nhỏ nhất của cây con phải.
    private static final int X_MIN = 11;
    // Dòng sao chép khoá của nút kế cận sau.
    private static final int X_COPY = 12;
    // Dòng dùng con phải thay cho nút bị xoá.
    private static final int X_TAKE_RIGHT = 18;
    // Dòng dùng con trái thay cho nút bị xoá.
    private static final int X_TAKE_LEFT = 20;
    // Dòng trả gốc cây con sau khi xoá.
    private static final int X_RETURN = 23;

    // Khởi tạo BST rỗng.
    public BinarySearchTree() {
        // Dùng cách tạo cây nhị phân của lớp cha.
        super();
    }

    // So sánh hai khoá a và b để chọn nhánh tìm kiếm.
    protected int compare(K a, K b) {
        // Dùng thứ tự tự nhiên do kiểu khoá định nghĩa.
        return a.compareTo(b);
    }


    // Tìm nút mang khoá mà không ghi các bước.
    public BinaryNode<K> search(K key) {
        // Dùng bộ ghi rỗng cho lần tìm này.
        return search(key, NoOpStepRecorder.INSTANCE);
    }

    // Tìm khoá và ghi các bước để phát lại (r: bộ ghi từng bước thuật toán).
    public BinaryNode<K> search(K key, StepRecorder r) {
        // found: nút tìm thấy mang khoá key, hoặc vị trí trống nếu không có.
        BinaryNode<K> found = searchRec(getRoot(), key, r);
        // Ghi nhận không tìm thấy khi đã hết nhánh.
        if (isNil(found)) {
            record(r, StepType.NOT_FOUND, "Không tìm thấy khoá " + key + " → trả về NULL", S_RETURN, null);
            return null;
        }
        // Ghi bước tìm thấy trước khi trả nút khớp khoá.
        record(r, StepType.FOUND, "Tìm thấy khoá " + key, S_RETURN, found);
        return found;
    }

    // Tìm đệ quy trong cây con theo thứ tự của khoá.
    // nodePtr: nút hiện tại đang xét; target: khoá cần tìm; r: bộ ghi bước.
    private BinaryNode<K> searchRec(BinaryNode<K> nodePtr, K target, StepRecorder r) {
        // Ghi điểm dừng khi đi đến vị trí trống.
        if (isNil(nodePtr)) {
            record(r, StepType.INFO, "nodePtr = NULL: đã đi hết nhánh", S_CHECK, null);
            return nodePtr;
        }
        // key: khoá của nút đang xét để so sánh với target.
        K key = nodePtr.getLabel();
        if (compare(target, key) < 0) {
            // Khoá đích nhỏ hơn nên chỉ tìm tiếp bên trái.
            record(r, StepType.MOVE_LEFT, target + " < " + key + " → tìm tiếp ở cây con trái", S_LEFT, nodePtr);
            nodePtr = searchRec(nodePtr.getLeft(), target, r);
        } else if (compare(target, key) > 0) {
            // Khoá đích lớn hơn nên chỉ tìm tiếp bên phải.
            record(r, StepType.MOVE_RIGHT, target + " > " + key + " → tìm tiếp ở cây con phải", S_RIGHT, nodePtr);
            nodePtr = searchRec(nodePtr.getRight(), target, r);
        }
        // Trả nút khớp hoặc kết quả do lần gọi đệ quy gửi về.
        return nodePtr;
    }


    // Tìm khoá nhỏ nhất mà không lưu các bước.
    public BinaryNode<K> findMin() throws EmptyTreeException {
        // Chuyển việc tìm kiếm cho phiên bản dùng bộ ghi rỗng.
        return findMin(NoOpStepRecorder.INSTANCE);
    }

    // Tìm khoá nhỏ nhất và ghi lại đường đi (r: bộ ghi bước).
    public BinaryNode<K> findMin(StepRecorder r) throws EmptyTreeException {
        // Kiểm tra cây rồi đi từ gốc xuống nhánh ngoài cùng bên trái.
        requireNotEmpty("tìm khoá nhỏ nhất");
        // min: nút ngoài cùng bên trái mang khoá nhỏ nhất.
        BinaryNode<K> min = walkToMin(getRoot(), r, MIN_LEFT);
        // Ghi nhận nút nhỏ nhất trước khi trả kết quả.
        record(r, StepType.FOUND, "Nút " + min.getLabel() + " không có con trái → khoá nhỏ nhất là "
                + min.getLabel(), MIN_FOUND, min);
        return min;
    }

    // Tìm khoá lớn nhất mà không lưu các bước.
    public BinaryNode<K> findMax() throws EmptyTreeException {
        // Gọi phiên bản tìm khoá lớn nhất với bộ ghi rỗng.
        return findMax(NoOpStepRecorder.INSTANCE);
    }

    // Tìm khoá lớn nhất và ghi lại đường đi (r: bộ ghi bước).
    public BinaryNode<K> findMax(StepRecorder r) throws EmptyTreeException {
        // Kiểm tra cây rồi đi từ gốc xuống nhánh ngoài cùng bên phải.
        requireNotEmpty("tìm khoá lớn nhất");
        // max: nút ngoài cùng bên phải mang khoá lớn nhất.
        BinaryNode<K> max = walkToMax(getRoot(), r, MAX_RIGHT);
        // Ghi nhận nút lớn nhất trước khi trả kết quả.
        record(r, StepType.FOUND, "Nút " + max.getLabel() + " không có con phải → khoá lớn nhất là "
                + max.getLabel(), MAX_RETURN, max);
        return max;
    }

    // Tìm nút nhỏ nhất của cây con bắt đầu tại t.
    // t: con trỏ nút đi dần sang trái; r: bộ ghi bước; line: số dòng giả mã tương ứng.
    private BinaryNode<K> walkToMin(BinaryNode<K> t, StepRecorder r, int line) {
        // Lần theo con trái và ghi lại từng lần di chuyển.
        while (!isNil(t.getLeft())) {
            record(r, StepType.MOVE_LEFT, "Nút " + t.getLabel() + " có con trái → đi sang con trái", line, t);
            t = t.getLeft();
        }
        // Trả về nút ngoài cùng bên trái.
        return t;
    }

    // Tìm nút lớn nhất của cây con bắt đầu tại t.
    // t: con trỏ nút đi dần sang phải; r: bộ ghi bước; line: số dòng giả mã tương ứng.
    private BinaryNode<K> walkToMax(BinaryNode<K> t, StepRecorder r, int line) {
        // Lần theo con phải và ghi lại từng lần di chuyển.
        while (!isNil(t.getRight())) {
            record(r, StepType.MOVE_RIGHT, "Nút " + t.getLabel() + " có con phải → đi sang con phải", line, t);
            t = t.getRight();
        }
        // Trả về nút ngoài cùng bên phải.
        return t;
    }


    // Tìm khoá kế cận sau mà không ghi các bước.
    public BinaryNode<K> successor(K key) throws KeyNotFoundException {
        // Chọn bộ ghi rỗng khi gọi phiên bản tìm kế cận sau.
        return successor(key, NoOpStepRecorder.INSTANCE);
    }

    // Tìm khoá nhỏ nhất lớn hơn khoá đang xét và ghi từng bước (r: bộ ghi bước).
    public BinaryNode<K> successor(K key, StepRecorder r) throws KeyNotFoundException {
        // x: nút đang xét (khởi đầu là nút mang khoá key, sau đó leo dần lên tổ tiên nếu không có con phải).
        BinaryNode<K> x = requireNode(key);
        record(r, StepType.VISIT, "Tìm kế cận sau của " + key, N_CALL, x);
        // y: nút kế cận sau cần tìm (hoặc nút cha đang kiểm tra khi leo ngược lên).
        BinaryNode<K> y;
        // Có con phải thì lấy nút nhỏ nhất của cây con phải.
        if (!isNil(x.getRight())) {
            record(r, StepType.MOVE_RIGHT, key + " có con phải → kế cận sau là nút nhỏ nhất của cây con phải",
                    N_CHILD, x.getRight());
            y = walkToMin(x.getRight(), r, N_CHILD);
        } else {
            // Thiếu con phải thì bắt đầu tìm từ cha.
            y = x.getParent();
            record(r, StepType.MOVE_UP, key + " không có con phải → y = cha của x", N_PARENT, y);
            // Đi lên cho tới khi vừa rời một nhánh trái hoặc hết tổ tiên.
            while (!isNil(y) && x == y.getRight()) {
                x = y;
                y = y.getParent();
                record(r, StepType.MOVE_UP, "x là con phải của cha → đi lên tiếp", N_UP, y);
            }
        }
        // Ghi kết quả, kể cả khi khoá ban đầu đã lớn nhất.
        return finishNeighbor(r, y, "Kế cận sau của " + key, key + " là khoá lớn nhất, không có kế cận sau");
    }

    // Tìm khoá kế cận trước mà không ghi các bước.
    public BinaryNode<K> predecessor(K key) throws KeyNotFoundException {
        // Chọn bộ ghi rỗng khi gọi phiên bản tìm kế cận trước.
        return predecessor(key, NoOpStepRecorder.INSTANCE);
    }

    // Tìm khoá lớn nhất nhỏ hơn khoá đang xét và ghi từng bước (r: bộ ghi bước).
    public BinaryNode<K> predecessor(K key, StepRecorder r) throws KeyNotFoundException {
        // x: nút đang xét (khởi đầu là nút mang khoá key, sau đó leo dần lên tổ tiên nếu không có con trái).
        BinaryNode<K> x = requireNode(key);
        record(r, StepType.VISIT, "Tìm kế cận trước của " + key, N_CALL, x);
        // y: nút kế cận trước cần tìm (hoặc nút cha đang kiểm tra khi leo ngược lên).
        BinaryNode<K> y;
        // Có con trái thì lấy nút lớn nhất của cây con trái.
        if (!isNil(x.getLeft())) {
            record(r, StepType.MOVE_LEFT, key + " có con trái → kế cận trước là nút lớn nhất của cây con trái",
                    N_CHILD, x.getLeft());
            y = walkToMax(x.getLeft(), r, N_CHILD);
        } else {
            // Thiếu con trái thì bắt đầu tìm từ cha.
            y = x.getParent();
            record(r, StepType.MOVE_UP, key + " không có con trái → y = cha của x", N_PARENT, y);
            // Đi lên cho tới khi vừa rời một nhánh phải hoặc hết tổ tiên.
            while (!isNil(y) && x == y.getLeft()) {
                x = y;
                y = y.getParent();
                record(r, StepType.MOVE_UP, "x là con trái của cha → đi lên tiếp", N_UP, y);
            }
        }
        // Ghi kết quả, kể cả khi khoá ban đầu đã nhỏ nhất.
        return finishNeighbor(r, y, "Kế cận trước của " + key, key + " là khoá nhỏ nhất, không có kế cận trước");
    }

    // Kết thúc tìm kế cận và ghi nhận kết quả.
    // y: nút kế cận tìm được (hoặc vị trí trống); foundText/noneText: thông báo khi có hoặc không có kết quả.
    private BinaryNode<K> finishNeighbor(StepRecorder r, BinaryNode<K> y, String foundText, String noneText) {
        // Ghi bước không tìm thấy nếu không còn nút kế cận.
        if (isNil(y)) {
            record(r, StepType.NOT_FOUND, noneText, N_RETURN, null);
            return null;
        }
        // Ghi khoá của nút kế cận và trả lại nút đó.
        record(r, StepType.FOUND, foundText + " là " + y.getLabel(), N_RETURN, y);
        return y;
    }


    // Chèn khoá mà không ghi các bước.
    public BinaryNode<K> insert(K key) throws DuplicateKeyException {
        // Gọi thao tác chèn với bộ ghi rỗng.
        return insert(key, NoOpStepRecorder.INSTANCE);
    }

    // Chèn khoá vào BST và ghi lại từng bước (r: bộ ghi bước).
    public BinaryNode<K> insert(K key, StepRecorder r) throws DuplicateKeyException {
        // Cập nhật gốc sau khi chèn rồi tăng số nút.
        setRoot(insertRec(getRoot(), key, r));
        setSize(size() + 1);
        // node: nút vừa được thêm vào cây, dùng để tô sáng trên bản chụp cuối.
        BinaryNode<K> node = search(key);
        record(r, StepType.INSERT, "Đã chèn " + key, I_RETURN, node);
        return node;
    }

    // Chèn khoá đệ quy và trả lại gốc của cây con.
    // nodePtr: gốc cây con đang xét; item: khoá cần chèn; r: bộ ghi bước.
    private BinaryNode<K> insertRec(BinaryNode<K> nodePtr, K item, StepRecorder r) throws DuplicateKeyException {
        // Gặp chỗ trống thì tạo nút mới ngay tại đó.
        if (isNil(nodePtr)) {
            record(r, StepType.INFO, "Gặp ô rỗng → tạo nút mới " + item + " tại đây", I_MAKE, null);
            nodePtr = createNode(item);
        } else if (compare(item, nodePtr.getLabel()) < 0) {
            // Khoá nhỏ hơn nên chèn vào trái và nối lại con trái.
            record(r, StepType.MOVE_LEFT, item + " < " + nodePtr.getLabel() + " → chèn vào cây con trái",
                    I_LEFT, nodePtr);
            nodePtr.setLeft(insertRec(nodePtr.getLeft(), item, r));
        } else if (compare(item, nodePtr.getLabel()) > 0) {
            // Khoá lớn hơn nên chèn vào phải và nối lại con phải.
            record(r, StepType.MOVE_RIGHT, item + " > " + nodePtr.getLabel() + " → chèn vào cây con phải",
                    I_RIGHT, nodePtr);
            nodePtr.setRight(insertRec(nodePtr.getRight(), item, r));
        } else {
            // Hai khoá bằng nhau thì báo lỗi trùng khoá.
            throw new DuplicateKeyException("Khoá " + item + " đã có trong cây");
        }
        // Trả về gốc cây con cho lần gọi bên trên.
        return nodePtr;
    }

    // Chèn lần lượt nhiều khoá theo thứ tự truyền vào.
    @SafeVarargs
    public final void insertAll(K... keys) throws DuplicateKeyException {
        // Dùng thao tác chèn thông thường cho từng khoá.
        for (K key : keys) {
            insert(key);
        }
    }


    // Xoá khoá mà không ghi lại các bước.
    public void delete(K key) throws KeyNotFoundException {
        // Gọi thao tác xoá với bộ ghi rỗng.
        delete(key, NoOpStepRecorder.INSTANCE);
    }

    // Xoá khoá khỏi BST và ghi lại từng bước.
    public void delete(K key, StepRecorder r) throws KeyNotFoundException {
        // Cập nhật gốc, giảm số nút rồi ghi nhận thao tác xoá.
        setRoot(deleteRec(getRoot(), key, r));
        setSize(size() - 1);
        record(r, StepType.DELETE, "Đã xoá khoá " + key, X_RETURN, null);
    }

    // Tìm khoá cần xoá và nối lại cây con sau khi xoá.
    // t: gốc cây con đang xét; x: khoá cần xoá; r: bộ ghi bước.
    private BinaryNode<K> deleteRec(BinaryNode<K> t, K x, StepRecorder r) throws KeyNotFoundException {
        // Gặp vị trí trống nghĩa là khoá cần xoá không tồn tại.
        if (isNil(t)) {
            throw new KeyNotFoundException("Cây không có khoá " + x);
        }
        // key: khoá của nút t hiện tại để so sánh với khoá cần xoá x.
        K key = t.getLabel();
        if (compare(x, key) < 0) {
            // Khoá cần xoá nhỏ hơn nên xử lý nhánh trái.
            record(r, StepType.MOVE_LEFT, x + " < " + key + " → xoá trong cây con trái", X_LEFT, t);
            t.setLeft(deleteRec(t.getLeft(), x, r));
        } else if (compare(x, key) > 0) {
            // Khoá cần xoá lớn hơn nên xử lý nhánh phải.
            record(r, StepType.MOVE_RIGHT, x + " > " + key + " → xoá trong cây con phải", X_RIGHT, t);
            t.setRight(deleteRec(t.getRight(), x, r));
        } else if (!isNil(t.getLeft()) && !isNil(t.getRight())) {
            // Tình huống 4: nút có hai con, chọn kế cận sau làm nút thay thế.
            record(r, StepType.CASE, "Tình huống 4: " + key + " có 2 con → thay bằng kế cận sau"
                    + " (khoá nhỏ nhất của cây con phải)", X_TWO, t);
            // tmp: nút kế cận sau (nhỏ nhất của cây con phải) dùng để chép khoá thay cho t.
            BinaryNode<K> tmp = walkToMin(t.getRight(), r, X_MIN);
            // Ghi lại hai nút trước khi sao chép khoá.
            record(r, StepType.REPLACE, "Chép khoá " + tmp.getLabel() + " của kế cận sau vào nút " + key,
                    X_COPY, t, tmp);
            // Chép khoá lên rồi xoá nút kế cận cũ khỏi nhánh phải.
            t.setLabel(tmp.getLabel());
            t.setRight(deleteRec(t.getRight(), t.getLabel(), r));
        } else {
            // Nút còn tối đa một con nên có thể gỡ trực tiếp.
            t = removeNode(t, r);
        }
        // Trả gốc mới của cây con cho cha.
        return t;
    }

    // Chọn nút thay thế khi nút bị xoá có tối đa một con.
    // t: nút cần gỡ; r: bộ ghi bước.
    private BinaryNode<K> removeNode(BinaryNode<K> t, StepRecorder r) {
        // key: khoá của nút t dùng để ghi mô tả tình huống xoá.
        K key = t.getLabel();
        // Tình huống 1: xoá lá bằng cách trả về vị trí trống.
        if (isNil(t.getLeft()) && isNil(t.getRight())) {
            record(r, StepType.CASE, "Tình huống 1: " + key + " là lá → cha trỏ tới rỗng", X_TAKE_RIGHT, t);
            return t.getRight();
        }
        // Tình huống 3: chỉ có con phải, đưa con phải lên thay.
        if (isNil(t.getLeft())) {
            record(r, StepType.CASE, "Tình huống 3: " + key + " chỉ có con phải → gắn cây con phải vào cha",
                    X_TAKE_RIGHT, t, t.getRight());
            return t.getRight();
        }
        // Tình huống 2: chỉ có con trái, đưa con trái lên thay.
        record(r, StepType.CASE, "Tình huống 2: " + key + " chỉ có con trái → gắn cây con trái vào cha",
                X_TAKE_LEFT, t, t.getLeft());
        return t.getLeft();
    }


    // Thu thập các khoá của BST theo thứ tự tăng dần.
    public List<K> inorderKeys() {
        // keys: danh sách chứa các khoá thu được theo thứ tự tăng dần.
        List<K> keys = new ArrayList<K>();
        for (K key : this) {
            keys.add(key);
        }
        // Trả về danh sách đã thu thập.
        return keys;
    }

    // Tạo bộ duyệt giữa cho BST.
    @Override
    public Iterator<K> iterator() {
        // Mỗi lượt duyệt có ngăn xếp riêng.
        return new InorderIterator<K>(this);
    }


    // Tìm nút bắt buộc phải có trong cây.
    protected BinaryNode<K> requireNode(K key) throws KeyNotFoundException {
        // Tìm khoá rồi báo lỗi nếu không có nút tương ứng.
        BinaryNode<K> node = search(key);
        if (node == null) {
            throw new KeyNotFoundException("Cây không có khoá " + key);
        }
        // Trả về nút đã tìm thấy.
        return node;
    }

    // Kiểm tra cây có nút trước thao tác cần dữ liệu.
    private void requireNotEmpty(String action) throws EmptyTreeException {
        // Báo lỗi kèm tên thao tác khi cây rỗng.
        if (isEmpty()) {
            throw new EmptyTreeException("Cây rỗng, không thể " + action);
        }
    }

    // Ghi một bước và đánh dấu tối đa một nút.
    protected final void record(StepRecorder r, StepType type, String message, int line, BinaryNode<K> node) {
        // Chuyển tiếp với vị trí nút thứ hai để trống.
        record(r, type, message, line, node, null);
    }

    // Ghi bước, các mã nút cần tô và ảnh cây hiện tại.
    // r: bộ ghi bước; line: số dòng giả mã; first, second: tối đa hai nút cần tô sáng.
    protected final void record(StepRecorder r, StepType type, String message, int line,
                                BinaryNode<K> first, BinaryNode<K> second) {
        // Bỏ qua việc chụp cây khi đang dùng bộ ghi rỗng.
        if (r == NoOpStepRecorder.INSTANCE) {
            return;
        }
        // ids: danh sách mã của các nút cần tô sáng ở bước này.
        List<Integer> ids = new ArrayList<Integer>();
        // Thêm mã nút thứ nhất nếu nút tồn tại.
        if (!isNil(first)) {
            ids.add(first.getId());
        }
        // Thêm mã nút thứ hai nếu nút tồn tại.
        if (!isNil(second)) {
            ids.add(second.getId());
        }
        // Gửi bước và bản chụp tới bộ ghi.
        r.record(new Step(type, message, line, ids, snapshot()));
    }
}
