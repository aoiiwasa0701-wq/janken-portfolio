# Janken Friends

ブラウザからグー・チョキ・パーを選び、コンピューターと対戦するJavaの学習用ポートフォリオです。

## スクリーンショット

### PC版

![PC版の対戦画面と対戦成績](docs/screenshots/desktop.jpg)

### スマートフォン版

<img src="docs/screenshots/mobile.jpg" alt="スマートフォン版の対戦画面" width="320">

## 学習の出典

じゃんけんのルールと勝敗判定は、侍テラコヤのJava基礎学習で取り組んだ課題に関連しています。このリポジトリは、別途制作したWeb版です。[Java基礎のじゃんけん課題](https://github.com/aoiiwasa0701-wq/java-basic-kadai/tree/main/kadai_028)

## 実装した機能

- 対戦相手の手をランダムに選び、勝ち・負け・引き分けを表示します。
- 勝敗の累計をサーバー側のファイルに記録します。
- メールアドレスで会員を登録し、重複と入力形式を検証します。パスワードはbcryptでハッシュ化し、フォーム送信にはCSRF保護を使用します。

登録した会員はメールアドレスとパスワードでログインできます。対戦はゲストでも遊べます。戦績はアプリ全体の累計です。

## イラスト

くうちゃん、もちちゃん、グー・チョキ・パーはOpenAIの画像生成ツールで制作したオリジナルの水彩風イラストです。画面で使用する画像はWebPに軽量化し、`src/main/resources/static/art/` に同梱しています。

## 使用技術

Java 17、Spring Boot 3.5.16、Spring MVC、Thymeleaf、Spring Security、JDBC、H2、MySQL、HTML/CSS、Maven、JUnit、MockMvc。

## ローカル起動

Java 17とMavenを用意し、プロジェクト直下で `mvn spring-boot:run` を実行します。ブラウザで `http://localhost:8080/` を開くと対戦でき、`/register` から会員登録を試せます。登録の確認には `player@example.test` などの架空のメールアドレスを使用してください。

既定では、このコピーの `data/` にH2の会員DBと戦績ファイルが作られます。公開ファイルには含まれません。

| 環境変数 | 用途 |
| --- | --- |
| `PORT` | HTTPポート。既定は `8080` |
| `JANKEN_H2_USER`、`JANKEN_H2_PASSWORD` | ローカルH2用。既定は `sa` と空のパスワード |
| `JANKEN_SCORE_FILE` | 戦績の保存先。既定は `data/score.txt` |
| `SPRING_PROFILES_ACTIVE=mysql` | MySQLプロファイルを有効にする場合に指定 |
| `MYSQL_JDBC_URL`、`MYSQL_USER`、`MYSQL_PASSWORD` | MySQLプロファイル用。専用のDBとユーザーを指定 |

自動テストは `mvn test` で実行します。会員登録のテストはメモリ内H2、対戦のテストは一時ファイルを使用します。

## Renderの公開デモ

Renderでは、リポジトリの `main` をDockerのWeb Serviceとして接続し、インスタンスタイプに **Free** を選びます。Dockerfileのパスは `./Dockerfile`、ヘルスチェックは `/` です。同じ設定は `render.yaml` にも記載しています。手動で追加する環境変数はありません。ポートはRenderの `PORT` を使います。

Dockerfileは `render` プロファイルで起動します。会員DBはメモリ内H2を使い、戦績ファイルはコンテナ内の一時ディレクトリに保存します。ログイン画面には起動ごとに生成する公開デモ用の認証情報が表示されます。登録と対戦には架空の情報を使用してください。無料インスタンスの停止や再作成により、会員・戦績データが初期化されます。
