/**
 * CSVから取り出した金額1項目を受け取る。
 * この例は桁区切りのない整数を想定する。
 */
public final class ImportService {
    public static void main(String[] args) {
        var service = new ImportService();
        String amount = args.length == 0 ? "1,200" : args[0];
        System.out.println(service.importRow(amount));
    }

    // 調査の順序は、取込の失敗から原因の変換へ。
    public int importRow(String amount) {
        // 外側に処理名を残す。
        try {
            return parseAmount(amount);
        } catch (NumberFormatException cause) {
            throw new IllegalStateException("注文CSVの取込に失敗しました", cause);
        }
    }

    private int parseAmount(String amount) {
        // この行で元の NumberFormatException が発生する。
        return Integer.parseInt(amount);
    }

    public int convertWithContext(String amount) {
        try {
            return Integer.parseInt(amount);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("注文金額の変換に失敗しました", e);
        }
    }
}
