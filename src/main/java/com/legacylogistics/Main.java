package com.legacylogistics;

import com.legacylogistics.model.*;

/**
 * メインクラス（動作確認用）
 * 
 * とりあえず正常系だけ動かして確認した。
 * エラーケースのテスト? 手動でやればいいでしょ（面倒だけど）
 * 
 * 実行方法:
 * mvn clean compile
 * mvn exec:java -Dexec.mainClass="com.legacylogistics.Main"
 * 
 * @author 田中
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  Legacy Logistics 注文処理システム");
        System.out.println("  (動いてるからヨシ！版)");
        System.out.println("==========================================\n");
        
        // ========================================
        // テストデータ準備（ハッピーパス）
        // ========================================
        
        // 顧客作成（VIP会員）
        Customer customer = new Customer(
            "C001",
            "山田太郎",
            "yamada@example.com",
            MemberRank.VIP
        );
        
        System.out.println("顧客情報:");
        System.out.println("  ID: " + customer.getCustomerId());
        System.out.println("  名前: " + customer.getName());
        System.out.println("  会員ランク: " + customer.getMemberRank());
        System.out.println();
        
        // 注文作成
        Order order = new Order("ORD-2024-0001", customer);
        
        // 商品を追加（在庫があるもの）
        OrderItem item1 = new OrderItem("P001", "ノートPC", 2, 89800);
        OrderItem item2 = new OrderItem("P002", "ワイヤレスマウス", 3, 2980);
        OrderItem item3 = new OrderItem("P003", "USB-Cケーブル", 5, 980);
        
        order.addItem(item1);
        order.addItem(item2);
        order.addItem(item3);
        
        System.out.println("注文商品:");
        for (OrderItem item : order.getItems()) {
            System.out.println("  - " + item.getProductName() 
                + " x " + item.getQuantity() 
                + " (¥" + item.getPrice() + ")");
        }
        System.out.println();
        
        // ========================================
        // 注文処理実行（神クラスのメソッド呼ぶだけ）
        // ========================================
        
        OrderManager orderManager = new OrderManager();
        boolean success = orderManager.processOrder(order);
        
        // ========================================
        // 結果表示
        // ========================================
        
        if (success) {
            System.out.println("\n✅ Order Processed Successfully!");
            System.out.println("\n最終結果:");
            System.out.println("  注文ID: " + order.getOrderId());
            System.out.println("  顧客名: " + order.getCustomer().getName());
            System.out.println("  商品数: " + order.getItems().size());
            System.out.println("  請求金額: ¥" + String.format("%.0f", order.getTotalAmount()));
            System.out.println("  ステータス: " + order.getStatus());
        } else {
            System.out.println("\n❌ Order Processing Failed!");
            System.out.println("エラーログを確認してください。");
        }
        
        System.out.println("\n==========================================");
        System.out.println("処理終了");
        System.out.println("==========================================");
        
        // ========================================
        // おまけ: 別のシナリオも試してみる?
        // ========================================
        
        // コメントアウトしてるけど、必要なら実行できる
        
        /*
        System.out.println("\n\n--- 別シナリオ: 在庫切れ商品 ---\n");
        
        Customer customer2 = new Customer(
            "C002",
            "鈴木花子",
            "suzuki@example.com",
            MemberRank.REGULAR
        );
        
        Order order2 = new Order("ORD-2024-0002", customer2);
        OrderItem outOfStockItem = new OrderItem("P005", "在庫切れ商品", 1, 9800);
        order2.addItem(outOfStockItem);
        
        boolean success2 = orderManager.processOrder(order2);
        System.out.println("結果: " + (success2 ? "成功" : "失敗（予想通り）"));
        */
    }
}
