package treeviz.util;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import treeviz.exception.InvalidInputException;
import treeviz.exception.InvalidTreeStructureException;
import treeviz.model.BinaryNode;
import treeviz.model.BinaryTree;
import treeviz.model.GeneralTree;
import treeviz.model.GeneralTreeNode;

// Phân tích chuỗi nhập thành danh sách khoá, cây tổng quát hoặc cây nhị phân.
public final class TreeTextParser {

    // Giá trị khoá nguyên nhỏ nhất được chấp nhận.
    public static final int MIN_KEY = -999;

    // Giá trị khoá nguyên lớn nhất được chấp nhận.
    public static final int MAX_KEY = 999;

    // Số lượng khoá tối đa trong một danh sách khoá.
    public static final int MAX_KEYS = 31;

    // Số nút tối đa cho phép của cây tổng quát.
    public static final int MAX_GENERAL_NODES = 40;

    // Số nút tối đa cho phép của cây nhị phân.
    public static final int MAX_BINARY_NODES = 31;

    // Độ dài ký tự tối đa của một nhãn nút chữ/số.
    public static final int MAX_LABEL_LENGTH = 3;

    // Ký tự đánh dấu nhánh con rỗng trong cây nhị phân.
    public static final char EMPTY_MARK = '#';

    // Chặn khởi tạo đối tượng vì chỉ dùng các phương thức tĩnh.
    private TreeTextParser() {
    }

    // Đọc chuỗi thành danh sách các khoá số nguyên hợp lệ.
    public static List<Integer> parseKeyList(String text) throws InvalidInputException {
        // scanner: bộ quét chuỗi đầu vào; keys: danh sách các khoá nguyên đã đọc hợp lệ.
        TextScanner scanner = new TextScanner(requireText(text));
        List<Integer> keys = new ArrayList<Integer>();
        scanner.skipSeparators();
        // Đọc từng token, chuyển sang số nguyên và kiểm tra miền giá trị.
        while (!scanner.atEnd()) {
            // start: vị trí bắt đầu token để báo lỗi chính xác; token: chuỗi khoá thô; key: giá trị nguyên.
            int start = scanner.position();
            String token = scanner.readToken();
            int key = parseNumber(token, start);
            // Báo lỗi nếu khoá vượt khỏi khoảng [MIN_KEY, MAX_KEY].
            if (key < MIN_KEY || key > MAX_KEY) {
                throw new InvalidInputException("Khoá " + key + " nằm ngoài khoảng ["
                        + MIN_KEY + ", " + MAX_KEY + "]", start);
            }
            // Thêm khoá vào danh sách và kiểm tra giới hạn số lượng.
            keys.add(key);
            if (keys.size() > MAX_KEYS) {
                throw new InvalidInputException("Nhiều hơn " + MAX_KEYS + " khoá", start);
            }
            scanner.skipSeparators();
        }
        return keys;
    }

    // Đọc chuỗi dạng ngoặc thành cây tổng quát.
    public static GeneralTree<String> parseGeneralTree(String text) throws InvalidInputException {
        // Đọc nhãn gốc, phân tích đệ quy các con rồi kiểm tra hết chuỗi.
        TextScanner scanner = new TextScanner(requireText(text));
        GeneralTree<String> tree = new GeneralTree<String>();
        GeneralTreeNode<String> root = tree.setRoot(scanner.readLabel(MAX_LABEL_LENGTH));
        parseGeneralChildren(scanner, tree, root);
        requireEnd(scanner);
        return tree;
    }

    // Đọc chuỗi dạng ngoặc (dùng # cho con rỗng) thành cây nhị phân.
    public static BinaryTree<String> parseBinaryTree(String text) throws InvalidInputException {
        // Kiểm tra nút gốc không được là dấu con rỗng '#'.
        TextScanner scanner = new TextScanner(requireText(text));
        if (scanner.peek() == EMPTY_MARK) {
            throw new InvalidInputException("Gốc của cây không được là con rỗng '#'", scanner.position());
        }
        // Tạo gốc, phân tích đệ quy hai nhánh con rồi kiểm tra hết chuỗi.
        BinaryTree<String> tree = new BinaryTree<String>();
        BinaryNode<String> root = tree.createRoot(scanner.readLabel(MAX_LABEL_LENGTH));
        parseBinaryChildren(scanner, tree, root);
        requireEnd(scanner);
        return tree;
    }

    // Đọc chuỗi theo mức (dùng # cho ô trống) thành cây nhị phân.
    public static BinaryTree<String> parseLevelOrder(String text) throws InvalidInputException {
        // scanner: bộ quét chuỗi; start: vị trí bắt đầu token; first: token đầu tiên làm nhãn gốc.
        TextScanner scanner = new TextScanner(requireText(text));
        scanner.skipSeparators();
        int start = scanner.position();
        String first = scanner.readToken();
        if (first.equals(String.valueOf(EMPTY_MARK))) {
            throw new InvalidInputException("Gốc của cây không được là con rỗng '#'", start);
        }
        // Khởi tạo cây với nút gốc đã kiểm tra nhãn hợp lệ.
        BinaryTree<String> tree = new BinaryTree<String>();
        tree.createRoot(checkLabel(first, start));

        // waiting: hàng đợi các nút đang chờ được gắn đủ con trái và con phải.
        // nextIsLeft: cờ cho biết token tiếp theo gắn vào con trái (true) hay con phải (false).
        Queue<BinaryNode<String>> waiting = new LinkedList<BinaryNode<String>>();
        waiting.add(tree.getRoot());
        boolean nextIsLeft = true;
        scanner.skipSeparators();
        // Lần lượt đọc từng token để gắn vào vị trí con trái/phải của nút đầu hàng đợi.
        while (!scanner.atEnd()) {
            // start: vị trí token hiện tại; token: nhãn nút con hoặc dấu '#'.
            start = scanner.position();
            String token = scanner.readToken();
            // Báo lỗi nếu không còn nút cha nào trong hàng đợi để gắn thêm.
            if (waiting.isEmpty()) {
                throw new InvalidInputException("Nhãn \"" + token + "\" không còn nút cha nào để gắn vào", start);
            }
            // parent: nút cha đang đứng đầu hàng đợi; child: nút con mới vừa gắn vào parent.
            BinaryNode<String> parent = waiting.peek();
            if (!token.equals(String.valueOf(EMPTY_MARK))) {
                BinaryNode<String> child = attach(tree, parent, checkLabel(token, start), nextIsLeft, start);
                waiting.add(child);
            }
            // Sau khi đã xét xong cả con trái và con phải thì bỏ nút cha khỏi hàng đợi.
            if (!nextIsLeft) {
                waiting.remove();
            }
            nextIsLeft = !nextIsLeft;
            scanner.skipSeparators();
        }
        return tree;
    }

    // ----- Các phương thức phụ trợ (private) -----

    // Đệ quy đọc danh sách nút con trong cặp ngoặc của cây tổng quát.
    private static void parseGeneralChildren(TextScanner scanner, GeneralTree<String> tree,
                                             GeneralTreeNode<String> node) throws InvalidInputException {
        // Không có dấu '(' nghĩa là nút lá nên dừng lại.
        if (scanner.peek() != '(') {
            return;
        }
        // Tiêu thụ '(' rồi lặp đọc từng nút con cách nhau bởi dấu phẩy.
        scanner.advance();
        while (true) {
            // start: vị trí bắt đầu nhãn con; child: nút con vừa thêm vào node.
            int start = scanner.position();
            GeneralTreeNode<String> child = tree.addChild(node, scanner.readLabel(MAX_LABEL_LENGTH));
            // Kiểm tra giới hạn số nút tối đa của cây tổng quát.
            if (tree.size() > MAX_GENERAL_NODES) {
                throw new InvalidInputException("Cây có nhiều hơn " + MAX_GENERAL_NODES + " nút", start);
            }
            // Phân tích tiếp cây con của nút vừa thêm.
            parseGeneralChildren(scanner, tree, child);
            // c: ký tự phân cách kế tiếp đang xem trước (',' để đọc con tiếp hoặc ')' để đóng ngoặc).
            char c = scanner.peek();
            if (c == ',') {
                scanner.advance();
            } else if (c == ')') {
                scanner.advance();
                return;
            } else {
                throw new InvalidInputException("Cần ',' hoặc ')' sau một nút con", scanner.position());
            }
        }
    }

    // Đọc cặp con trái và con phải trong ngoặc của nút cây nhị phân.
    private static void parseBinaryChildren(TextScanner scanner, BinaryTree<String> tree,
                                            BinaryNode<String> node) throws InvalidInputException {
        // Không có dấu '(' nghĩa là nút lá nên dừng lại.
        if (scanner.peek() != '(') {
            return;
        }
        // Tiêu thụ '(' rồi đọc vị trí con trái.
        scanner.advance();
        parseBinarySlot(scanner, tree, node, true);
        // Báo lỗi nếu đóng ngoặc sớm khi mới có 1 con.
        if (scanner.peek() == ')') {
            throw new InvalidInputException("Mỗi ngoặc của cây nhị phân cần đúng 2 con (dùng # cho con rỗng)",
                    scanner.position());
        }
        // Đọc dấu phẩy, vị trí con phải rồi dấu đóng ngoặc ')'.
        scanner.expect(',');
        parseBinarySlot(scanner, tree, node, false);
        scanner.expect(')');
    }

    // Đọc một vị trí con của cây nhị phân: '#' nếu rỗng hoặc cây con mới.
    // left: true nếu đang đọc nhánh con trái, false nếu là nhánh con phải.
    private static void parseBinarySlot(TextScanner scanner, BinaryTree<String> tree,
                                        BinaryNode<String> parent, boolean left) throws InvalidInputException {
        // Gặp '#' thì tiêu thụ và để nhánh con trống.
        if (scanner.peek() == EMPTY_MARK) {
            scanner.advance();
            return;
        }
        // start: vị trí bắt đầu nhãn con; child: nút con vừa gắn vào parent.
        int start = scanner.position();
        BinaryNode<String> child = attach(tree, parent, scanner.readLabel(MAX_LABEL_LENGTH), left, start);
        parseBinaryChildren(scanner, tree, child);
    }

    // Gắn nút con trái/phải vào parent và kiểm tra giới hạn số nút.
    // left: true để gắn con trái, false để gắn con phải; position: vị trí ký tự dùng khi báo lỗi.
    private static BinaryNode<String> attach(BinaryTree<String> tree, BinaryNode<String> parent, String label,
                                             boolean left, int position) throws InvalidInputException {
        // child: nút con mới được thêm vào cây.
        BinaryNode<String> child;
        try {
            if (left) {
                child = tree.addLeft(parent, label);
            } else {
                child = tree.addRight(parent, label);
            }
        } catch (InvalidTreeStructureException e) {
            throw new InvalidInputException(e.getMessage(), position, e);
        }
        // Báo lỗi nếu tổng số nút vượt quá MAX_BINARY_NODES.
        if (tree.size() > MAX_BINARY_NODES) {
            throw new InvalidInputException("Cây có nhiều hơn " + MAX_BINARY_NODES + " nút", position);
        }
        return child;
    }

    // Chuyển token sang số nguyên và báo lỗi nếu định dạng không hợp lệ.
    private static int parseNumber(String token, int position) throws InvalidInputException {
        // Thử phân tích số nguyên; ném InvalidInputException nếu sai định dạng.
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("\"" + token + "\" không phải số nguyên", position, e);
        }
    }

    // Kiểm tra một token độc lập có phải nhãn nút hợp lệ hay không.
    private static String checkLabel(String token, int position) throws InvalidInputException {
        // one: bộ quét cục bộ chạy riêng trên token; label: nhãn hợp lệ đọc được từ token.
        TextScanner one = new TextScanner(token);
        String label;
        try {
            label = one.readLabel(MAX_LABEL_LENGTH);
        } catch (InvalidInputException e) {
            throw new InvalidInputException("Nhãn \"" + token + "\" không hợp lệ", position, e);
        }
        // Báo lỗi nếu sau nhãn vẫn còn ký tự thừa trong token.
        if (!one.atEnd()) {
            throw new InvalidInputException("Nhãn \"" + token + "\" không hợp lệ", position);
        }
        return label;
    }

    // Đảm bảo chuỗi đầu vào không null và không chỉ gồm khoảng trắng.
    private static String requireText(String text) throws InvalidInputException {
        // Báo lỗi ngay nếu người dùng chưa nhập nội dung.
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException("Chưa nhập dữ liệu");
        }
        return text;
    }

    // Đảm bảo bộ quét đã đến cuối chuỗi, không còn ký tự thừa.
    private static void requireEnd(TextScanner scanner) throws InvalidInputException {
        // Báo lỗi tại vị trí hiện tại nếu vẫn còn ký tự chưa đọc.
        if (!scanner.atEnd()) {
            throw new InvalidInputException("Thừa ký tự sau khi đã đọc xong cây", scanner.position());
        }
    }
}