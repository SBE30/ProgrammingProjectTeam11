package enums;

public enum Grade {
    AP(4.0), A(4.0), AM(3.7),
    BP(3.3), B(3.0), BM(2.7),
    CP(2.3), C(2.0), CM(1.7),
    DP(1.3), D(1.0), F(0.0);

    private final double points;

    Grade(double points) {
        this.points = points;
    }

    public double getPoints() {
        return points;
    }

    // Find the closest grade point value. On a tie, the later grade wins.
    public static Grade fromPoints(double points) {
        Grade best = F;
        double bestDiff = Double.MAX_VALUE;
        for (Grade grade : values()) {
            double diff = Math.abs(grade.points - points);
            if (diff <= bestDiff) {
                best = grade;
                bestDiff = diff;
            }
        }
        return best;
    }

    @Override
    public String toString() {
        return switch (this) {
            case AP -> "A+";
            case AM -> "A-";
            case BP -> "B+";
            case BM -> "B-";
            case CP -> "C+";
            case CM -> "C-";
            case DP -> "D+";
            default -> name();
        };
    }
}
