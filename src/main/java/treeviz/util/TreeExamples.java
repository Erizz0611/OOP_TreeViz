package treeviz.util;

// Sinh các chuỗi dữ liệu cây mẫu có đúng n nút cho từng loại cây.
public final class TreeExamples {

    // Số nút ít nhất cho phép khi tạo ví dụ.
    public static final int MIN_NODES = 1;

    // Số nút nhiều nhất cho phép khi tạo ví dụ.
    public static final int MAX_NODES = 10;

    // Dãy khoá mẫu tạo cây nhị phân tìm kiếm tương đối cân đối.
    private static final int[] SEARCH_KEYS = {50, 30, 70, 20, 40, 60, 80, 10, 35, 65};

    // Dãy khoá mẫu có đoạn tăng dần để kích hoạt xoay cây đỏ-đen.
    private static final int[] RED_BLACK_KEYS = {10, 20, 30, 15, 25, 5, 1, 40, 35, 50};

    // Chặn khởi tạo đối tượng vì chỉ dùng các phương thức tĩnh.
    private TreeExamples() {
    }

    // Tạo chuỗi cây tổng quát dạng ngoặc gồm đúng n nút.
    public static String generalTree(int n) {
        // Kiểm tra số nút hợp lệ rồi dựng đệ quy từ nút gốc 0.
        checkCount(n);
        return generalNode(0, n);
    }

    // Tạo chuỗi cây nhị phân hoàn chỉnh theo mức gồm n nhãn từ A.
    public static String binaryTree(int n) {
        // sb: bộ đệm ghép các nhãn A, B, C...; i: chỉ số thứ tự nút từ 0 đến n - 1.
        checkCount(n);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append((char) ('A' + i));
        }
        return sb.toString();
    }

    // Tạo chuỗi n khoá mẫu cho cây nhị phân tìm kiếm.
    public static String searchTreeKeys(int n) {
        // Kiểm tra số nút hợp lệ rồi lấy n khoá đầu trong SEARCH_KEYS.
        checkCount(n);
        return firstKeys(SEARCH_KEYS, n);
    }

    // Tạo chuỗi n khoá mẫu cho cây đỏ-đen.
    public static String redBlackKeys(int n) {
        // Kiểm tra số nút hợp lệ rồi lấy n khoá đầu trong RED_BLACK_KEYS.
        checkCount(n);
        return firstKeys(RED_BLACK_KEYS, n);
    }

    // Dựng chuỗi dạng ngoặc cho nút i và tối đa 3 con 3i+1..3i+3.
    // i: chỉ số nút hiện tại (0 ứng với 'a'); n: tổng số nút cần sinh.
    private static String generalNode(int i, int n) {
        // sb: bộ đệm ghép biểu thức ngoặc của cây con gốc i.
        StringBuilder sb = new StringBuilder();
        sb.append((char) ('a' + i));
        // hasChild: cờ cho biết nút i đã ghi con nào chưa (để chọn '(' hay ", ").
        // c: chỉ số của từng nút con trực tiếp (tối đa 3 con từ 3*i + 1 đến 3*i + 3).
        boolean hasChild = false;
        for (int c = 3 * i + 1; c <= 3 * i + 3 && c < n; c++) {
            sb.append(hasChild ? ", " : "(");
            sb.append(generalNode(c, n));
            hasChild = true;
        }
        // Đóng ngoặc nếu nút có ít nhất một con.
        if (hasChild) {
            sb.append(')');
        }
        return sb.toString();
    }

    // Ghép n phần tử đầu của mảng khoá thành chuỗi cách nhau bởi dấu cách.
    // keys: mảng khoá mẫu nguồn; n: số lượng khoá đầu cần lấy.
    private static String firstKeys(int[] keys, int n) {
        // sb: bộ đệm ghép chuỗi kết quả; i: chỉ số duyệt từ 0 đến n - 1.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(keys[i]);
        }
        return sb.toString();
    }

    // Kiểm tra số nút n nằm trong khoảng [MIN_NODES, MAX_NODES].
    private static void checkCount(int n) {
        // Ném ngoại lệ nếu số nút nằm ngoài giới hạn cho phép.
        if (n < MIN_NODES || n > MAX_NODES) {
            throw new IllegalArgumentException("Số nút phải từ " + MIN_NODES + " đến " + MAX_NODES);
        }
    }
}