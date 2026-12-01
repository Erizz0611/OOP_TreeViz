package treeviz.algorithm;

import java.util.ArrayList;
import java.util.List;

import treeviz.model.BinaryNode;
import treeviz.model.BinaryTree;
import treeviz.model.GeneralTree;
import treeviz.model.GeneralTreeNode;
import treeviz.model.RBNode;
import treeviz.trace.Step;
import treeviz.trace.StepRecorder;
import treeviz.trace.StepType;

/**
 * Phần dùng chung của mọi cách duyệt: chụp ảnh cây, xử lý cây rỗng, tạo
 * {@link StepContext}, gọi phần đệ quy riêng của lớp con, rồi ghi bước kết quả cuối.
 * <p>
 * Ô rỗng của cây nhị phân được hỏi qua {@link #isEmpty(BinaryNode)}: với cây nhị phân/BST là {@code null}, với cây
 * đỏ‑đen là nút NIL lính canh (khác {@code null}) – nhờ vậy duyệt cây đỏ‑đen không đi vào NIL.
 */
public abstract class AbstractTraversal implements TreeTraversal {

    @Override
    public final List<String> traverse(GeneralTree<?> tree, StepRecorder r) {
        if (tree.isEmpty()) {
            r.record(new Step(StepType.INFO, "Cây rỗng: danh sách duyệt rỗng."));
            return new ArrayList<String>();
        }
        StepContext ctx = new StepContext(r, tree.snapshot());
        walk(tree.getRoot(), ctx);
        finish(ctx);
        return new ArrayList<String>(ctx.getOutput());
    }

    @Override
    public final List<String> traverse(BinaryTree<?> tree, StepRecorder r) {
        if (tree.isEmpty()) {
            r.record(new Step(StepType.INFO, "Cây rỗng: danh sách duyệt rỗng."));
            return new ArrayList<String>();
        }
        StepContext ctx = new StepContext(r, tree.snapshot());
        walk(tree.getRoot(), ctx);
        finish(ctx);
        return new ArrayList<String>(ctx.getOutput());
    }

    /** Phần đệ quy trên cây tổng quát (lớp con cài theo giả mã). */
    protected abstract void walk(GeneralTreeNode<?> node, StepContext ctx);

    /** Phần đệ quy trên cây nhị phân (lớp con cài theo giả mã). */
    protected abstract void walk(BinaryNode<?> node, StepContext ctx);

    /** Ghi bước cuối cùng chứa toàn bộ kết quả. Lớp con có thể ghi đè để tóm tắt khác. */
    protected void finish(StepContext ctx) {
        ctx.record(StepType.OUTPUT, -1, getName() + ": " + join(ctx.getOutput()), Step.NO_LINE);
    }

    /** Ô có rỗng không? Rỗng là {@code null}, hoặc là nút NIL của cây đỏ‑đen. */
    protected static boolean isEmpty(BinaryNode<?> node) {
        return node == null || (node instanceof RBNode && ((RBNode<?>) node).isNil());
    }

    protected static String join(List<String> labels) {
        return String.join(" ", labels);
    }

    protected static String labelOf(GeneralTreeNode<?> node) {
        return String.valueOf(node.getLabel());
    }

    protected static String labelOf(BinaryNode<?> node) {
        return String.valueOf(node.getLabel());
    }
}