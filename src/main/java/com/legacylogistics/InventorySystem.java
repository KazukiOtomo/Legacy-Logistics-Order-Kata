package com.legacylogistics;

import java.util.HashMap;
import java.util.Map;

/**
 * 在庫管理システム
 * staticメソッドが便利だから全部staticにした
 * テストしにくい? そんなの知らん
 */
public class InventorySystem {
    
    // 在庫データ（本当はDBに入れるべきだけど面倒なのでメモリ上に）
    private static Map<String, Integer> stockData = new HashMap<>();
    
    // 初期化ブロック - アプリ起動時にダミーデータ入れとく
    static {
        stockData.put("P001", 100);
        stockData.put("P002", 50);
        stockData.put("P003", 200);
        stockData.put("P004", 30);
        stockData.put("P005", 0);   // 在庫切れ商品
    }
    
    /**
     * 在庫確認
     * @param productId 商品ID
     * @return 在庫があればtrue
     */
    public static boolean checkStock(String productId) {
        // nullチェック? 後で追加する（TODO）
        Integer stock = stockData.get(productId);
        if (stock == null) {
            return false;  // 商品が存在しない
        }
        return stock > 0;
    }
    
    /**
     * 在庫数取得
     */
    public static int getStockLevel(String productId) {
        Integer stock = stockData.get(productId);
        return stock != null ? stock : 0;
    }
    
    /**
     * 在庫引当
     * @param productId 商品ID
     * @param quantity 数量
     * @return 成功したらtrue
     */
    public static boolean reduceStock(String productId, int quantity) {
        Integer currentStock = stockData.get(productId);
        
        if (currentStock == null) {
            System.out.println("ERROR: 商品が見つかりません: " + productId);
            return false;
        }
        
        if (currentStock < quantity) {
            System.out.println("ERROR: 在庫不足 - 商品: " + productId 
                + ", 在庫: " + currentStock + ", 必要: " + quantity);
            return false;
        }
        
        // 在庫減らす
        stockData.put(productId, currentStock - quantity);
        System.out.println("在庫引当成功: " + productId + " x " + quantity);
        return true;
    }
    
    /**
     * 在庫追加（返品とか入荷の時用）
     */
    public static void addStock(String productId, int quantity) {
        Integer currentStock = stockData.getOrDefault(productId, 0);
        stockData.put(productId, currentStock + quantity);
    }
    
    /**
     * 全在庫リセット（テスト用...って言ってもテスト書いてないけど）
     */
    public static void resetStock() {
        stockData.clear();
        stockData.put("P001", 100);
        stockData.put("P002", 50);
        stockData.put("P003", 200);
        stockData.put("P004", 30);
        stockData.put("P005", 0);
    }
}
