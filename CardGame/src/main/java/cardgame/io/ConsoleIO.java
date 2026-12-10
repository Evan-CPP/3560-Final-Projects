package cardgame.io;

public interface ConsoleIO {
    String readLine();

    void println(String message);

    void print(String message);

    default void println() {
        println("");
    }
}