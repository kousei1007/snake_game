import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    // ゲームの更新速度（ミリ秒単位）。数値を大きくするほどヘビの移動スピードが遅くなります。（例: 75ms -> 110ms に変更）
    static final int INITIAL_DELAY = 110;
    static final int MIN_DELAY = 400;  // スピードアップの最小値
    int currentDelay;
    
    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];
    int bodyParts = 6;
    int applesEaten;
    int appleX;
    int appleY;
    char direction = 'R'; // R = right, L = left, U = up, D = down
    boolean running = false;
    Timer timer;
    Random random;
    
    // ハイスコア管理マネージャーとセーブ済みフラグ
    HighScoreManager highScoreManager = new HighScoreManager();
    boolean scoreSaved = false;

    public GamePanel() {
        random = new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(new Color(30, 39, 46)); // モダンなダークブルーグレー
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        startGame();
    }

    public void startGame() {
        bodyParts = 6;
        applesEaten = 0;
        direction = 'R';
        currentDelay = INITIAL_DELAY;  // スピードをリセット
        for (int i = 0; i < bodyParts; i++) {
            x[i] = 0;
            y[i] = 0;
        }
        newApple();
        running = true;
        scoreSaved = false; // 新規ゲーム開始時にフラグをリセット
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(currentDelay, this);
        timer.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        // グラフィックスオブジェクトを高機能なGraphics2Dにキャスト（変換）
        Graphics2D g2d = (Graphics2D) g;
        // 描画エッジを滑らかにするアンチエイリアシングの設定を有効にする
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (running) {
            // 【グリッド線の描画】
            // 色を白（RGB: 255,255,255）にし、透明度を10（255が最大で透明に近い状態）に設定
            g2d.setColor(new Color(255, 255, 255, 10));
            // 画面の横幅をユニットサイズ（マスのサイズ）で割り、マス目の数だけループ
            for (int i = 0; i < SCREEN_HEIGHT / UNIT_SIZE; i++) {
                // 縦のグリッド線を引く（X座標がiマス分、Yは上端0から下端SCREEN_HEIGHTまで）
                g2d.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, SCREEN_HEIGHT);
                // 横のグリッド線を引く（Xは左端0から右端SCREEN_WIDTHまで、Y座標がiマス分）
                g2d.drawLine(0, i * UNIT_SIZE, SCREEN_WIDTH, i * UNIT_SIZE);
            }

            // 【エサ（リンゴ）の描画】
            // 1. 葉っぱの描画色を黄緑色（R: 46, G: 204, B: 113）に設定
            g2d.setColor(new Color(46, 204, 113));
            // マスの中央上部（Xはマスの半分から2px左、Yは上から1px目）に幅5x高さ5の葉を描く
            g2d.fillOval(appleX + UNIT_SIZE / 2 - 2, appleY + 1, 5, 5);
            // 2. リンゴ本体の描画色を美味しそうな赤色（R: 231, G: 76, B: 60）に設定
            g2d.setColor(new Color(231, 76, 60));
            // 四角いマスの中で少し余白を取るため、座標をX:+2, Y:+3ズラし、幅・高さを4px小さくして丸を描く
            g2d.fillOval(appleX + 2, appleY + 3, UNIT_SIZE - 4, UNIT_SIZE - 4);
            // 3. リンゴの光沢（ハイライト）の描画色を半透明の白色（R,G,B: 255, 不透明度: 180）に設定
            g2d.setColor(new Color(255, 255, 255, 180));
            // リンゴの左上（X座標から+6px, Y座標から+6pxの位置）に幅5x高さ5の小さな光沢を描く
            g2d.fillOval(appleX + 6, appleY + 6, 5, 5);

            // 【ヘビの描画】
            for (int i = 0; i < bodyParts; i++) {
                // 頭（最初の関節：i == 0）の描画
                if (i == 0) {
                    // 1. 頭の輪郭の色を鮮やかな緑色（R: 46, G: 204, B: 113）に設定
                    g2d.setColor(new Color(46, 204, 113));
                    // 頭の座標にマスのサイズ（UNIT_SIZE）で、角を丸めた四角（角の丸み12px）を描く
                    g2d.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 12, 12);
                    
                    // 2. 白目の色を完全な白色に設定
                    g2d.setColor(Color.WHITE);
                    int eyeSize = 6;    // 白目の直径を6pxに設定
                    int pupilSize = 3;  // 黒目の直径を3pxに設定
                    
                    // 右方向に進んでいる時の目の位置（進行方向の右側＝頭の右端に目を寄せる）
                    if (direction == 'R') {
                        // 右上側の白目を描画（X座標は右寄りの+12px、Y座標は上から+4px）
                        g2d.fillOval(x[i] + 12, y[i] + 4, eyeSize, eyeSize);
                        // 右下側の白目を描画（X座標は右寄りの+12px、Y座標は下から+14px）
                        g2d.fillOval(x[i] + 12, y[i] + 14, eyeSize, eyeSize);
                        // 目の色を黒色に変更
                        g2d.setColor(Color.BLACK);
                        // 右上側の黒目を描画（白目の中心よりさらに進行方向の右寄り+14px、Y座標+5pxに配置）
                        g2d.fillOval(x[i] + 14, y[i] + 5, pupilSize, pupilSize);
                        // 右下側の黒目を描画（白目の中心よりさらに進行方向の右寄り+14px、Y座標+15pxに配置）
                        g2d.fillOval(x[i] + 14, y[i] + 15, pupilSize, pupilSize);
                    } 
                    // 左方向に進んでいる時の目の位置（進行方向の左側＝頭の左端に目を寄せる）
                    else if (direction == 'L') {
                        // 左上側の白目を描画（X座標は左寄りの+6px、Y座標は上から+4px）
                        g2d.fillOval(x[i] + 6, y[i] + 4, eyeSize, eyeSize);
                        // 左下側の白目を描画（X座標は左寄りの+6px、Y座標は下から+14px）
                        g2d.fillOval(x[i] + 6, y[i] + 14, eyeSize, eyeSize);
                        // 目の色を黒色に変更
                        g2d.setColor(Color.BLACK);
                        // 左上側の黒目を描画（進行方向の左端寄りの+7px、Y座標+5pxに配置）
                        g2d.fillOval(x[i] + 7, y[i] + 5, pupilSize, pupilSize);
                        // 左下側の黒目を描画（進行方向の左端寄りの+7px、Y座標+15pxに配置）
                        g2d.fillOval(x[i] + 7, y[i] + 15, pupilSize, pupilSize);
                    } 
                    // 上方向に進んでいる時の目の位置（進行方向の上側＝頭の上端に目を寄せる）
                    else if (direction == 'U') {
                        // 左上側の白目を描画（X座標は左から+4px、Y座標は上寄りの+6px）
                        g2d.fillOval(x[i] + 4, y[i] + 6, eyeSize, eyeSize);
                        // 右上側の白目を描画（X座標は右から+14px、Y座標は上寄りの+6px）
                        g2d.fillOval(x[i] + 14, y[i] + 6, eyeSize, eyeSize);
                        // 目の色を黒色に変更
                        g2d.setColor(Color.BLACK);
                        // 左上側の黒目を描画（X座標+5px、進行方向の上端寄りのY座標+7pxに配置）
                        g2d.fillOval(x[i] + 5, y[i] + 7, pupilSize, pupilSize);
                        // 右上側の黒目を描画（X座標+15px、進行方向の上端寄りのY座標+7pxに配置）
                        g2d.fillOval(x[i] + 15, y[i] + 7, pupilSize, pupilSize);
                    } 
                    // 下方向に進んでいる時の目の位置（進行方向の下側＝頭の下端に目を寄せる）
                    else if (direction == 'D') {
                        // 左下側の白目を描画（X座標は左から+4px、Y座標は下寄りの+12px）
                        g2d.fillOval(x[i] + 4, y[i] + 12, eyeSize, eyeSize);
                        // 右下側の白目を描画（X座標は右から+14px、Y座標は下寄りの+12px）
                        g2d.fillOval(x[i] + 14, y[i] + 12, eyeSize, eyeSize);
                        // 目の色を黒色に変更
                        g2d.setColor(Color.BLACK);
                        // 左下側の黒目を描画（X座標+5px、進行方向の下端寄りのY座標+13pxに配置）
                        g2d.fillOval(x[i] + 5, y[i] + 13, pupilSize, pupilSize);
                        // 右下側の黒目を描画（X座標+15px、進行方向の下端寄りのY座標+13pxに配置）
                        g2d.fillOval(x[i] + 15, y[i] + 13, pupilSize, pupilSize);
                    }
                } 
                // 体（頭以外の関節：i > 0）の描画
                else {
                    // 尻尾に向かう（ループ回数 i が増える）ほど緑の値（G）を減算し、暗い緑にする計算（最低輝度は100でキープ）
                    int greenValue = Math.max(100, 180 - (i * 6));
                    // 計算した色（RGB: 39, greenValue, 96）を体パーツの描画色として設定
                    g2d.setColor(new Color(39, greenValue, 96));
                    // 節々の境界線（スキマ）を作るために、X座標+1, Y座標+1し、サイズをマスの大きさより縦横2px小さくして角丸四角（丸み8px）を描画
                    g2d.fillRoundRect(x[i] + 1, y[i] + 1, UNIT_SIZE - 2, UNIT_SIZE - 2, 8, 8);
                }
            }
            
            // 【スコア表示】
            // 文字の色を少し控えめな半透明の白（RGB: 255,255,255, 不透明度: 200）に設定
            g2d.setColor(new Color(255, 255, 255, 200));
            // 文字フォントを OS標準の「Segoe UI」、太字（BOLD）、サイズ30に設定
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 30));
            // 設定したフォントのピクセル幅や高さを取得するためのメトリクス（計算器）を取得
            FontMetrics metrics = getFontMetrics(g2d.getFont());
            // 文字列を描画（X座標は「(画面幅 - スコア文字全体の幅) / 2」で水平中央揃え、Y座標はフォントサイズ+10px上から下げた位置）
            g2d.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics.stringWidth("Score: " + applesEaten)) / 2, g2d.getFont().getSize() + 10);
        } else {
            // ゲームオーバー処理へ移行
            gameOver(g);
        }
    }

    public void newApple() {
        boolean onSnake;
        do {
            appleX = random.nextInt((int)(SCREEN_WIDTH / UNIT_SIZE)) * UNIT_SIZE;
            appleY = random.nextInt((int)(SCREEN_HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
            
            // リンゴが蛇の体上にないかチェック
            onSnake = false;
            for (int i = 0; i < bodyParts; i++) {
                if (x[i] == appleX && y[i] == appleY) {
                    onSnake = true;
                    break;
                }
            }
        } while (onSnake);  // 蛇の上にある限り、ループを続ける
    }

    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U':
                y[0] = y[0] - UNIT_SIZE;
                break;
            case 'D':
                y[0] = y[0] + UNIT_SIZE;
                break;
            case 'L':
                x[0] = x[0] - UNIT_SIZE;
                break;
            case 'R':
                x[0] = x[0] + UNIT_SIZE;
                break;
        }
    }

    public void checkApple() {
        if ((x[0] == appleX) && (y[0] == appleY)) {
            bodyParts++;
            applesEaten++;
            newApple();
            
            // リンゴを食べるたびにスピードアップ（DELAYを短くする）
            if (currentDelay > MIN_DELAY) {
                currentDelay -= 2;  // 3ms短くする（緩やかなスピードアップ）
                if (currentDelay < MIN_DELAY) {
                    currentDelay = MIN_DELAY;  // 最小値を超えないようにする
                }
                // タイマーを新しいDELAY値で再開始
                timer.stop();
                timer = new Timer(currentDelay, this);
                timer.start();
            }
        }
    }

    public void checkCollisions() {
        // 頭が体にぶつかったかチェック
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                running = false;
            }
        }
        // 左の壁
        if (x[0] < 0) {
            running = false;
        }
        // 右の壁
        if (x[0] >= SCREEN_WIDTH) {
            running = false;
        }
        // 上の壁
        if (y[0] < 0) {
            running = false;
        }
        // 下の壁
        if (y[0] >= SCREEN_HEIGHT) {
            running = false;
        }

        if (!running) {
            timer.stop();
            checkAndSaveHighScore(); // ゲーム終了時にハイスコア判定・保存処理を呼ぶ
        }
    }

    public void gameOver(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 暗い半透明のオーバーレイを描画してゲーム画面を暗くする
        g2d.setColor(new Color(0, 0, 0, 200)); // 少し濃い黒
        g2d.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        // --- 左半分：ゲームオーバー情報 ---
        // 1. "Game Over" テキスト
        g2d.setColor(new Color(231, 76, 60)); // 赤色
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 45));
        FontMetrics fmGameOver = getFontMetrics(g2d.getFont());
        int leftCenterX = 175; // 左半分の中心（0〜350の範囲）
        g2d.drawString("Game Over", leftCenterX - fmGameOver.stringWidth("Game Over") / 2, 220);

        // 2. スコア
        g2d.setColor(Color.white);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 28));
        FontMetrics fmScore = getFontMetrics(g2d.getFont());
        g2d.drawString("Your Score: " + applesEaten, leftCenterX - fmScore.stringWidth("Your Score: " + applesEaten) / 2, 280);

        // 3. リスタート案内
        g2d.setColor(new Color(255, 255, 255, 180));
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        FontMetrics fmRestart = getFontMetrics(g2d.getFont());
        g2d.drawString("Press SPACE to Restart", leftCenterX - fmRestart.stringWidth("Press SPACE to Restart") / 2, 360);

        // --- 右半分：ハイスコアボード (境界線を引く) ---
        g2d.setColor(new Color(255, 255, 255, 30));
        g2d.drawLine(350, 80, 350, 520); // 縦のセパレーター

        // 1. ハイスコアタイトル
        g2d.setColor(new Color(241, 196, 15)); // ゴールド色
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 24));
        FontMetrics fmLeaderboard = getFontMetrics(g2d.getFont());
        int rightCenterX = 475; // 右半分の中心（350〜600の範囲）
        g2d.drawString("HIGH SCORES", rightCenterX - fmLeaderboard.stringWidth("HIGH SCORES") / 2, 110);

        // 2. リスト表示
        java.util.List<HighScoreManager.HighScoreEntry> scores = highScoreManager.getHighScores();
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        int startY = 160;
        int rowHeight = 33; // 10個表示するのに十分な高さ（160 + 33 * 10 = 490）

        for (int i = 0; i < 10; i++) {
            int currentY = startY + (i * rowHeight);
            
            // 順位番号
            g2d.setColor(new Color(241, 196, 15)); // 順位はゴールド調
            g2d.drawString(String.format("%2d. ", i + 1), 380, currentY);

            if (i < scores.size()) {
                HighScoreManager.HighScoreEntry entry = scores.get(i);
                
                // プレイヤー名
                g2d.setColor(Color.WHITE);
                // 長すぎる名前は省略する
                String displayName = entry.getName();
                if (displayName.length() > 10) {
                    displayName = displayName.substring(0, 8) + "..";
                }
                g2d.drawString(displayName, 420, currentY);

                // スコア（右寄せ）
                g2d.setColor(new Color(46, 204, 113)); // スコアは明るい緑
                String scoreStr = String.valueOf(entry.getScore());
                FontMetrics fmItemScore = getFontMetrics(g2d.getFont());
                g2d.drawString(scoreStr, 560 - fmItemScore.stringWidth(scoreStr), currentY);
            } else {
                // 空き枠
                g2d.setColor(new Color(255, 255, 255, 50));
                g2d.drawString("---", 420, currentY);
                g2d.drawString("---", 540, currentY);
            }
        }
    }

    /**
     * ハイスコア判定と保存ダイアログの表示
     */
    private void checkAndSaveHighScore() {
        if (!scoreSaved) {
            scoreSaved = true;
            if (highScoreManager.isHighScore(applesEaten)) {
                // ダイアログを表示してプレイヤー名を入力してもらう
                javax.swing.SwingUtilities.invokeLater(() -> {
                    String name = javax.swing.JOptionPane.showInputDialog(
                        this,
                        "ハイスコア達成！名前を入力してください（10文字以内）:",
                        "NEW HIGH SCORE!",
                        javax.swing.JOptionPane.PLAIN_MESSAGE
                    );
                    highScoreManager.addHighScore(name, applesEaten);
                    repaint(); // ランキング更新を即座に再描画する
                });
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') {
                        direction = 'L';
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') {
                        direction = 'R';
                    }
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') {
                        direction = 'U';
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') {
                        direction = 'D';
                    }
                    break;
                case KeyEvent.VK_SPACE:
                    if (!running) {
                        startGame();
                    }
                    break;
            }
        }
    }
}
