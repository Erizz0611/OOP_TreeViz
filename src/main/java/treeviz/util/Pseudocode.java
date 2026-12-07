package treeviz.util;

import java.util.HashMap;
import java.util.Map;

// Kho giả mã các thuật toán cây, tra cứu theo khoá viết hoa.
public final class Pseudocode {

    // ===================== Duyệt cây tổng quát =====================

    // Duyệt thứ tự trước trên cây tổng quát.
    public static final String[] PREORDER_GENERAL = {
        "void PREORDER(nodeT r)",
        "{",
        "    Đưa ra r;",
        "    for (mỗi con c của r, theo thứ tự từ trái sang)",
        "        PREORDER(c);",
        "}"
    };

    // Duyệt thứ tự sau trên cây tổng quát.
    public static final String[] POSTORDER_GENERAL = {
        "void POSTORDER(nodeT r)",
        "{",
        "    for (mỗi con c của r, theo thứ tự từ trái sang)",
        "        POSTORDER(c);",
        "    Đưa ra r;",
        "}"
    };

    // Duyệt thứ tự giữa trên cây tổng quát.
    public static final String[] INORDER_GENERAL = {
        "void INORDER(nodeT r)",
        "{",
        "    if (r là lá) Đưa ra r;",
        "    else {",
        "        INORDER(con trái nhất của r);",
        "        Đưa ra r;",
        "        for (mỗi con c của r, trừ con trái nhất, từ trái sang)",
        "            INORDER(c);",
        "    }",
        "}"
    };

    // ===================== Duyệt cây nhị phân =====================

    // Duyệt thứ tự trước trên cây nhị phân.
    public static final String[] PREORDER_BINARY = {
        "void printPreorder(treeNode *tree)",
        "{",
        "    if (tree != NULL) {",
        "        printf(\"%s\\n\", tree->word);",
        "        printPreorder(tree->left);",
        "        printPreorder(tree->right);",
        "    }",
        "}"
    };

    // Duyệt thứ tự giữa trên cây nhị phân, dùng được cả cho cây nhị phân tìm kiếm.
    public static final String[] INORDER_BINARY = {
        "void printInorder(treeNode *tree)",
        "{",
        "    if (tree != NULL) {",
        "        printInorder(tree->left);",
        "        printf(\"%s\\n\", tree->word);",
        "        printInorder(tree->right);",
        "    }",
        "}"
    };

    // Duyệt thứ tự sau trên cây nhị phân.
    public static final String[] POSTORDER_BINARY = {
        "void printPostorder(treeNode *tree)",
        "{",
        "    if (tree != NULL) {",
        "        printPostorder(tree->left);",
        "        printPostorder(tree->right);",
        "        printf(\"%s\\n\", tree->word);",
        "    }",
        "}"
    };

    // ===================== Chiều cao, độ sâu =====================

    // Tính chiều cao của nút theo cấu trúc con trái nhất - em kế cận phải.
    public static final String[] HEIGHT = {
        "int height(Node* p) {",
        "    if (p == NULL) return 0;",
        "    int maxh = 0;",
        "    Node* q = p->leftMostChild;",
        "    while (q != NULL) {",
        "        int h = height(q);",
        "        if (h > maxh) maxh = h;",
        "        q = q->rightSibling;",
        "    }",
        "    return maxh + 1;",
        "}"
    };

    // Tính độ sâu của nút v qua hàm find_depth.
    public static final String[] DEPTH = {
        "int depth(Node* r, int v, int d) {   // d là độ sâu của nút r",
        "    if (r == NULL) return -1;",
        "    if (r->id == v) return d;",
        "    Node* p = r->leftMostChild;",
        "    while (p != NULL) {",
        "        if (p->id == v) return d + 1;",
        "        int dv = depth(p, v, d + 1);",
        "        if (dv > 0) return dv;",
        "        p = p->rightSibling;",
        "    }",
        "    return -1;",
        "}",
        "int find_depth(Node* r, int v) { return depth(r, v, 1); }"
    };

    // Tính chiều cao của nút trên cây nhị phân.
    public static final String[] HEIGHT_BINARY = {
        "int height(treeNode* p) {",
        "    if (p == NULL) return 0;",
        "    int hl = height(p->left);",
        "    int hr = height(p->right);",
        "    return 1 + max(hl, hr);",
        "}"
    };

    // Tính độ sâu của nút v trên cây nhị phân qua hàm find_depth.
    public static final String[] DEPTH_BINARY = {
        "int depth(treeNode* r, DataType v, int d) {   // d là độ sâu của nút r",
        "    if (r == NULL) return -1;",
        "    if (r->label == v) return d;",
        "    int dl = depth(r->left, v, d + 1);",
        "    if (dl > 0) return dl;",
        "    return depth(r->right, v, d + 1);",
        "}",
        "int find_depth(treeNode* r, DataType v) { return depth(r, v, 1); }"
    };

    // Phân loại cây nhị phân theo ba tính chất: đầy đủ, hoàn chỉnh và cân đối.
    public static final String[] CLASSIFY_BINARY = {
        "void classify(treeNode* root) {",
        "    // 1. Đầy đủ: mọi nút trong có 2 con, mọi lá cùng độ sâu h",
        "    full = checkFull(root, 1, height(root));",
        "    // 2. Hoàn chỉnh: duyệt theo mức, không có nút sau ô trống",
        "    complete = checkComplete(root);",
        "    // 3. Cân đối: mọi nút có |height(left) - height(right)| <= 1",
        "    balanced = checkBalanced(root);",
        "    // Kết luận: đầy đủ => hoàn chỉnh => cân đối",
        "    return (full, complete, balanced);",
        "}"
    };

    // ===================== Cây nhị phân tìm kiếm =====================

    // Tìm kiếm trên cây nhị phân tìm kiếm.
    public static final String[] BST_SEARCH = {
        "TreeNode* search(TreeNode* nodePtr, float target) {",
        "    if (nodePtr != NULL) {",
        "        if (target < nodePtr->key) {",
        "            nodePtr = search(nodePtr->leftPtr, target);",
        "        }",
        "        else if (target > nodePtr->key) {",
        "            nodePtr = search(nodePtr->rightPtr, target);",
        "        }",
        "    }",
        "    return nodePtr;",
        "}"
    };

    // Tìm khóa nhỏ nhất (dòng 1-5) và lớn nhất (dòng 6-11).
    public static final String[] BST_MIN_MAX = {
        "TreeNode* find_min(TreeNode* T) {      /* luôn đi theo con trái */",
        "    if (T == NULL) return NULL;",
        "    else if (T->leftPtr == NULL) return T;",
        "    else return find_min(T->leftPtr);",
        "}",
        "TreeNode* find_max(TreeNode* T) {      /* luôn đi theo con phải */",
        "    if (T != NULL)",
        "        while (T->rightPtr != NULL)",
        "            T = T->rightPtr;",
        "    return T;",
        "}"
    };

    // Tìm nút kế cận sau.
    public static final String[] BST_SUCCESSOR = {
        "TreeNode* successor(TreeNode* x) {",
        "    if (x->rightPtr != NULL)",
        "        return find_min(x->rightPtr);",
        "    TreeNode* y = x->parent;",
        "    while (y != NULL && x == y->rightPtr) {",
        "        x = y;",
        "        y = y->parent;",
        "    }",
        "    return y;",
        "}"
    };

    // Tìm nút kế cận trước.
    public static final String[] BST_PREDECESSOR = {
        "TreeNode* predecessor(TreeNode* x) {",
        "    if (x->leftPtr != NULL)",
        "        return find_max(x->leftPtr);",
        "    TreeNode* y = x->parent;",
        "    while (y != NULL && x == y->leftPtr) {",
        "        x = y;",
        "        y = y->parent;",
        "    }",
        "    return y;",
        "}"
    };

    // Chèn khóa.
    public static final String[] BST_INSERT = {
        "TreeNode* insert(TreeNode* nodePtr, float item) {",
        "    if (nodePtr == NULL) {",
        "        nodePtr = makeTreeNode(item);",
        "    }",
        "    else if (item < nodePtr->key) {",
        "        nodePtr->leftPtr = insert(nodePtr->leftPtr, item);",
        "    }",
        "    else if (item > nodePtr->key) {",
        "        nodePtr->rightPtr = insert(nodePtr->rightPtr, item);",
        "    }",
        "    return nodePtr;",
        "}"
    };

    // Xóa khóa theo bốn trường hợp.
    public static final String[] BST_DELETE = {
        "TreeNode* delete(TreeNode* T, float x) {",
        "    TreeNode* tmp;",
        "    if (T == NULL) printf(\"Not found\\n\");",
        "    else if (x < T->key)                       /* đi bên trái */",
        "        T->leftPtr = delete(T->leftPtr, x);",
        "    else if (x > T->key)                       /* đi bên phải */",
        "        T->rightPtr = delete(T->rightPtr, x);",
        "    else                                       /* tìm được phần tử cần xoá */",
        "        if (T->leftPtr && T->rightPtr) {",
        "            /* Tình huống 4: phần tử thế chỗ là min ở cây con phải */",
        "            tmp = find_min(T->rightPtr);",
        "            T->key = tmp->key;",
        "            T->rightPtr = delete(T->rightPtr, T->key);",
        "        }",
        "        else {                                 /* có 1 con hoặc không có con */",
        "            tmp = T;",
        "            if (T->leftPtr == NULL)            /* chỉ có con phải hoặc không có con */",
        "                T = T->rightPtr;",
        "            else if (T->rightPtr == NULL)      /* chỉ có con trái */",
        "                T = T->leftPtr;",
        "            free(tmp);",
        "        }",
        "    return T;",
        "}"
    };

    // ===================== Cây đỏ‑đen =====================

    // Chèn vào cây đỏ-đen.
    public static final String[] RB_INSERT = {
        "RB-INSERT(T, k)",
        "    BST-INSERT(T, k)                       // chèn BST thông thường",
        "    while k.parent.color == RED",
        "        if k.parent == k.parent.parent.right       // cha của x là con phải",
        "            u = k.parent.parent.left               // chú",
        "            if u.color == RED                      // chú đỏ",
        "                u.color = BLACK",
        "                k.parent.color = BLACK",
        "                k.parent.parent.color = RED",
        "                k = k.parent.parent",
        "            else",
        "                if k == k.parent.left              // RL: chú đen, x là con trái",
        "                    k = k.parent",
        "                    RIGHT-ROTATE(T, k)",
        "                // RR: chú đen, x là con phải",
        "                k.parent.color = BLACK",
        "                k.parent.parent.color = RED",
        "                LEFT-ROTATE(T, k.parent.parent)",
        "        else (giống nhánh then, đổi \"left\" và \"right\")  // LL, LR",
        "    T.root.color = BLACK"
    };

    // Xóa khỏi cây đỏ-đen.
    public static final String[] RB_DELETE = {
        "RB-DELETE(T, k)",
        "    (c, x) = BST-DELETE(T, k)   // xoá k; nút x thay chỗ k hoặc kế cận sau của k",
        "    if c == RED then return     // quy tắc 1; c là màu của nút thực sự bị xoá",
        "    while x != T.root and x.color == BLACK",
        "        if x == x.parent.left",
        "            s = x.parent.right",
        "            if s.color == RED                        // NDK-TH1",
        "                s.color = BLACK",
        "                x.parent.color = RED",
        "                LEFT-ROTATE(T, x.parent)",
        "                s = x.parent.right",
        "            if s.left.color == BLACK and s.right.color == BLACK   // NDK-TH2",
        "                s.color = RED",
        "                x = x.parent",
        "            else",
        "                if s.right.color == BLACK            // NDK-TH3",
        "                    s.left.color = BLACK",
        "                    s.color = RED",
        "                    RIGHT-ROTATE(T, s)",
        "                    s = x.parent.right",
        "                s.color = x.parent.color             // NDK-TH4",
        "                x.parent.color = BLACK",
        "                s.right.color = BLACK",
        "                LEFT-ROTATE(T, x.parent)",
        "                x = T.root                           // thoát vòng lặp",
        "        else (giống nhánh then, đổi \"right\" và \"left\")",
        "    x.color = BLACK"
    };

    // Bảng tra khóa đến giả mã, được điền một lần khi lớp khởi tạo.
    private static final Map<String, String[]> TABLE = new HashMap<String, String[]>();

    // Nạp toàn bộ giả mã vào bảng tra khi lớp khởi tạo lần đầu.
    static {
        // Đăng ký từng mảng giả mã theo khoá tương ứng.
        TABLE.put("PREORDER_GENERAL", PREORDER_GENERAL);
        TABLE.put("POSTORDER_GENERAL", POSTORDER_GENERAL);
        TABLE.put("INORDER_GENERAL", INORDER_GENERAL);
        TABLE.put("PREORDER_BINARY", PREORDER_BINARY);
        TABLE.put("INORDER_BINARY", INORDER_BINARY);
        TABLE.put("POSTORDER_BINARY", POSTORDER_BINARY);
        TABLE.put("HEIGHT", HEIGHT);
        TABLE.put("DEPTH", DEPTH);
        TABLE.put("HEIGHT_BINARY", HEIGHT_BINARY);
        TABLE.put("DEPTH_BINARY", DEPTH_BINARY);
        TABLE.put("CLASSIFY_BINARY", CLASSIFY_BINARY);
        TABLE.put("BST_SEARCH", BST_SEARCH);
        TABLE.put("BST_MIN_MAX", BST_MIN_MAX);
        TABLE.put("BST_SUCCESSOR", BST_SUCCESSOR);
        TABLE.put("BST_PREDECESSOR", BST_PREDECESSOR);
        TABLE.put("BST_INSERT", BST_INSERT);
        TABLE.put("BST_DELETE", BST_DELETE);
        TABLE.put("RB_INSERT", RB_INSERT);
        TABLE.put("RB_DELETE", RB_DELETE);
    }

    // Chặn khởi tạo đối tượng vì chỉ dùng các phương thức tĩnh.
    private Pseudocode() {
    }

    // Tra cứu bản sao mảng dòng giả mã theo khoá viết hoa.
    public static String[] get(String key) {
        // Lấy mảng giả mã theo khoá và báo lỗi nếu không tồn tại.
        String[] lines = TABLE.get(key);
        if (lines == null) {
            throw new IllegalArgumentException("Không có giả mã với khoá: " + key);
        }
        // Trả về bản sao để bên ngoài không sửa được dữ liệu gốc.
        return lines.clone();
    }

    // Kiểm tra khoá có tồn tại trong bảng giả mã hay không.
    public static boolean contains(String key) {
        // Trả về true nếu khoá khác null và có trong bảng tra.
        return key != null && TABLE.containsKey(key);
    }

}