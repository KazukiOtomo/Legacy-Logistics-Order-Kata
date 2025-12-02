package com.legacylogistics.model;

/**
 * 顧客エンティティ
 * ゲッターセッター自動生成したかったけど時間なかった
 */
public class Customer {
    public String customerId;      // publicで直アクセス、楽だから
    public String name;
    public String email;
    public MemberRank memberRank;
    
    public Customer() {
        // デフォルトコンストラクタ必要だった
    }
    
    public Customer(String customerId, String name, String email, MemberRank memberRank) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.memberRank = memberRank;
    }
    
    // getterは一応作った
    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public MemberRank getMemberRank() { return memberRank; }
    
    // setterも念のため
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setMemberRank(MemberRank memberRank) { this.memberRank = memberRank; }
}
