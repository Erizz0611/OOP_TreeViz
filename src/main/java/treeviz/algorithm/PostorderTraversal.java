package treeviz.algorithm;

import treeviz.model.BinaryNode;
import treeviz.model.GeneralTreeNode;

/**
 * Duyệt cây theo <b>thứ tự sau</b>: duyệt các cây con từ trái sang, cuối cùng đưa ra gốc.
 * Cài đặt đệ quy đúng giả mã {@code POSTORDER} (cây tổng quát) và {@code printPostorder} (cây nhị phân).
 */
public class PostorderTraversal extends AbstractTraversal {

    // Dòng giả mã cây tổng quát
    private static final int G_FOR = 3;
    private static final int G_CALL = 4;
    private static final int G_OUTPUT = 5;

    // Dòng giả mã cây nhị phân
    private static final int B_CHECK = 3;
    private static final int B_LEFT = 4;
    private static final int B_RIGHT = 5;
    private static final int B_OUTPUT = 6;

    @Override
    public String getName() {
        return "Duyệt thứ tự sau";
    }

    @Override
    public String getPseudocodeKey(boolean binary) {
        return binary ? "POSTORDER_BINARY" : "POSTORDER_GENERAL";
    }

    @Override
    protected void walk(GeneralTreeNode<?> node, StepContext ctx) {
        for (GeneralTreeNode<?> c : node.getChildren()) {
            ctx.visit(node.getId(), "Xét con " + labelOf(c) + " của " + labelOf(node), G_FOR);
            ctx.visit(c.getId(), "Gọi POSTORDER(" + labelOf(c) + ")", G_CALL);
            walk(c, ctx);
        }
        ctx.emit(node.getId(), labelOf(node), G_OUTPUT);
    }

    @Override
    protected void walk(BinaryNode<?> node, StepContext ctx) {
        if (isEmpty(node)) {
            return;
        }
        ctx.visit(node.getId(), "Nút " + labelOf(node) + " khác NULL", B_CHECK);
        ctx.visit(node.getId(), "Duyệt cây con trái của " + labelOf(node), B_LEFT);
        walk(node.getLeft(), ctx);
        ctx.visit(node.getId(), "Duyệt cây con phải của " + labelOf(node), B_RIGHT);
        walk(node.getRight(), ctx);
        ctx.emit(node.getId(), labelOf(node), B_OUTPUT);
    }
}