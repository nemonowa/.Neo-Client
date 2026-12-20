<div align="center">

# 🚀｜.Neo-Client - Minecraft Launcher Profile

**説明：** NEXUS専用のMinecraft の特殊バージョン。<br>`.minecraft/versions`に`.Neo-Client`フォルダを置くだけで、環境構築が自動でできる！

*Install once. Launch from the official launcher. Mods come by themselves.*

![Minecraft](https://img.shields.io/badge/Minecraft-26.3-62b47a)
![Loader](https://img.shields.io/badge/loader-Fabric-dbd0b4)
![Java](https://img.shields.io/badge/Java-25-b07219)
![Platform](https://img.shields.io/badge/platform-Windows%20%7C%20macOS%20%7C%20Linux-555)

</div>

---

## ❱ 情報【Information】

Minecraft の公式ランチャーのインストール一覧に「.Neo-Client」を足す。<br>
起動すると Fabric 経由で 26.3 を立ち上げ、必要な Mod（Fabric API・Sodium・Iris・NeoMods）が無ければ自動で入れる。

```text
Name     : .Neo-Client
Version  : 1.1
Requires : Minecraft 26.3 / Java 25 / 公式ランチャー
Platform : Windows / macOS / Linux
Loader   : Fabric Loader 0.19.5
Author   : argonaute_nemo
```

---

## ❱ 特徴【Highlights】

- 🖱️ **公式ランチャーのまま**：別のランチャーを入れず、いつものインストール一覧から起動する
- 📦 **Mod を自動で用意**：Fabric API・Sodium・Iris は Modrinth から、NeoMods は GitHub のリリースから、起動時に入れる
- 🛡️ **確かめてから入れる**：取得先は Modrinth と NeoMods のリリースだけ。ハッシュが合わないファイルは捨てる
- 🛟 **止まらない**：Mod を取得できなくても、ゲームはそのまま起動を続ける
- 🔄 **自動で最新に**：リリースを出すと、次の起動から .Neo-Client 本体と NeoMods が最新の版に入れ替わる
- 🗂️ **専用のフォルダ**：セーブ・設定・Mod は `versions\.Neo-Client` に置き、通常の Minecraft とは混ざらない
- 📝 **ログを残す**：起動のたびにログをファイルへ保存する

---

## ❱ 導入【Introduction】

**Windows・macOS・Linux のどれでも使える。** [`Neo-Client.zip`](https://github.com/nemonowa/.Neo-Client/releases/latest/download/Neo-Client.zip) をダウンロードして展開し、次のどちらかで入れる。結果は同じ。

### あなたの Minecraft フォルダ（`.minecraft`）の場所

| OS | 場所 |
|---|---|
| Windows | `%APPDATA%\.minecraft` |
| macOS | `~/Library/Application Support/minecraft` |
| Linux | `~/.minecraft` |

以下、この場所を `<minecraft>` と書く。

### 方法A：スクリプトで入れる

ランチャーを終了してから、展開したフォルダのスクリプトを実行する（「OK: ...」と出れば成功）。展開先はダウンロードなどどこでもよく、`versions` の中に展開する必要はない。

| OS | 実行するもの |
|---|---|
| Windows | `install.cmd` をダブルクリック |
| macOS・Linux | ターミナルで `./install.sh`（実行権限が無ければ `chmod +x install.sh`、または `bash install.sh`） |

`.minecraft` の場所が違う場合は、`./install.sh /path/to/minecraft`（Windows はコマンドプロンプトで `install.cmd "D:\path\to\.minecraft"`）のように第1引数で指定する。Windows で `%APPDATA%\.minecraft` が無い時は、Microsoft Store 版ランチャーの `.minecraft` を探す。

### 方法B：手動で写す

ランチャーを終了してから、展開した中の `.Neo-Client` フォルダを `<minecraft>/versions` に写す。

```text
<minecraft>/versions/.Neo-Client/.Neo-Client.json
```

上の場所に `.Neo-Client.json`（**先頭の `.` ドット抜け注意！** macOS・Linux のファイラーはドット始まりのファイルを隠すので、隠しファイルの表示をオンにして確かめる）ができていればよい。リリースにある単体の `Neo-Client.json` は自動更新用なので、置かない。

### 起動

ランチャーを起動し、インストール一覧の「.Neo-Client」で起動する。Minecraft 26.3・Fabric Loader・`neoclient.jar` は、起動した時にランチャーが自動でダウンロードする。

---

初めて起動した時だけ、コンソールに注意書きを出す。

自分でビルドする場合（JDK 21 以上）：

Windows では `build.cmd` を実行すると、コンパイル・テスト・`neoclient.jar` の作成・`.Neo-Client.json` の sha1 とサイズの更新までまとめて行う（新しい版を出す時は `build.ps1 -Version 1.2` のように版を付ける）。手で行う場合（macOS・Linux。パスに空白が無い所で）：

```text
javac --release 21 -encoding UTF-8 -d out $(find src -name "*.java")
jar --create --file neoclient.jar -C out neo
```

テスト（ローカルの仮サーバーで Mod の取得を確かめる。最後に `ALL PASS`）。テストのクラスは `out` とは別の `tout` に置き、jar に混ぜない：

```text
javac -encoding UTF-8 -cp out -d tout $(find tester -name "*.java")
java -Dtest.root=<空のフォルダ> -cp out:tout neo.client.setup.ModSetupTester
java -Dtest.root=<空のフォルダ> -cp out:tout neo.client.loader.NeoClientTester
```

（Windows のコマンドプロンプトでは `-cp out;tout`）

---

## ❱ 機能【Features】

| 分類 | 内容 |
|---|---|
| 🚀 起動 | Fabric Loader 経由で起動する（Fabric Loader が見つからなければ、案内を出して止める） |
| 📦 Mod | Fabric API・Sodium・Iris を Modrinth から、NeoMods を GitHub のリリース（v26.3 など、Minecraft の版と同じタグ）から取得。同じ Mod の jar が2つあると Fabric が起動しないので、今の版以外は消さずに名前の末尾に `.disabled` を付けて使わないようにする |
| 🔒 安全 | 取得先は Modrinth と NeoMods のリリースだけ・SHA-512 / SHA-256 で検証・大きすぎるファイルは入れない |
| ☕ Java | Java 25 未満で起動すると警告を出す |
| 🗂️ フォルダ | セーブ・`options.txt`・`mods`・リソースパックは `<minecraft>/versions/.Neo-Client/` に保存。音などのアセットとライブラリは通常の Minecraft と共有 |
| 📝 ログ | `versions/.Neo-Client/neoclient_logs/` に保存（最新は `latest.log`。2つ同時に起動した時、後の方は `latest-<番号>.log`）。GitHub への問い合わせのかかった時間と残り回数、MOD の準備にかかった時間も記録する |

---

## ❱ 設定【Options】

ランチャーの「JVM 引数」に足して使う。

| 引数 | 動作 |
|---|---|
| `-Dneo.skipModSetup=true` | Mod の自動導入をしない |
| `-Dneo.updateMods=true` | Fabric API・Sodium・Iris を最新の版に更新する（NeoMods は起動のたびに最新の版を確かめる） |

---

## ❱ 困った時【Troubleshooting】

- **「Minecraft 26.3 本体が見つかりません」**：ランチャーで 26.3 を一度起動してから、もう一度起動する
- **「Fabric Loader が見つかりません」**：ランチャーがライブラリをダウンロードし終えているか確かめる
- **自分で入れた Fabric API・Sodium・Iris・NeoMods の jar が `.jar.disabled` になった**：同じ Mod が2つあったため、.Neo-Client が入れた版を残して名前を変えた。自分の版を使いたい時は、JVM 引数に `-Dneo.skipModSetup=true` を足し、.Neo-Client が入れた方を消してから末尾の `.disabled` を外す（自動導入を止めないと、次の起動でまた入れ直して名前を変える）
- **起動に失敗する**：1回だけ起動して失敗させ、`<minecraft>/versions/.Neo-Client/neoclient_logs/latest.log`（無ければランチャーの `launcher_log.txt`）を送ってください

---

## ❱ 権利【License】

- Minecraft は Mojang の商標であり.Neo-Client は Mojang・Microsoft と無関係。
- Fabric API・Sodium・Iris は、各著作者に帰属し Mod のライセンスに従う。

---

## ❱ 連繫【Link】

- **Download：** [Neo-Client.zip](https://github.com/nemonowa/.Neo-Client/releases/latest/download/Neo-Client.zip)
- **Mod：** [NeoMod](https://github.com/nemonowa/NeoMod)
