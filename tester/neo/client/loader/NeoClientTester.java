package neo.client.loader;

import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;

/**
 * NeoClient のゲームのフォルダの切り替えのテスト。
 * 実行: java -Dtest.root=<空の作業dir> -cp out:tout neo.client.loader.NeoClientTester   (最後に ALL PASS。Windows は out;tout)
 */
public class NeoClientTester {

    static int pass = 0, fail = 0;

    static void check(String name, boolean ok) {
        if (ok) pass++; else fail++;
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + name);
    }

    static void touch(File f, long time) throws Exception {
        Files.write(f.toPath(), new byte[]{1});
        f.setLastModified(time);
    }

    public static void main(String[] args) throws Exception {
        File root = Files.createTempDirectory(new File(System.getProperty("test.root")).toPath(), "mc").toFile();
        File own = new File(root, "versions/.Neo-Client");
        own.mkdirs();

        System.out.println("T1: .minecraft を渡されたら versions/.Neo-Client に切り替える");
        check("切り替え先", NeoClient.selectGameDir(root).equals(own));
        check("versionDir は自分自身", NeoClient.versionDir(own).equals(own));
        check("元の .minecraft からの versionDir", NeoClient.versionDir(root).equals(own));

        System.out.println("T2: versions/.Neo-Client が無い(ランチャーで別のフォルダを指定した)なら変えない");
        File custom = Files.createTempDirectory(root.toPath(), "custom").toFile();
        check("変えない", NeoClient.selectGameDir(custom).equals(custom));

        System.out.println("T3: 引数の --gameDir を差し替える(無ければ足す)");
        String[] in = {"--username", "a", "--gameDir", root.getPath(), "--assetsDir", "x"};
        String[] out = NeoClient.withGameDir(in, own);
        check("値だけ差し替え、ほかはそのまま", Arrays.equals(out,
                new String[]{"--username", "a", "--gameDir", own.getPath(), "--assetsDir", "x"}));
        check("元の配列は変えない", in[3].equals(root.getPath()));
        check("--gameDir が無ければ末尾に足す", Arrays.equals(NeoClient.withGameDir(new String[]{"--demo"}, own),
                new String[]{"--demo", "--gameDir", own.getPath()}));
        check("--gameDir は1つだけ", Arrays.stream(out).filter("--gameDir"::equals).count() == 1);

        System.out.println("T4: ゲームのフォルダを別の場所にしていても、neoclient.jar の場所から本当の versions/.Neo-Client を見つける");
        File jar = new File(root, "libraries/neo/neoclient.jar");
        jar.getParentFile().mkdirs();
        Files.write(jar.toPath(), new byte[]{0});
        check("別のフォルダでも本当の versions/.Neo-Client", NeoClient.clientDir(jar, custom).equals(own.getAbsoluteFile()));
        check("通常の起動でも同じ場所", NeoClient.clientDir(jar, NeoClient.selectGameDir(root)).equals(own.getAbsoluteFile()));
        check("jar の場所が分からなければ今まで通り", NeoClient.clientDir(null, custom).equals(NeoClient.versionDir(custom)));
        File stray = new File(Files.createTempDirectory(root.toPath(), "x").toFile(), "neoclient.jar");
        Files.write(stray.toPath(), new byte[]{0});
        check("libraries/neo の外の jar なら今まで通り", NeoClient.clientDir(stray, custom).equals(NeoClient.versionDir(custom)));

        System.out.println("T5: ログや初回の印を書けなくても、例外を投げずに続ける");
        File blocked = Files.createTempDirectory(root.toPath(), "blocked").toFile();
        Files.write(new File(blocked, "neoclient_logs").toPath(), new byte[]{0}); // フォルダの代わりにファイルがある
        java.io.PrintStream err = System.err;
        System.setErr(new java.io.PrintStream(new java.io.ByteArrayOutputStream()));
        boolean logOk, firstRun;
        try {
            logOk = NeoClient.startLogCapture(blocked);
            firstRun = NeoClient.markFirstRun(new File(new File(blocked, "neoclient_logs"), "game"));
        } finally {
            System.setErr(err);
        }
        check("ログを作れなければ false(落ちない)", !logOk);
        check("初回の印を書けなければ false(落ちない)", !firstRun);

        System.out.println("T6: 古いログは更新日時の古い順に消し、前回のログは残す");
        File logs = Files.createTempDirectory(root.toPath(), "logs").toFile();
        long base = 1_700_000_000_000L;
        // 古い latest-<番号>.log (名前順では日時の名前より後ろに並ぶ)
        for (int i = 0; i < 3; i++) touch(new File(logs, "latest-" + (100 + i) + ".log"), base + i * 1000);
        for (int i = 0; i < 8; i++) touch(new File(logs, "20240101-0000" + (10 + i) + ".log"), base + 10_000 + i * 1000);
        File latest = new File(logs, "latest.log");
        touch(latest, base + 100_000);
        String stamp = new java.text.SimpleDateFormat("yyyyMMdd-HHmmss").format(new java.util.Date(base + 100_000));
        touch(new File(logs, stamp + ".log"), base + 50_000); // 同じ秒の名前が既にある
        File next = NeoClient.rotateLogs(logs);
        String[] left = logs.list((d, n) -> n.endsWith(".log"));
        check("今回は latest.log へ書く", next.equals(latest));
        check("前回の latest.log は別の名前で残る", new File(logs, stamp + "-1.log").isFile() && new File(logs, stamp + ".log").isFile());
        check("残すのは10個まで", left != null && left.length == 10);
        check("消えるのは更新日時の古い latest-<番号>.log", !new File(logs, "latest-100.log").exists()
                && !new File(logs, "latest-101.log").exists() && !new File(logs, "latest-102.log").exists());

        System.out.println();
        System.out.println(fail == 0 ? "ALL PASS (" + pass + ")" : "FAILED: PASS=" + pass + " FAIL=" + fail);
        System.exit(fail == 0 ? 0 : 1);
    }
}
