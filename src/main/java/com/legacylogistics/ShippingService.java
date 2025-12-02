package com.legacylogistics;

import com.legacylogistics.model.Order;

/**
 * 配送サービス
 * 配送業者のAPI呼んだりする（予定）
 */
public class ShippingService {
    
    // 配送業者のAPIエンドポイント（ハードコード）
    private static final String SHIPPING_API_URL = "https://shipping-api.example.com/v1/create";
    private static final String API_KEY = "sk_test_1234567890abcdef";  // APIキーべた書き
    
    /**
     * 配送手配
     * @param order 注文情報
     * @return 配送伝票番号
     */
    public String arrangeShipping(Order order) {
        System.out.println("=== 配送手配開始 ===");
        System.out.println("注文ID: " + order.getOrderId());
        System.out.println("配送先: " + order.getCustomer().getName());
        
        // TODO: 本当は配送業者のAPIを呼ぶ
        // でも面倒なのでダミーの伝票番号を返す
        String trackingNumber = generateTrackingNumber(order.getOrderId());
        
        System.out.println("配送伝票番号: " + trackingNumber);
        System.out.println("配送手配完了！");
        System.out.println("==================");
        
        return trackingNumber;
    }
    
    /**
     * 伝票番号生成（適当）
     */
    private String generateTrackingNumber(String orderId) {
        // 超適当な実装、本当は配送業者から返ってくる
        long timestamp = System.currentTimeMillis();
        return "SHIP-" + orderId + "-" + timestamp;
    }
    
    /**
     * 配送状況確認（未実装）
     */
    public String getShippingStatus(String trackingNumber) {
        // TODO: 実装する（いつか）
        return "配送中";
    }
    
    /**
     * 送料計算
     * 本当はもっと複雑だけど簡略化
     */
    public double calculateShippingFee(double orderAmount) {
        // 5000円以上なら送料無料（マジックナンバー！）
        if (orderAmount >= 5000) {
            return 0;
        } else if (orderAmount >= 3000) {
            return 300;  // 3000円以上は300円
        } else {
            return 500;  // それ以下は500円
        }
    }
}
