# web-diary

Web アプリケーションの学習を目的に作成している個人用の日記アプリです。日付と本文を入力して日記を保存し、月ごとに読み返せます。

## ローカルでの起動方法

### 1. JDK 25 を用意する

リポジトリのルート（`gradlew` があるディレクトリ）で `java -version` を実行し、Java 25 が使えることを確認します。
Gradle は同梱の Wrapper を使い、データベースには組み込みの H2 を使います。初回起動時は依存関係のダウンロードにインターネット接続が必要です。

### 2. アプリを起動する

macOS / Linux

```sh
./gradlew bootRun
```

Windows（PowerShell）

```powershell
.\gradlew.bat bootRun
```

ターミナルに `Started WebdiaryApplication` と表示されたら、起動完了です。アプリの使用中はターミナルを開いたままにします。

### 3. ブラウザでログインする

[http://localhost:8080/](http://localhost:8080/) を開き、次の情報でログインします。

| 項目 | 入力する値 |
| --- | --- |
| ユーザー名 | `user` |
| パスワード | 起動ログの `Using generated security password:` に続く文字列 |

パスワードは起動するたびに変わります。ログイン後、ホームの「新しく書く」から日付と本文を入力して「保存」を押すと、日記一覧に移動します。

### 4. アプリを停止する

起動したターミナルで `Ctrl+C` を押します。日記は `data/webdiary.mv.db` に保存され、次回の起動後も読み返せます。`data/` は Git の管理対象外です。

## 関連ドキュメント

- [アプリの構成と処理の流れ](docs/architecture.md) — 画面ごとの URL、クラスの役割、保存から一覧表示までの流れ
- [データ構造](docs/data-model.md) — Java のレコード、フォームの入力値、月別一覧の組み立て方
- [データベースの構成](docs/database.md) — H2 の接続設定、初期化処理、テーブル定義
