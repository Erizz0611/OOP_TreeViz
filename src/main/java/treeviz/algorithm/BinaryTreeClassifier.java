package treeviz.algorithm;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import treeviz.model.BinaryNode;
import treeviz.model.BinaryTree;

// Phân loại cây nhị phân theo ba tính chất: đầy đủ, hoàn chỉnh và cân đối.
public final class BinaryTreeClassifier {

    // Chặn khởi tạo đối tượng vì chỉ dùng các phương thức tĩnh.
    private BinaryTreeClassifier() {
    }

    // Trả về true nếu cây nhị phân là cây đầy đủ.
    public static boolean isFull(BinaryTree<?> tree) {
        // Kiểm tra tính chất đầy đủ và lấy cờ kết quả.
        return checkFull(tree).isSatisfied();
    }

    // Trả về true nếu cây nhị phân là cây hoàn chỉnh.
    public static boolean isComplete(BinaryTree<?> tree) {
        // Kiểm tra tính chất hoàn chỉnh và lấy cờ kết quả.
        return checkComplete(tree).isSatisfied();
    }

    // Trả về true nếu cây nhị phân cân đối tại mọi nút.
    public static boolean isBalanced(BinaryTree<?> tree) {
        // Kiểm tra tính chất cân đối và lấy cờ kết quả.
        return checkBalanced(tree).isSatisfied();
    }

    // Kiểm tra cây đầy đủ và thu thập các nút vi phạm.
    public static ClassificationResult checkFull(BinaryTree<?> tree) {
        // bad: danh sách id các nút vi phạm tính chất đầy đủ (dùng để tô sáng).
        List<Integer> bad = new ArrayList<Integer>();
        if (tree.isEmpty()) {
            return new ClassificationResult(true, "Cây rỗng được coi là đầy đủ.", bad);
        }
        // h: chiều cao toàn cây (lá có chiều cao 1).
        // oneChild: nhãn các nút trong chỉ có 1 con; shallowLeaves: nhãn các lá chưa đạt độ sâu h.
        int h = TreeMetrics.height(tree.getRoot());
        List<String> oneChild = new ArrayList<String>();
        List<String> shallowLeaves = new ArrayList<String>();
        checkFull(tree.getRoot(), 1, h, bad, oneChild, shallowLeaves);
        // Nếu không có nút vi phạm thì kết luận cây đầy đủ.
        if (bad.isEmpty()) {
            return new ClassificationResult(true, "Mọi nút trong có đúng 2 con và mọi lá cùng ở độ sâu "
                    + h + ".", bad);
        }
        // sb: bộ đệm ghép câu giải thích chi tiết các nút vi phạm.
        StringBuilder sb = new StringBuilder("Không đầy đủ.");
        if (!oneChild.isEmpty()) {
            sb.append(" Nút trong chỉ có 1 con: ").append(String.join(", ", oneChild)).append(".");
        }
        if (!shallowLeaves.isEmpty()) {
            sb.append(" Lá không ở độ sâu ").append(h).append(": ")
                    .append(String.join(", ", shallowLeaves)).append(".");
        }
        return new ClassificationResult(false, sb.toString(), bad);
    }

    // Đệ quy kiểm tra lá đúng độ sâu h và nút trong đủ 2 con.
    // depth: độ sâu của node hiện tại (gốc = 1); h: chiều cao chuẩn của toàn cây.
    // bad, oneChild, shallowLeaves: các danh sách gom id và mô tả nút vi phạm.
    private static void checkFull(BinaryNode<?> node, int depth, int h, List<Integer> bad,
                                  List<String> oneChild, List<String> shallowLeaves) {
        // Dừng khi gặp nhánh rỗng.
        if (node == null) {
            return;
        }
        // Trường hợp nút lá: ghi nhận vi phạm nếu độ sâu khác h.
        if (node.isLeaf()) {
            if (depth != h) {
                bad.add(node.getId());
                shallowLeaves.add(node.getLabel() + " (độ sâu " + depth + ")");
            }
            return;
        }
        // Trường hợp nút trong chỉ có 1 con: ghi nhận nút vi phạm.
        if (!node.hasLeft() || !node.hasRight()) {
            bad.add(node.getId());
            oneChild.add(String.valueOf(node.getLabel()));
        }
        // Tiếp tục kiểm tra đệ quy hai cây con trái và phải.
        checkFull(node.getLeft(), depth + 1, h, bad, oneChild, shallowLeaves);
        checkFull(node.getRight(), depth + 1, h, bad, oneChild, shallowLeaves);
    }

    // Kiểm tra cây hoàn chỉnh bằng duyệt theo mức, tìm nút sau ô trống.
    public static ClassificationResult checkComplete(BinaryTree<?> tree) {
        // bad: danh sách id các nút nằm sau ô trống (vi phạm tính chất hoàn chỉnh).
        List<Integer> bad = new ArrayList<Integer>();
        if (tree.isEmpty()) {
            return new ClassificationResult(true, "Cây rỗng được coi là hoàn chỉnh.", bad);
        }
        // labels: nhãn các nút vi phạm để ghép thông báo.
        // queue: hàng đợi duyệt theo mức từ trên xuống, chứa cả null đại diện cho ô trống.
        // gapSeen: cờ đánh dấu đã gặp ô trống (null) đầu tiên trong quá trình duyệt hay chưa.
        List<String> labels = new ArrayList<String>();
        Queue<BinaryNode<?>> queue = new LinkedList<BinaryNode<?>>();
        queue.add(tree.getRoot());
        boolean gapSeen = false;
        // Duyệt theo mức: mọi nút xuất hiện sau ô trống đầu tiên đều vi phạm.
        while (!queue.isEmpty()) {
            // node: nút (hoặc null nếu là ô trống) vừa lấy ra ở đầu hàng đợi.
            BinaryNode<?> node = queue.poll();
            // Gặp ô trống đầu tiên thì bật cờ đánh dấu.
            if (node == null) {
                gapSeen = true;
                continue;
            }
            // Nếu đã gặp ô trống trước đó thì nút hiện tại chưa dồn sang trái.
            if (gapSeen) {
                bad.add(node.getId());
                labels.add(String.valueOf(node.getLabel()));
            }
            // Đưa cả hai con (kể cả null) vào hàng đợi.
            queue.add(node.getLeft());
            queue.add(node.getRight());
        }
        // Trả về kết quả thoả mãn nếu không có nút nào nằm sau ô trống.
        if (bad.isEmpty()) {
            return new ClassificationResult(true, "Các mức trên đều đủ nút và các nút ở mức cuối "
                    + "dồn sang trái nhất.", bad);
        }
        // Trả về danh sách các nút vi phạm tính chất hoàn chỉnh.
        return new ClassificationResult(false, "Không hoàn chỉnh: duyệt theo mức thì các nút "
                + String.join(", ", labels) + " nằm sau một ô trống (chưa dồn sang trái).", bad);
    }

    // Kiểm tra cây cân đối tại mọi nút (độ lệch chiều cao không quá 1).
    public static ClassificationResult checkBalanced(BinaryTree<?> tree) {
        // bad: danh sách id các nút bị lệch chiều cao quá 1; details: mô tả chi tiết từng nút lệch.
        List<Integer> bad = new ArrayList<Integer>();
        List<String> details = new ArrayList<String>();
        heightAndCheck(tree.getRoot(), bad, details);
        // Nếu không có nút nào lệch quá 1 thì cây cân đối.
        if (bad.isEmpty()) {
            return new ClassificationResult(true, "Tại mọi nút, chiều cao cây con trái và cây con phải "
                    + "chênh nhau không quá 1.", bad);
        }
        // Trả về danh sách các nút bị mất cân đối.
        return new ClassificationResult(false, "Không cân đối tại: " + String.join("; ", details) + ".", bad);
    }

    // Tính chiều cao nút (lá = 1) đồng thời ghi lại các nút lệch quá 1.
    private static int heightAndCheck(BinaryNode<?> node, List<Integer> bad, List<String> details) {
        // Nút rỗng có chiều cao bằng 0.
        if (node == null) {
            return 0;
        }
        // hl, hr: chiều cao của cây con trái và cây con phải tại node.
        int hl = heightAndCheck(node.getLeft(), bad, details);
        int hr = heightAndCheck(node.getRight(), bad, details);
        // Nếu hai nhánh lệch quá 1 thì ghi nhận nút vi phạm.
        if (Math.abs(hl - hr) > 1) {
            bad.add(node.getId());
            details.add(node.getLabel() + " (trái cao " + hl + ", phải cao " + hr + ")");
        }
        // Trả về chiều cao của nút hiện tại.
        return 1 + Math.max(hl, hr);
    }
}