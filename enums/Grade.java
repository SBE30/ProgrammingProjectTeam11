package enums;
public enum Grade {
    AP(4.0), A(4.0), AM(3.7),
    BP(3.3), B(3.0), BM(2.7),
    CP(2.3), C(2.0), CM(1.7),
    DP(1.3), D(1.0), F(0.0);

    private final double points;
    Grade(double points) { this.points = points; }
    public double getPoints() { return points; }
    // the grade whose points are closest to p; on a tie the later constant wins (A over AP)
    public static Grade fromPoints(double p) {
        Grade best = F;
        double bestDiff = Double.MAX_VALUE;
        for (Grade g : values()) {
            double diff = Math.abs(g.points - p);
            if (diff <= bestDiff) {
                best = g;
                bestDiff = diff;
            }
        }
        return best;
}
}