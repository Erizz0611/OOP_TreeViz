package treeviz.algorithm;

import treeviz.model.BinaryNode;
import treeviz.model.BinaryTree;
import treeviz.model.GeneralTree;
import treeviz.model.GeneralTreeNode;
import treeviz.trace.NoOpStepRecorder;
import treeviz.trace.Step;
import treeviz.trace.StepRecorder;
import treeviz.trace.StepType;

// Tính chiều cao và độ sâu của nút trên cây tổng quát và cây nhị phân.
public final class TreeMetrics {

    // Giá trị trả về khi không tìm thấy nút cần tính độ sâu.
    public static final int NOT_FOUND = -1;

    // Dòng giả mã gọi đệ quy hàm height.
    private static final int H_CALL = 1;
    // Dòng giả mã cập nhật chiều cao lớn nhất trong hàm height.
    private static final int H_MAX = 7;
    // Dòng giả mã trả về kết quả hàm height.
    private static final int H_RETURN = 10;

    // Dòng giả mã gọi đệ quy hàm depth.
    private static final int D_CALL = 1;
    // Dòng giả mã so khớp chính nút hiện tại trong hàm depth.
    private static final int D_SELF = 3;
    // Dòng giả mã so khớp nút con trực tiếp trong hàm depth.
    private static final int D_CHILD = 6;
    // Dòng giả mã nhận kết quả tìm thấy từ cây con trong hàm depth.
    private static final int D_FOUND_BELOW = 8;
    // Dòng giả mã chuyển sang em kế cận phải trong hàm depth.
    private static final int D_NEXT = 9;
    // Dòng giả mã trả về -1 khi không tìm thấy trong hàm depth.
    private static final int D_NONE = 11;

    // Chặn khởi tạo đối tượng vì chỉ dùng các phương thức tĩnh.
    private TreeMetrics() {
    }

    // ===================== Cây tổng quát =====================

    // Tính chiều cao nút cây tổng quát không ghi bước (lá = 1, null = 0).
    // p: nút gốc của cây con cần tính chiều cao.
    public static int height(GeneralTreeNode<?> p) {
        // Nút rỗng có chiều cao bằng 0.
        if (p == null) {
            return 0;
        }
        // maxh: chiều cao lớn nhất trong các cây con đã xét của p.
        // q: con trỏ duyệt từng nút con của p qua liên kết con trái nhất và em kế cận phải.
        int maxh = 0;
        GeneralTreeNode<?> q = p.getLeftmostChild();
        while (q != null) {
            // h: chiều cao của cây con gốc q.
            int h = height(q);
            if (h > maxh) {
                maxh = h;
            }
            q = q.getRightSibling();
        }
        // Trả về chiều cao lớn nhất của các con cộng 1.
        return maxh + 1;
    }

    // Tính chiều cao nút cây tổng quát và ghi lại từng bước thực hiện.
    // p: nút cần tính chiều cao; r: bộ ghi từng bước thực thi.
    public static int height(GeneralTree<?> tree, GeneralTreeNode<?> p, StepRecorder r) {
        // ctx: ngữ cảnh ghi bước; result: chiều cao tính được; name: nhãn hiển thị của nút p.
        StepContext ctx = new StepContext(r, tree.snapshot());
        int result = heightRec(p, ctx);
        String name = p == null ? "NULL" : String.valueOf(p.getLabel());
        ctx.record(StepType.OUTPUT, p == null ? -1 : p.getId(),
                "Chiều cao của " + name + " = " + result, Step.NO_LINE);
        return result;
    }

    // Đệ quy tính chiều cao nút cây tổng quát kèm ghi bước.
    // p: nút hiện tại đang tính; ctx: ngữ cảnh ghi bước dùng chung.
    private static int heightRec(GeneralTreeNode<?> p, StepContext ctx) {
        // Nút rỗng có chiều cao bằng 0.
        if (p == null) {
            return 0;
        }
        // name: chuỗi nhãn của nút p để ghi thông điệp bước.
        String name = String.valueOf(p.getLabel());
        ctx.visit(p.getId(), "Gọi height(" + name + ")", H_CALL);
        // maxh: chiều cao lớn nhất trong các con của p; q: nút con hiện tại đang xét.
        int maxh = 0;
        GeneralTreeNode<?> q = p.getLeftmostChild();
        while (q != null) {
            // h: chiều cao của cây con gốc q.
            int h = heightRec(q, ctx);
            if (h > maxh) {
                maxh = h;
            }
            ctx.record(StepType.COMPARE, p.getId(), "Tại " + name + ": h(" + q.getLabel() + ") = " + h
                    + ", maxh = " + maxh, H_MAX);
            q = q.getRightSibling();
        }
        // Lưu kết quả vào dãy hiển thị rồi trả về maxh + 1.
        ctx.append("h(" + name + ")=" + (maxh + 1));
        ctx.record(StepType.INFO, p.getId(), "height(" + name + ") = maxh + 1 = " + (maxh + 1), H_RETURN);
        return maxh + 1;
    }

    // Tính độ sâu nút theo nhãn trên cây tổng quát mà không ghi bước.
    public static <T> int depth(GeneralTree<T> tree, T label) {
        // Gọi bản ghi bước bằng bộ ghi rỗng NoOpStepRecorder.
        return depth(tree, label, NoOpStepRecorder.INSTANCE);
    }

    // Tính độ sâu nút theo nhãn trên cây tổng quát kèm ghi bước.
    // label: nhãn nút cần tìm; r: bộ ghi từng bước thực thi.
    public static <T> int depth(GeneralTree<T> tree, T label, StepRecorder r) {
        // ctx: ngữ cảnh ghi bước; d: độ sâu tìm được của label (gốc = 1, hoặc NOT_FOUND).
        StepContext ctx = new StepContext(r, tree.snapshot());
        int d = depthRec(tree.getRoot(), label, 1, ctx);
        // Ghi bước kết quả tìm thấy hoặc không tìm thấy nút.
        if (d == NOT_FOUND) {
            ctx.record(StepType.NOT_FOUND, -1, "Không có nút " + label + " → độ sâu −1", Step.NO_LINE);
        } else {
            // node: nút khớp nhãn label để lấy id tô sáng trên hình.
            GeneralTreeNode<T> node = tree.findByLabel(label);
            ctx.record(StepType.FOUND, node.getId(), "Độ sâu của " + label + " = " + d, Step.NO_LINE);
        }
        return d;
    }

    // Đệ quy tìm độ sâu nhãn v trong cây tổng quát kèm ghi bước.
    // r: nút gốc cây con đang xét; v: nhãn cần tìm; d: độ sâu hiện tại của r (gốc = 1).
    private static <T> int depthRec(GeneralTreeNode<T> r, T v, int d, StepContext ctx) {
        // Nhánh rỗng thì trả về NOT_FOUND.
        if (r == null) {
            return NOT_FOUND;
        }
        // Ghi bước gọi đệ quy và kiểm tra ngay nút hiện tại.
        ctx.visit(r.getId(), "Gọi depth(" + r.getLabel() + ", " + v + ", " + d + ")", D_CALL);
        if (r.getLabel().equals(v)) {
            ctx.record(StepType.COMPARE, r.getId(), r.getLabel() + " = " + v + " → trả về " + d, D_SELF);
            return d;
        }
        // p: con trỏ duyệt lần lượt các con của r từ trái sang phải.
        GeneralTreeNode<T> p = r.getLeftmostChild();
        while (p != null) {
            // Nếu nút con khớp nhãn v thì trả về d + 1 ngay.
            if (p.getLabel().equals(v)) {
                ctx.record(StepType.COMPARE, p.getId(), "Con " + p.getLabel() + " = " + v
                        + " → trả về d + 1 = " + (d + 1), D_CHILD);
                return d + 1;
            }
            // dv: độ sâu của v tìm được trong cây con gốc p (bằng NOT_FOUND nếu không thấy).
            int dv = depthRec(p, v, d + 1, ctx);
            if (dv > 0) {
                ctx.record(StepType.INFO, r.getId(), "Tìm thấy trong cây con " + p.getLabel()
                        + " → trả về " + dv, D_FOUND_BELOW);
                return dv;
            }
            // Chưa thấy ở nhánh này thì chuyển sang em kế cận phải.
            ctx.record(StepType.MOVE_RIGHT, p.getId(), "Sang em kế cận phải của " + p.getLabel(), D_NEXT);
            p = p.getRightSibling();
        }
        // Không tìm thấy v trong toàn bộ cây con gốc r.
        ctx.record(StepType.INFO, r.getId(), "Không có " + v + " trong cây con " + r.getLabel()
                + " → trả về −1", D_NONE);
        return NOT_FOUND;
    }

    // ===================== Cây nhị phân =====================

    // Tính chiều cao nút cây nhị phân không ghi bước (lá = 1, null = 0).
    public static int height(BinaryNode<?> p) {
        // Nút rỗng có chiều cao bằng 0.
        if (p == null) {
            return 0;
        }
        // Chiều cao bằng 1 cộng chiều cao lớn hơn của hai cây con.
        return 1 + Math.max(height(p.getLeft()), height(p.getRight()));
    }

    // Tính chiều cao nút cây nhị phân và ghi lại từng bước thực hiện.
    // p: nút nhị phân cần tính chiều cao; r: bộ ghi từng bước thực thi.
    public static int height(BinaryTree<?> tree, BinaryNode<?> p, StepRecorder r) {
        // ctx: ngữ cảnh ghi bước; result: chiều cao tính được; name: nhãn hiển thị của nút p.
        StepContext ctx = new StepContext(r, tree.snapshot());
        int result = heightRec(p, ctx);
        String name = p == null ? "NULL" : String.valueOf(p.getLabel());
        ctx.record(StepType.OUTPUT, p == null ? -1 : p.getId(),
                "Chiều cao của " + name + " = " + result, Step.NO_LINE);
        return result;
    }

    // Đệ quy tính chiều cao nút cây nhị phân kèm ghi bước.
    // p: nút nhị phân đang xét; ctx: ngữ cảnh ghi bước dùng chung.
    private static int heightRec(BinaryNode<?> p, StepContext ctx) {
        // Nút rỗng có chiều cao bằng 0.
        if (p == null) {
            return 0;
        }
        // name: nhãn của nút p; hl, hr: chiều cao cây con trái và cây con phải của p.
        String name = String.valueOf(p.getLabel());
        ctx.visit(p.getId(), "Gọi height(" + name + ")", Step.NO_LINE);
        int hl = heightRec(p.getLeft(), ctx);
        int hr = heightRec(p.getRight(), ctx);
        // h: chiều cao của nút p (bằng 1 + max(hl, hr)).
        int h = 1 + Math.max(hl, hr);
        ctx.append("h(" + name + ")=" + h);
        ctx.record(StepType.INFO, p.getId(), "height(" + name + ") = 1 + max(" + hl + ", " + hr + ") = " + h,
                Step.NO_LINE);
        return h;
    }

    // Tính độ sâu nút theo nhãn trên cây nhị phân kèm ghi bước.
    // label: nhãn nút cần tìm; r: bộ ghi từng bước thực thi.
    public static <T> int depth(BinaryTree<T> tree, T label, StepRecorder r) {
        // ctx: ngữ cảnh ghi bước; d: độ sâu tìm được của label (gốc = 1, hoặc NOT_FOUND).
        StepContext ctx = new StepContext(r, tree.snapshot());
        int d = depthRec(tree.getRoot(), label, 1, ctx);
        // Ghi bước kết quả tìm thấy hoặc không tìm thấy nút.
        if (d == NOT_FOUND) {
            ctx.record(StepType.NOT_FOUND, -1, "Không có nút " + label + " → độ sâu −1", Step.NO_LINE);
        } else {
            ctx.record(StepType.FOUND, -1, "Độ sâu của " + label + " = " + d, Step.NO_LINE);
        }
        return d;
    }

    // Đệ quy tìm độ sâu nhãn v trong cây nhị phân kèm ghi bước.
    // r: nút đang xét; v: nhãn cần tìm; d: độ sâu hiện tại của r (gốc = 1).
    private static <T> int depthRec(BinaryNode<T> r, T v, int d, StepContext ctx) {
        // Nhánh rỗng thì trả về NOT_FOUND.
        if (r == null) {
            return NOT_FOUND;
        }
        // Ghi bước xét nút hiện tại và trả về d nếu khớp nhãn.
        ctx.visit(r.getId(), "Xét " + r.getLabel() + " ở độ sâu " + d, Step.NO_LINE);
        if (r.getLabel().equals(v)) {
            return d;
        }
        // dl: độ sâu tìm thấy bên cây con trái (khác NOT_FOUND thì trả về luôn).
        int dl = depthRec(r.getLeft(), v, d + 1, ctx);
        if (dl != NOT_FOUND) {
            return dl;
        }
        return depthRec(r.getRight(), v, d + 1, ctx);
    }
}