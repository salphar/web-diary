# データ構造

アプリではホーム表示用の `DateSet` と、日記 1 件を表す `Diary` の 2 つの Java レコードを使います。
H2 に保存するのは `Diary` の各項目です。挨拶や一覧の月見出しは、画面を開くときに作ります。

## ホームの日時と挨拶

[`DateSet`](../src/main/java/com/github/salphar/webdiary/DateSet.java) は、同じ時点の日時と挨拶をまとめて Service から Controller に渡します。

| フィールド | Java の型 | ホームでの表示例 |
| --- | --- | --- |
| `dateTime` | `LocalDateTime` | `2026/12/20 09:30` |
| `comment` | `String` | おはようございます！ |

[`HomeService`](../src/main/java/com/github/salphar/webdiary/HomeService.java) は `dateTime` の「時」を使って挨拶を決めます。

| 時間帯 | `comment` |
| --- | --- |
| 05:00〜10:59 | おはようございます！ |
| 11:00〜17:59 | こんにちは！ |
| 18:00〜翌 04:59 | こんばんは！ |

ホームの現在日時と日記作成フォームの初期日付は、どちらもアプリを実行する JVM のデフォルトタイムゾーンを基準にします。ホームの時刻はページを開いた時点の値で、再読み込みすると更新されます。

## 日記 1 件とフォームの対応

[`Diary`](../src/main/java/com/github/salphar/webdiary/diary/Diary.java) の各フィールドは、[`diaries` テーブル](database.md) の同名の列に対応します。

| フィールド | Java の型 | 新規作成時の値 | 例 |
| --- | --- | --- | --- |
| `id` | `String` | `Diary` のコンストラクタが生成する UUID | `9ea69146-669a-443a-8b8e-e330ea251715` |
| `date` | `LocalDate` | フォームで選択した日付 | `2026-12-20` |
| `content` | `String` | フォームに入力した本文 | 朝、公園を散歩した。 |

- **新規作成時**は `Diary(date, content)` が新しい ID を割り当てます。同じ日付でも、保存するたびに別の行になります。
- **読み込み時**は `Diary(id, date, content)` に保存済みの ID を渡します。日記を読み返しても ID は変わりません。
- **本文が空の場合**もフォームは送信できます。`content` パラメーター自体は必須ですが、空文字列を拒否する入力チェックはありません。DB の `NOT NULL` 制約でも空文字列は許容されます。

日記には作成時刻やユーザー ID のフィールドがありません。一覧はログイン中のユーザーによる絞り込みを行わず、テーブルの全件を対象にします。

## 月別一覧の組み立て方

[`DiaryController.listDiaries()`](../src/main/java/com/github/salphar/webdiary/diary/DiaryController.java) は、取得した日記を 2 つの形で `Model` に入れます。

| 属性名 | Java の型 | [`list.html`](../src/main/resources/templates/diary/list.html) での用途 |
| --- | --- | --- |
| `diaries` | `List<Diary>` | 取得した全件のリスト。空かどうかを判定する |
| `diariesByMonth` | `Map<YearMonth, List<Diary>>` | キーを月見出しに使い、値のリストから各日記を表示する |

たとえば次の 3 件をこの順番で取得したとします。説明のため ID は省略しています。

| `date` | `content` |
| --- | --- |
| 2026-12-01 | 本を買った。 |
| 2027-01-02 | 初詣に行った。 |
| 2026-12-20 | 朝、公園を散歩した。 |

まず `Diary.date()` の降順に並べ、次に `YearMonth.from(diary.date())` をキーにしてグループ化します。
キーの挿入順を保つ `LinkedHashMap` を使うため、月も月内の日記も新しい順に並びます。

```text
diariesByMonth
├── 2027-01
│   └── 1/2   初詣に行った。
└── 2026-12
    ├── 12/20 朝、公園を散歩した。
    └── 12/1  本を買った。
```

日記がない月の見出しは作りません。同じ日付の中では、SQL に `ORDER BY` がなく、Java 側の比較対象も日付だけなので、表示順は保証されません。

関連資料は [アプリの構成と処理の流れ](architecture.md) と [データベースの構成](database.md) です。
