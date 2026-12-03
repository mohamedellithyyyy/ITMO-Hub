import java.math.BigDecimal;

public final class VariantArea implements Area {

    private static final BigDecimal TWO = BigDecimal.valueOf(2);

    @Override
    public boolean contains(BigDecimal x, BigDecimal y, BigDecimal r) {
        BigDecimal half = r.divide(TWO);

        // First quadrant: quarter circle, radius R/2
        if (x.signum() >= 0 && y.signum() >= 0) {
            BigDecimal distanceSquared =
                x.multiply(x).add(y.multiply(y));

            BigDecimal radiusSquared = half.multiply(half);

            return distanceSquared.compareTo(radiusSquared) <= 0;
        }

        // Fourth quadrant: rectangle [0, R/2] × [-R, 0]
        if (x.signum() >= 0 && y.signum() <= 0) {
            return x.compareTo(half) <= 0
                && y.compareTo(r.negate()) >= 0;
        }

        // Third quadrant: triangle
        // x >= -R and 2y >= -(x + R)
        if (x.signum() <= 0 && y.signum() <= 0) {
            return x.compareTo(r.negate()) >= 0
                && TWO.multiply(y).compareTo(
                    x.add(r).negate()
                ) >= 0;
        }

        // Second quadrant: outside
        return false;
    }
}
