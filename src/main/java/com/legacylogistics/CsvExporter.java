package com.legacylogistics;

import com.legacylogistics.model.Order;
import com.legacylogistics.model.OrderItem;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

/**
 * CSV出力クラス
 * 注文データをCSVでエクスポートする
 * ファイルパスがベタ書きだから環境依存バリバリ
 */
public class CsvExporter {
    
    // CSVファイル出力先（Windowsパス決め打ち）
    private static final String EXPORT_PATH = "C:\\data\\orders.csv";
    
    /**
     * 注文データをCSV出力
     */
    public void exportOrder(Order order) {
        System.out.println("CSV出力開始: " + EXPORT_PATH);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(EXPORT_PATH, true))) {
            
            // ヘッダーは書かない（面倒だから）
            // フォーマット: 注文ID,顧客ID,顧客名,商品数,合計金額,ステータス
            
            String line = String.format("%s,%s,%s,%d,%.2f,%s",
                order.getOrderId(),
                order.getCustomer().getCustomerId(),
                order.getCustomer().getName(),
                order.getItems().size(),
                order.getTotalAmount(),
                order.getStatus()
            );
            
            writer.write(line);
            writer.newLine();
            
            System.out.println("CSV出力完了！");
            
        } catch (IOException e) {
            // エラーハンドリング適当
            System.out.println("ERROR: CSV出力に失敗しました");
            e.printStackTrace();
            // 例外は握りつぶす（良くない）
        }
    }
    
    /**
     * 注文明細をCSV出力（詳細版）
     */
    public void exportOrderDetails(Order order) {
        // 明細用のファイルパス（これもハードコード）
        String detailPath = "C:\\data\\order_details.csv";
        
        System.out.println("注文明細CSV出力開始: " + detailPath);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(detailPath, true))) {
            
            // 各商品を1行ずつ出力
            for (OrderItem item : order.getItems()) {
                String line = String.format("%s,%s,%s,%d,%.2f,%.2f",
                    order.getOrderId(),
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getSubtotal()
                );
                
                writer.write(line);
                writer.newLine();
            }
            
            System.out.println("注文明細CSV出力完了！");
            
        } catch (IOException e) {
            System.out.println("ERROR: 注文明細CSV出力に失敗");
            e.printStackTrace();
        }
    }
}
