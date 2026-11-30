package treeviz.algorithm;

import treeviz.model.BinaryNode;
import treeviz.model.GeneralTreeNode;

/**
 * Duyệt cây theo <b>thứ tự trước</b>: đưa ra gốc, rồi lần lượt duyệt các cây con từ trái sang.
 * Cài đặt đệ quy đúng giả mã {@code PREORDER} (cây tổng quát) và {@code printPreorder} (cây nhị phân).
 */
public class PreorderTraversal extends AbstractTraversal {

    // Dòng giả mã cây tổng quát
    private static final int G_OUTPUT = 3;
    private static final int G_FOR = 4;
    private static final int G_CALL = 5;

    // Dòng giả mã cây nhị phân
    private static final int B_CHECK = 3;
    private static final int B_OUTPUT = 4;
    private static final int B_LEFT = 5;
    private static final int B_RIGHT = 6;

    @Override
    public String getName() {
        return "Duyệt thứ tự trước";
    }

    @Override
    public String getPseudocodeKey(boolean binary) {
        return binary ? "PREORDER_BINARY" : "PREORDER_GENERAL";
    }

    @Override
    protected void walk(GeneralTreeNode<?> node, StepContext ctx) {
        ctx.emit(node.getId(), labelOf(node), G_OUTPUT);
        for (GeneralTreeNode<?> c : node.getChildren()) {
            ctx.visit(node.getId(), "Xét con " + labelOf(c) + " của " + labelOf(node), G_FOR);
            ctx.visit(c.getId(), "Gọi PREORDER(" + labelOf(c) + ")", G_CALL);
            walk(c, ctx);
        }
    }

    @Override
    protected void walk(BinaryNode<?> node, StepContext ctx) {
        if (isEmpty(node)) {
            return;
        }
        ctx.visit(node.getId(), "Nút " + labelOf(node) + " khác NULL", B_CHECK);
        ctx.emit(node.getId(), labelOf(node), B_OUTPUT);
        ctx.visit(node.getId(), "Duyệt cây con trái của " + labelOf(node), B_LEFT);
        walk(node.getLeft(), ctx);
        ctx.visit(node.getId(), "Duyệt cây con phải của " + labelOf(node), B_RIGHT);
        walk(node.getRight(), ctx);
    }
}