package sidly.build_maker.crafteds;

import sidly.build_maker.build.Pair;

public class Constants {
    public record RecipeRange(Pair<Integer, Integer> level,
                              Pair<Integer, Integer> durability,
                              Pair<Integer, Integer> consuDuration,
                              Pair<Integer, Integer> cookingDuration,
                              Pair<Integer, Integer> health) {

        public boolean containsLevel(int lvl) {
                return lvl >= level.first() && lvl < level.second();
            }
        }

    private static final RecipeRange[] RANGES = {
            new RecipeRange(new Pair<>(1, 3),   new Pair<>(175, 182), new Pair<>(360, 372), new Pair<>(1080, 1116), new Pair<>(11, 14)),
            new RecipeRange(new Pair<>(3, 5),   new Pair<>(182, 189), new Pair<>(372, 384), new Pair<>(1116, 1152), new Pair<>(14, 21)),
            new RecipeRange(new Pair<>(5, 7),   new Pair<>(189, 196), new Pair<>(384, 396), new Pair<>(1152, 1188), new Pair<>(21, 27)),
            new RecipeRange(new Pair<>(7, 9),   new Pair<>(196, 203), new Pair<>(396, 408), new Pair<>(1188, 1224), new Pair<>(26, 38)),

            new RecipeRange(new Pair<>(10, 13), new Pair<>(207, 217), new Pair<>(414, 432), new Pair<>(1242, 1296), new Pair<>(35, 47)),
            new RecipeRange(new Pair<>(13, 15), new Pair<>(217, 224), new Pair<>(432, 444), new Pair<>(1296, 1332), new Pair<>(47, 67)),
            new RecipeRange(new Pair<>(15, 17), new Pair<>(224, 231), new Pair<>(444, 456), new Pair<>(1332, 1368), new Pair<>(67, 79)),
            new RecipeRange(new Pair<>(17, 19), new Pair<>(231, 238), new Pair<>(456, 468), new Pair<>(1368, 1404), new Pair<>(79, 92)),

            new RecipeRange(new Pair<>(20, 23), new Pair<>(242, 252), new Pair<>(474, 492), new Pair<>(1422, 1476), new Pair<>(87, 104)),
            new RecipeRange(new Pair<>(23, 25), new Pair<>(252, 259), new Pair<>(492, 504), new Pair<>(1476, 1512), new Pair<>(99, 121)),
            new RecipeRange(new Pair<>(25, 27), new Pair<>(259, 266), new Pair<>(504, 516), new Pair<>(1512, 1548), new Pair<>(121, 148)),
            new RecipeRange(new Pair<>(27, 29), new Pair<>(266, 273), new Pair<>(516, 528), new Pair<>(1548, 1584), new Pair<>(148, 176)),

            new RecipeRange(new Pair<>(30, 33), new Pair<>(277, 287), new Pair<>(534, 552), new Pair<>(1602, 1656), new Pair<>(160, 190)),
            new RecipeRange(new Pair<>(33, 35), new Pair<>(287, 294), new Pair<>(552, 564), new Pair<>(1656, 1692), new Pair<>(190, 225)),
            new RecipeRange(new Pair<>(35, 37), new Pair<>(294, 301), new Pair<>(564, 576), new Pair<>(1692, 1728), new Pair<>(225, 260)),
            new RecipeRange(new Pair<>(37, 39), new Pair<>(301, 308), new Pair<>(576, 588), new Pair<>(1728, 1764), new Pair<>(260, 300)),

            new RecipeRange(new Pair<>(40, 43), new Pair<>(312, 322), new Pair<>(594, 612), new Pair<>(1782, 1836), new Pair<>(310, 365)),
            new RecipeRange(new Pair<>(43, 45), new Pair<>(322, 329), new Pair<>(612, 624), new Pair<>(1836, 1872), new Pair<>(365, 420)),
            new RecipeRange(new Pair<>(45, 47), new Pair<>(329, 336), new Pair<>(624, 636), new Pair<>(1872, 1908), new Pair<>(420, 480)),
            new RecipeRange(new Pair<>(47, 49), new Pair<>(336, 343), new Pair<>(636, 648), new Pair<>(1908, 1944), new Pair<>(480, 540)),

            new RecipeRange(new Pair<>(50, 53), new Pair<>(347, 357), new Pair<>(654, 672), new Pair<>(1962, 2016), new Pair<>(550, 630)),
            new RecipeRange(new Pair<>(53, 55), new Pair<>(357, 364), new Pair<>(672, 684), new Pair<>(2022, 2052), new Pair<>(630, 740)),
            new RecipeRange(new Pair<>(55, 57), new Pair<>(364, 371), new Pair<>(684, 696), new Pair<>(2052, 2088), new Pair<>(740, 850)),
            new RecipeRange(new Pair<>(57, 59), new Pair<>(371, 378), new Pair<>(696, 708), new Pair<>(2088, 2124), new Pair<>(850, 960)),

            new RecipeRange(new Pair<>(60, 63), new Pair<>(382, 392), new Pair<>(714, 732), new Pair<>(2142, 2196), new Pair<>(970, 1070)),
            new RecipeRange(new Pair<>(63, 65), new Pair<>(392, 399), new Pair<>(732, 744), new Pair<>(2196, 2232), new Pair<>(1070, 1160)),
            new RecipeRange(new Pair<>(65, 67), new Pair<>(399, 406), new Pair<>(744, 756), new Pair<>(2232, 2268), new Pair<>(1160, 1260)),
            new RecipeRange(new Pair<>(67, 69), new Pair<>(406, 413), new Pair<>(756, 768), new Pair<>(2268, 2304), new Pair<>(1260, 1350)),

            new RecipeRange(new Pair<>(70, 73), new Pair<>(417, 427), new Pair<>(774, 792), new Pair<>(2322, 2376), new Pair<>(1360, 1480)),
            new RecipeRange(new Pair<>(73, 75), new Pair<>(427, 434), new Pair<>(792, 804), new Pair<>(2376, 2412), new Pair<>(1380, 1600)),
            new RecipeRange(new Pair<>(75, 77), new Pair<>(434, 441), new Pair<>(804, 816), new Pair<>(2412, 2448), new Pair<>(1600, 1730)),
            new RecipeRange(new Pair<>(77, 79), new Pair<>(441, 448), new Pair<>(816, 828), new Pair<>(2448, 2484), new Pair<>(1730, 1850)),

            new RecipeRange(new Pair<>(80, 83), new Pair<>(452, 462), new Pair<>(834, 852), new Pair<>(2502, 2556), new Pair<>(1870, 2010)),
            new RecipeRange(new Pair<>(83, 85), new Pair<>(462, 469), new Pair<>(852, 864), new Pair<>(2556, 2592), new Pair<>(2001, 2160)),
            new RecipeRange(new Pair<>(85, 87), new Pair<>(469, 476), new Pair<>(864, 876), new Pair<>(2593, 2628), new Pair<>(2160, 2320)),
            new RecipeRange(new Pair<>(87, 89), new Pair<>(476, 483), new Pair<>(876, 888), new Pair<>(2628, 2664), new Pair<>(2320, 2460)),

            new RecipeRange(new Pair<>(90, 93), new Pair<>(487, 497), new Pair<>(894, 912), new Pair<>(2682, 2736), new Pair<>(2480, 2640)),
            new RecipeRange(new Pair<>(93, 95), new Pair<>(497, 504), new Pair<>(912, 924), new Pair<>(2736, 2772), new Pair<>(2640, 2840)),
            new RecipeRange(new Pair<>(95, 97), new Pair<>(504, 511), new Pair<>(924, 936), new Pair<>(2772, 2808), new Pair<>(2840, 3020)),
            new RecipeRange(new Pair<>(97, 99), new Pair<>(511, 518), new Pair<>(936, 948), new Pair<>(2808, 2844), new Pair<>(3020, 3200)),

            new RecipeRange(new Pair<>(100, 103), new Pair<>(522, 525), new Pair<>(954, 960), new Pair<>(2862, 2880), new Pair<>(3250, 3300)),
            new RecipeRange(new Pair<>(103, 105), new Pair<>(525, 527), new Pair<>(960, 964), new Pair<>(2880, 2900), new Pair<>(3300, 3350)),
    };


    public static RecipeRange getByLevel(int level) {
        for (RecipeRange range : RANGES) {
            if (range.containsLevel(level)) return range;
        }
        return null;
    }

    public static double getMaterialMultiplier(int tier) {
        return switch (tier) { // ideally this should take in the tier of each mat individually
            case 1 -> 1;
            case 2 -> 1.25;
            case 3 -> 1.4;
            default -> {
                System.out.println("invalid Material tier");
                yield 0;
            }
        };
    }
}
