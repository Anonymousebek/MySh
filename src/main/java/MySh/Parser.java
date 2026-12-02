package MySh;

import java.util.List;
import java.util.ArrayList;

class Parser {
  public enum Mode {
    NORMAL_MODE, STRONG_MODE, WEAK_MODE, ESCAPE_MODE, REDIRECT_MODE
  };

  private Mode mode = Mode.NORMAL_MODE;
  private Mode backToMode = Mode.NORMAL_MODE;

  public Mode getMode() {
    return mode;
  }

  public Mode getBackToMode() {
    return backToMode;
  }

  String[] parse(String input) {
    StringBuilder sb = new StringBuilder();
    List<String> args = new ArrayList<>();

    for (int i = 0; i < input.length(); i++) {
      char c = input.charAt(i);

      switch (mode) {
        case NORMAL_MODE:
          if (c == Chars.SPACE || c == Chars.LF || c == Chars.CR) {
            args.add(sb.toString());
            sb.setLength(0);
          } else if (c == Chars.SINGLE_Q) {
            mode = Mode.STRONG_MODE;
          } else if (c == Chars.DOUBLE_Q) {
            mode = Mode.WEAK_MODE;
          } else if (c == Chars.BACKSLASH) {
            mode = Mode.ESCAPE_MODE;
            backToMode = Mode.NORMAL_MODE;
          } else {
            sb.append(c);
          }
          break;
        case STRONG_MODE:
          if (c == Chars.SINGLE_Q) {
            if (sb.length() == 0) {
              args.add("");
            }
            mode = Mode.NORMAL_MODE;
          } else {
            sb.append(c);
          }
          break;
        case WEAK_MODE:
        case ESCAPE_MODE:
          sb.append(c);
          mode = backToMode;
          backToMode = Mode.NORMAL_MODE;
          break;
        case REDIRECT_MODE:
          break;
      }
    }

    return args.toArray(String[]::new);
  }
}
