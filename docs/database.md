# データベースの構成

## 接続とデータの保存先

標準設定では、Spring Boot の自動構成で組み込みの H2 に接続します。[`build.gradle`](../build.gradle) で Spring Data JDBC と H2 を依存関係に追加し、[`application.properties`](../src/main/resources/application.properties) で JDBC URL を `jdbc:h2:file:./data/webdiary;DB_CLOSE_ON_EXIT=FALSE` に設定しています。

アプリケーションを起動したディレクトリを基準に、H2 が `data/webdiary.mv.db` を作成します。同じディレクトリから起動すると、アプリケーションを終了しても保存済みの日記を読み出せます。リポジトリ直下の `data/` は Git の管理対象外です。

## 起動時の初期化

`spring.sql.init.mode=always` により、Spring Boot がファイルモードでも起動時に [`schema.sql`](../src/main/resources/schema.sql) を実行します。`CREATE TABLE IF NOT EXISTS` で初回起動時に空の `diaries` テーブルを作成し、以降の起動では既存のテーブルをそのまま使います。

`WebdiaryApplicationTests` はテスト専用のインメモリ DB に接続します。`DiaryPersistenceTest` は一時ディレクトリに H2 ファイルを作成し、アプリの再起動後も日記を取得できることを確認します。

## `diaries` テーブル

| 列名 | SQL での宣言 | Java の型 | 用途・制約 |
| --- | --- | --- | --- |
| `id` | `VARCHAR(64)` | `String` | 日記の主キー。新規作成時にアプリケーションが UUID を生成し、文字列で保存します。 |
| `date` | `DATE` | `LocalDate` | 日記の日付。`NOT NULL`。同じ日付の日記を複数登録できます。 |
| `content` | `TEXT` | `String` | 日記の本文。`NOT NULL`。 |

## アプリケーションからのアクセス

[`DiaryService`](../src/main/java/com/github/salphar/webdiary/diary/DiaryService.java) が [`DiaryRepository`](../src/main/java/com/github/salphar/webdiary/diary/DiaryRepository.java) を呼び出し、`DiaryRepository` が `JdbcTemplate` で SQL を実行します。

| 操作 | データベースでの処理 |
| --- | --- |
| 作成 | UUID・日付・本文を `diaries` に挿入します。 |
| 一覧取得 | `SELECT * FROM diaries` で全件を取得し、各行を `Diary` レコードに変換します。取得順はデータベースに依存します。 |
| 更新 | `id` で行を指定し、日付と本文を更新します。 |
| 削除 | `id` で行を指定し、該当する日記を削除します。 |

このうち、画面から利用できるのは作成と一覧取得です。[処理の流れ](architecture.md) ではリクエストごとの呼び出し順を、[データ構造](data-model.md) では取得した日記を月別に並べる方法を説明しています。
