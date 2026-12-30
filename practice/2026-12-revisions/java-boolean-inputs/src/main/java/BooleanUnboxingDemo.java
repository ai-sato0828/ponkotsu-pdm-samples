class BooleanUnboxingDemo {
    public static void main(String[] args) {
        Boolean enabled = null;

        if (args.length == 0) {
            if (enabled) { // 引数なし：ここでNullPointerException
                System.out.println("実行");
            }
        } else {
            boolean copied = enabled; // assign指定：ここでNullPointerException
            System.out.println(copied);
        }
    }
}
