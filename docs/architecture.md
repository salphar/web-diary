# アプリの構成と処理の流れ

このアプリは Spring MVC でブラウザからのリクエストを受け取り、Thymeleaf で HTML を生成して返します。
日記の保存と取得には Spring JDBC の `JdbcTemplate` と組み込みの H2 を使います。

| 役割 | このアプリでの処理 |
| --- | --- |
| Controller | リクエストを受け取り、画面に渡す値を `Model` に入れ、表示する画面やリダイレクト先を決める |
| Service | 時間帯に応じた挨拶を選ぶ、新しい日記を作るなど、アプリの処理を担当する |
| Repository | SQL を実行し、日記を保存したり、取得した行を Java のオブジェクトに変換したりする |
| Thymeleaf テンプレート | `Model` から値を取り出して HTML に埋め込む |

## 起動からホーム表示まで

1. [README の手順](../README.md)で起動すると、[`WebdiaryApplication.main()`](../src/main/java/com/github/salphar/webdiary/WebdiaryApplication.java) が Spring Boot を起動します。
2. 起動時に H2 に接続し、[`schema.sql`](../src/main/resources/schema.sql) を実行します。`diaries` テーブルがなければ作成します。
3. 未ログインの状態でブラウザから `/` を開くと、Spring Security がログイン画面（`/login`）に案内します。
4. ログイン後、[`HomeController`](../src/main/java/com/github/salphar/webdiary/HomeController.java) が [`HomeService`](../src/main/java/com/github/salphar/webdiary/HomeService.java) から現在日時と挨拶を受け取ります。
5. Controller が日時を `dateTime`、挨拶を `comment` として `Model` に入れ、[`home.html`](../src/main/resources/templates/home.html) が両方を表示します。ホームを開くときは日記を取得しません。

## 画面とリクエストの対応

| 操作 | リクエスト | Controller のメソッド | 正常時の結果 |
| --- | --- | --- | --- |
| ホームを開く | `GET /` | `HomeController.returnDateTime()` | ホームを表示 |
| 「新しく書く」を押す | `GET /diary/create` | `DiaryController.showCreateForm()` | 日付に今日を設定した作成フォームを表示 |
| 「保存」を押す | `POST /diary/create` | `DiaryController.createDiary()` | 保存後、`/diary` にリダイレクト |
| 「日記一覧」または「一覧に戻る」を押す | `GET /diary` | `DiaryController.listDiaries()` | 日記を月別に表示 |

更新・削除のメソッドは Service と Repository にありますが、対応する Controller のルートや画面はありません。

## 日記を作成して一覧に表示するまで

ホームまたは一覧から「新しく書く」を押すと、[`DiaryController`](../src/main/java/com/github/salphar/webdiary/diary/DiaryController.java) が `LocalDate.now()` を `date` として [`create.html`](../src/main/resources/templates/diary/create.html) に渡します。日付は保存前に変更できます。

```mermaid
sequenceDiagram
    actor B as ブラウザ
    participant C as DiaryController
    participant S as DiaryService
    participant R as DiaryRepository
    participant DB as H2

    B->>C: POST /diary/create (date, content)
    C->>S: addDiary(date, content)
    S->>S: UUID 付きの Diary を作成
    S->>R: addDiary(diary)
    R->>DB: INSERT INTO diaries
    DB-->>R: 挿入完了
    R-->>S: 保存完了
    S-->>C: 保存完了
    C-->>B: 302 Found（/diary へリダイレクト）

    B->>C: GET /diary
    C->>S: getAllDiaries()
    S->>R: getAllDiaries()
    R->>DB: SELECT * FROM diaries
    DB-->>R: 全行
    R-->>S: Diary のリスト
    S-->>C: Diary のリスト
    C->>C: 日付の降順に並べて年月ごとにまとめる
    C-->>B: Thymeleaf で生成した一覧の HTML
```

### 保存処理

フォームは `date` と `content` を送信します。Spring MVC が日付を `LocalDate` に変換し、Controller が本文とともに [`DiaryService.addDiary()`](../src/main/java/com/github/salphar/webdiary/diary/DiaryService.java) に渡します。
Service は `new Diary(date, content)` で ID 付きの日記を作り、[`DiaryRepository`](../src/main/java/com/github/salphar/webdiary/diary/DiaryRepository.java) が `JdbcTemplate.update()` で 1 行を挿入します。

保存後、Controller は `redirect:/diary` を返します。ブラウザが一覧を改めて GET するため、表示された一覧を再読み込みしても保存の POST は繰り返されません。

### 一覧の取得と表示

Repository は全件を読み、`DataClassRowMapper` で各行を `Diary` に変換します。
Service がそのリストを返し、Controller が表示用の月別データを作ります。
[`list.html`](../src/main/resources/templates/diary/list.html) は 0 件なら「まだ日記がありません。」を表示し、1 件以上なら月ごとに日付と本文を表示します。

具体例は [データ構造](data-model.md)、保存先とテーブル定義は [データベースの構成](database.md) を参照してください。
