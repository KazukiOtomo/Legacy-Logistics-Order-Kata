package com.legacylogistics;

/**
 * アプリケーション設定クラス（シングルトン）
 * グローバルに設定を持つと便利だから作った
 * スレッドセーフとか考えてないけど、まあ大丈夫でしょ
 */
public class AppConfig {
    private static AppConfig instance;
    
    // publicで可変 - どこからでも変更可能！便利！
    public double taxRate = 0.10;              // 消費税率 10%
    public double vipDiscountRate = 0.15;      // VIP割引率 15%
    public double premiumDiscountRate = 0.20;  // プレミアム割引率 20%
    public boolean campaignActive = false;      // キャンペーン中かどうか
    public double campaignDiscountRate = 0.05;  // キャンペーン割引 5%
    
    // コンストラクタはprivate（シングルトンパターン）
    private AppConfig() {
        // とりあえず初期値は上で設定してる
    }
    
    /**
     * インスタンス取得
     * どこからでも呼べるから便利
     */
    public static AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();  // 遅延初期化、マルチスレッド? 知らない子ですね
        }
        return instance;
    }
    
    // getter は一応作った（使わないけど）
    public double getTaxRate() { return taxRate; }
    public double getVipDiscountRate() { return vipDiscountRate; }
    public double getPremiumDiscountRate() { return premiumDiscountRate; }
    public boolean isCampaignActive() { return campaignActive; }
    public double getCampaignDiscountRate() { return campaignDiscountRate; }
    
    // setter も一応
    public void setTaxRate(double taxRate) { this.taxRate = taxRate; }
    public void setVipDiscountRate(double rate) { this.vipDiscountRate = rate; }
    public void setPremiumDiscountRate(double rate) { this.premiumDiscountRate = rate; }
    public void setCampaignActive(boolean active) { this.campaignActive = active; }
    public void setCampaignDiscountRate(double rate) { this.campaignDiscountRate = rate; }
}
