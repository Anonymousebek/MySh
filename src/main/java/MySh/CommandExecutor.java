package MySh;

import java.io.PrintStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;

class CommandExecutor {
  void execute(String[] args) {
    if (args.length == 0) {
      return;
    }

    String cmd = args[0];

    if (cmd.length() == 0) {
      return;
    }

    if (Shell.isBuiltInCommand(cmd)) {
      Command command = Shell.builtInCommands.get(cmd);
      command.run(args);
    } else if (Shell.locateExecutable(cmd) != null) {
      ProcessBuilder pb = new ProcessBuilder()
          .directory(Shell.getCwd().toFile())
          .command(args);

      PrintStream out = Shell.getOut();
      PrintStream err = Shell.getErr();

      try {
        Process proc = pb.start();

        try (
          BufferedReader outputReader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
          BufferedReader errorReader = new BufferedReader(new InputStreamReader(proc.getErrorStream()))
        ) {
          String line;

          while ((line = outputReader.readLine()) != null) {
            out.println("\r" + line);
          }

          if (line == null) {
            while ((line = errorReader.readLine()) != null) {
              err.println("\r" + line);
            }
          }
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
    } else {
      Shell.getOut().println("\r" + cmd + ": command not found");
    }
  }
}
