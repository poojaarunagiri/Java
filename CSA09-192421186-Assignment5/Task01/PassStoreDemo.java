import java.nio.file.*;
import java.math.BigDecimal;

public class PassStoreDemo {
    public static void main(String[] args) throws Exception {
        Path p = Path.of("passes.txt");
        Files.deleteIfExists(p);
        PassStore store = new PassStore(p);
        store.add(new PassRecord("P1003","192421186","Pooja",12,"Main Gate","2026-12-31",new BigDecimal("500.00")));
        Files.writeString(p, "P1002|bad|damaged\n", StandardOpenOption.APPEND);
        System.out.println(store.find("P1003"));
        System.out.println(store.find("P1002"));
    }
}
