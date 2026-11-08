package MySh;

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
    } else {
      Shell.getOut().println("\r" + cmd + ": command not found");
    }
  }
}
