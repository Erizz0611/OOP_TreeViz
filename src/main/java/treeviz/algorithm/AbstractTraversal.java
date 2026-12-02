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

// Khung dùng chung cho mọi cách duyệt cây tổng quát và cây nhị phân.
public abstract class AbstractTraversal implements TreeTraversal {

    // Duyệt cây tổng quát, ghi từng bước và trả về danh sách nhãn.
    // tree: cây tổng quát cần duyệt; r: bộ ghi lại từng bước thực thi.
    @Override
    public final List<String> traverse(GeneralTree<?> tree, StepRecorder r) {
        // Trường hợp cây rỗng thì ghi thông báo và trả về danh sách rỗng.
        if (tree.isEmpty()) {
            r.record(new Step(StepType.INFO, "Cây rỗng: danh sách duyệt rỗng."));
            return new ArrayList<String>();
        }
        // ctx: ngữ cảnh dùng chung giữ bộ ghi bước, ảnh chụp cây và dãy nhãn kết quả.
        // Chụp ảnh cây, chạy đệ quy của lớp con rồi ghi bước kết thúc.
        StepContext ctx = new StepContext(r, tree.snapshot());
        walk(tree.getRoot(), ctx);
        finish(ctx);
        // Trả về bản sao dãy nhãn đã duyệt.
        return new ArrayList<String>(ctx.getOutput());
    }

    // Duyệt cây nhị phân, ghi từng bước và trả về danh sách nhãn.
    // tree: cây nhị phân cần duyệt; r: bộ ghi lại từng bước thực thi.
    @Override
    public final List<String> traverse(BinaryTree<?> tree, StepRecorder r) {
        // Trường hợp cây rỗng thì ghi thông báo và trả về danh sách rỗng.
        if (tree.isEmpty()) {
            r.record(new Step(StepType.INFO, "Cây rỗng: danh sách duyệt rỗng."));
            return new ArrayList<String>();
        }
        // ctx: ngữ cảnh dùng chung giữ bộ ghi bước, ảnh chụp cây và dãy nhãn kết quả.
        // Chụp ảnh cây, chạy đệ quy của lớp con rồi ghi bước kết thúc.
        StepContext ctx = new StepContext(r, tree.snapshot());
        walk(tree.getRoot(), ctx);
        finish(ctx);
        // Trả về bản sao dãy nhãn đã duyệt.
        return new ArrayList<String>(ctx.getOutput());
    }

    // Duyệt đệ quy trên cây tổng quát theo thứ tự riêng của lớp con.
    protected abstract void walk(GeneralTreeNode<?> node, StepContext ctx);

    // Duyệt đệ quy trên cây nhị phân theo thứ tự riêng của lớp con.
    protected abstract void walk(BinaryNode<?> node, StepContext ctx);

    // Ghi bước tổng kết chứa toàn bộ dãy nhãn kết quả.
    protected void finish(StepContext ctx) {
        // Ghi bước OUTPUT với tên phép duyệt và chuỗi kết quả.
        ctx.record(StepType.OUTPUT, -1, getName() + ": " + join(ctx.getOutput()), Step.NO_LINE);
    }

    // Kiểm tra nút nhị phân có rỗng (null hoặc nút NIL cây đỏ-đen) hay không.
    protected static boolean isEmpty(BinaryNode<?> node) {
        // Coi null và nút NIL lính canh đều là nhánh rỗng.
        return node == null || (node instanceof RBNode && ((RBNode<?>) node).isNil());
    }

    // Ghép danh sách nhãn thành một chuỗi cách nhau bởi dấu cách.
    protected static String join(List<String> labels) {
        // Nối từng nhãn bằng khoảng trắng.
        return String.join(" ", labels);
    }

    // Lấy chuỗi nhãn hiển thị của nút cây tổng quát.
    protected static String labelOf(GeneralTreeNode<?> node) {
        // Chuyển nhãn của nút sang chuỗi.
        return String.valueOf(node.getLabel());
    }

    // Lấy chuỗi nhãn hiển thị của nút cây nhị phân.
    protected static String labelOf(BinaryNode<?> node) {
        // Chuyển nhãn của nút sang chuỗi.
        return String.valueOf(node.getLabel());
    }
}