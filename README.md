# Legacy Logistics Order Kata

**レガシーコードのリファクタリング学習プロジェクト**

このプロジェクトは、Java 初中級者向けに「自動テストの重要性」と「リファクタリングの効果」を体感するための学習用 Kata です。

⚠️ **重要**: このコードは**意図的に悪い設計**で書かれています。これは「反面教師」として使用し、テストを書くことの難しさ、そしてリファクタリングの必要性を学ぶためのものです。

---

## 📋 目次

1. [プロジェクト概要](#プロジェクト概要)
2. [セットアップ手順](#セットアップ手順)
3. [現在の問題点（アンチパターン）](#現在の問題点アンチパターン)
4. [学習課題](#学習課題)
5. [期待される学習成果](#期待される学習成果)
6. [リファクタリングのヒント](#リファクタリングのヒント)
7. [推奨される学習方法](#推奨される学習方法)

---

## 🎯 プロジェクト概要

### ドメイン: EC サイト受注・配送管理システム

このシステムは、以下の機能を持つ注文処理システムです:

- 顧客（Customer）が注文（Order）を行う
- 在庫（Inventory）を確認し、引き当てる
- 会員ランクやキャンペーンに応じた価格計算を行う
- 支払（Payment）を実行する
- 配送（Shipping）手配をする
- 完了メール（Email）を送る

### 技術スタック

- **言語**: Java 17+
- **ビルドツール**: Maven
- **テストフレームワーク**: JUnit 5, Mockito（環境は整っているが、テストコードは未実装）
- **規模**: クラス数 13、総コード行数約 2,000 行

---

## 🔧 セットアップ手順

### 必要な環境

- Java 17 以上
- Maven 3.6 以上

### ビルドと実行

```bash
# プロジェクトをクローン
git clone https://github.com/KazukiOtomo/Legacy-Logistics-Order-Kata.git
cd Legacy-Logistics-Order-Kata

# ビルド
mvn clean compile

# 実行（ハッピーパスの動作確認）
mvn exec:java -Dexec.mainClass="com.legacylogistics.Main"

# テスト実行（現時点では空）
mvn test
```

### 動作確認

`Main.java` を実行すると、正常系の注文処理が実行され、「Order Processed Successfully!」と表示されます。

---

## 🚨 現在の問題点（アンチパターン）

このプロジェクトには、意図的に以下のアンチパターンが含まれています:

### 1. **The God Class（神クラス）**

- **クラス**: `OrderManager`
- **問題**: `processOrder()` メソッドに全ての処理ロジックが詰め込まれている（270 行超）
- **影響**:
  - メソッドが長すぎて理解が困難
  - 単一責任の原則（SRP）違反
  - if 文のネストが深い（4 階層）
  - 変更時の影響範囲が大きい

### 2. **Static Cling（静的メソッドへの依存）**

- **クラス**: `InventorySystem`
- **問題**: 全てのメソッドが `public static`
- **影響**:
  - モック化が不可能（または非常に困難）
  - テスト時に実際の在庫データに依存
  - 並行実行時の問題

### 3. **Hidden Dependencies（隠れた依存関係）**

- **クラス**: `OrderManager`
- **問題**: メソッド内部で依存オブジェクトを直接 `new` している
  ```java
  PaymentGateway paymentGateway = new PaymentGateway();
  EmailService emailService = new EmailService();
  ```
- **影響**:
  - 依存関係の注入（DI）ができない
  - テストでモックオブジェクトに差し替えられない
  - 実装の置き換えが困難

### 4. **The Slow Poke（遅い依存先）**

- **クラス**: `EmailService`
- **問題**: `send()` メソッド内に `Thread.sleep(2000)` が含まれている
- **影響**:
  - テスト実行が遅い（1 回のテストで 2 秒待たされる）
  - 高速なフィードバックループが得られない
  - CI/CD でのビルド時間が増大

### 5. **Global Mutable State（グローバル可変状態）**

- **クラス**: `AppConfig`
- **問題**: シングルトンパターンで可変なフィールドを持つ
  ```java
  public double taxRate = 0.10;  // public で変更可能！
  public boolean campaignActive = false;
  ```
- **影響**:
  - テスト間で状態が共有され、独立性が失われる
  - テストの実行順序に依存する
  - 並行テスト実行が不可能

### 6. **Hardcoded Infrastructure（インフラのハードコード）**

- **複数クラス**: `DatabaseConnection`, `LogWriter`, `CsvExporter`
- **問題**:
  - DB 接続文字列: `jdbc:mysql://localhost:3306/legacy_db`
  - ファイルパス: `C:\\data\\orders.csv`
  - SMTP パスワード: `P@ssw0rd123`（ソースコードに平文！）
- **影響**:
  - 環境が変わると動かない
  - セキュリティリスク
  - 設定変更のたびにコード修正が必要

---

## 📝 学習課題

この課題は 3 段階で構成されています。順番に取り組んでください。

### 【初級】課題 1: VIP 割引率の変更

**課題内容**: VIP 会員の割引率を現在の 15%から 20%に変更してください。

**期待される体験**:

- コードの変更箇所を探すのに時間がかかる
- 変更後、手動で動作確認が必要
- 「本当に正しく動いているか？」の不安
- 回帰テストの重要性を実感

**ヒント**: `AppConfig.java` の `vipDiscountRate` を変更します。

---

### 【中級】課題 2: 新機能の追加

**課題内容**: 注文金額に応じてポイントを付与する機能を追加してください。

- 100 円ごとに 1 ポイント付与
- VIP 会員は 2 倍、プレミアム会員は 3 倍のポイント
- ポイント情報を注文完了メールに含める

**期待される体験**:

- `OrderManager` のコードがさらに長くなる恐怖
- どこに追加すべきか迷う
- 既存機能を壊していないか心配
- **「テストがあれば...」という切実な願い**

**ヒント**:

1. `Order` クラスに `points` フィールドを追加
2. `OrderManager.processOrder()` 内の価格計算部分にポイント計算を追加
3. `EmailService.sendOrderCompletionEmail()` を修正

---

### 【上級】課題 3: テストの作成とリファクタリング

**課題内容**: 以下のテストケースを作成してください。

1. **在庫切れの場合、注文が失敗すること**
2. **VIP 会員の場合、正しく割引が適用されること**
3. **決済が失敗した場合、在庫がロールバックされること**

**期待される体験**:

- テストを書こうとして「書けない」ことに気づく
- モック化したいのに、できない（static, new, シングルトン）
- テスト実行に 2 秒以上かかる（EmailService）
- **「このコードはテストできない！」という壁**

**あなたのミッション**:
このコードをリファクタリングして、**テスト可能**にしてください。

**達成目標**:

- [ ] 上記 3 つのテストケースが書ける
- [ ] テストが 1 秒以内に完了する
- [ ] テストがモックオブジェクトを使用している
- [ ] テストが独立している（実行順序に依存しない）

---

## 🎓 期待される学習成果

この Kata を通じて、以下のことを体感できます:

### 1. **自動テストの価値**

- 手動確認の煩雑さと不確実性
- テストがないことの恐怖
- 高速なフィードバックループの重要性

### 2. **テスタビリティ（テストのしやすさ）の重要性**

- テストしにくいコード vs. テストしやすいコード
- 設計とテスタビリティの関係

### 3. **SOLID 原則の実践的な理解**

- **S**: Single Responsibility Principle（単一責任の原則）
- **D**: Dependency Inversion Principle（依存性逆転の原則）

### 4. **リファクタリングの効果**

- コードを「動く状態のまま」改善する技術
- テストによる安全網の価値

---

## 💡 リファクタリングのヒント

### ステップ 1: 依存性の注入（Dependency Injection）

**Before**:

```java
public boolean processOrder(Order order) {
    PaymentGateway gateway = new PaymentGateway();  // ❌ 直接生成
    gateway.processPayment(...);
}
```

**After**:

```java
private final PaymentGateway gateway;

public OrderManager(PaymentGateway gateway) {  // ✅ コンストラクタで受け取る
    this.gateway = gateway;
}

public boolean processOrder(Order order) {
    gateway.processPayment(...);
}
```

---

### ステップ 2: Static メソッドの排除

**Before**:

```java
public class InventorySystem {
    public static boolean checkStock(String productId) { ... }
}

// 呼び出し側
InventorySystem.checkStock("P001");  // ❌ モック化不可能
```

**After**:

```java
// インターフェースを定義
public interface InventoryService {
    boolean checkStock(String productId);
}

// 実装クラス
public class InventoryServiceImpl implements InventoryService {
    public boolean checkStock(String productId) { ... }
}

// テスト用モック
public class MockInventoryService implements InventoryService {
    public boolean checkStock(String productId) { return true; }
}
```

---

### ステップ 3: シングルトンの排除

**Before**:

```java
AppConfig config = AppConfig.getInstance();  // ❌ グローバル状態
double rate = config.taxRate;
```

**After**:

```java
// 設定クラスを普通のPOJOに
public class AppConfig {
    private final double taxRate;

    public AppConfig(double taxRate) {  // ✅ イミュータブル
        this.taxRate = taxRate;
    }

    public double getTaxRate() { return taxRate; }
}

// 使用側
public OrderManager(AppConfig config, ...) {
    this.config = config;
}
```

---

### ステップ 4: メソッドの抽出

**Before**:

```java
public boolean processOrder(Order order) {
    // 270行の巨大メソッド
    // バリデーション、在庫確認、価格計算、決済...全部ここ
}
```

**After**:

```java
public boolean processOrder(Order order) {
    if (!validateOrder(order)) return false;
    if (!checkAndReduceInventory(order)) return false;
    double totalAmount = calculateTotalAmount(order);
    if (!processPayment(order, totalAmount)) return false;
    sendNotifications(order);
    return true;
}

private boolean validateOrder(Order order) { ... }
private boolean checkAndReduceInventory(Order order) { ... }
private double calculateTotalAmount(Order order) { ... }
// ...
```

---

## 👥 推奨される学習方法

### ペアプログラミング推奨

この Kata は、2〜3 人のペアで取り組むことを強く推奨します:

- **ドライバー**: コードを書く人
- **ナビゲーター**: 設計を考え、指示を出す人

定期的に役割を交代しながら進めてください。

### 学習の流れ

1. **課題 1**: 機能変更を試み、手動テストの煩雑さを体験（30 分）
2. **課題 2**: 新機能追加を試み、コードの複雑さに直面（1 時間）
3. **ディスカッション**: 「なぜテストが必要か？」を議論（15 分）
4. **課題 3**: テストを書こうとして、壁にぶつかる（30 分）
5. **ディスカッション**: 「なぜテストが書けないか？」を分析（15 分）
6. **リファクタリング**: 段階的にコードを改善（2〜3 時間）
7. **振り返り**: Before/After を比較し、学びを共有（30 分）

### 推奨書籍

- 『[リファクタリング 既存のコードを安全に改善する（第 2 版）](https://www.amazon.co.jp/dp/4274224546)』 Martin Fowler
- 『[レガシーコード改善ガイド](https://www.amazon.co.jp/dp/4798116831)』 Michael C. Feathers
- 『[Clean Code アジャイルソフトウェア達人の技](https://www.amazon.co.jp/dp/4048930591)』 Robert C. Martin

---

## 📊 プロジェクト構造

```
Legacy-Logistics-Order-Kata/
├── pom.xml                          # Maven設定
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/legacylogistics/
│   │           ├── OrderManager.java           # ⚠️ 神クラス（270行）
│   │           ├── InventorySystem.java        # ⚠️ 全staticメソッド
│   │           ├── PaymentGateway.java
│   │           ├── EmailService.java           # ⚠️ Thread.sleep(2000)
│   │           ├── AppConfig.java              # ⚠️ シングルトン
│   │           ├── DatabaseConnection.java     # ⚠️ ハードコード
│   │           ├── ShippingService.java
│   │           ├── LogWriter.java
│   │           ├── CsvExporter.java
│   │           ├── Main.java                   # 動作確認用
│   │           └── model/
│   │               ├── Customer.java
│   │               ├── Order.java
│   │               ├── OrderItem.java
│   │               ├── Product.java
│   │               └── MemberRank.java
│   └── test/
│       └── java/
│           └── com/legacylogistics/
│               └── (空 - あなたが書く！)
└── README.md                        # このファイル
```

---

## 🏆 成功の基準

以下ができるようになれば、この Kata は成功です:

- [ ] テストなしでコードを変更することの恐怖を理解した
- [ ] テストしにくいコードの特徴を説明できる
- [ ] 依存性の注入（DI）の価値を体感した
- [ ] static メソッドの問題点を理解した
- [ ] シングルトンパターンの落とし穴を知った
- [ ] リファクタリング前後でテストカバレッジが向上した
- [ ] テスト実行速度が劇的に改善した（2 秒 → 0.1 秒以下）

---

## 📄 ライセンス

MIT License - 自由に学習、改変、共有してください。

---

## 🙋 質問・フィードバック

この Kata を改善するためのフィードバックをお待ちしています！

- Issue: [GitHub Issues](https://github.com/KazukiOtomo/Legacy-Logistics-Order-Kata/issues)
- Pull Request: 大歓迎です

---

**Happy Refactoring! 🚀**
