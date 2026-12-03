import java.math.BigDecimal;

public interface Area {
    /**
     * Checks whether a validated point belongs to the area.
     */
    boolean contains(BigDecimal x, BigDecimal y, BigDecimal r);
}
