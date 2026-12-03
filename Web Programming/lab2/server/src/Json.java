import java.math.BigDecimal;
import java.util.List;

public final class Json {

    private Json() {}

    public static String error(
            String message, String time, long scriptMs,
            List<History.Entry> history) {

        StringBuilder sb = new StringBuilder();

        sb.append("{\"success\":false")
          .append(",\"message\":\"").append(escape(message)).append("\"")
          .append(",\"time\":\"").append(escape(time)).append("\"")
          .append(",\"scriptMs\":").append(scriptMs)
          .append(",\"history\":");

        appendHistory(sb, history);
        sb.append("}");

        return sb.toString();
    }

    public static String ok(
            BigDecimal x, String yString, BigDecimal r,
            boolean hit, String time, long scriptMs,
            List<History.Entry> history) {

        StringBuilder sb = new StringBuilder();

        sb.append("{\"success\":true")
          .append(",\"x\":").append(decimal(x))
          .append(",\"y\":\"").append(escape(yString)).append("\"")
          .append(",\"r\":").append(decimal(r))
          .append(",\"hit\":").append(hit)
          .append(",\"time\":\"").append(escape(time)).append("\"")
          .append(",\"scriptMs\":").append(scriptMs)
          .append(",\"history\":");

        appendHistory(sb, history);
        sb.append("}");

        return sb.toString();
    }

    private static void appendHistory(
            StringBuilder sb, List<History.Entry> history) {

        sb.append("[");

        for (int i = 0; i < history.size(); i++) {
            History.Entry e = history.get(i);

            if (i > 0) {
                sb.append(",");
            }

            sb.append("{\"x\":").append(decimal(e.x))
              .append(",\"y\":\"").append(escape(e.yString)).append("\"")
              .append(",\"r\":").append(decimal(e.r))
              .append(",\"hit\":").append(e.hit)
              .append(",\"time\":\"").append(escape(e.time)).append("\"")
              .append(",\"scriptMs\":").append(e.scriptMs)
              .append("}");
        }

        sb.append("]");
    }

    private static String decimal(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
