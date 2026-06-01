import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ハイスコアの読み込み、保存、判定を行うクラス
 */
public class HighScoreManager {
    // スコアを保存するファイル名
    private static final String FILE_NAME = "highscores.txt";
    // 保存する最大スコア数（上位10個）
    private static final int MAX_SCORES = 10;
    // ハイスコアのエントリーリスト
    private List<HighScoreEntry> highScores;

    /**
     * ハイスコアの1件分のデータを表す内部クラス
     */
    public static class HighScoreEntry implements Comparable<HighScoreEntry> {
        private String name;
        private int score;

        public HighScoreEntry(String name, int score) {
            this.name = name;
            this.score = score;
        }

        public String getName() {
            return name;
        }

        public int getScore() {
            return score;
        }

        @Override
        public int compareTo(HighScoreEntry o) {
            // スコアの降順（高い順）でソートするための比較
            return Integer.compare(o.score, this.score);
        }
    }

    public HighScoreManager() {
        highScores = new ArrayList<>();
        loadScores(); // 起動時にファイルからロード
    }

    /**
     * 現在のハイスコアリストを取得
     */
    public List<HighScoreEntry> getHighScores() {
        return highScores;
    }

    /**
     * スコアが上位10位にランクインできるか判定
     */
    public boolean isHighScore(int score) {
        if (score <= 0) return false; // 0点以下は対象外
        if (highScores.size() < MAX_SCORES) {
            return true; // 登録数が10未満なら無条件でランクイン
        }
        // 最下位のスコアよりも高ければランクイン
        return score > highScores.get(highScores.size() - 1).getScore();
    }

    /**
     * 新しいハイスコアを追加し、保存する
     */
    public void addHighScore(String name, int score) {
        if (name == null || name.trim().isEmpty()) {
            name = "Player"; // 名前が空ならデフォルト値
        }
        // 特殊文字のカンマを除去して登録
        name = name.replace(",", "").trim();
        highScores.add(new HighScoreEntry(name, score));
        
        // ソートして上位10個のみ残す
        Collections.sort(highScores);
        while (highScores.size() > MAX_SCORES) {
            highScores.remove(highScores.size() - 1);
        }
        
        saveScores(); // ファイルに保存
    }

    /**
     * ファイルからスコアを読み込む
     */
    private void loadScores() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 2);
                if (parts.length == 2) {
                    try {
                        String name = parts[0];
                        int score = Integer.parseInt(parts[1]);
                        highScores.add(new HighScoreEntry(name, score));
                    } catch (NumberFormatException e) {
                        // 不正な数値フォーマットはスキップ
                    }
                }
            }
            Collections.sort(highScores); // 念のためソート
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * スコアをファイルに保存する
     */
    private void saveScores() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (HighScoreEntry entry : highScores) {
                writer.write(entry.getName() + "," + entry.getScore());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
