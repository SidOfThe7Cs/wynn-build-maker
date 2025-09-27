package sidly.build_maker.wynnBuilder;

// https://github.com/wynnbuilder/wynnbuilder.github.io/blob/master/data/2.1.3.4/encoding_consts.json
// https://github.com/wynnbuilder/wynnbuilder.github.io/blob/master/ENCODING.md
public class ENC {
    public static class EQUIPMENT_KIND {
        public static final int NORMAL = 0;
        public static final int CRAFTED = 1;
        public static final int CUSTOM = 2;
        public static final int BITLEN = 2;
    }

    public static final int ITEM_ID_BITLEN = 13;
    public static final int VERSION_BITLEN = 10;
    public static final int MAX_SP_BITLEN = 12;


    public static class EQUIPMENT_POWDERS_FLAG {
        public static final int NO_POWDERS = 0;
        public static final int HAS_POWDERS = 1;
        public static final int BITLEN = 1;
    }

    public static class SP_FLAG {
        public static final int ASSIGNED = 0;
        public static final int AUTOMATIC = 1;
        public static final int BITLEN = 1;
    }

    public static class SP_ELEMENT_FLAG {
        public static final int ELEMENT_UNASSIGNED = 0;
        public static final int ELEMENT_ASSIGNED = 1;
        public static final int BITLEN = 1;
    }

    public static class TOMES_FLAG {
        public static final int NO_TOMES = 0;
        public static final int HAS_TOMES = 1;
        public static final int BITLEN = 1;
    }

    public static class TOME_SLOT_FLAG {
        public static final int UNUSED = 0;
        public static final int USED = 1;
        public static final int BITLEN = 1;
    }

    public static class LEVEL_FLAG {
        public static final int MAX = 0;
        public static final int OTHER = 1;
        public static final int BITLEN = 1;
    }

    // "EQUIPMENT_NUM": 9,
    // "POWDERABLE_EQUIPMENT_NUM": 5,
    // "POWDER_ELEMENTS": ["E", "T", "W", "F", "A"],
    // "POWDER_TIERS": 6,
    // "POWDER_WRAPPER_BITLEN": 2,
    // "POWDER_ID_BITLEN": 5,
    // "POWDER_REPEAT_OP": {"REPEAT": 0, "NO_REPEAT": 1, "BITLEN": 1},
    // "POWDER_REPEAT_TIER_OP": {"REPEAT_TIER": 0, "CHANGE_POWDER": 1, "BITLEN": 1},
    // "POWDER_CHANGE_OP": {"NEW_POWDER": 0, "NEW_ITEM": 1, "BITLEN": 1},
    // "TOME_NUM": 14,
    // "ASPECT_TIERS": 4,
    // "NUM_ASPECTS": 5,
    // "ASPECT_TIER_BITLEN": 2,
    // "ASPECTS_FLAG": {"NO_ASPECTS": 0, "HAS_ASPECTS": 1, "BITLEN": 1},
    // "ASPECT_SLOT_FLAG": {"UNUSED": 0, "USED": 1, "BITLEN": 1},
    // "MAX_SP": 2048,
    // "SP_TYPES": 5,
    // "MAX_LEVEL": 106,
    // "LEVEL_BITLEN": 7,
    // "TOME_ID_BITLEN": 8,
    // "ASPECT_ID_BITLEN": 5}


    /*
    const CRAFTER_ENC = {
    CRAFTED_ATK_SPD: {
        "SLOW": 0,
        "NORMAL": 1,
        "FAST": 2,
        "BITLEN": 4,
    },
    MAT_TIERS: 3,
    MAT_TIER_BITLEN: 3,
    NUM_MATS: 2,
    NUM_INGS: 6,
    ING_ID_BITLEN: 12,
    RECIPE_ID_BITLEN: 12,
    CRAFTED_VERSION_BITLEN: 7,
    CRAFTED_ENCODING_VERSION: 2,
}
     */
}

