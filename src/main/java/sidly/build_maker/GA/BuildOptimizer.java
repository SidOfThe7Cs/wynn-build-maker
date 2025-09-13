package sidly.build_maker.GA;

import io.jenetics.*;
import io.jenetics.engine.Engine;
import io.jenetics.engine.EvolutionResult;
import io.jenetics.engine.Limits;
import sidly.build_maker.build.Build;
import sidly.build_maker.Main;
import sidly.build_maker.WynnItem;

import io.jenetics.util.ISeq;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.enums.sub_types.AccessoryType;
import sidly.build_maker.enums.sub_types.ArmourType;
import sidly.build_maker.enums.sub_types.SubType;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class BuildOptimizer {

    public static Genotype<WynnItemGene> createGenotype() {
        ISeq<WynnItemGene> genes = ISeq.of(
                new WynnItemGene(randomWeapon()),
                new WynnItemGene(randomHelmet()),
                new WynnItemGene(randomChestplate()),
                new WynnItemGene(randomLeggings()),
                new WynnItemGene(randomBoots()),
                new WynnItemGene(randomRing()),
                new WynnItemGene(randomRing()),
                new WynnItemGene(randomBracelet()),
                new WynnItemGene(randomNecklace())
        );
        return Genotype.of(new WynnItemChromosome(genes));
    }

    public static double evaluate(Genotype<WynnItemGene> gt) {
        Chromosome<WynnItemGene> chr = gt.chromosome(); // first chromosome

        Build build = new Build();
        /*
        build.weapon     = chr.get(0).allele();
        build.helmet     = chr.get(1).allele();
        build.chestplate = chr.get(2).allele();
        build.leggings   = chr.get(3).allele();
        build.boots      = chr.get(4).allele();
        build.ring1      = chr.get(5).allele();
        build.ring2      = chr.get(6).allele();
        build.bracelet   = chr.get(7).allele();
        build.necklace   = chr.get(8).allele();

         */

        try {
            return 0;//build.fitness();
        } catch (NullPointerException e) {
            System.err.println("NullPointerException in build.fitness()!");
            System.err.println(build); // print partial build for debugging
            throw e;
        }
    }

    public static void runGA() {
        // Build the engine
        Engine<WynnItemGene, Double> engine = Engine
                .builder(BuildOptimizer::evaluate, BuildOptimizer::createGenotype)
                .populationSize(500)
                .optimize(Optimize.MAXIMUM) // we want max EHP
                .alterers(
                        new Mutator<>(0.3),               // 30% mutation chance
                        new SinglePointCrossover<>(0.6)   // 60% crossover
                )
                .build();

        // Run the GA
        Phenotype<WynnItemGene, Double> best = engine.stream()
                .limit(Limits.byExecutionTime(Duration.ofSeconds(15)))
                .collect(EvolutionResult.toBestPhenotype());

        // Print best build
        printBuild(best.genotype());
        System.out.println("Best EHP: " + best.fitness());
    }

    private static void printBuild(Genotype<WynnItemGene> gt) {
        Chromosome<WynnItemGene> chr = gt.chromosome(); // first chromosome

        Build build = new Build();
        /*
        build.weapon     = chr.get(0).allele();
        build.helmet     = chr.get(1).allele();
        build.chestplate = chr.get(2).allele();
        build.leggings   = chr.get(3).allele();
        build.boots      = chr.get(4).allele();
        build.ring1      = chr.get(5).allele();
        build.ring2      = chr.get(6).allele();
        build.bracelet   = chr.get(7).allele();
        build.necklace   = chr.get(8).allele();

         */

        System.out.println(build);
    }

    // Example random item pickers
    private static WynnItem randomWeapon() {
        ArrayList<WynnItem> pool = new ArrayList<>(Main.itemsByType.get(ItemType.WEAPON));
        Random random = new Random();
        int randomIndex = random.nextInt(pool.size());
        return pool.get(randomIndex);
    }
    private static WynnItem randomHelmet() { return pickRandom(ArmourType.HELMET); }
    private static WynnItem randomChestplate() { return pickRandom(ArmourType.CHESTPLATE); }
    private static WynnItem randomLeggings() { return pickRandom(ArmourType.LEGGINGS); }
    private static WynnItem randomBoots() { return pickRandom(ArmourType.BOOTS); }
    private static WynnItem randomRing() { return pickRandom(AccessoryType.RING); }
    private static WynnItem randomBracelet() { return pickRandom(AccessoryType.BRACELET); }
    private static WynnItem randomNecklace() { return pickRandom(AccessoryType.NECKLACE); }

    private static WynnItem pickRandom(SubType subType) {
        List<WynnItem> pool;
        if (subType instanceof ArmourType) {
            pool = new ArrayList<>(Main.armourBySubType.getOrDefault(subType, Set.of()));
        } else if (subType instanceof AccessoryType) {
            pool = new ArrayList<>(Main.accessoriesBySubType.getOrDefault(subType, Set.of()));
        } else {
            throw new RuntimeException("subtype not found " + subType);
        }

        if (pool.isEmpty()) {
            throw new RuntimeException("No items to pick from " + subType);
        }

        Random random = new Random();
        int randomIndex = random.nextInt(pool.size());
        return pool.get(randomIndex);
    }

}

