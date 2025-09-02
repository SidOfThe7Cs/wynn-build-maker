package sidly.build_maker;

@FunctionalInterface
public interface ValueFunction {
    double getValue(Build build);
}
