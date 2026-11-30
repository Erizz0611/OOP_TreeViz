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

// Đọc dữ liệu cây từ chuỗi nhập, hỗ trợ danh sách khóa, cây dạng ngoặc và cây theo mức.
// Lỗi cú pháp có kèm vị trí ký tự; giao diện kiểm tra số nút được chọn.
public final class TreeTextParser {

    // Khóa nhỏ nhất được phép.
    public static final int MIN_KEY = -999;

    // Khóa lớn nhất được phép.
    public static final int MAX_KEY = 999;

    // Số khóa tối đa trong danh sách khóa.
    public static final int MAX_KEYS = 31;

    // Số nút tối đa của cây tổng quát.
    public static final int MAX_GENERAL_NODES = 40;

    // Số nút tối đa của cây nhị phân.
    public static final int MAX_BINARY_NODES = 31;

    // Số ký tự tối đa của một nhãn chữ/số.
    public static final int MAX_LABEL_LENGTH = 3;

    // Ký hiệu con rỗng trong cây nhị phân.
    public static final char EMPTY_MARK = '#';

    private TreeTextParser() {
        // Lớp tiện ích: không cho tạo đối tượng.
    }

    // Đọc danh sách khóa số nguyên, ví dụ: 50, 30 70.
    public static List<Integer> parseKeyList(String text) throws InvalidInputException {
        TextScanner scanner = new TextScanner(requireText(text));
        List<Integer> keys = new ArrayList<Integer>();
        scanner.skipSeparators();
        while (!scanner.atEnd()) {
            int start = scanner.position();
            String token = scanner.readToken();
            int key = parseNumber(token, start);
            if (key < MIN_KEY || key > MAX_KEY) {
                throw new InvalidInputException("Khoá " + key + " nằm ngoài khoảng ["
                        + MIN_KEY + ", " + MAX_KEY + "]", start);
            }
            keys.add(key);
            if (keys.size() > MAX_KEYS) {
                throw new InvalidInputException("Nhiều hơn " + MAX_KEYS + " khoá", start);
            }
            scanner.skipSeparators();
        }
        return keys;
    }

    // Đọc cây tổng quát dạng ngoặc, ví dụ: nhãn(con1, con2, ...).
    public static GeneralTree<String> parseGeneralTree(String text) throws InvalidInputException {
        TextScanner scanner = new TextScanner(requireText(text));
        GeneralTree<String> tree = new GeneralTree<String>();
        GeneralTreeNode<String> root = tree.setRoot(scanner.readLabel(MAX_LABEL_LENGTH));
        parseGeneralChildren(scanner, tree, root);
        requireEnd(scanner);
        return tree;
    }

    // Đọc cây nhị phân dạng ngoặc; dùng # cho con rỗng.
    // Ví dụ: 2(4(7, 3), 5(#, 8)).
    public static BinaryTree<String> parseBinaryTree(String text) throws InvalidInputException {
        TextScanner scanner = new TextScanner(requireText(text));
        if (scanner.peek() == EMPTY_MARK) {
            throw new InvalidInputException("Gốc của cây không được là con rỗng '#'", scanner.position());
        }
        BinaryTree<String> tree = new BinaryTree<String>();
        BinaryNode<String> root = tree.createRoot(scanner.readLabel(MAX_LABEL_LENGTH));
        parseBinaryChildren(scanner, tree, root);
        requireEnd(scanner);
        return tree;
    }

    // Đọc cây nhị phân theo mức, từ trên xuống và trái qua phải.
    // Dùng # cho vị trí trống; ví dụ: H D K B F J L A C E.
    public static BinaryTree<String> parseLevelOrder(String text) throws InvalidInputException {
        TextScanner scanner = new TextScanner(requireText(text));
        scanner.skipSeparators();
        int start = scanner.position();
        String first = scanner.readToken();
        if (first.equals(String.valueOf(EMPTY_MARK))) {
            throw new InvalidInputException("Gốc của cây không được là con rỗng '#'", start);
        }
        BinaryTree<String> tree = new BinaryTree<String>();
        tree.createRoot(checkLabel(first, start));

        // Hàng đợi các nút đang chờ được gắn con (giống duyệt theo mức).
        Queue<BinaryNode<String>> waiting = new LinkedList<BinaryNode<String>>();
        waiting.add(tree.getRoot());
        boolean nextIsLeft = true;
        scanner.skipSeparators();
        while (!scanner.atEnd()) {
            start = scanner.position();
            String token = scanner.readToken();
            if (waiting.isEmpty()) {
                throw new InvalidInputException("Nhãn \"" + token + "\" không còn nút cha nào để gắn vào", start);
            }
            BinaryNode<String> parent = waiting.peek();
            if (!token.equals(String.valueOf(EMPTY_MARK))) {
                BinaryNode<String> child = attach(tree, parent, checkLabel(token, start), nextIsLeft, start);
                waiting.add(child);
            }
            if (!nextIsLeft) {
                waiting.remove();
            }
            nextIsLeft = !nextIsLeft;
            scanner.skipSeparators();
        }
        return tree;
    }

    // ----- Các phương thức phụ trợ (private) -----

    // Đọc danh sách nút con trong ngoặc theo cách đệ quy.
    private static void parseGeneralChildren(TextScanner scanner, GeneralTree<String> tree,
                                             GeneralTreeNode<String> node) throws InvalidInputException {
        if (scanner.peek() != '(') {
            return; // nút lá
        }
        scanner.advance();
        while (true) {
            int start = scanner.position();
            GeneralTreeNode<String> child = tree.addChild(node, scanner.readLabel(MAX_LABEL_LENGTH));
            if (tree.size() > MAX_GENERAL_NODES) {
                throw new InvalidInputException("Cây có nhiều hơn " + MAX_GENERAL_NODES + " nút", start);
            }
            parseGeneralChildren(scanner, tree, child);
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

    // Đọc hai nút con trái và phải nếu có.
    private static void parseBinaryChildren(TextScanner scanner, BinaryTree<String> tree,
                                            BinaryNode<String> node) throws InvalidInputException {
        if (scanner.peek() != '(') {
            return; // nút lá
        }
        scanner.advance();
        parseBinarySlot(scanner, tree, node, true);
        if (scanner.peek() == ')') {
            throw new InvalidInputException("Mỗi ngoặc của cây nhị phân cần đúng 2 con (dùng # cho con rỗng)",
                    scanner.position());
        }
        scanner.expect(',');
        parseBinarySlot(scanner, tree, node, false);
        scanner.expect(')');
    }

    // Đọc một nút con: # nếu rỗng, hoặc một cây con.
    private static void parseBinarySlot(TextScanner scanner, BinaryTree<String> tree,
                                        BinaryNode<String> parent, boolean left) throws InvalidInputException {
        if (scanner.peek() == EMPTY_MARK) {
            scanner.advance();
            return;
        }
        int start = scanner.position();
        BinaryNode<String> child = attach(tree, parent, scanner.readLabel(MAX_LABEL_LENGTH), left, start);
        parseBinaryChildren(scanner, tree, child);
    }

    // Gắn nút con, kiểm tra giới hạn và đổi lỗi cấu trúc thành lỗi đầu vào.
    private static BinaryNode<String> attach(BinaryTree<String> tree, BinaryNode<String> parent, String label,
                                             boolean left, int position) throws InvalidInputException {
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
        if (tree.size() > MAX_BINARY_NODES) {
            throw new InvalidInputException("Cây có nhiều hơn " + MAX_BINARY_NODES + " nút", position);
        }
        return child;
    }

    // Chuyển token thành số nguyên; báo lỗi đầu vào nếu token không phải số.
    private static int parseNumber(String token, int position) throws InvalidInputException {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("\"" + token + "\" không phải số nguyên", position, e);
        }
    }

    // Kiểm tra token có phải nhãn hợp lệ hay không.
    private static String checkLabel(String token, int position) throws InvalidInputException {
        TextScanner one = new TextScanner(token);
        String label;
        try {
            label = one.readLabel(MAX_LABEL_LENGTH);
        } catch (InvalidInputException e) {
            throw new InvalidInputException("Nhãn \"" + token + "\" không hợp lệ", position, e);
        }
        if (!one.atEnd()) {
            throw new InvalidInputException("Nhãn \"" + token + "\" không hợp lệ", position);
        }
        return label;
    }

    // Báo lỗi nếu chuỗi rỗng hoặc chỉ chứa khoảng trắng.
    private static String requireText(String text) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException("Chưa nhập dữ liệu");
        }
        return text;
    }

    // Kiểm tra không còn ký tự thừa sau cây.
    private static void requireEnd(TextScanner scanner) throws InvalidInputException {
        if (!scanner.atEnd()) {
            throw new InvalidInputException("Thừa ký tự sau khi đã đọc xong cây", scanner.position());
        }
    }
}