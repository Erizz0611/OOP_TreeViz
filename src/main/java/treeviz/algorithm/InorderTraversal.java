package treeviz.algorithm;

import java.util.List;

import treeviz.model.BinaryNode;
import treeviz.model.GeneralTreeNode;

// Duyệt cây theo thứ tự giữa cho cả cây tổng quát và cây nhị phân.
public class InorderTraversal extends AbstractTraversal {

    // Dòng giả mã xử lý nút lá ở cây tổng quát.
    private static final int G_LEAF = 3;
    // Dòng giả mã gọi đệ quy con trái nhất ở cây tổng quát.
    private static final int G_FIRST = 5;
    // Dòng giả mã đưa ra gốc ở cây tổng quát.
    private static final int G_OUTPUT = 6;
    // Dòng giả mã vòng lặp duyệt các con còn lại ở cây tổng quát.
    private static final int G_FOR = 7;
    // Dòng giả mã gọi đệ quy từng con còn lại ở cây tổng quát.
    private static final int G_CALL = 8;

    // Dòng giả mã kiểm tra nút khác NULL ở cây nhị phân.
    private static final int B_CHECK = 3;
    // Dòng giả mã duyệt cây con trái ở cây nhị phân.
    private static final int B_LEFT = 4;
    // Dòng giả mã đưa ra gốc ở cây nhị phân.
    private static final int B_OUTPUT = 5;
    // Dòng giả mã duyệt cây con phải ở cây nhị phân.
    private static final int B_RIGHT = 6;

    // Lấy tên hiển thị của phép duyệt thứ tự giữa.
    @Override
    public String getName() {
        // Trả về tên tiếng Việt của phép duyệt.
        return "Duyệt thứ tự giữa";
    }

    // Lấy khoá tra giả mã tương ứng theo loại cây.
    @Override
    public String getPseudocodeKey(boolean binary) {
        // Chọn khoá giả mã cây nhị phân hoặc cây tổng quát.
        return binary ? "INORDER_BINARY" : "INORDER_GENERAL";
    }

    // Duyệt thứ tự giữa đệ quy trên cây tổng quát.
    @Override
    protected void walk(GeneralTreeNode<?> node, StepContext ctx) {
        // Trường hợp nút lá thì đưa ra nhãn ngay và dừng.
        if (node.isLeaf()) {
            ctx.emit(node.getId(), labelOf(node), G_LEAF);
            return;
        }
        // children: danh sách các nút con của node từ trái sang phải; first: con trái nhất (chỉ số 0).
        List<? extends GeneralTreeNode<?>> children = node.getChildren();
        GeneralTreeNode<?> first = children.get(0);
        ctx.visit(first.getId(), "Gọi INORDER(" + labelOf(first) + ") – con trái nhất của "
                + labelOf(node), G_FIRST);
        walk(first, ctx);
        // Đưa ra nhãn của nút hiện tại sau con trái nhất.
        ctx.emit(node.getId(), labelOf(node), G_OUTPUT);
        // i: chỉ số duyệt các con còn lại (bắt đầu từ con thứ 2); c: nút con thứ i đang xét.
        for (int i = 1; i < children.size(); i++) {
            GeneralTreeNode<?> c = children.get(i);
            ctx.visit(node.getId(), "Xét con " + labelOf(c) + " của " + labelOf(node), G_FOR);
            ctx.visit(c.getId(), "Gọi INORDER(" + labelOf(c) + ")", G_CALL);
            walk(c, ctx);
        }
    }

    // Duyệt thứ tự giữa đệ quy trên cây nhị phân (trái - gốc - phải).
    @Override
    protected void walk(BinaryNode<?> node, StepContext ctx) {
        // Dừng đệ quy khi gặp nhánh rỗng.
        if (isEmpty(node)) {
            return;
        }
        // Ghi bước kiểm tra nút khác rỗng và duyệt nhánh trái.
        ctx.visit(node.getId(), "Nút " + labelOf(node) + " khác NULL", B_CHECK);
        ctx.visit(node.getId(), "Duyệt cây con trái của " + labelOf(node), B_LEFT);
        walk(node.getLeft(), ctx);
        // Đưa ra nhãn nút hiện tại rồi duyệt nhánh phải.
        ctx.emit(node.getId(), labelOf(node), B_OUTPUT);
        ctx.visit(node.getId(), "Duyệt cây con phải của " + labelOf(node), B_RIGHT);
        walk(node.getRight(), ctx);
    }
}