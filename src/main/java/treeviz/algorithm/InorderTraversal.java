package treeviz.algorithm;

import java.util.List;

import treeviz.model.BinaryNode;
import treeviz.model.GeneralTreeNode;

/**
 * Duyệt cây theo <b>thứ tự giữa</b>.
 * <ul>
 *   <li>Cây tổng quát (giả mã {@code INORDER}): nếu là lá thì đưa ra luôn; ngược lại duyệt con trái
 *       nhất, đưa ra gốc, rồi duyệt các con còn lại từ trái sang.</li>
 *   <li>Cây nhị phân (giả mã {@code printInorder}): cây con trái, gốc, cây con phải.</li>
 * </ul>
 */
public class InorderTraversal extends AbstractTraversal {

    // Dòng giả mã cây tổng quát
    private static final int G_LEAF = 3;
    private static final int G_FIRST = 5;
    private static final int G_OUTPUT = 6;
    private static final int G_FOR = 7;
    private static final int G_CALL = 8;

    // Dòng giả mã cây nhị phân
    private static final int B_CHECK = 3;
    private static final int B_LEFT = 4;
    private static final int B_OUTPUT = 5;
    private static final int B_RIGHT = 6;

    @Override
    public String getName() {
        return "Duyệt thứ tự giữa";
    }

    @Override
    public String getPseudocodeKey(boolean binary) {
        return binary ? "INORDER_BINARY" : "INORDER_GENERAL";
    }

    @Override
    protected void walk(GeneralTreeNode<?> node, StepContext ctx) {
        if (node.isLeaf()) {
            ctx.emit(node.getId(), labelOf(node), G_LEAF);
            return;
        }
        List<? extends GeneralTreeNode<?>> children = node.getChildren();
        GeneralTreeNode<?> first = children.get(0);
        ctx.visit(first.getId(), "Gọi INORDER(" + labelOf(first) + ") – con trái nhất của "
                + labelOf(node), G_FIRST);
        walk(first, ctx);
        ctx.emit(node.getId(), labelOf(node), G_OUTPUT);
        for (int i = 1; i < children.size(); i++) {
            GeneralTreeNode<?> c = children.get(i);
            ctx.visit(node.getId(), "Xét con " + labelOf(c) + " của " + labelOf(node), G_FOR);
            ctx.visit(c.getId(), "Gọi INORDER(" + labelOf(c) + ")", G_CALL);
            walk(c, ctx);
        }
    }

    @Override
    protected void walk(BinaryNode<?> node, StepContext ctx) {
        if (isEmpty(node)) {
            return;
        }
        ctx.visit(node.getId(), "Nút " + labelOf(node) + " khác NULL", B_CHECK);
        ctx.visit(node.getId(), "Duyệt cây con trái của " + labelOf(node), B_LEFT);
        walk(node.getLeft(), ctx);
        ctx.emit(node.getId(), labelOf(node), B_OUTPUT);
        ctx.visit(node.getId(), "Duyệt cây con phải của " + labelOf(node), B_RIGHT);
        walk(node.getRight(), ctx);
    }
}