package MySh;

import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

class BuiltinCommands {
  static private PrintStream out = Shell.getOut();

  private BuiltinCommands() {}

  static void echo(String[] arguments) {
    if (arguments.length == 1) {
      out.print("\r\n");
      return;
    }

    String content = String.join(" ", Arrays.copyOfRange(arguments, 1, arguments.length));
    out.println("\r" + content);
  }

  static void exit(String[] arguments) {
    Shell.terminateSession();
  }

  static void type(String[] arguments) {
    if (arguments.length == 1) {
      out.println("Error: not enough arguments");
      return;
    }

    String command = arguments[1];

    if (Shell.isBuiltInCommand(command)) {
      out.println(command + " is a shell builtin");
      return;
    }

    String cmdPath = Shell.locateExecutable(command);

    if (cmdPath == null) {
      out.println(command + ": not found");
      return;
    }

    out.println(command + " is " + cmdPath);
  }

  static void pwd(String[] arguments) {
    out.print("\r" + Shell.getCwd() + "\n");
  }

  static void cd(String[] arguments) {
    if (arguments.length == 1) {
      out.println("cd: not enough arguments");
      return;
    }

    String pathArg = arguments[1];
    Path newPath = Path.of(pathArg).normalize();

    // Handle tilde ~
    if (newPath.startsWith("~")) {
      newPath = Path.of(newPath.toString().replaceFirst("~", System.getenv("HOME") + "/")).normalize();
    }

    // Relative path . or ..
    if (!newPath.startsWith("~") && !newPath.startsWith(File.separator)) {
      newPath = Path.of(Shell.getCwd() + File.separator + newPath.toString()).normalize();
    }

    if (Files.isDirectory(newPath)) {
      if (Files.isExecutable(newPath)) {
        Shell.cd(newPath);
      } else {
        out.println("cd: " + newPath + ": Permission denied");
      }
    } else {
      out.println("cd: " + newPath + ": No such file or directory");
    }
  }
}
