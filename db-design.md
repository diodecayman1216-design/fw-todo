# やること管理アプリ DB設計書

## 1. 保存先とテーブル

DB（データベース）は情報を保存する仕組みです。このアプリでは MySQL 8.0（情報を保存・検索するソフトウェア）を使い、`todoapp` の中の `todos` テーブル（表）に、やること1件を1行で保存します。

設計のもとにした資料は [requirements.md](requirements.md) と [handout_app_spec.md](handout_app_spec.md) です。

## 2. カラムと要件の対応

カラムは表の列です。型は列に入れられる値の種類、既定値は保存時に値の指定を省いた場合に入る値です。`NULL` は値が入っていないことを表します。表の「要件」は `requirements.md` の節番号です。列名と型は `handout_app_spec.md` の「2. 保存するもの」に従います。

| カラム | 保存する内容 | 型 | 値なし | 既定値・自動入力 | 対応する要件 |
| --- | --- | --- | --- | --- | --- |
| `id` | 1件を見分ける番号 | `BIGINT`（大きな整数） | 不可 | MySQL が自動で採番（番号を割り当て） | 3 の番号、2.3・2.4・4.2 の編集・削除対象の特定、5 の操作記録 |
| `title` | やることの名前。1行で255文字まで | `VARCHAR(255)`（255文字までの文字列） | 不可 | なし | 2.1 の一覧、2.5 の名前検索、3・4.1 の必須入力と文字数 |
| `detail` | メモ。1行で255文字まで | `VARCHAR(255)`（255文字までの文字列） | 可 | `NULL`（値なし） | 2.2・2.3 の登録・編集、3・4.1 の任意入力と文字数 |
| `category` | ジャンル。指定の5種類の名前のいずれか | `VARCHAR(255)`（255文字までの文字列） | 不可 | なし | 2.1 の一覧、2.5 のジャンル検索、3・4.1 の必須選択 |
| `priority` | 優先度。`1` が高、`2` が中、`3` が低 | `INT`（整数） | 不可 | `2`（中） | 2.1 の一覧、3・4.1 の保存値と必須選択 |
| `due_date` | 期限。時刻を含まない日付 | `DATE`（日付） | 可 | `NULL`（値なし） | 2.1 の一覧、2.5 の期限順、3 の任意入力 |
| `completed` | 状態。`0` が未完了、`1` が完了 | `BOOLEAN`（はい・いいえの値） | 不可 | `0`（未完了） | 2.1 の状態表示、2.2 の未完了での登録、2.3・3 の編集での状態変更 |
| `created_at` | 登録した日付と時刻 | `DATETIME`（日付と時刻） | 不可 | 登録時に MySQL が記録 | 3 の登録日時 |
| `updated_at` | 最後に変更した日付と時刻 | `DATETIME`（日付と時刻） | 不可 | 登録時と保存内容が変わったときに MySQL が記録 | 3 の最終更新日時 |

## 3. 保存と読み出しのきまり

- `id` を主キー（1行を一意に見分ける番号）にします。編集や削除ではこの番号で対象の1行を探し、削除を確定したらその行を取り除きます。番号、登録日時、最終更新日時は MySQL が入れます。
- やることとメモは、アプリが1行かどうかと文字数を確かめます。やることが空欄か、半角・全角の空白だけなら保存できません。メモと期限を空欄で保存するときは `NULL`（値なし）を使います。期限は MySQL で扱える日付の範囲に従います。
- `category` に保存できるのは「デザイン」「マーケティング」「プログラミング」「資格」「就職活動」です。ジャンルと優先度は、登録・編集の入力時にアプリが選択されていることを確かめます。`priority` の既定値 `2` は、MySQL に保存する値の指定を省いた場合に使われます。
- 名前の絞り込みは `title` に入力した言葉を含むもの、ジャンルの絞り込みは `category` が選んだ名前と一致するものを探します。両方を指定したときは両方を満たすものを表示します。ジャンルの「すべて」はジャンルの絞り込みを外す指定です。条件をどちらも指定しなければ全件を表示します。
- 並び替えには `due_date` を使います。初回表示と「期限が近い順」は早い日付から、「期限が遠い順」は遅い日付から並べます。期限が空欄の行の位置と、期限が同じ行の順番は、要件定義書の「8. 追記」で未決定です。
- 登録・編集・削除のログ（操作の記録）は、アプリ側で操作の種類と対象の `id` を1行に記録します。ログに含める項目はこの2つです。

## 4. テーブルを作るSQL（DDL）

SQL は MySQL に指示を伝えるための言葉で、DDL はその中でも表などの構造を決める命令です。次の `CREATE TABLE` は `todoapp` を選んだ状態で `todos` の表を作る命令です。

- `NOT NULL` は値が必要、`NULL` は値なしを許可、`DEFAULT` は値の指定を省いたときに使う値を表します。
- `PRIMARY KEY` は主キー（1行を一意に見分ける列）、`AUTO_INCREMENT` は番号を自動で割り当てる指定です。番号は通常1ずつ増えますが、削除などで欠番が生じます。
- `CHECK` は保存できる値のきまりです。`REPLACE`（文字の置き換え）で半角と全角の空白を取り除き、`CHAR_LENGTH`（文字数）が0より大きいかを確かめます。ほかの `CHECK` はジャンル・優先度・状態を決められた値に限ります。
- `CURRENT_TIMESTAMP` は現在の日付と時刻、`ON UPDATE` は保存内容が変わったときに指定の値を入れる設定です。
- `utf8mb4` は日本語などを扱う文字の保存方式です。ジャンルの `COLLATE utf8mb4_0900_bin` は、末尾の空白も含めて文字を区別する比較の設定です。

```sql
CREATE TABLE todos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    detail VARCHAR(255) NULL DEFAULT NULL,
    category VARCHAR(255) COLLATE utf8mb4_0900_bin NOT NULL,
    priority INT NOT NULL DEFAULT 2,
    due_date DATE NULL DEFAULT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CHECK (CHAR_LENGTH(REPLACE(REPLACE(title, ' ', ''), '　', '')) > 0),
    CHECK (category IN ('デザイン', 'マーケティング', 'プログラミング', '資格', '就職活動')),
    CHECK (priority IN (1, 2, 3)),
    CHECK (completed IN (0, 1))
) DEFAULT CHARACTER SET utf8mb4;
```
