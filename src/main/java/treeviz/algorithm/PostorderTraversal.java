package treeviz.algorithm;

import treeviz.model.BinaryNode;
import treeviz.model.GeneralTreeNode;

// Duyệt cây theo thứ tự sau cho cả cây tổng quát và cây nhị phân.
public class PostorderTraversal extends AbstractTraversal {

    // Dòng giả mã vòng lặp duyệt các con ở cây tổng quát.
    private static final int G_FOR = 3;
    // Dòng giả mã gọi đệ quy từng con ở cây tổng quát.
    private static final int G_CALL = 4;
    // Dòng giả mã đưa ra gốc ở cây tổng quát.
    private static final int G_OUTPUT = 5;

    // Dòng giả mã kiểm tra nút khác NULL ở cây nhị phân.
    private static final int B_CHECK = 3;
    // Dòng giả mã duyệt cây con trái ở cây nhị phân.
    private static final int B_LEFT = 4;
    // Dòng giả mã duyệt cây con phải ở cây nhị phân.
    private static final int B_RIGHT = 5;
    // Dòng giả mã đưa ra gốc ở cây nhị phân.
    private static final int B_OUTPUT = 6;

    // Lấy tên hiển thị của phép duyệt thứ tự sau.
    @Override
    public String getName() {
        // Trả về tên tiếng Việt của phép duyệt.
        return "Duyệt thứ tự sau";
    }

    // Lấy khoá tra giả mã tương ứng theo loại cây.
    @Override
    public String getPseudocodeKey(boolean binary) {
        // Chọn khoá giả mã cây nhị phân hoặc cây tổng quát.
        return binary ? "POSTORDER_BINARY" : "POSTORDER_GENERAL";
    }

    // Duyệt thứ tự sau đệ quy trên cây tổng quát.
    @Override
    protected void walk(GeneralTreeNode<?> node, StepContext ctx) {
        // c: từng nút con của node duyệt theo thứ tự từ trái sang phải.
        for (GeneralTreeNode<?> c : node.getChildren()) {
            ctx.visit(node.getId(), "Xét con " + labelOf(c) + " của " + labelOf(node), G_FOR);
            ctx.visit(c.getId(), "Gọi POSTORDER(" + labelOf(c) + ")", G_CALL);
            walk(c, ctx);
        }
        // Cuối cùng đưa ra nhãn của nút hiện tại.
        ctx.emit(node.getId(), labelOf(node), G_OUTPUT);
    }

    // Duyệt thứ tự sau đệ quy trên cây nhị phân (trái - phải - gốc).
    @Override
    protected void walk(BinaryNode<?> node, StepContext ctx) {
        // Dừng đệ quy khi gặp nhánh rỗng.
        if (isEmpty(node)) {
            return;
        }
        // Kiểm tra nút khác rỗng rồi duyệt lần lượt nhánh trái và nhánh phải.
        ctx.visit(node.getId(), "Nút " + labelOf(node) + " khác NULL", B_CHECK);
        ctx.visit(node.getId(), "Duyệt cây con trái của " + labelOf(node), B_LEFT);
        walk(node.getLeft(), ctx);
        ctx.visit(node.getId(), "Duyệt cây con phải của " + labelOf(node), B_RIGHT);
        walk(node.getRight(), ctx);
        // Cuối cùng đưa ra nhãn của nút hiện tại.
        ctx.emit(node.getId(), labelOf(node), B_OUTPUT);
    }
}