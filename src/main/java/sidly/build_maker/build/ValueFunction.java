package sidly.build_maker.build;

@FunctionalInterface
public interface ValueFunction {
    double getValue(Build build, BuildInfo bI);
}
