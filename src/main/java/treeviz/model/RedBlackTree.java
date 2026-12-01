package treeviz.model;


import treeviz.exception.DuplicateKeyException;
import treeviz.exception.InvalidTreeStructureException;
import treeviz.exception.KeyNotFoundException;
import treeviz.trace.NoOpStepRecorder;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.Step;
import treeviz.trace.StepRecorder;
import treeviz.trace.StepType;

/**
 * Cây tìm kiếm đỏ-đen tự cân bằng sau khi thêm hoặc xoá khoá.
 * Kỹ thuật OOP minh hoạ: kế thừa BinarySearchTree và ghi đè thao tác thêm, xoá.
 */
public class RedBlackTree<K extends Comparable<K>> extends BinarySearchTree<K> {

    /** Khoá giả mã chèn/xoá của cây đỏ‑đen (tìm kiếm dùng chung giả mã của BST). */
    public static final String PSEUDO_RB_INSERT = "RB_INSERT";
    public static final String PSEUDO_RB_DELETE = "RB_DELETE";

    // Số dòng giả mã "RB-INSERT" (dòng 1: "RB-INSERT(T, k)"). Nhánh else (dòng 19) là nhánh đối xứng:
    // các bước của nó ghi ở dòng tương ứng của nhánh then (5–18).
    private static final int I_BST = 2;
    private static final int I_LOOP = 3;
    private static final int I_UNCLE = 5;
    private static final int I_UNCLE_RED = 6;
    private static final int I_RECOLOR = 9;
    private static final int I_K_UP = 10;
    private static final int I_INNER = 12;
    private static final int I_INNER_ROTATE = 14;
    private static final int I_OUTER = 15;
    private static final int I_OUTER_COLOR = 17;
    private static final int I_OUTER_ROTATE = 18;
    private static final int I_MIRROR = 19;
    private static final int I_ROOT_BLACK = 20;
    // Số dòng giả mã "RB-DELETE" (dòng 1: "RB-DELETE(T, k)"). Nhánh else (dòng 26) là nhánh đối xứng.
    private static final int D_BST = 2;
    private static final int D_RULE1 = 3;
    private static final int D_LOOP = 4;
    private static final int D_X_LEFT = 5;
    private static final int D_C1 = 7;
    private static final int D_C1_COLOR = 9;
    private static final int D_C1_ROTATE = 10;
    private static final int D_C1_NEW_S = 11;
    private static final int D_C2 = 12;
    private static final int D_C2_COLOR = 13;
    private static final int D_C2_UP = 14;
    private static final int D_C3 = 16;
    private static final int D_C3_COLOR = 18;
    private static final int D_C3_ROTATE = 19;
    private static final int D_C3_NEW_S = 20;
    private static final int D_C4 = 21;
    private static final int D_C4_COLOR = 23;
    private static final int D_C4_ROTATE = 24;
    private static final int D_C4_END = 25;
    private static final int D_MIRROR = 26;
    private static final int D_LAST = 27;

    /** Nút lính canh NIL của cây này (luôn đen). */
    private final RBNode<K> nil = RBNode.createNil();

    /** Tạo cây đỏ‑đen rỗng, so sánh khoá bằng {@code compareTo}. */
    public RedBlackTree() {
        super();
    }

    // ===================== Ghi đè các "điểm móc" của lớp cha =====================

    /** Ô rỗng: {@code null} (cây rỗng) hoặc nút lính canh NIL. */
    @Override
    protected boolean isNil(BinaryNode<K> node) {
        return node == null || node == nil;
    }

    /** Factory method: nút mới là {@link RBNode} màu đỏ, hai con trỏ tới NIL. */
    @Override
    protected BinaryNode<K> createNode(K key) {
        RBNode<K> node = new RBNode<K>(key);
        node.setLeft(nil);
        node.setRight(nil);
        return node;
    }

    /** Đổi gốc; cha của gốc là NIL (như giả mã). Gốc là NIL nghĩa là cây rỗng → lưu {@code null}. */
    @Override
    protected void setRoot(BinaryNode<K> newRoot) {
        if (isNil(newRoot)) {
            super.setRoot(null);
            return;
        }
        super.setRoot(newRoot);
        newRoot.setParent(nil);
    }

    /** Ảnh chụp nút có thêm tên màu ("RED"/"BLACK"); dùng lại ảnh chụp của lớp cha. */
    @Override
    protected NodeSnapshot snapshotOf(BinaryNode<K> node) {
        NodeSnapshot plain = super.snapshotOf(node);
        return new NodeSnapshot(plain.getId(), plain.getLabel(), getColor(node).name(),
                plain.getParentId(), plain.getChildIds(), false);
    }

    /**
     * Màu của một nút (ô rỗng/NIL là đen).
     *
     * @param node nút của cây này hoặc ô rỗng
     * @return màu của nút
     */
    public NodeColor getColor(BinaryNode<K> node) {
        if (isNil(node)) {
            return NodeColor.BLACK;
        }
        return rb(node).getColor();
    }

    // ===================== Dựng tay cây có sẵn màu (tuỳ chọn) ========================

    /**
     * Bỏ cây cũ, tạo gốc với màu cho trước (chồng phương thức với {@link #createRoot(Object)}).
     * Dùng để dựng tay một cây có sẵn màu (ví dụ để thử bộ kiểm tra tính chất); nên kiểm tra lại bằng bộ kiểm tra tính chất sau khi nạp.
     *
     * @param key   khoá của gốc
     * @param color màu của gốc
     * @return nút gốc
     */
    public BinaryNode<K> createRoot(K key, NodeColor color) {
        BinaryNode<K> node = createRoot(key);
        rb(node).setColor(color);
        return node;
    }

    /**
     * Thêm con trái có màu cho trước.
     *
     * @throws InvalidTreeStructureException nếu {@code parent} đã có con trái
     */
    public BinaryNode<K> addLeft(BinaryNode<K> parent, K key, NodeColor color)
            throws InvalidTreeStructureException {
        BinaryNode<K> node = addLeft(parent, key);
        rb(node).setColor(color);
        return node;
    }

    /**
     * Thêm con phải có màu cho trước.
     *
     * @throws InvalidTreeStructureException nếu {@code parent} đã có con phải
     */
    public BinaryNode<K> addRight(BinaryNode<K> parent, K key, NodeColor color)
            throws InvalidTreeStructureException {
        BinaryNode<K> node = addRight(parent, key);
        rb(node).setColor(color);
        return node;
    }

    // ===================== Chèn =====================

    /**
     * Chèn theo giả mã {@code RB-INSERT}: chèn như BST (nút mới đỏ) rồi sửa cây.
     *
     * @param key khoá mới
     * @param r   bộ ghi bước
     * @return nút chứa khoá mới
     * @throws DuplicateKeyException nếu khoá đã có (cây không đổi)
     */
    @Override
    public BinaryNode<K> insert(K key, StepRecorder r) throws DuplicateKeyException {
        RBNode<K> k = rb(super.insert(key, atLine(r, I_BST)));
        record(r, StepType.INFO, "Nút mới " + key + " màu đỏ → kiểm tra cha của nó", I_BST, k);
        insertFixup(k, r);
        record(r, StepType.INSERT, "Đã chèn " + key + ", cây thoả 5 tính chất", I_ROOT_BLACK, k);
        return k;
    }

    /** Vòng lặp sửa cây sau khi chèn: còn "cha đỏ" thì còn vi phạm tính chất 4. */
    private void insertFixup(RBNode<K> k, StepRecorder r) {
        while (getColor(k.getParent()) == NodeColor.RED) {
            RBNode<K> p = rb(k.getParent());
            RBNode<K> g = rb(p.getParent());
            boolean parentIsRight = p == g.getRight();
            RBNode<K> u = rb(child(g, parentIsRight));
            if (parentIsRight) {
                record(r, StepType.VISIT, "Cha P = " + p.getLabel() + " đỏ (vi phạm tính chất 4), P là con phải"
                        + " của G = " + g.getLabel() + " → chú U = " + nameOf(u), I_UNCLE, k, p);
            } else {
                record(r, StepType.VISIT, "Cha P = " + p.getLabel() + " đỏ (vi phạm tính chất 4), P là con trái"
                        + " của G = " + g.getLabel() + " → nhánh đối xứng, chú U = " + nameOf(u), I_MIRROR, k, p);
            }
            if (u.isRed()) {
                k = fixRedUncle(p, g, u, r);
            } else {
                // Phải nhận lại k: Java truyền THAM TRỊ (bản sao tham chiếu), gán k = P bên trong
                // fixBlackUncle không đổi được biến k ở đây.
                k = fixBlackUncle(k, parentIsRight, r);
            }
        }
        RBNode<K> root = rb(getRoot());
        if (k == root) {
            record(r, StepType.INFO, "x = " + k.getLabel() + " là gốc → dừng vòng lặp", I_LOOP, k);
        } else {
            record(r, StepType.INFO, "Cha của x = " + k.getLabel() + " màu đen → không vi phạm, dừng", I_LOOP, k);
        }
        if (root.isRed()) {
            root.setColor(NodeColor.BLACK);
            record(r, StepType.RECOLOR, "Gốc " + root.getLabel() + " được tô đen (tính chất 2)", I_ROOT_BLACK, root);
        }
    }

    /** Trường hợp chú đỏ: P, U thành đen, G thành đỏ, xét tiếp G. */
    private RBNode<K> fixRedUncle(RBNode<K> p, RBNode<K> g, RBNode<K> u, StepRecorder r) {
        record(r, StepType.CASE, "Chú đỏ – đổi màu: P = " + p.getLabel() + " và U = " + u.getLabel()
                + " thành đen, G = " + g.getLabel() + " thành đỏ", I_UNCLE_RED, p, u);
        u.setColor(NodeColor.BLACK);
        p.setColor(NodeColor.BLACK);
        g.setColor(NodeColor.RED);
        record(r, StepType.RECOLOR, "Đã đổi màu P, U, G", I_RECOLOR, g);
        record(r, StepType.MOVE_UP, "x = G = " + g.getLabel() + ", xét tiếp như nút mới chèn", I_K_UP, g);
        return g;
    }

    /**
     * Trường hợp chú đen: LR/RL xoay tại P để đưa về LL/RR; LL/RR đổi màu P, G rồi xoay tại G.
     *
     * @param parentIsRight {@code true} nếu P là con phải của G (RR, RL), {@code false} nếu đối xứng (LL, LR)
     * @return x sau khi xử lý (ở LR/RL, x đã chuyển thành P cũ như dòng "k = k.parent")
     */
    private RBNode<K> fixBlackUncle(RBNode<K> k, boolean parentIsRight, StepRecorder r) {
        RBNode<K> p = rb(k.getParent());
        String outerName = parentIsRight ? "RR" : "LL";
        String outerSide = parentIsRight ? "phải" : "trái";
        String innerSide = parentIsRight ? "trái" : "phải";
        if (k == child(p, parentIsRight)) {
            String innerName = parentIsRight ? "RL" : "LR";
            record(r, StepType.CASE, innerName + ": chú đen, x = " + k.getLabel() + " là con " + innerSide
                    + " của P → x = P, xoay " + outerSide + " tại P để đưa về " + outerName, I_INNER, k, p);
            k = p;
            rotate(k, !parentIsRight, r, I_INNER_ROTATE);
            p = rb(k.getParent());
        }
        RBNode<K> g = rb(p.getParent());
        record(r, StepType.CASE, outerName + ": chú đen, x = " + k.getLabel() + " là con " + outerSide
                + " của P → P = " + p.getLabel() + " thành đen, G = " + g.getLabel() + " thành đỏ, xoay "
                + innerSide + " tại G", I_OUTER, k, p);
        p.setColor(NodeColor.BLACK);
        g.setColor(NodeColor.RED);
        record(r, StepType.RECOLOR, "Đã đổi màu P và G", I_OUTER_COLOR, p, g);
        rotate(g, parentIsRight, r, I_OUTER_ROTATE);
        return k;
    }

    // ===================== Xoá =====================

    /**
     * Xoá theo giả mã {@code RB-DELETE}: xoá như BST (nút 2 con thì chép khoá kế cận sau và xoá
     * kế cận sau), rồi khôi phục theo quy tắc 1/2/3 và các trường hợp nút đen kép.
     *
     * @param key khoá cần xoá
     * @param r   bộ ghi bước
     * @throws KeyNotFoundException nếu khoá không có (cây không đổi)
     */
    @Override
    public void delete(K key, StepRecorder r) throws KeyNotFoundException {
        StepRecorder bstSteps = atLine(r, D_BST);
        BinaryNode<K> z = search(key, bstSteps);
        if (z == null) {
            throw new KeyNotFoundException("Cây không có khoá " + key);
        }
        RBNode<K> y = rb(z);
        if (y.hasLeft() && y.hasRight()) {
            y = rb(successor(key, bstSteps));
            record(r, StepType.REPLACE, key + " có 2 con → chép khoá " + y.getLabel() + " của kế cận sau vào"
                    + " nút này; nút thực sự bị xoá là nút " + y.getLabel() + " cũ", D_BST, z, y);
            z.setLabel(y.getLabel());
        }
        NodeColor c = y.getColor();
        RBNode<K> x = rb(y.hasLeft() ? y.getLeft() : y.getRight());
        removeNode(y, x, r);
        if (c == NodeColor.RED) {
            record(r, StepType.CASE, "Quy tắc 1: nút bị xoá màu đỏ → không vi phạm, không cần sửa", D_RULE1, x);
            record(r, StepType.DELETE, "Đã xoá khoá " + key, D_RULE1, x);
            return;
        }
        if (x.isRed()) {
            record(r, StepType.CASE, "Quy tắc 2: nút bị xoá đen có một con đỏ " + x.getLabel()
                    + " → tô con đó thành đen", D_LOOP, x);
        } else if (!isEmpty()) {
            record(r, StepType.CASE, "Quy tắc 3: nút bị xoá đen, không có con → vị trí của nó (NIL, con của "
                    + nameOf(x.getParent()) + ") thành nút đen kép x", D_LOOP, x.getParent());
        }
        deleteFixup(x, r);
        record(r, StepType.DELETE, "Đã xoá khoá " + key + ", cây thoả 5 tính chất", D_LAST, x);
    }

    /** Gỡ nút {@code y} (có không quá 1 con) và gắn {@code x} (con duy nhất hoặc NIL) vào chỗ của nó. */
    private void removeNode(RBNode<K> y, RBNode<K> x, StepRecorder r) {
        if (y.isLeaf()) {
            record(r, StepType.CASE, "BST‑TH1: " + y + " không có con → chỗ của nó thành NIL", D_BST, y);
        } else {
            record(r, StepType.CASE, "BST‑TH2: " + y + " có một con " + x + " → gắn con vào cha của "
                    + y.getLabel(), D_BST, y, x);
        }
        BinaryNode<K> p = y.getParent();
        transplant(y, x);
        setSize(size() - 1);
        record(r, StepType.DELETE, "Đã gỡ nút " + y + " khỏi cây", D_BST, p, x);
    }

    /**
     * Đặt {@code v} vào chỗ của {@code u} trong cây. Cha của {@code v} luôn được gán, kể cả khi
     * {@code v} là NIL – để bước sửa cây đọc được {@code x.parent}.
     */
    private void transplant(BinaryNode<K> u, BinaryNode<K> v) {
        BinaryNode<K> p = u.getParent();
        if (isNil(p)) {
            setRoot(v);
        } else if (u == p.getLeft()) {
            p.setLeft(v);
        } else {
            p.setRight(v);
        }
        v.setParent(p);
    }

    /** Vòng lặp xử lý nút đen kép, rồi tô x đen (quy tắc 2 và "cha đỏ" của TH2 cũng xong ở đây). */
    private void deleteFixup(RBNode<K> x, StepRecorder r) {
        // "x != T.root": gốc là nút duy nhất có cha là NIL (cả khi cây vừa thành rỗng và x là NIL).
        while (!isNil(x.getParent()) && x.isBlack()) {
            x = fixDoubleBlack(x, r);
        }
        if (x.isRed()) {
            x.setColor(NodeColor.BLACK);
            record(r, StepType.RECOLOR, "x = " + x.getLabel() + " đỏ → tô đen, xong", D_LAST, x);
        } else if (!isNil(x)) {
            record(r, StepType.INFO, "x = " + x.getLabel() + " là gốc → gốc giữ màu đen, xong", D_LAST, x);
        }
    }

    /**
     * Một vòng lặp xử lý nút đen kép {@code x}. Trả về x mới (cha của x ở TH2, gốc sau TH4).
     */
    private RBNode<K> fixDoubleBlack(RBNode<K> x, StepRecorder r) {
        RBNode<K> p = rb(x.getParent());
        boolean xIsLeft = x == p.getLeft();
        RBNode<K> s = rb(child(p, !xIsLeft));
        String sym = xIsLeft ? "" : " (đối xứng)";
        record(r, StepType.VISIT, "Nút đen kép x = " + nameOf(x) + " là con " + (xIsLeft ? "trái" : "phải")
                + " của " + p.getLabel() + "; anh em S = " + nameOf(s), xIsLeft ? D_X_LEFT : D_MIRROR, p, s);
        if (s.isRed()) {
            s = deleteCase1(p, s, xIsLeft, sym, r);
        }
        if (rb(s.getLeft()).isBlack() && rb(s.getRight()).isBlack()) {
            return deleteCase2(p, s, sym, r);
        }
        if (rb(child(s, !xIsLeft)).isBlack()) {
            s = deleteCase3(p, s, xIsLeft, sym, r);
        }
        deleteCase4(p, s, xIsLeft, sym, r);
        return rb(getRoot());
    }

    /** NDK‑TH1: S đỏ → đổi màu S và cha, xoay tại cha; trả về S mới (đen). */
    private RBNode<K> deleteCase1(RBNode<K> p, RBNode<K> s, boolean xIsLeft, String sym, StepRecorder r) {
        record(r, StepType.CASE, "NDK‑TH1" + sym + ": S = " + s.getLabel() + " đỏ → S thành đen, cha "
                + p.getLabel() + " thành đỏ, xoay " + side(xIsLeft) + " tại cha", D_C1, p, s);
        s.setColor(NodeColor.BLACK);
        p.setColor(NodeColor.RED);
        record(r, StepType.RECOLOR, "Đã đổi màu S và cha", D_C1_COLOR, p, s);
        rotate(p, xIsLeft, r, D_C1_ROTATE);
        RBNode<K> newS = rb(child(p, !xIsLeft));
        record(r, StepType.VISIT, "S mới = " + nameOf(newS) + " (đen) → xét tiếp TH2/TH3/TH4", D_C1_NEW_S, newS);
        return newS;
    }

    /** NDK‑TH2: S đen, 2 con của S đen → S thành đỏ, cha thành x mới. */
    private RBNode<K> deleteCase2(RBNode<K> p, RBNode<K> s, String sym, StepRecorder r) {
        String next = p.isRed() ? "cha " + p.getLabel() + " đỏ → sẽ tô cha thành đen, xong"
                : "cha " + p.getLabel() + " đen → cha thành nút đen kép, xử lý tiếp";
        record(r, StepType.CASE, "NDK‑TH2" + sym + ": S = " + s.getLabel() + " đen, 2 con của S đều đen → S"
                + " thành đỏ; " + next, D_C2, p, s);
        s.setColor(NodeColor.RED);
        record(r, StepType.RECOLOR, "S = " + s.getLabel() + " thành đỏ", D_C2_COLOR, s);
        record(r, StepType.MOVE_UP, "x = cha = " + p.getLabel(), D_C2_UP, p);
        return p;
    }

    /** NDK‑TH3: S đen, con gần đỏ, con xa đen → đổi màu, xoay tại S; trả về S mới (đưa về TH4). */
    private RBNode<K> deleteCase3(RBNode<K> p, RBNode<K> s, boolean xIsLeft, String sym, StepRecorder r) {
        RBNode<K> near = rb(child(s, xIsLeft));
        record(r, StepType.CASE, "NDK‑TH3" + sym + ": S = " + s.getLabel() + " đen, con " + side(xIsLeft)
                + " của S (" + near.getLabel() + ") đỏ, con " + side(!xIsLeft) + " đen → đổi màu S và "
                + near.getLabel() + ", xoay " + side(!xIsLeft) + " tại S → chuyển thành TH4", D_C3, s, near);
        near.setColor(NodeColor.BLACK);
        s.setColor(NodeColor.RED);
        record(r, StepType.RECOLOR, "Đã đổi màu S và con " + side(xIsLeft) + " của S", D_C3_COLOR, s, near);
        rotate(s, !xIsLeft, r, D_C3_ROTATE);
        RBNode<K> newS = rb(child(p, !xIsLeft));
        record(r, StepType.VISIT, "S mới = " + newS.getLabel(), D_C3_NEW_S, newS);
        return newS;
    }

    /** NDK‑TH4: S đen, con xa đỏ → S lấy màu cha, cha và con xa thành đen, xoay tại cha. Xong. */
    private void deleteCase4(RBNode<K> p, RBNode<K> s, boolean xIsLeft, String sym, StepRecorder r) {
        RBNode<K> far = rb(child(s, !xIsLeft));
        record(r, StepType.CASE, "NDK‑TH4" + sym + ": S = " + s.getLabel() + " đen, con " + side(!xIsLeft)
                + " của S (" + far.getLabel() + ") đỏ → S lấy màu của cha, cha và " + far.getLabel()
                + " thành đen, xoay " + side(xIsLeft) + " tại cha", D_C4, s, far);
        s.setColor(p.getColor());
        p.setColor(NodeColor.BLACK);
        far.setColor(NodeColor.BLACK);
        record(r, StepType.RECOLOR, "Đã đổi màu S, cha và con " + side(!xIsLeft) + " của S", D_C4_COLOR, s, far);
        rotate(p, xIsLeft, r, D_C4_ROTATE);
        record(r, StepType.INFO, "x = gốc → thoát vòng lặp", D_C4_END, getRoot());
    }

    // ===================== Xoay =====================

    /** Xoay trái nếu {@code left}, ngược lại xoay phải. */
    private void rotate(RBNode<K> x, boolean left, StepRecorder r, int line) {
        if (left) {
            rotateLeft(x, r, line);
        } else {
            rotateRight(x, r, line);
        }
    }

    /** Xoay trái tại {@code x}: con phải y của x lên thay x, x thành con trái của y. */
    private void rotateLeft(RBNode<K> x, StepRecorder r, int line) {
        BinaryNode<K> y = x.getRight();
        record(r, StepType.ROTATE_LEFT, "Trước khi xoay trái tại " + x.getLabel() + ": " + y.getLabel()
                + " sẽ lên thay chỗ " + x.getLabel(), line, x, y);
        BinaryNode<K> p = x.getParent();
        x.setRight(y.getLeft());
        if (isNil(p)) {
            setRoot(y);
        } else if (x == p.getLeft()) {
            p.setLeft(y);
        } else {
            p.setRight(y);
        }
        y.setLeft(x);
        record(r, StepType.ROTATE_LEFT, "Sau khi xoay trái tại " + x.getLabel() + ": " + x.getLabel()
                + " thành con trái của " + y.getLabel(), line, x, y);
    }

    /** Xoay phải tại {@code x}: con trái y của x lên thay x, x thành con phải của y. */
    private void rotateRight(RBNode<K> x, StepRecorder r, int line) {
        BinaryNode<K> y = x.getLeft();
        record(r, StepType.ROTATE_RIGHT, "Trước khi xoay phải tại " + x.getLabel() + ": " + y.getLabel()
                + " sẽ lên thay chỗ " + x.getLabel(), line, x, y);
        BinaryNode<K> p = x.getParent();
        x.setLeft(y.getRight());
        if (isNil(p)) {
            setRoot(y);
        } else if (x == p.getRight()) {
            p.setRight(y);
        } else {
            p.setLeft(y);
        }
        y.setRight(x);
        record(r, StepType.ROTATE_RIGHT, "Sau khi xoay phải tại " + x.getLabel() + ": " + x.getLabel()
                + " thành con phải của " + y.getLabel(), line, x, y);
    }

    // ===================== Phụ trợ =====================

    /** Ép kiểu xuống: mọi nút của cây này đều là {@link RBNode} (do {@link #createNode} tạo ra). */
    private RBNode<K> rb(BinaryNode<K> node) {
        return (RBNode<K>) node;
    }

    /** @return con trái nếu {@code left}, ngược lại con phải */
    private BinaryNode<K> child(BinaryNode<K> node, boolean left) {
        if (left) {
            return node.getLeft();
        }
        return node.getRight();
    }

    private static String side(boolean left) {
        if (left) {
            return "trái";
        }
        return "phải";
    }

    /** Tên để ghi vào thông điệp: khoá, hoặc "NIL". */
    private String nameOf(BinaryNode<K> node) {
        if (isNil(node)) {
            return "NIL";
        }
        return String.valueOf(node.getLabel());
    }

    /**
     * Bộ ghi bước "đặt lại số dòng": các bước do phần BST (lớp cha) ghi có số dòng theo giả mã BST;
     * khi chạy trong giả mã đỏ‑đen thì cả phần đó ứng với một dòng (ví dụ dòng "BST-INSERT(T, k)").
     * Viết bằng <b>lớp vô danh</b> thực thi {@link StepRecorder}, bọc bộ ghi gốc {@code r}.
     */
    private StepRecorder atLine(final StepRecorder r, final int line) {
        if (r == NoOpStepRecorder.INSTANCE) {
            return r;
        }
        return new StepRecorder() {
            @Override
            public void record(Step step) {
                r.record(new Step(step.getType(), step.getMessage(), line, step.getHighlightIds(),
                        step.getSnapshot(), step.getOutput()));
            }
        };
    }
}
