<details>

<summary>よく使うコマンド</summary>

# PostgreSQL

## Mac

```
psql --version
brew services start postgresql@17
brew services restart postgresql@17
brew services stop postgresql@17
pg_isready -h localhost
psql -U postgres -h localhost -c "select version();"
```

## Windows

VSCodeを管理者権限で起動すること

```
psql --version
net start postgresql-x64-17
net stop postgresql-x64-17
pg_isready -h localhost
psql -U postgres -h localhost -c "select version();"
```

# VSCode

```
# キャッシュを使用せず最新の情報に更新
./gradlew --refresh-dependencies

# ビルド(テスト・カバレッジ 80% の検証を含む)
./gradlew build

# テスト(fasse_test データベースを使用する)
./gradlew test

# カバレッジレポート(build/reports/jacoco/test/html/index.html)
./gradlew jacocoTestReport

# 開発用 DB(fasse)の全データを削除してテストデータを投入
./gradlew seedLocal -Pconfirm=yes

# ローカル起動(システム環境変数 SPRING_PROFILES_ACTIVE=local が必要)
./gradlew bootRun

```

**テストは[fasse_test]のデータを削除・投入する。データベース名が[_test]で終わらない場合、テストデータの投入は中止される**

[Ctrl + Shift + P]を押下し、コマンドパレットを開く

```
> Developer: Reload Window
```

</details>

<details>

<summary>Mac環境構築</summary>

# Mac 環境構築

ワークスペースの[docs]リポジトリの手順書に従う

- [Mac_PostgreSQL.md]: PostgreSQL 17 のインストール、[postgres]ユーザー、[fasse] / [fasse_test]の作成
- [Mac_SpringBoot.md]: JDK 21、VSCode の設定、[application-*.yaml]の作成、起動・テスト

[application-*.yaml]の内容、開発用データの投入、API の呼び出しは、下の「Windows環境構築」の[SpringBoot]と同じ

</details>

<details>

<summary>Windows環境構築</summary>

# Windows 環境構築

## Google Chrome

Google Chrome がインストールされていないと、[flutter doctor -v]が終了しないため、インストールする

## Git For Windows

### install

[Override the default branch name for new repositories]を選択 > [main]に変更
[Checkout as-is, commit as-is]を選択
他は default で[Next] > [Finish]を押下

### コマンドプロンプトを開き、version を確認

```
git --version
```

### Git 初期設定

```
git config --global user.name "<<_git_user_name_>>"
git config --global user.email "<<_git_user_email_>>"
```

## TortoiseGit

### install

すべてデフォルトでインストール

## Flutter SDK

### install

[`C:\Users\<<_username_>>\dev\flutter\`]となる様に保存

### システム環境変数に以下を追加

```
PATH=%PATH%;"C:\Users\<<_username_>>\dev\flutter\bin"
```

### Flutter が利用可能になっていることを確認

コマンドプロンプトを開き、以下のコマンドを実行

```
flutter --version
flutter doctor -v
```

**10 分程度、何も表示されずに処理に時間が掛かる可能性あり**

## OpenJDK21

[openjdk-21+35_windows-x64_bin.zip]
[`C:\Users\<<_username_>>\dev\jdk-21\`]となる様に保存

### システム環境変数に以下を追加

```
JAVA_HOME="C:\Users\<<_username_>>\dev\jdk-21"
PATH=%PATH%;"%JAVA_HOME%\bin"
```

### コマンドプロンプトを開き、version を確認

```
java --version
```

## Visual Studio Code

### install

すべてデフォルトでインストール

### システム環境変数に以下を追加

```
SPRING_PROFILES_ACTIVE=local
```

### Visual Studio Code Settings

[File] > [Preferences] > [Settings]を押下 > 右上の[Open Settings(JSON)]を押下
以下の設定を追加

```
{
    "java.jdt.ls.java.home": "C:/Users/<<_username_>>/dev/jdk-21",
    "java.configuration.runtimes": [
        {
            "name": "JavaSE-21",
            "path": "C:/Users/<<_username_>>/dev/jdk-21",
            "default": true,
        },
    ],
    "java.import.gradle.java.home": "C:/Users/<<_username_>>/dev/jdk-21",
    // "http.proxy": "http://<<_proxy_>>:8080",
    // "https.proxy": "http://<<_proxy_>>:8080",
    // "http.proxyStrictSSL": false
}
```

### VSCode Extensions

[Visual Studio Code] > [左側の Extensions]を押下
[Search Extensions in Marketplace]で以下を検索して[install]を押下

- Flutter
- Extension Pack for Java
- Gradle for Java
- Spring Boot Extension Pack

## PostgreSQL 17

### download

[https://www.enterprisedb.com/downloads/postgres-postgresql-downloads]を開く
[PostgreSQL Version]: [17.x]の[Windows x86-64]の[Download]を押下して[postgresql-17.x-windows-x64.exe]を保存

### install

[postgresql-17.x-windows-x64.exe]を実行し、以下の通り設定する

> **[`<<_password_>>`]には、普段使っているパスワードを絶対に使い回さないこと**
>
> - このパスワードは[application-local.yaml]等に平文で記載する
> - ローカル DB は自分の PC からのみ接続でき、中身もテストデータのみのため、見られても問題ない
> - そのため、簡単な値(例: [postgres]。Mac の手順と同じ)で構わない

- "Installation Directory": [C:\Program Files\PostgreSQL\17]のまま[Next]
- "Select Components": [PostgreSQL Server]、[Command Line Tools]にチェック。[pgAdmin 4]は任意、[Stack Builder]はチェックを外して[Next]
- "Data Directory": [C:\Program Files\PostgreSQL\17\data]のまま[Next]
- "Password": [`<<_password_>>`]を入力して[Next](スーパーユーザー[postgres]のパスワード)
- "Port": [5432]のまま[Next]
- "Advanced Options": [Locale]は[DEFAULT]のまま[Next]
- [Next]でインストールし、[Finish]を押下

**Windows のサービス名は[postgresql-x64-17]。Windows 起動時に自動で起動する**

### 外部から接続されないようにする

[C:\Program Files\PostgreSQL\17\data\postgresql.conf]を管理者権限のエディタで開く
[listen_addresses]が[`'*'`]になっている場合は、以下の通り変更する

```
listen_addresses = 'localhost'
```

コマンドプロンプトを管理者権限で起動し、以下のコマンドを実行してサービスを再起動する

```
net stop postgresql-x64-17
net start postgresql-x64-17
```

**Windows ファイアウォールの許可を求められた場合も、外部からの接続は許可しないこと**

### システム環境変数に以下を追加

> [PATH=%PATH%;"C:\Program Files\PostgreSQL\17\bin"]となる様に追加する

[Win + R] > [sysdm.cpl]を入力 > [OK]を押下
[詳細設定] > [環境変数]を押下
[システム環境変数] > [Path]を選択 > [編集]を押下
[新規]を押下 > [C:\Program Files\PostgreSQL\17\bin]を入力
[%JAVA_HOME%\bin]の下に配置されるまで[上へ]を押下
[環境変数名]: [OK]を押下
[環境変数]: [OK]を押下
[システムのプロパティ]: [OK]を押下

### コマンドプロンプトを開き、version を確認

```
psql --version
```

> [psql (PostgreSQL) 17.x]が表示されることを確認

### 引き続きコマンドプロンプトで database を作成

以下のコマンドを実行し、パスワードを求められたら install 時の[`<<_password_>>`]を入力する

```
createdb -U postgres -h localhost fasse
createdb -U postgres -h localhost fasse_test
psql -U postgres -h localhost -l
```

> 一覧に[fasse]、[fasse_test]が表示され、Owner が[postgres]であることを確認

- [fasse]: ローカル起動(local プロファイル)で使うデータベース
- [fasse_test]: 自動テスト(test プロファイル)で使うデータベース。テストのたびにデータを削除・投入するため、[fasse]とは分ける
- テーブルはアプリケーション起動時・テスト開始時に Flyway が作成するため、ここではデータベースの作成のみを行う

以下のコマンドで接続できることを確認

```
psql -U postgres -h localhost -d fasse -c "select version();"
```

> [PostgreSQL 17.x]と表示されることを確認

GUI クライアントが必要な場合は、[pgAdmin 4]や VSCode の拡張機能等を利用する

## Visual Studio Code 動作確認手順

### PostgreSQL

コマンドプロンプトを管理者権限で起動し、以下のコマンドを実行

```
# 停止
net stop postgresql-x64-17
# 起動
net start postgresql-x64-17
```

上記コマンドで起動できない場合、[サービス]から起動する

```
[Win + R > services.msc]を入力
[postgresql-x64-17]を右クリック > [再起動]を押下
```

### SpringBoot

[fasse_back]プロジェクトを[Git Clone]
[fasse_back]プロジェクトを[Visual Studio Code]で開く

#### application-\*.yaml 設定

[src/main/resources/application-*.yaml]は DB のパスワード等を直接記載するため、[.gitignore]の対象としてリポジトリに含めていない
[src/main/resources/application.yaml]をコピーして、以下の 2 ファイルを[src/main/resources/]に作成する

**作成したファイルはコミットしないこと**

[application-local.yaml]: ローカル起動用

```
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fasse
    username: postgres
    password: <<_password_>>

fasse:
  jwt:
    # local プロファイルでは認証を行わないため、JWT の公開鍵(fasse.jwt)は設定不要
    public-key-pem: ""
  cors:
    allowed-origins: http://localhost:5000
```

[application-test.yaml]: 自動テスト用

```
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fasse_test
    username: postgres
    password: <<_password_>>

fasse:
  jwt:
    # テストではテストコード内で生成した鍵ペアの公開鍵を設定するため空とする
    public-key-pem: ""
  cors:
    allowed-origins: http://localhost:5000
```

- [`<<_password_>>`]は PostgreSQL の install 時に[postgres]に設定したパスワード(Mac は[postgres])
- 本ファイルは画面共有で見られる前提のため、普段使っているパスワードを記載しないこと(Windows は[PostgreSQL 17]の[install]を参照)
- [public-key-pem]が未設定・不正の場合もアプリケーションは起動するが、全 API が 401 を返す

[src/main/java/com/example/fasse_back/FasseBackApplication.java]をデバッグ実行

- 起動時に Flyway が[fasse]にテーブルを作成する(作成済みの場合は未適用のマイグレーションのみ適用する)
- ログはコンソールと[logs/fasse_back.log]に出力される(日次ローテーション、7 日保持)

#### 開発用データの投入(任意)

[fasse]はテーブルのみの空の状態で始まるため、動作確認用にテストデータ([src/test/resources/testdata/])を投入できる

```
./gradlew seedLocal -Pconfirm=yes
```

**実行すると[fasse]の全データを削除してから投入する。登録済みのデータはすべて消えるため注意すること**

- [-Pconfirm=yes]を付けない場合は、DB に接続せずに終了する
- 接続先は[application-local.yaml]の設定。ホストが[localhost]以外の場合は実行されない
- テーブルが未作成でも実行できる(投入前に Flyway がテーブルを作成する)
- 投入後にアプリケーションから登録しても、伝票番号・id はテストデータと重複しない
- 動作確認でデータが崩れた場合も、同じコマンドで元の状態に戻せる

#### API の呼び出し(認証なし)

local プロファイルでは認証を行わないため、[Authorization]ヘッダを付けずに API を呼び出せる(仕様は[docs/specs/authentication/]の REQ-A08)

- 起動時に[Authentication is DISABLED (local profile)]の WARN ログが出力される
- [Authorization]ヘッダを付けた場合も、ヘッダは参照されずに受け付けられる
- ログの[userId]は空になる
- Postman で確認する場合は[fasse_infra/postman/]のコレクションを使い、ベース URL を[http://localhost:8080]に変更した環境で実行する

```
curl http://localhost:8080/items
```

> 認証を無効化できるのは local プロファイルのみ。dev / stg(aws プロファイル)では JWT が必須で、JWT が無い・不正な場合は 401 と[{"message": "...", "requestId": "..."}]が返る

### Flutter

[fasse_front]プロジェクトを[Git Clone]
[fasse_front]プロジェクトを[Visual Studio Code]で開く
[Ctrl + @]を押下して[Terminal]を開く
以下のコマンドを実行する

```
flutter clean
flutter pub get
flutter build web
flutter run -d chrome
```

#### CORS 対応

Flutter-SpringBoot をローカル環境で連携すると、[CORS: Cross-Origin Resource Sharing]で止められるため、開発用に以下を修正

[`C:\Users\<<_username_>>\dev\flutter\packages\flutter_tools\lib\src\web\chrome.dart`]を開く

```
      '--disable-extensions',
      '--disable-web-security', // 開発用にこの行を追加
```

[`C:\Users\<<_username_>>\dev\flutter\bin\cache\flutter_tools.stamp`]を削除
**ビルド時に再作成されるファイルのため、削除しても問題ない**

Chrome で Flutter アプリが動作することを確認

### Android Studio をインストールした場合

flutter doctor --android-licenses

</details>

<details>

<summary>実装機能</summary>

# システム構成

- Database: PostgreSQL
- Back-End: SpringBoot
- Front-End: Flutter

# 実装機能

- データ抽出、表示
- データ登録
- 画像登録
- ファイルアップロード、データ登録
- ファイルダウンロード
- PDF 出力
- ログイン
- ログアウト
- ログ出力
- オンデマンドバッチ

# テスト自動化

- SpringBoot のテスト自動化
- Flutter のテスト自動化

# 教育目標

- SpringBoot で PostgreSQL からデータを抽出し、JSON データを返却できること
- SpringBoot で JSON データを PostgreSQL に登録できること
- Flutter で WebAPI の GET メソッドをコールし、返却された JSON データを表示できること
- Flutter で WebAPI の POST メソッドをコールし、JSON データを送信できること

</details>
