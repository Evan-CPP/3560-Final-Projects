package cardgame.io;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

public class StandardConsoleIO implements ConsoleIO {
    private final Scanner scanner;
    private final PrintStream out;

    public StandardConsoleIO() {
        this(System.in, System.out);
    }

    public StandardConsoleIO(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in);
        this.out = out;
    }

    @Override
    public String readLine() {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }

    @Override
    public void println(String message) {
        out.println(message);
    }

    @Override
    public void print(String message) {
        out.print(message);
    }
}