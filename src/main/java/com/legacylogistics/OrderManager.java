package com.legacylogistics;

import com.legacylogistics.model.*;

/**
 * 注文管理クラス（神クラス）
 * 
 * このクラスは注文処理に関する全ての責務を持っている。
 * バリデーション、在庫確認、価格計算、決済、配送、メール送信...全部ここ。
 * 
 * リファクタリングしたいけど、動いてるから触りたくない。
 * 新しい機能追加するたびにこのクラスが肥大化していく...
 * 
 * TODO: いつかリファクタリングする（多分やらない）
 * 
 * @author 田中（2024/03）
 */
public class OrderManager {
    
    /**
     * 注文処理のメインメソッド
     * 
     * このメソッドで全部やる。長いけど、まあ動いてるからヨシ！
     * ネストも深いけど、とりあえず動くから問題ない（はず）
     * 
     * @param order 注文オブジェクト
     * @return 処理が成功したらtrue、失敗したらfalse
     */
    public boolean processOrder(Order order) {
        System.out.println("\n========================================");
        System.out.println("注文処理開始: " + order.getOrderId());
        System.out.println("========================================\n");
        
        // ログ書き込み（staticメソッド便利）
        LogWriter.info("注文処理開始: " + order.getOrderId());
        
        try {
            // ========================================
            // Step 1: 入力バリデーション
            // ========================================
            System.out.println("[Step 1] 入力チェック中...");
            
            if (order == null) {
                System.out.println("ERROR: 注文オブジェクトがnullです");
                LogWriter.error("注文オブジェクトがnull");
                return false;
            }
            
            if (order.getCustomer() == null) {
                System.out.println("ERROR: 顧客情報がありません");
                LogWriter.error("顧客情報がnull: " + order.getOrderId());
                return false;
            }
            
            if (order.getItems() == null || order.getItems().isEmpty()) {
                System.out.println("ERROR: 注文商品がありません");
                LogWriter.error("注文商品が空: " + order.getOrderId());
                return false;
            }
            
            // メールアドレスチェック（簡易版）
            String email = order.getCustomer().getEmail();
            if (email == null || !email.contains("@")) {
                System.out.println("ERROR: メールアドレスが不正です: " + email);
                LogWriter.error("不正なメールアドレス: " + email);
                return false;
            }
            
            System.out.println("入力チェックOK");
            
            // ========================================
            // Step 2: 在庫確認と引当
            // ========================================
            System.out.println("\n[Step 2] 在庫確認中...");
            
            // 全商品の在庫をチェック（まず確認だけ）
            for (OrderItem item : order.getItems()) {
                String productId = item.getProductId();
                int quantity = item.getQuantity();
                
                if (quantity <= 0) {
                    System.out.println("ERROR: 数量が不正です: " + productId);
                    LogWriter.error("不正な数量: " + productId + " qty=" + quantity);
                    return false;
                }
                
                // staticメソッドで在庫確認（便利だから使ってる）
                if (!InventorySystem.checkStock(productId)) {
                    System.out.println("ERROR: 在庫切れです: " + productId);
                    LogWriter.error("在庫切れ: " + productId);
                    
                    // 在庫切れメールを送る（新しくインスタンス作る）
                    EmailService emailService = new EmailService();
                    emailService.send(
                        order.getCustomer().getEmail(),
                        "在庫切れのお知らせ",
                        "申し訳ございません。商品 " + productId + " は在庫切れです。"
                    );
                    
                    return false;
                }
                
                // 在庫数チェック
                int stockLevel = InventorySystem.getStockLevel(productId);
                if (stockLevel < quantity) {
                    System.out.println("ERROR: 在庫不足です: " + productId 
                        + " (在庫:" + stockLevel + " 必要:" + quantity + ")");
                    LogWriter.error("在庫不足: " + productId);
                    return false;
                }
            }
            
            // 在庫引当実行
            for (OrderItem item : order.getItems()) {
                boolean reduced = InventorySystem.reduceStock(
                    item.getProductId(), 
                    item.getQuantity()
                );
                
                if (!reduced) {
                    // 引当失敗...どうする? とりあえずエラー返す
                    // TODO: ロールバック処理を実装する（後回し）
                    System.out.println("ERROR: 在庫引当に失敗: " + item.getProductId());
                    LogWriter.error("在庫引当失敗: " + item.getProductId());
                    return false;
                }
            }
            
            System.out.println("在庫確認OK、引当完了");
            
            // ========================================
            // Step 3: 価格計算
            // ========================================
            System.out.println("\n[Step 3] 価格計算中...");
            
            double subtotal = 0.0;
            
            // 商品小計を計算
            for (OrderItem item : order.getItems()) {
                double itemTotal = item.getPrice() * item.getQuantity();
                subtotal += itemTotal;
                System.out.println("  " + item.getProductName() 
                    + ": ¥" + item.getPrice() + " x " + item.getQuantity() 
                    + " = ¥" + itemTotal);
            }
            
            System.out.println("小計: ¥" + subtotal);
            
            // 会員ランク割引を適用（グローバルシングルトンから取得）
            AppConfig config = AppConfig.getInstance();
            double discount = 0.0;
            MemberRank rank = order.getCustomer().getMemberRank();
            
            if (rank != null) {
                if (rank == MemberRank.VIP) {
                    discount = subtotal * config.vipDiscountRate;
                    System.out.println("VIP割引: -¥" + discount 
                        + " (" + (config.vipDiscountRate * 100) + "%)");
                } else if (rank == MemberRank.PREMIUM) {
                    discount = subtotal * config.premiumDiscountRate;
                    System.out.println("プレミアム割引: -¥" + discount 
                        + " (" + (config.premiumDiscountRate * 100) + "%)");
                } else {
                    System.out.println("一般会員: 割引なし");
                }
            }
            
            // キャンペーン割引（グローバル状態で管理してる）
            double campaignDiscount = 0.0;
            if (config.campaignActive) {
                campaignDiscount = subtotal * config.campaignDiscountRate;
                System.out.println("キャンペーン割引: -¥" + campaignDiscount 
                    + " (" + (config.campaignDiscountRate * 100) + "%)");
            }
            
            // 送料計算（新しくインスタンス作る）
            ShippingService shippingService = new ShippingService();
            double shippingFee = shippingService.calculateShippingFee(subtotal);
            System.out.println("送料: ¥" + shippingFee);
            
            // 税込合計
            double afterDiscount = subtotal - discount - campaignDiscount;
            double totalBeforeTax = afterDiscount + shippingFee;
            double tax = totalBeforeTax * config.taxRate;
            double totalAmount = totalBeforeTax + tax;
            
            System.out.println("税額: ¥" + tax + " (" + (config.taxRate * 100) + "%)");
            System.out.println("請求金額合計: ¥" + totalAmount);
            
            // 注文オブジェクトに金額をセット
            order.setTotalAmount(totalAmount);
            
            // ========================================
            // Step 4: 決済処理
            // ========================================
            System.out.println("\n[Step 4] 決済処理中...");
            
            // クレジットカード番号（本当はフォームから取得するけど、ここではダミー）
            String cardNumber = "4111111111111111";  // テスト用カード番号
            
            // 決済ゲートウェイを生成（ここでnew！）
            PaymentGateway paymentGateway = new PaymentGateway();
            boolean paymentSuccess = paymentGateway.processPayment(cardNumber, totalAmount);
            
            if (!paymentSuccess) {
                System.out.println("ERROR: 決済に失敗しました");
                LogWriter.error("決済失敗: " + order.getOrderId());
                
                // 決済失敗したら在庫を戻す（ロールバック的な）
                System.out.println("在庫を戻しています...");
                for (OrderItem item : order.getItems()) {
                    InventorySystem.addStock(item.getProductId(), item.getQuantity());
                }
                
                // エラーメール送信
                EmailService errorMailService = new EmailService();
                errorMailService.sendErrorNotification(
                    order.getOrderId(), 
                    "決済処理に失敗しました"
                );
                
                return false;
            }
            
            System.out.println("決済完了");
            
            // ========================================
            // Step 5: 配送手配
            // ========================================
            System.out.println("\n[Step 5] 配送手配中...");
            
            String trackingNumber = shippingService.arrangeShipping(order);
            System.out.println("配送伝票番号: " + trackingNumber);
            
            // ========================================
            // Step 6: メール送信
            // ========================================
            System.out.println("\n[Step 6] 確認メール送信中...");
            
            // メールサービスを生成（またnew）
            EmailService emailService = new EmailService();
            // この処理は遅い（Thread.sleep(2000)が入ってる）
            emailService.sendOrderCompletionEmail(
                order.getCustomer().getEmail(),
                order.getOrderId(),
                totalAmount
            );
            
            System.out.println("メール送信完了");
            
            // ========================================
            // Step 7: CSV出力
            // ========================================
            System.out.println("\n[Step 7] CSV出力中...");
            
            CsvExporter csvExporter = new CsvExporter();
            csvExporter.exportOrder(order);
            csvExporter.exportOrderDetails(order);
            
            System.out.println("CSV出力完了");
            
            // ========================================
            // Step 8: ステータス更新
            // ========================================
            order.setStatus("COMPLETED");
            LogWriter.info("注文処理完了: " + order.getOrderId());
            
            System.out.println("\n========================================");
            System.out.println("注文処理が正常に完了しました！");
            System.out.println("注文ID: " + order.getOrderId());
            System.out.println("合計金額: ¥" + totalAmount);
            System.out.println("========================================\n");
            
            return true;
            
        } catch (Exception e) {
            // 例外が発生したら...まあエラーログ出して終わり
            System.out.println("ERROR: 予期しないエラーが発生しました");
            e.printStackTrace();
            LogWriter.error("予期しないエラー: " + order.getOrderId() + " - " + e.getMessage());
            
            // ステータスを失敗に
            order.setStatus("FAILED");
            
            return false;
        }
    }
    
    /**
     * 注文キャンセル（未実装）
     * TODO: いつか実装する
     */
    public boolean cancelOrder(String orderId) {
        System.out.println("注文キャンセル機能は未実装です");
        return false;
    }
    
    /**
     * 注文状況確認（適当な実装）
     */
    public String getOrderStatus(String orderId) {
        // TODO: DBから取得するべきだけど、面倒なので固定値
        return "処理中";
    }
}
