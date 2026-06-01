// ウィンドウを表示するためのSwingライブラリの「JFrame」クラスをインポート
import javax.swing.JFrame;

// Window枠（JFrame）の機能を引き継いだ（継承した）「SnakeGame」クラスを定義
public class SnakeGame extends JFrame {

    // コンストラクタ（このクラスが呼び出された時に最初に動く初期設定）
    public SnakeGame() {
        // 先ほど作成したゲーム画面（JPanelを継承したGamePanel）をウィンドウに追加
        this.add(new GamePanel());
        // ウィンドウの左上のタイトルバーに表示される名前を設定
        this.setTitle("Snake Game");
        // ウィンドウの「×」ボタンを押した時に、プログラム自体も完全に終了するように設定
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // ユーザーがウィンドウのサイズを手動で引き伸ばしたり縮めたりできないように固定
        this.setResizable(false);
        // 中に追加したGamePanelの推奨サイズ（600x600）に合わせて、ウィンドウ枠のサイズを自動調整
        this.pack();
        // ウィンドウを画面上に表示（これをtrueにしないと画面に出てきません）
        this.setVisible(true);
        // ウィンドウを画面の中央に配置（引数をnullにするとデスクトップの真ん中に表示されます）
        this.setLocationRelativeTo(null);
    }

    // Javaプログラムが起動したときに最初に実行される「メインメソッド」
    public static void main(String[] args) {
        // SnakeGameクラスのインスタンス（実体）を作成し、ゲームを起動する
        new SnakeGame();
    }
}
