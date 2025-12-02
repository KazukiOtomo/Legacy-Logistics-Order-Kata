package com.legacylogistics;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ログ出力クラス
 * ファイルパスがハードコードされてるから環境変わると動かない
 * でもとりあえず動くからヨシ！
 */
public class LogWriter {
    
    // ログファイルパス（Windowsのパス決め打ち...Macだと動かない）
    private static final String LOG_FILE_PATH = "C:\\logs\\legacy_logistics.log";
    
    // バックアップ用（こっちもハードコード）
    private static final String BACKUP_LOG_PATH = "/tmp/legacy_logistics.log";
    
    /**
     * ログ出力
     * @param level ログレベル（INFO, ERROR, WARNとか）
     * @param message メッセージ
     */
    public static void writeLog(String level, String message) {
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logEntry = String.format("[%s] [%s] %s", timestamp, level, message);
        
        // コンソールにも出す
        System.out.println(logEntry);
        
        // ファイルにも書き込む（try-with-resourcesくらい使おう）
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE_PATH, true))) {
            writer.write(logEntry);
            writer.newLine();
        } catch (IOException e) {
            // ログ出力に失敗...どうしよう
            // とりあえずバックアップパスに書いてみる
            try (BufferedWriter backupWriter = new BufferedWriter(
                    new FileWriter(BACKUP_LOG_PATH, true))) {
                backupWriter.write(logEntry);
                backupWriter.newLine();
            } catch (IOException e2) {
                // バックアップもダメなら諦める
                System.err.println("ログ書き込み失敗: " + e2.getMessage());
            }
        }
    }
    
    /**
     * INFOレベルログ
     */
    public static void info(String message) {
        writeLog("INFO", message);
    }
    
    /**
     * ERRORレベルログ
     */
    public static void error(String message) {
        writeLog("ERROR", message);
    }
    
    /**
     * WARNレベルログ
     */
    public static void warn(String message) {
        writeLog("WARN", message);
    }
    
    /**
     * DEBUGレベルログ
     */
    public static void debug(String message) {
        // デバッグログは本番では出さない...はずだけど条件分岐してない
        writeLog("DEBUG", message);
    }
}
