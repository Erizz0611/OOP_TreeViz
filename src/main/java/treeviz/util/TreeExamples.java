package treeviz.util;

// Tạo chuỗi ví dụ có đúng n nút để dùng khi nhập cây.
// Các chuỗi đều được TreeTextParser đọc: cây thường, cây nhị phân và dãy khóa.
public final class TreeExamples {

    // Số nút ít nhất.
    public static final int MIN_NODES = 1;

    // Số nút nhiều nhất.
    public static final int MAX_NODES = 10;

    // Khóa ví dụ cho cây nhị phân tìm kiếm, lấy n khóa đầu để tạo cây khá cân đối.
    private static final int[] SEARCH_KEYS = {50, 30, 70, 20, 40, 60, 80, 10, 35, 65};

    // Khóa ví dụ cho cây đỏ-đen, có đoạn tăng dần để minh họa phép xoay và đổi màu.
    private static final int[] RED_BLACK_KEYS = {10, 20, 30, 15, 25, 5, 1, 40, 35, 50};

    private TreeExamples() {
        // Lớp tiện ích: không cho tạo đối tượng.
    }

    // Tạo cây thường dạng ngoặc; nút i có các con 3i+1, 3i+2, 3i+3 nếu nhỏ hơn n.
    // Ví dụ n = 7: a(b(e, f, g), c, d).
    public static String generalTree(int n) {
        checkCount(n);
        return generalNode(0, n);
    }

    // Tạo cây nhị phân hoàn chỉnh theo mức với n nhãn từ A trở đi.
    // Ví dụ n = 7: A B C D E F G.
    public static String binaryTree(int n) {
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

    // Tạo dãy n khóa cho cây nhị phân tìm kiếm.
    // Ví dụ n = 7: 50 30 70 20 40 60 80.
    public static String searchTreeKeys(int n) {
        checkCount(n);
        return firstKeys(SEARCH_KEYS, n);
    }

    // Tạo dãy n khóa cho cây đỏ-đen.
    // Ví dụ n = 6: 10 20 30 15 25 5.
    public static String redBlackKeys(int n) {
        checkCount(n);
        return firstKeys(RED_BLACK_KEYS, n);
    }

    // Tạo nhãn nút i và đệ quy tạo các nút con.
    private static String generalNode(int i, int n) {
        StringBuilder sb = new StringBuilder();
        sb.append((char) ('a' + i));
        boolean hasChild = false;
        for (int c = 3 * i + 1; c <= 3 * i + 3 && c < n; c++) {
            sb.append(hasChild ? ", " : "(");
            sb.append(generalNode(c, n));
            hasChild = true;
        }
        if (hasChild) {
            sb.append(')');
        }
        return sb.toString();
    }

    private static String firstKeys(int[] keys, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(keys[i]);
        }
        return sb.toString();
    }

    private static void checkCount(int n) {
        if (n < MIN_NODES || n > MAX_NODES) {
            throw new IllegalArgumentException("Số nút phải từ " + MIN_NODES + " đến " + MAX_NODES);
        }
    }
}