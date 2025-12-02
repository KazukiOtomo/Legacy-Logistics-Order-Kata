package com.legacylogistics;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * データベース接続クラス
 * 接続情報は全部ここにベタ書き（環境変数? 設定ファイル? 知らない子ですね）
 */
public class DatabaseConnection {
    
    // DB接続情報（本番も開発も同じ...まずいけど動いてるからいいか）
    private static final String DB_URL = "jdbc:mysql://localhost:3306/legacy_logistics_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password123";  // パスワードべた書き最高！
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    private static Connection connection = null;
    
    /**
     * DB接続取得（シングルトン的な）
     * コネクションプール? 贅沢は敵だ
     */
    public static Connection getConnection() {
        try {
            // 接続が切れてたら再接続
            if (connection == null || connection.isClosed()) {
                // ドライバーロード
                Class.forName(DB_DRIVER);
                
                System.out.println("DB接続中: " + DB_URL);
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("DB接続成功！");
            }
            
            return connection;
            
        } catch (ClassNotFoundException e) {
            // ドライバーが見つからない（pom.xmlに追加し忘れた?）
            System.out.println("ERROR: JDBCドライバーが見つかりません");
            e.printStackTrace();
            return null;
            
        } catch (SQLException e) {
            // 接続失敗（DBが起動してない? パスワード間違ってる?）
            System.out.println("ERROR: DB接続に失敗しました");
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 接続クローズ（誰も呼ばないけど一応作った）
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("DB接続をクローズしました");
            }
        } catch (SQLException e) {
            System.out.println("ERROR: DB接続のクローズに失敗");
            e.printStackTrace();
        }
    }
    
    /**
     * トランザクション開始
     * 使ってないけど後で使うかも
     */
    public static void beginTransaction() {
        try {
            Connection conn = getConnection();
            if (conn != null) {
                conn.setAutoCommit(false);
                System.out.println("トランザクション開始");
            }
        } catch (SQLException e) {
            System.out.println("ERROR: トランザクション開始失敗");
            e.printStackTrace();
        }
    }
    
    /**
     * コミット
     */
    public static void commit() {
        try {
            Connection conn = getConnection();
            if (conn != null) {
                conn.commit();
                System.out.println("トランザクションコミット");
            }
        } catch (SQLException e) {
            System.out.println("ERROR: コミット失敗");
            e.printStackTrace();
        }
    }
    
    /**
     * ロールバック
     */
    public static void rollback() {
        try {
            Connection conn = getConnection();
            if (conn != null) {
                conn.rollback();
                System.out.println("トランザクションロールバック");
            }
        } catch (SQLException e) {
            System.out.println("ERROR: ロールバック失敗");
            e.printStackTrace();
        }
    }
}
