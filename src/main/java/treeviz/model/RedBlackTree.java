package treeviz.model;


import treeviz.exception.DuplicateKeyException;
import treeviz.exception.InvalidTreeStructureException;
import treeviz.exception.KeyNotFoundException;
import treeviz.trace.NoOpStepRecorder;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.Step;
import treeviz.trace.StepRecorder;
import treeviz.trace.StepType;

// Duy trì cân bằng cho BST bằng cách đổi màu và xoay khi chèn, xoá.
public class RedBlackTree<K extends Comparable<K>> extends BinarySearchTree<K> {

    // Mã chọn giả mã chèn vào cây đỏ-đen.
    public static final String PSEUDO_RB_INSERT = "RB_INSERT";
    // Mã chọn giả mã xoá khỏi cây đỏ-đen.
    public static final String PSEUDO_RB_DELETE = "RB_DELETE";

    // Dòng giả mã chèn nút theo quy tắc BST.
    private static final int I_BST = 2;
    // Dòng kiểm tra có cần tiếp tục sửa sau khi chèn.
    private static final int I_LOOP = 3;
    // Dòng xác định nút chú ở phía đối diện cha.
    private static final int I_UNCLE = 5;
    // Dòng xử lý trường hợp chú đỏ.
    private static final int I_UNCLE_RED = 6;
    // Dòng đổi màu cha, chú và ông.
    private static final int I_RECOLOR = 9;
    // Dòng chuyển vị trí đang xét lên ông.
    private static final int I_K_UP = 10;
    // Dòng nhận diện trường hợp gấp khúc LR hoặc RL.
    private static final int I_INNER = 12;
    // Dòng xoay tại cha để đưa ba nút về cùng một phía.
    private static final int I_INNER_ROTATE = 14;
    // Dòng nhận diện trường hợp thẳng hàng LL hoặc RR.
    private static final int I_OUTER = 15;
    // Dòng đổi màu cha và ông trong trường hợp thẳng hàng.
    private static final int I_OUTER_COLOR = 17;
    // Dòng xoay tại ông để kết thúc cân bằng.
    private static final int I_OUTER_ROTATE = 18;
    // Dòng chuyển sang nhánh chèn đối xứng.
    private static final int I_MIRROR = 19;
    // Dòng tô gốc thành đen sau khi chèn.
    private static final int I_ROOT_BLACK = 20;
    // Dòng giả mã gỡ nút theo quy tắc BST.
    private static final int D_BST = 2;
    // Dòng kết thúc khi nút bị gỡ có màu đỏ.
    private static final int D_RULE1 = 3;
    // Dòng kiểm tra vòng lặp sửa sau xoá.
    private static final int D_LOOP = 4;
    // Dòng xử lý nút đen kép nằm bên trái.
    private static final int D_X_LEFT = 5;
    // Dòng nhận diện NDK-TH1 khi anh em đỏ.
    private static final int D_C1 = 7;
    // Dòng đổi màu anh em và cha trong NDK-TH1.
    private static final int D_C1_COLOR = 9;
    // Dòng xoay tại cha trong NDK-TH1.
    private static final int D_C1_ROTATE = 10;
    // Dòng xác định lại nút anh em sau NDK-TH1.
    private static final int D_C1_NEW_S = 11;
    // Dòng nhận diện NDK-TH2 khi anh em có hai con đen.
    private static final int D_C2 = 12;
    // Dòng tô đỏ nút anh em trong NDK-TH2.
    private static final int D_C2_COLOR = 13;
    // Dòng đưa vị trí đen kép lên cha trong NDK-TH2.
    private static final int D_C2_UP = 14;
    // Dòng nhận diện NDK-TH3 khi con xa đen và con gần đỏ.
    private static final int D_C3 = 16;
    // Dòng đổi màu anh em và con gần trong NDK-TH3.
    private static final int D_C3_COLOR = 18;
    // Dòng xoay tại anh em trong NDK-TH3.
    private static final int D_C3_ROTATE = 19;
    // Dòng xác định lại anh em sau phép xoay NDK-TH3.
    private static final int D_C3_NEW_S = 20;
    // Dòng nhận diện NDK-TH4 khi con xa đỏ.
    private static final int D_C4 = 21;
    // Dòng đổi màu cha, anh em và con xa trong NDK-TH4.
    private static final int D_C4_COLOR = 23;
    // Dòng xoay tại cha trong NDK-TH4.
    private static final int D_C4_ROTATE = 24;
    // Dòng kết thúc xử lý đen kép sau NDK-TH4.
    private static final int D_C4_END = 25;
    // Dòng xử lý đối xứng khi nút đen kép nằm bên phải.
    private static final int D_MIRROR = 26;
    // Dòng hoàn tất việc sửa màu sau xoá.
    private static final int D_LAST = 27;

    // Nút NIL màu đen dùng chung cho các vị trí trống của cây.
    private final RBNode<K> nil = RBNode.createNil();

    // Khởi tạo cây đỏ-đen rỗng.
    public RedBlackTree() {
        // Dùng cách khởi tạo BST của lớp cha.
        super();
    }


    // Kiểm tra liên kết có trỏ vào vị trí trống.
    @Override
    protected boolean isNil(BinaryNode<K> node) {
        // Chấp nhận cả null và lính canh NIL.
        return node == null || node == nil;
    }

    // Tạo nút đỏ có hai con là NIL.
    @Override
    protected BinaryNode<K> createNode(K key) {
        // Khởi tạo nút thường rồi nối cả hai phía với lính canh.
        RBNode<K> node = new RBNode<K>(key);
        node.setLeft(nil);
        node.setRight(nil);
        return node;
    }

    // Đặt gốc mới và cập nhật cha của gốc.
    @Override
    protected void setRoot(BinaryNode<K> newRoot) {
        // Nếu gốc mới là NIL thì lưu cây rỗng.
        if (isNil(newRoot)) {
            super.setRoot(null);
            return;
        }
        // Đặt gốc thật và dùng NIL làm cha của gốc.
        super.setRoot(newRoot);
        newRoot.setParent(nil);
    }

    // Chụp trạng thái nút kèm màu đỏ hoặc đen.
    @Override
    protected NodeSnapshot snapshotOf(BinaryNode<K> node) {
        // Lấy ảnh nút nhị phân rồi bổ sung màu hiện tại.
        NodeSnapshot plain = super.snapshotOf(node);
        return new NodeSnapshot(plain.getId(), plain.getLabel(), getColor(node).name(),
                plain.getParentId(), plain.getChildIds(), false);
    }

    // Lấy màu của nút, kể cả khi vị trí rỗng.
    public NodeColor getColor(BinaryNode<K> node) {
        // Quy ước mọi vị trí trống đều đen.
        if (isNil(node)) {
            return NodeColor.BLACK;
        }
        // Đọc màu đang lưu trên nút thật.
        return rb(node).getColor();
    }


    // Tạo nút gốc có màu cho trước.
    public BinaryNode<K> createRoot(K key, NodeColor color) {
        // Tạo gốc theo khoá rồi gán màu yêu cầu.
        BinaryNode<K> node = createRoot(key);
        rb(node).setColor(color);
        return node;
    }

    // Thêm con trái có màu chỉ định.
    public BinaryNode<K> addLeft(BinaryNode<K> parent, K key, NodeColor color)
            throws InvalidTreeStructureException {
        // Gắn con trái bằng thao tác chung rồi đổi màu của con.
        BinaryNode<K> node = addLeft(parent, key);
        rb(node).setColor(color);
        return node;
    }

    // Thêm con phải có màu chỉ định.
    public BinaryNode<K> addRight(BinaryNode<K> parent, K key, NodeColor color)
            throws InvalidTreeStructureException {
        // Gắn con phải bằng thao tác chung rồi đổi màu của con.
        BinaryNode<K> node = addRight(parent, key);
        rb(node).setColor(color);
        return node;
    }


    // Chèn khoá và khôi phục các tính chất của cây đỏ-đen.
    @Override
    public BinaryNode<K> insert(K key, StepRecorder r) throws DuplicateKeyException {
        // Chèn nút đỏ như BST và ghi lại vị trí mới.
        RBNode<K> k = rb(super.insert(key, atLine(r, I_BST)));
        record(r, StepType.INFO, "Nút mới " + key + " màu đỏ → kiểm tra cha của nó", I_BST, k);
        // Sửa vi phạm màu rồi đánh dấu nút đã chèn.
        insertFixup(k, r);
        record(r, StepType.INSERT, "Đã chèn " + key + ", cây thoả 5 tính chất", I_ROOT_BLACK, k);
        return k;
    }

    // Sửa vi phạm hai nút đỏ liền nhau sau khi chèn.
    private void insertFixup(RBNode<K> k, StepRecorder r) {
        // Tiếp tục sửa khi cha của nút hiện tại còn đỏ.
        while (getColor(k.getParent()) == NodeColor.RED) {
            // Xác định cha, ông và nút chú nằm phía đối diện cha.
            RBNode<K> p = rb(k.getParent());
            RBNode<K> g = rb(p.getParent());
            boolean parentIsRight = p == g.getRight();
            RBNode<K> u = rb(child(g, parentIsRight));
            // Cha ở bên phải ông, chú nằm bên trái.
            if (parentIsRight) {
                record(r, StepType.VISIT, "Cha P = " + p.getLabel() + " đỏ (vi phạm tính chất 4), P là con phải"
                        + " của G = " + g.getLabel() + " → chú U = " + nameOf(u), I_UNCLE, k, p);
            } else {
                // Cha ở bên trái ông, xử lý theo hướng đối xứng.
                record(r, StepType.VISIT, "Cha P = " + p.getLabel() + " đỏ (vi phạm tính chất 4), P là con trái"
                        + " của G = " + g.getLabel() + " → nhánh đối xứng, chú U = " + nameOf(u), I_MIRROR, k, p);
            }
            // Chú đỏ thì đổi màu và xét tiếp ở phía ông.
            if (u.isRed()) {
                k = fixRedUncle(p, g, u, r);
            } else {
                // Chú đen thì chọn phép xoay theo vị trí của ba nút.
                k = fixBlackUncle(k, parentIsRight, r);
            }
        }
        // Lấy gốc hiện tại để ghi lý do dừng.
        RBNode<K> root = rb(getRoot());
        // Nút đang xét đã tới gốc.
        if (k == root) {
            record(r, StepType.INFO, "x = " + k.getLabel() + " là gốc → dừng vòng lặp", I_LOOP, k);
        } else {
            // Nếu chưa tới gốc, vòng lặp dừng vì cha đã đen.
            record(r, StepType.INFO, "Cha của x = " + k.getLabel() + " màu đen → không vi phạm, dừng", I_LOOP, k);
        }
        // Tô gốc đen nếu việc sửa trước đó làm gốc đỏ.
        if (root.isRed()) {
            root.setColor(NodeColor.BLACK);
            record(r, StepType.RECOLOR, "Gốc " + root.getLabel() + " được tô đen (tính chất 2)", I_ROOT_BLACK, root);
        }
    }

    // Đổi màu cha, chú và ông khi cả cha lẫn chú đều đỏ.
    private RBNode<K> fixRedUncle(RBNode<K> p, RBNode<K> g, RBNode<K> u, StepRecorder r) {
        // Ghi trường hợp chú đỏ trước khi đổi màu.
        record(r, StepType.CASE, "Chú đỏ – đổi màu: P = " + p.getLabel() + " và U = " + u.getLabel()
                + " thành đen, G = " + g.getLabel() + " thành đỏ", I_UNCLE_RED, p, u);
        // Tô cha và chú đen, tô ông đỏ.
        u.setColor(NodeColor.BLACK);
        p.setColor(NodeColor.BLACK);
        g.setColor(NodeColor.RED);
        // Ghi sự đổi màu rồi chuyển vị trí đang xét lên ông.
        record(r, StepType.RECOLOR, "Đã đổi màu P, U, G", I_RECOLOR, g);
        record(r, StepType.MOVE_UP, "x = G = " + g.getLabel() + ", xét tiếp như nút mới chèn", I_K_UP, g);
        return g;
    }

    // Sửa trường hợp chú đen theo dạng LL, LR, RR hoặc RL.
    private RBNode<K> fixBlackUncle(RBNode<K> k, boolean parentIsRight, StepRecorder r) {
        // Xác định hướng thẳng hàng và hướng gấp khúc từ vị trí cha.
        RBNode<K> p = rb(k.getParent());
        String outerName = parentIsRight ? "RR" : "LL";
        String outerSide = parentIsRight ? "phải" : "trái";
        String innerSide = parentIsRight ? "trái" : "phải";
        // LR hoặc RL: xoay tại cha để chuyển thành LL hoặc RR.
        if (k == child(p, parentIsRight)) {
            String innerName = parentIsRight ? "RL" : "LR";
            record(r, StepType.CASE, innerName + ": chú đen, x = " + k.getLabel() + " là con " + innerSide
                    + " của P → x = P, xoay " + outerSide + " tại P để đưa về " + outerName, I_INNER, k, p);
            // Sau khi xoay, xác định lại cha của nút đang xét.
            k = p;
            rotate(k, !parentIsRight, r, I_INNER_ROTATE);
            p = rb(k.getParent());
        }
        // LL hoặc RR: xác định ông và ghi trường hợp thẳng hàng.
        RBNode<K> g = rb(p.getParent());
        record(r, StepType.CASE, outerName + ": chú đen, x = " + k.getLabel() + " là con " + outerSide
                + " của P → P = " + p.getLabel() + " thành đen, G = " + g.getLabel() + " thành đỏ, xoay "
                + innerSide + " tại G", I_OUTER, k, p);
        // Tô cha đen, ông đỏ rồi xoay tại ông để cân bằng.
        p.setColor(NodeColor.BLACK);
        g.setColor(NodeColor.RED);
        record(r, StepType.RECOLOR, "Đã đổi màu P và G", I_OUTER_COLOR, p, g);
        rotate(g, parentIsRight, r, I_OUTER_ROTATE);
        return k;
    }


    // Xoá khoá và sửa màu để duy trì các tính chất đỏ-đen.
    @Override
    public void delete(K key, StepRecorder r) throws KeyNotFoundException {
        // Tìm nút cần xoá và gắn các bước tìm với dòng giả mã BST.
        StepRecorder bstSteps = atLine(r, D_BST);
        BinaryNode<K> z = search(key, bstSteps);
        // Báo lỗi nếu khoá không có trong cây.
        if (z == null) {
            throw new KeyNotFoundException("Cây không có khoá " + key);
        }
        // Ban đầu chọn chính nút tìm thấy làm nút cần gỡ.
        RBNode<K> y = rb(z);
        // Với hai con, sao chép khoá kế cận sau rồi gỡ nút kế cận.
        if (y.hasLeft() && y.hasRight()) {
            y = rb(successor(key, bstSteps));
            record(r, StepType.REPLACE, key + " có 2 con → chép khoá " + y.getLabel() + " của kế cận sau vào"
                    + " nút này; nút thực sự bị xoá là nút " + y.getLabel() + " cũ", D_BST, z, y);
            z.setLabel(y.getLabel());
        }
        // Nhớ màu nút bị gỡ và lấy con thay thế, có thể là NIL.
        NodeColor c = y.getColor();
        RBNode<K> x = rb(y.hasLeft() ? y.getLeft() : y.getRight());
        removeNode(y, x, r);
        // Quy tắc 1: xoá nút đỏ thì kết thúc ngay.
        if (c == NodeColor.RED) {
            record(r, StepType.CASE, "Quy tắc 1: nút bị xoá màu đỏ → không vi phạm, không cần sửa", D_RULE1, x);
            record(r, StepType.DELETE, "Đã xoá khoá " + key, D_RULE1, x);
            return;
        }
        // Quy tắc 2: con thay thế màu đỏ sẽ được tô đen.
        if (x.isRed()) {
            record(r, StepType.CASE, "Quy tắc 2: nút bị xoá đen có một con đỏ " + x.getLabel()
                    + " → tô con đó thành đen", D_LOOP, x);
        } else if (!isEmpty()) {
            // Quy tắc 3: xoá lá đen tạo vị trí NIL đen kép.
            record(r, StepType.CASE, "Quy tắc 3: nút bị xoá đen, không có con → vị trí của nó (NIL, con của "
                    + nameOf(x.getParent()) + ") thành nút đen kép x", D_LOOP, x.getParent());
        }
        // Sửa màu tại vị trí thay thế rồi ghi bước kết thúc.
        deleteFixup(x, r);
        record(r, StepType.DELETE, "Đã xoá khoá " + key + ", cây thoả 5 tính chất", D_LAST, x);
    }

    // Gỡ nút có tối đa một con và cập nhật số nút.
    private void removeNode(RBNode<K> y, RBNode<K> x, StepRecorder r) {
        // BST-TH1: vị trí của lá được thay bằng NIL.
        if (y.isLeaf()) {
            record(r, StepType.CASE, "BST‑TH1: " + y + " không có con → chỗ của nó thành NIL", D_BST, y);
        } else {
            // BST-TH2: nối con duy nhất của nút bị gỡ vào cha.
            record(r, StepType.CASE, "BST‑TH2: " + y + " có một con " + x + " → gắn con vào cha của "
                    + y.getLabel(), D_BST, y, x);
        }
        // Thay nút, giảm bộ đếm và ghi trạng thái mới.
        BinaryNode<K> p = y.getParent();
        transplant(y, x);
        setSize(size() - 1);
        record(r, StepType.DELETE, "Đã gỡ nút " + y + " khỏi cây", D_BST, p, x);
    }

    // Đặt nút thay thế vào đúng vị trí của nút bị gỡ.
    private void transplant(BinaryNode<K> u, BinaryNode<K> v) {
        // Lấy cha để xác định liên kết cần thay.
        BinaryNode<K> p = u.getParent();
        // Nếu gỡ gốc thì dùng nút thay thế làm gốc.
        if (isNil(p)) {
            setRoot(v);
        } else if (u == p.getLeft()) {
            // Nút bị gỡ nằm bên trái nên cập nhật con trái của cha.
            p.setLeft(v);
        } else {
            // Nút bị gỡ nằm bên phải nên cập nhật con phải của cha.
            p.setRight(v);
        }
        // Giữ liên kết cha cho cả NIL để sửa đen kép.
        v.setParent(p);
    }

    // Khôi phục số nút đen trên các đường đi sau khi xoá.
    private void deleteFixup(RBNode<K> x, StepRecorder r) {
        // Sửa đen kép khi nút còn đen và chưa lên tới gốc.
        while (!isNil(x.getParent()) && x.isBlack()) {
            x = fixDoubleBlack(x, r);
        }
        // Khi gặp nút đỏ, tô đen để bù màu bị mất.
        if (x.isRed()) {
            x.setColor(NodeColor.BLACK);
            record(r, StepType.RECOLOR, "x = " + x.getLabel() + " đỏ → tô đen, xong", D_LAST, x);
        } else if (!isNil(x)) {
            // Nếu đã tới gốc thật màu đen thì kết thúc.
            record(r, StepType.INFO, "x = " + x.getLabel() + " là gốc → gốc giữ màu đen, xong", D_LAST, x);
        }
    }

    // Chọn trường hợp NDK-TH1 đến NDK-TH4 theo màu anh em và hai con.
    private RBNode<K> fixDoubleBlack(RBNode<K> x, StepRecorder r) {
        // Tìm cha, phía của nút đen kép và nút anh em đối diện.
        RBNode<K> p = rb(x.getParent());
        boolean xIsLeft = x == p.getLeft();
        RBNode<K> s = rb(child(p, !xIsLeft));
        String sym = xIsLeft ? "" : " (đối xứng)";
        // Ghi vị trí nút đen kép cùng nút anh em để theo dõi.
        record(r, StepType.VISIT, "Nút đen kép x = " + nameOf(x) + " là con " + (xIsLeft ? "trái" : "phải")
                + " của " + p.getLabel() + "; anh em S = " + nameOf(s), xIsLeft ? D_X_LEFT : D_MIRROR, p, s);
        // NDK-TH1: anh em đỏ, đổi màu và xoay để có anh em đen.
        if (s.isRed()) {
            s = deleteCase1(p, s, xIsLeft, sym, r);
        }
        // NDK-TH2: hai con của anh em đều đen, chuyển việc sửa lên cha.
        if (rb(s.getLeft()).isBlack() && rb(s.getRight()).isBlack()) {
            return deleteCase2(p, s, sym, r);
        }
        // NDK-TH3: con xa đen, xoay tại anh em để đưa con đỏ ra xa.
        if (rb(child(s, !xIsLeft)).isBlack()) {
            s = deleteCase3(p, s, xIsLeft, sym, r);
        }
        // NDK-TH4: con xa đỏ, xử lý dứt điểm rồi trả về gốc.
        deleteCase4(p, s, xIsLeft, sym, r);
        return rb(getRoot());
    }

    // NDK-TH1: đổi màu anh em đỏ và xoay tại cha.
    private RBNode<K> deleteCase1(RBNode<K> p, RBNode<K> s, boolean xIsLeft, String sym, StepRecorder r) {
        // Ghi trạng thái cha và anh em trước khi đổi màu.
        record(r, StepType.CASE, "NDK‑TH1" + sym + ": S = " + s.getLabel() + " đỏ → S thành đen, cha "
                + p.getLabel() + " thành đỏ, xoay " + side(xIsLeft) + " tại cha", D_C1, p, s);
        // Tô anh em đen và cha đỏ.
        s.setColor(NodeColor.BLACK);
        p.setColor(NodeColor.RED);
        record(r, StepType.RECOLOR, "Đã đổi màu S và cha", D_C1_COLOR, p, s);
        // Xoay tại cha rồi lấy anh em mới để xét tiếp.
        rotate(p, xIsLeft, r, D_C1_ROTATE);
        RBNode<K> newS = rb(child(p, !xIsLeft));
        record(r, StepType.VISIT, "S mới = " + nameOf(newS) + " (đen) → xét tiếp TH2/TH3/TH4", D_C1_NEW_S, newS);
        return newS;
    }

    // NDK-TH2: tô đỏ anh em có hai con đen và xét tiếp ở cha.
    private RBNode<K> deleteCase2(RBNode<K> p, RBNode<K> s, String sym, StepRecorder r) {
        // Chọn lời giải thích theo màu của cha trước khi chuyển lên.
        String next = p.isRed() ? "cha " + p.getLabel() + " đỏ → sẽ tô cha thành đen, xong"
                : "cha " + p.getLabel() + " đen → cha thành nút đen kép, xử lý tiếp";
        record(r, StepType.CASE, "NDK‑TH2" + sym + ": S = " + s.getLabel() + " đen, 2 con của S đều đen → S"
                + " thành đỏ; " + next, D_C2, p, s);
        // Tô anh em đỏ và ghi bước chuyển vị trí đang xét lên cha.
        s.setColor(NodeColor.RED);
        record(r, StepType.RECOLOR, "S = " + s.getLabel() + " thành đỏ", D_C2_COLOR, s);
        record(r, StepType.MOVE_UP, "x = cha = " + p.getLabel(), D_C2_UP, p);
        return p;
    }

    // NDK-TH3: con gần đỏ, con xa đen, xoay để chuyển sang NDK-TH4.
    private RBNode<K> deleteCase3(RBNode<K> p, RBNode<K> s, boolean xIsLeft, String sym, StepRecorder r) {
        // Lấy con gần phía nút đen kép và ghi trạng thái ban đầu.
        RBNode<K> near = rb(child(s, xIsLeft));
        record(r, StepType.CASE, "NDK‑TH3" + sym + ": S = " + s.getLabel() + " đen, con " + side(xIsLeft)
                + " của S (" + near.getLabel() + ") đỏ, con " + side(!xIsLeft) + " đen → đổi màu S và "
                + near.getLabel() + ", xoay " + side(!xIsLeft) + " tại S → chuyển thành TH4", D_C3, s, near);
        // Tô con gần đen, tô anh em đỏ trước khi xoay.
        near.setColor(NodeColor.BLACK);
        s.setColor(NodeColor.RED);
        record(r, StepType.RECOLOR, "Đã đổi màu S và con " + side(xIsLeft) + " của S", D_C3_COLOR, s, near);
        // Xoay tại anh em rồi xác định anh em mới cho NDK-TH4.
        rotate(s, !xIsLeft, r, D_C3_ROTATE);
        RBNode<K> newS = rb(child(p, !xIsLeft));
        record(r, StepType.VISIT, "S mới = " + newS.getLabel(), D_C3_NEW_S, newS);
        return newS;
    }

    // NDK-TH4: dùng con xa đỏ để khôi phục cân bằng đen.
    private void deleteCase4(RBNode<K> p, RBNode<K> s, boolean xIsLeft, String sym, StepRecorder r) {
        // Xác định con xa và ghi trường hợp trước khi đổi màu.
        RBNode<K> far = rb(child(s, !xIsLeft));
        record(r, StepType.CASE, "NDK‑TH4" + sym + ": S = " + s.getLabel() + " đen, con " + side(!xIsLeft)
                + " của S (" + far.getLabel() + ") đỏ → S lấy màu của cha, cha và " + far.getLabel()
                + " thành đen, xoay " + side(xIsLeft) + " tại cha", D_C4, s, far);
        // Cho anh em nhận màu cha, tô đen cha và con xa.
        s.setColor(p.getColor());
        p.setColor(NodeColor.BLACK);
        far.setColor(NodeColor.BLACK);
        record(r, StepType.RECOLOR, "Đã đổi màu S, cha và con " + side(!xIsLeft) + " của S", D_C4_COLOR, s, far);
        // Xoay tại cha để kết thúc việc sửa đen kép.
        rotate(p, xIsLeft, r, D_C4_ROTATE);
        record(r, StepType.INFO, "x = gốc → thoát vòng lặp", D_C4_END, getRoot());
    }


    // Chọn phép xoay trái hoặc phải theo hướng được yêu cầu.
    private void rotate(RBNode<K> x, boolean left, StepRecorder r, int line) {
        // Cờ hướng bật thì xoay trái.
        if (left) {
            rotateLeft(x, r, line);
        } else {
            // Cờ hướng tắt thì xoay phải.
            rotateRight(x, r, line);
        }
    }

    // Xoay trái quanh nút x và ghi trạng thái trước, sau khi xoay.
    private void rotateLeft(RBNode<K> x, StepRecorder r, int line) {
        // Chọn con phải làm nút thay x.
        BinaryNode<K> y = x.getRight();
        record(r, StepType.ROTATE_LEFT, "Trước khi xoay trái tại " + x.getLabel() + ": " + y.getLabel()
                + " sẽ lên thay chỗ " + x.getLabel(), line, x, y);
        // Lưu cha cũ và chuyển cây con trái của y sang phải của x.
        BinaryNode<K> p = x.getParent();
        x.setRight(y.getLeft());
        // Nếu x là gốc thì đặt y làm gốc.
        if (isNil(p)) {
            setRoot(y);
        } else if (x == p.getLeft()) {
            // Nếu x là con trái thì nối y vào bên trái của cha.
            p.setLeft(y);
        } else {
            // Nếu x là con phải thì nối y vào bên phải của cha.
            p.setRight(y);
        }
        // Gắn x làm con trái của y rồi ghi trạng thái sau xoay.
        y.setLeft(x);
        record(r, StepType.ROTATE_LEFT, "Sau khi xoay trái tại " + x.getLabel() + ": " + x.getLabel()
                + " thành con trái của " + y.getLabel(), line, x, y);
    }

    // Xoay phải quanh nút x và ghi trạng thái trước, sau khi xoay.
    private void rotateRight(RBNode<K> x, StepRecorder r, int line) {
        // Chọn con trái làm nút thay x.
        BinaryNode<K> y = x.getLeft();
        record(r, StepType.ROTATE_RIGHT, "Trước khi xoay phải tại " + x.getLabel() + ": " + y.getLabel()
                + " sẽ lên thay chỗ " + x.getLabel(), line, x, y);
        // Lưu cha cũ và chuyển cây con phải của y sang trái của x.
        BinaryNode<K> p = x.getParent();
        x.setLeft(y.getRight());
        // Nếu x là gốc thì đặt y làm gốc.
        if (isNil(p)) {
            setRoot(y);
        } else if (x == p.getRight()) {
            // Nếu x là con phải thì nối y vào bên phải của cha.
            p.setRight(y);
        } else {
            // Nếu x là con trái thì nối y vào bên trái của cha.
            p.setLeft(y);
        }
        // Gắn x làm con phải của y rồi ghi trạng thái sau xoay.
        y.setRight(x);
        record(r, StepType.ROTATE_RIGHT, "Sau khi xoay phải tại " + x.getLabel() + ": " + x.getLabel()
                + " thành con phải của " + y.getLabel(), line, x, y);
    }


    // Chuyển kiểu nút nhị phân sang nút đỏ-đen.
    private RBNode<K> rb(BinaryNode<K> node) {
        // Dùng kiểu RBNode để đọc hoặc cập nhật màu.
        return (RBNode<K>) node;
    }

    // Lấy con ở phía được chọn.
    private BinaryNode<K> child(BinaryNode<K> node, boolean left) {
        // Cờ hướng bật thì lấy con trái.
        if (left) {
            return node.getLeft();
        }
        // Cờ hướng tắt thì lấy con phải.
        return node.getRight();
    }

    // Đổi cờ hướng thành chữ để hiển thị.
    private static String side(boolean left) {
        // Với hướng trái, trả về chữ trái.
        if (left) {
            return "trái";
        }
        // Với hướng còn lại, trả về chữ phải.
        return "phải";
    }

    // Lấy tên nút để hiển thị trong bước thuật toán.
    private String nameOf(BinaryNode<K> node) {
        // Hiển thị NIL cho vị trí trống.
        if (isNil(node)) {
            return "NIL";
        }
        // Chuyển nhãn của nút thật thành chuỗi.
        return String.valueOf(node.getLabel());
    }

    // Tạo bộ ghi giữ nội dung bước nhưng thay số dòng giả mã.
    private StepRecorder atLine(final StepRecorder r, final int line) {
        // Trả nguyên bộ ghi rỗng khi không cần lưu bước.
        if (r == NoOpStepRecorder.INSTANCE) {
            return r;
        }
        // Tạo bộ ghi trung gian chuyển các bước về cùng dòng giả mã.
        return new StepRecorder() {
            // Chép bước với số dòng giả mã được chỉ định.
            @Override
            public void record(Step step) {
                // Giữ loại bước, mô tả, các nút tô sáng, ảnh cây và kết quả.
                r.record(new Step(step.getType(), step.getMessage(), line, step.getHighlightIds(),
                        step.getSnapshot(), step.getOutput()));
            }
        };
    }
}
