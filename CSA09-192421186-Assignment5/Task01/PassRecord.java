import java.math.BigDecimal;

public record PassRecord(String passId, String registerNumber, String name,
                         int routeNumber, String boardingStop,
                         String validityDate, BigDecimal amountPaid) {
    public String toLine() {
        return String.join("|", passId, registerNumber, name,
                Integer.toString(routeNumber), boardingStop, validityDate,
                amountPaid.toPlainString());
    }
    public static PassRecord parse(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length != 7) throw new IllegalArgumentException("wrong field count");
        int route = Integer.parseInt(p[3]);
        BigDecimal amount = new BigDecimal(p[6]);
        if (amount.signum() < 0) throw new IllegalArgumentException("negative amount");
        return new PassRecord(p[0], p[1], p[2], route, p[4], p[5], amount);
    }
}
