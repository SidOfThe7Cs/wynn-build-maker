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


    public static class EQUIPMENT_POWDERS_FLAG {
        public static final int NO_POWDERS = 0;
        public static final int HAS_POWDERS = 1;
        public static final int BITLEN = 1;
    }

    // Add other constants as needed...
}

