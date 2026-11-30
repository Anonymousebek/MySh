package MySh;

import java.io.File;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public final class Shell {
  private Shell() {}

  private static InputStream in = System.in;
  private static PrintStream out = System.out;
  private static PrintStream err = System.err;
  private static Path cwd = Path.of(System.getProperty("user.dir"));

  public static Path getCwd() {
    return cwd;
  }

  public static InputStream getIn() {
    return in;
  }

  public static PrintStream getOut() {
    return out;
  }

  public static PrintStream getErr() {
    return err;
  }

  private static boolean isOpen = true;

  public static boolean isOpen() {
    return isOpen;
  }

  public static void terminateSession() {
    out.print(Chars.CTRL_D);
    out.close();
    isOpen = false;
  }

  public final static Map<String, Command> builtInCommands = new HashMap<>() {
    {
      put("exit", (args) -> isOpen = false);
      put("echo", (args) -> {
        if (args.length == 1) {
          out.print("\r\n");
          return;
        }

        String content = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        out.println("\r" + content);
      });
      put("type", new TypeCommand());
      put("pwd", (args) -> out.print("\r" + cwd + "\n"));
    }
  };

  public static boolean isBuiltInCommand(String cmd) {
    return builtInCommands.containsKey(cmd);
  }

  private static void enableRawMode() {
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        String[] command = { "/bin/sh", "-c", "stty sane </dev/tty" };
        new ProcessBuilder().command(command).inheritIO().start().waitFor();
      } catch (Exception ex) {
        ex.printStackTrace();
      }
    }));

    try {
      String[] command = { "/bin/sh", "-c", "stty -echo raw </dev/tty" };
      new ProcessBuilder().command(command).inheritIO().start().waitFor();
    } catch (Exception ex) {
      ex.printStackTrace();
    }
  }

  static String locateExecutable(String cmd) {
    String[] syspath = System.getenv("PATH").split(File.pathSeparator);
    for (String path : syspath) {
      String cmdPath = path + File.separatorChar + cmd;
      if (Files.isExecutable(Path.of(cmdPath))) {
        return cmdPath;
      }
    }
    return null;
  }

  public static String[] getCompletionList() {
    return new String[] {};
  }

  public static void run(InputStream stdin, PrintStream stdout) {
    in = stdin;
    out = stdout;

    enableRawMode();

    Parser parser = new Parser();
    CommandExecutor executor = new CommandExecutor();

    InputController reader = new InputController(parser, executor);

    int c;

    out.print("$ ");
    out.flush();

    while (isOpen) {
      try {
        c = in.read();
        reader.read(c);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }
}
