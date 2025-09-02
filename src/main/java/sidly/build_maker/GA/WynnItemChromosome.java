package sidly.build_maker.GA;
import io.jenetics.Chromosome;
import io.jenetics.util.ISeq;

public class WynnItemChromosome implements Chromosome<WynnItemGene> {
    private final ISeq<WynnItemGene> genes;

    public WynnItemChromosome(ISeq<WynnItemGene> genes) {
        this.genes = genes;
    }

    // Required by 8.2: must implement newInstance()
    @Override
    public WynnItemChromosome newInstance() {
        ISeq<WynnItemGene> newGenes = ISeq.of(
                genes.stream()
                        .map(g -> g.newInstance())
                        .toArray(WynnItemGene[]::new)
        );
        return new WynnItemChromosome(newGenes);
    }

    @Override
    public WynnItemChromosome newInstance(ISeq<WynnItemGene> genes) {
        return new WynnItemChromosome(genes);
    }

    @Override
    public int length() {
        return genes.length();
    }

    @Override
    public WynnItemGene get(int index) {
        return genes.get(index);
    }
}

