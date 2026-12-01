package treeviz.algorithm;

import treeviz.model.BinaryNode;
import treeviz.model.BinaryTree;
import treeviz.model.GeneralTree;
import treeviz.model.GeneralTreeNode;
import treeviz.trace.NoOpStepRecorder;
import treeviz.trace.Step;
import treeviz.trace.StepRecorder;
import treeviz.trace.StepType;

/**
 * Tính <b>chiều cao</b> và <b>độ sâu</b> của nút, ghi lại từng bước.
 * <p>
 * Quy ước: lá có chiều cao 1, cây rỗng (nút {@code NULL}) cao 0; gốc có độ sâu 1;
 * không tìm thấy nút → độ sâu −1.
 * Bản cho cây tổng quát làm đúng giả mã {@code height} và {@code depth}
 * (đi theo con trái nhất – em kế cận phải). Bản cho cây nhị phân cùng ý tưởng,
 * thay "các con" bằng con trái và con phải (không gắn dòng giả mã).
 */
public final class TreeMetrics {

    /** Giá trị trả về khi không tìm thấy nút. */
    public static final int NOT_FOUND = -1;

    // Dòng giả mã height
    private static final int H_CALL = 1;
    private static final int H_MAX = 7;
    private static final int H_RETURN = 10;

    // Dòng giả mã depth
    private static final int D_CALL = 1;
    private static final int D_SELF = 3;
    private static final int D_CHILD = 6;
    private static final int D_FOUND_BELOW = 8;
    private static final int D_NEXT = 9;
    private static final int D_NONE = 11;

    private TreeMetrics() {
    }

    // ===================== Cây tổng quát =====================

    /** Chiều cao của nút {@code p}, không ghi bước (lá = 1, {@code null} = 0). */
    public static int height(GeneralTreeNode<?> p) {
        if (p == null) {
            return 0;
        }
        int maxh = 0;
        GeneralTreeNode<?> q = p.getLeftmostChild();
        while (q != null) {
            int h = height(q);
            if (h > maxh) {
                maxh = h;
            }
            q = q.getRightSibling();
        }
        return maxh + 1;
    }

    /** Chiều cao của nút {@code p} trong {@code tree}, ghi từng bước. */
    public static int height(GeneralTree<?> tree, GeneralTreeNode<?> p, StepRecorder r) {
        StepContext ctx = new StepContext(r, tree.snapshot());
        int result = heightRec(p, ctx);
        String name = p == null ? "NULL" : String.valueOf(p.getLabel());
        ctx.record(StepType.OUTPUT, p == null ? -1 : p.getId(),
                "Chiều cao của " + name + " = " + result, Step.NO_LINE);
        return result;
    }

    private static int heightRec(GeneralTreeNode<?> p, StepContext ctx) {
        if (p == null) {
            return 0;
        }
        String name = String.valueOf(p.getLabel());
        ctx.visit(p.getId(), "Gọi height(" + name + ")", H_CALL);
        int maxh = 0;
        GeneralTreeNode<?> q = p.getLeftmostChild();
        while (q != null) {
            int h = heightRec(q, ctx);
            if (h > maxh) {
                maxh = h;
            }
            ctx.record(StepType.COMPARE, p.getId(), "Tại " + name + ": h(" + q.getLabel() + ") = " + h
                    + ", maxh = " + maxh, H_MAX);
            q = q.getRightSibling();
        }
        ctx.append("h(" + name + ")=" + (maxh + 1));
        ctx.record(StepType.INFO, p.getId(), "height(" + name + ") = maxh + 1 = " + (maxh + 1), H_RETURN);
        return maxh + 1;
    }

    /** Độ sâu của nút có nhãn {@code label}, không ghi bước (gốc = 1 hoặc {@link #NOT_FOUND}). */
    public static <T> int depth(GeneralTree<T> tree, T label) {
        return depth(tree, label, NoOpStepRecorder.INSTANCE);
    }

    /** Độ sâu của nút có nhãn {@code label}, ghi từng bước. */
    public static <T> int depth(GeneralTree<T> tree, T label, StepRecorder r) {
        StepContext ctx = new StepContext(r, tree.snapshot());
        int d = depthRec(tree.getRoot(), label, 1, ctx);
        if (d == NOT_FOUND) {
            ctx.record(StepType.NOT_FOUND, -1, "Không có nút " + label + " → độ sâu −1", Step.NO_LINE);
        } else {
            GeneralTreeNode<T> node = tree.findByLabel(label);
            ctx.record(StepType.FOUND, node.getId(), "Độ sâu của " + label + " = " + d, Step.NO_LINE);
        }
        return d;
    }

    private static <T> int depthRec(GeneralTreeNode<T> r, T v, int d, StepContext ctx) {
        if (r == null) {
            return NOT_FOUND;
        }
        ctx.visit(r.getId(), "Gọi depth(" + r.getLabel() + ", " + v + ", " + d + ")", D_CALL);
        if (r.getLabel().equals(v)) {
            ctx.record(StepType.COMPARE, r.getId(), r.getLabel() + " = " + v + " → trả về " + d, D_SELF);
            return d;
        }
        GeneralTreeNode<T> p = r.getLeftmostChild();
        while (p != null) {
            if (p.getLabel().equals(v)) {
                ctx.record(StepType.COMPARE, p.getId(), "Con " + p.getLabel() + " = " + v
                        + " → trả về d + 1 = " + (d + 1), D_CHILD);
                return d + 1;
            }
            int dv = depthRec(p, v, d + 1, ctx);
            if (dv > 0) {
                ctx.record(StepType.INFO, r.getId(), "Tìm thấy trong cây con " + p.getLabel()
                        + " → trả về " + dv, D_FOUND_BELOW);
                return dv;
            }
            ctx.record(StepType.MOVE_RIGHT, p.getId(), "Sang em kế cận phải của " + p.getLabel(), D_NEXT);
            p = p.getRightSibling();
        }
        ctx.record(StepType.INFO, r.getId(), "Không có " + v + " trong cây con " + r.getLabel()
                + " → trả về −1", D_NONE);
        return NOT_FOUND;
    }

    // ===================== Cây nhị phân =====================

    /** Chiều cao của nút cây nhị phân, không ghi bước (lá = 1, {@code null} = 0). */
    public static int height(BinaryNode<?> p) {
        if (p == null) {
            return 0;
        }
        return 1 + Math.max(height(p.getLeft()), height(p.getRight()));
    }

    /** Chiều cao của nút cây nhị phân, ghi từng bước. */
    public static int height(BinaryTree<?> tree, BinaryNode<?> p, StepRecorder r) {
        StepContext ctx = new StepContext(r, tree.snapshot());
        int result = heightRec(p, ctx);
        String name = p == null ? "NULL" : String.valueOf(p.getLabel());
        ctx.record(StepType.OUTPUT, p == null ? -1 : p.getId(),
                "Chiều cao của " + name + " = " + result, Step.NO_LINE);
        return result;
    }

    private static int heightRec(BinaryNode<?> p, StepContext ctx) {
        if (p == null) {
            return 0;
        }
        String name = String.valueOf(p.getLabel());
        ctx.visit(p.getId(), "Gọi height(" + name + ")", Step.NO_LINE);
        int hl = heightRec(p.getLeft(), ctx);
        int hr = heightRec(p.getRight(), ctx);
        int h = 1 + Math.max(hl, hr);
        ctx.append("h(" + name + ")=" + h);
        ctx.record(StepType.INFO, p.getId(), "height(" + name + ") = 1 + max(" + hl + ", " + hr + ") = " + h,
                Step.NO_LINE);
        return h;
    }

    /** Độ sâu của nút có nhãn {@code label} trong cây nhị phân, ghi từng bước. */
    public static <T> int depth(BinaryTree<T> tree, T label, StepRecorder r) {
        StepContext ctx = new StepContext(r, tree.snapshot());
        int d = depthRec(tree.getRoot(), label, 1, ctx);
        if (d == NOT_FOUND) {
            ctx.record(StepType.NOT_FOUND, -1, "Không có nút " + label + " → độ sâu −1", Step.NO_LINE);
        } else {
            ctx.record(StepType.FOUND, -1, "Độ sâu của " + label + " = " + d, Step.NO_LINE);
        }
        return d;
    }

    private static <T> int depthRec(BinaryNode<T> r, T v, int d, StepContext ctx) {
        if (r == null) {
            return NOT_FOUND;
        }
        ctx.visit(r.getId(), "Xét " + r.getLabel() + " ở độ sâu " + d, Step.NO_LINE);
        if (r.getLabel().equals(v)) {
            return d;
        }
        int dl = depthRec(r.getLeft(), v, d + 1, ctx);
        if (dl != NOT_FOUND) {
            return dl;
        }
        return depthRec(r.getRight(), v, d + 1, ctx);
    }
}