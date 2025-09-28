package sidly.build_maker.build;

public record Pair<A, B>(A first, B second) {

    // --- Arithmetic helpers ---
    private static double toDouble(Object o) {
        if (!(o instanceof Number)) {
            throw new UnsupportedOperationException("Element is not a Number: " + o);
        }
        return ((Number) o).doubleValue();
    }

    private static <X, Y> Pair<X, Y> cast(Object f, Object s) {
        @SuppressWarnings("unchecked")
        X first = (X) f;
        @SuppressWarnings("unchecked")
        Y second = (Y) s;
        return new Pair<>(first, second);
    }

    // Multiply by scalar
    public Pair<A, B> multiply(Number n) {
        double f = toDouble(first) * n.doubleValue();
        double s = toDouble(second) * n.doubleValue();
        return cast(f, s);
    }

    // Multiply element-wise by another pair
    public Pair<A, B> multiply(Pair<? extends Number, ? extends Number> p) {
        double f = toDouble(first) * toDouble(p.first);
        double s = toDouble(second) * toDouble(p.second);
        return cast(f, s);
    }

    // Add element-wise
    public Pair<A, B> add(Pair<? extends Number, ? extends Number> p) {
        double f = toDouble(first) + toDouble(p.first);
        double s = toDouble(second) + toDouble(p.second);
        return cast(f, s);
    }

    // Subtract element-wise
    public Pair<A, B> subtract(Pair<? extends Number, ? extends Number> p) {
        double f = toDouble(first) - toDouble(p.first);
        double s = toDouble(second) - toDouble(p.second);
        return cast(f, s);
    }

    // Divide element-wise
    public Pair<A, B> divide(Pair<? extends Number, ? extends Number> p) {
        double f = toDouble(first) / toDouble(p.first);
        double s = toDouble(second) / toDouble(p.second);
        return cast(f, s);
    }

    // Add scalar to both elements
    public Pair<A, B> add(Number n) {
        double f = toDouble(first) + n.doubleValue();
        double s = toDouble(second) + n.doubleValue();
        return cast(f, s);
    }

    // Subtract scalar from both elements
    public Pair<A, B> subtract(Number n) {
        double f = toDouble(first) - n.doubleValue();
        double s = toDouble(second) - n.doubleValue();
        return cast(f, s);
    }

    // Divide both elements by scalar
    public Pair<A, B> divide(Number n) {
        double f = toDouble(first) / n.doubleValue();
        double s = toDouble(second) / n.doubleValue();
        return cast(f, s);
    }

    public Pair<Integer, Integer> roundToInt() {
        int f = (int) Math.round(toDouble(first));
        int s = (int) Math.round(toDouble(second));
        return new Pair<>(f, s);
    }


    // Get average of both elements
    public double getAverage() {
        double f = toDouble(first);
        double s = toDouble(second);
        return (f + s) / 2.0;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pair<?, ?> pair)) return false;
        return java.util.Objects.equals(first, pair.first)
                && java.util.Objects.equals(second, pair.second);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(first, second);
    }

    @Override
    public String toString() {
        return "[" + first + ", " + second + "]";
    }

    public String toStringAsRange() {
        if (first.equals(second)) return String.valueOf(first);
        return first + "to" + second;
    }
}

