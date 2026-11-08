package MySh;

import java.io.PrintStream;

class InputController {
  private StringBuilder sb = new StringBuilder();

  public final Parser parser;
  public final CommandExecutor executor;

  InputController(Parser parser, CommandExecutor executor) {
    this.parser = parser;
    this.executor = executor;
  }

  void read(int c) {
    PrintStream out = Shell.getOut();

    if (!Shell.isOpen()) {
      out.print(Chars.CTRL_D);
      return;
    }

    switch (c) {
      case -1:
        Shell.terminateSession();
        break;
      case Chars.CTRL_D:
        Shell.terminateSession();
        break;
      case Chars.CTRL_C:
        out.print("\r\n\n$ ");
        sb.setLength(0);
        break;
      case Chars.BACKSPACE1:
      case Chars.BACKSPACE2:
        if (sb.length() > 0) {
          sb.deleteCharAt(sb.length() - 1);
          out.print("\b \b");
        }
        break;
      case Chars.RETURN:
        out.print("\r\n");
        sb.append('\n');

        String[] args = parser.parse(sb.toString());

        sb.setLength(0);

        executor.execute(args);

        if (!Shell.isOpen()) {
          out.print(Chars.CTRL_D);
          return;
        }
        out.print("\r\n" + "$ ");
        break;
      case Chars.TAB:
        if (Shell.getCompletionList().length > 0) {
          out.write(Chars.BELL_SIGNAL);
          out.flush();
        } else {
          String spaces = "        ";
          out.print(spaces);
          sb.append(spaces);
        }
        break;
      default:
        out.print((char) c);
        sb.append((char) c);
    }
  }
}
