package com.legacylogistics;

/**
 * 決済ゲートウェイ
 * 本当は外部ライブラリ使いたかったけど時間なかった
 */
public class PaymentGateway {
    
    // 決済APIのエンドポイント（本番も開発も同じURL...やばいけど動いてるからヨシ）
    private static final String PAYMENT_API_ENDPOINT = "https://payment.example.com/api/charge";
    
    /**
     * 決済処理
     * @param cardNumber クレジットカード番号
     * @param amount 金額
     * @return 成功したらtrue
     */
    public boolean processPayment(String cardNumber, double amount) {
        // 入力チェック（適当）
        if (cardNumber == null || cardNumber.isEmpty()) {
            System.out.println("ERROR: カード番号が空です");
            return false;
        }
        
        if (amount <= 0) {
            System.out.println("ERROR: 金額が不正です: " + amount);
            return false;
        }
        
        // カード番号の簡易バリデーション（最低限）
        if (cardNumber.length() < 13 || cardNumber.length() > 19) {
            System.out.println("ERROR: カード番号の桁数が不正です");
            return false;
        }
        
        // 数字チェック
        try {
            Long.parseLong(cardNumber);  // 数字かどうか確認
        } catch (NumberFormatException e) {
            System.out.println("ERROR: カード番号は数字のみです");
            return false;
        }
        
        // TODO: 本当はここで外部APIを呼ぶべきだけど、面倒なのでシミュレート
        // 実際の実装では HttpClient とか使う
        System.out.println("決済API呼び出し: " + PAYMENT_API_ENDPOINT);
        System.out.println("  カード: " + maskCardNumber(cardNumber));
        System.out.println("  金額: ¥" + String.format("%.0f", amount));
        
        // テスト用の特殊カード番号で失敗をシミュレート
        if (cardNumber.equals("4111111111111111")) {
            System.out.println("決済承認: OK");
            return true;
        } else if (cardNumber.startsWith("9999")) {
            System.out.println("決済失敗: カード会社により拒否されました");
            return false;
        } else {
            // その他は成功扱い（適当）
            System.out.println("決済承認: OK");
            return true;
        }
    }
    
    /**
     * カード番号マスク処理（下4桁以外を隠す）
     */
    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() <= 4) {
            return "****";
        }
        int maskLength = cardNumber.length() - 4;
        String masked = "*".repeat(maskLength);
        return masked + cardNumber.substring(maskLength);
    }
    
    /**
     * 返金処理（まだ実装してない、TODO）
     */
    public boolean refund(String transactionId, double amount) {
        System.out.println("返金処理は未実装です");
        return false;
    }
}
