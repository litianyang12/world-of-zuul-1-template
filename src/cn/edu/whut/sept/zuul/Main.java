package cn.edu.whut.sept.zuul;

/**
 * 程序入口类。
 * 负责创建 Game 对象并启动游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Main {

    /**
     * 程序入口方法。
     *
     * @param args 命令行参数，本程序未使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
