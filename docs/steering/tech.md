# tech.md — 技術スタック・技術方針

## 1. 技術スタック

| 層 | 技術 |
|---|---|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 3.5 系(Spring Web / Spring Security / Bean Validation) |
| 永続化 | MyBatis(`mybatis-spring-boot-starter`)。JPA は使わない |
| DB | PostgreSQL 17(ローカル)。AWS は Aurora PostgreSQL Serverless v2 を予定(構築は `fasse_infra` の別仕様) |
| スキーマ管理 | Flyway(`src/main/resources/db/migration/`) |
| 認証(JWT 検証) | `spring-boot-starter-oauth2-resource-server`(Nimbus)。KMS 公開鍵(PEM)で RS256 署名を検証 |
| ログ | SLF4J + Logback(`logback-spring.xml`)。AWS 上は構造化ログ(JSON)を標準出力 → CloudWatch Logs |
| ビルド | Gradle(Wrapper) |
| テスト | JUnit 5 / Mockito / Spring Boot Test / MyBatis Test / JaCoCo |
| 実行基盤 | AWS Fargate(コンテナ)。デプロイは別仕様 |

## 2. 環境

| 環境 | 位置づけ | DB | JWT 公開鍵 |
|---|---|---|---|
| local | 開発者 PC(Windows / Mac)上での実行 | ローカルの PostgreSQL 17、データベース `fasse` | 不要(認証を行わない) |
| test | 自動テスト(`./gradlew test`) | ローカルの PostgreSQL 17、データベース `fasse_test` | テスト内で生成した鍵ペア |
| dev / stg | AWS(Fargate + Aurora)。`fasse_infra` の環境名に合わせる | Aurora PostgreSQL Serverless v2(未構築) | `fasse_infra` の stg と同じ公開鍵 PEM |

- 環境は Spring Profile(`local` / `test` / `aws`)で切り替える
- テストはデータを削除・投入するため、`local` とは別のデータベース(`fasse_test`)を使う
- Aurora PostgreSQL を構築する際は、メジャーバージョンをローカル(PostgreSQL 17)に合わせる

### 設定値・機密情報の与え方

| 環境 | 設定ファイル | 機密情報(DB 接続情報等)の与え方 |
|---|---|---|
| local | `application-local.yaml` | ファイルに直接記載する |
| test | `application-test.yaml` | ファイルに直接記載する |
| dev / stg | `application.yaml`(`aws` プロファイル) | 環境変数。Secrets Manager から ECS タスク定義経由で注入する |

- `application-*.yaml` は `.gitignore` の対象とし、リポジトリに含めない。各開発者が `README.md` の手順で作成する
- `application.yaml` はリポジトリに含める。機密情報を直接書かず、環境変数の参照(`${...}`)のみを記載する。`application-local.yaml` / `application-test.yaml` はこれを上書きする
- `aws` プロファイル用の設定ファイルは作らない(`.gitignore` の対象のためコンテナイメージに含まれない)。`aws` プロファイルはログの出力形式の切り替え(`logback-spring.xml`)に用いる
- CI でテストを実行する場合は、CI のシークレットから `application-test.yaml` を生成する(CI の構築は別仕様)

| 環境変数(dev / stg) | 内容 |
|---|---|
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | 接続先 DB |
| `JWT_PUBLIC_KEY_PEM` | KMS 公開鍵(PEM 文字列)。未設定の場合、全 API が 401 を返す(フェイルクローズ) |
| `CORS_ALLOWED_ORIGINS` | CORS で許可するオリジン(カンマ区切り) |
| `LOG_LEVEL` | ログレベル(既定 `INFO`) |

### ローカル開発での認証

- `local` プロファイルでは認証を行わない。`Authorization` ヘッダを付けずに API を呼び出せる(`docs/specs/authentication/` REQ-A08)
- 認証を無効化できるのは `local` プロファイルのみ。dev / stg(`aws` プロファイル)では無効化できない
- 本リポジトリは JWT を発行しない。JWT 検証の動作は自動テストで確認する。自動テストでは、テストコード内で RSA 鍵ペアを生成して JWT を署名する(AWS への接続は不要)

## 3. 技術方針

- API 仕様・入力検証・エラー応答の正本は本リポジトリの `docs/specs/purchase-sales/openapi.yaml` と `design.md` とする。`fasse_infra` の Lambda 実装を基に定めており、置き換えまでの間 Lambda もこの仕様に従う
- JWT は KMS 公開鍵(PEM)を起動時に読み込んで検証し、リクエストの都度 KMS にアクセスしない
- SQL は MyBatis の Mapper XML にプレースホルダ(`#{}`)で記述し、`${}` による文字列埋め込みは使わない
- 依存ライブラリは Spring Boot の依存管理(BOM)に従い、個別にバージョンを固定しない
- セキュリティ、ログ、例外処理、テストのルールは、ルートおよび本リポジトリの `CLAUDE.md` に従う

## 4. 開発環境

- Windows / Mac
- JDK 21
- PostgreSQL 17(ローカルにインストール)

インストール・初期設定の手順は `README.md` に記載する。

## 5. よく使うコマンド

```bash
./gradlew bootRun                             # SPRING_PROFILES_ACTIVE=local
./gradlew test                                # unit + integration tests (requires local PostgreSQL)
./gradlew build                               # build with tests
./gradlew jacocoTestReport                    # coverage report
./gradlew seedLocal -Pconfirm=yes             # reset local DB (fasse) and load test data
```

- 例は Mac のコマンド。Windows では `./gradlew` を `gradlew.bat` に読み替える

- 動作確認は Postman で行う。`fasse_infra/postman/` のコレクションを、ベース URL を `http://localhost:8080` に変えた環境で利用する

## 6. 開発プロセス

- 仕様駆動開発: 機能ごとに `docs/specs/<feature>/` に `requirements.md` / `design.md` / `tasks.md` を作成し、承認を得てから実装する
- 実装が仕様と食い違う場合は、先に仕様を更新してから実装を直す
- コミット前に `./gradlew build` を実行し、テストが失敗する変更はコミットしない
