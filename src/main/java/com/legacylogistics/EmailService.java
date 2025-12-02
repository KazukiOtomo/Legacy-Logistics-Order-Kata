package com.legacylogistics;

/**
 * メール送信サービス
 * SMTP設定とかベタ書きだけど、まあいいでしょ
 */
public class EmailService {
    
    // SMTP設定（ハードコード、本番環境でもこのまま...）
    private static final String SMTP_HOST = "smtp.example.com";
    private static final int SMTP_PORT = 587;
    private static final String SMTP_USER = "noreply@legacylogistics.com";
    private static final String SMTP_PASSWORD = "P@ssw0rd123";  // パスワードべた書き、やばい
    
    /**
     * メール送信
     * ネットワーク遅延があるから遅い、でも仕方ない
     */
    public void send(String to, String subject, String body) {
        System.out.println("=== メール送信開始 ===");
        System.out.println("To: " + to);
        System.out.println("Subject: " + subject);
        System.out.println("Body: " + body);
        
        try {
            // メール送信は遅いのでスリープで再現（本当はSMTPライブラリ使う）
            System.out.println("メール送信中...");
            Thread.sleep(2000);  // 2秒待つ、ネットワーク遅延のシミュレート
            
            // TODO: 実際のメール送信処理を実装する
            // JavaMailとか使えばいいんだけど、依存関係増やしたくなかった
            
            System.out.println("メール送信完了！");
            
        } catch (InterruptedException e) {
            // スリープ中断されたら...まあ無視でいいか
            System.out.println("メール送信が中断されました");
            Thread.currentThread().interrupt();  // 一応フラグは戻しとく
        }
        
        System.out.println("======================");
    }
    
    /**
     * 注文完了メール送信（専用メソッド）
     */
    public void sendOrderCompletionEmail(String customerEmail, String orderId, double totalAmount) {
        String subject = "【受注完了】ご注文ありがとうございます（注文番号: " + orderId + "）";
        String body = String.format(
            "この度はご注文いただき、誠にありがとうございます。\n\n" +
            "注文番号: %s\n" +
            "ご請求金額: ¥%,.0f\n\n" +
            "商品の発送準備ができ次第、改めてご連絡いたします。\n\n" +
            "今後ともよろしくお願いいたします。",
            orderId, totalAmount
        );
        
        send(customerEmail, subject, body);
    }
    
    /**
     * エラー通知メール（管理者向け）
     */
    public void sendErrorNotification(String orderId, String errorMessage) {
        // 管理者メールアドレスもハードコード
        String adminEmail = "admin@legacylogistics.com";
        String subject = "【エラー】注文処理失敗: " + orderId;
        String body = "注文処理中にエラーが発生しました。\n\n" +
                     "注文番号: " + orderId + "\n" +
                     "エラー内容: " + errorMessage;
        
        send(adminEmail, subject, body);
    }
}
