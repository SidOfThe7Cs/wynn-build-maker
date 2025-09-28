package sidly.build_maker.enums;

public enum CraftableType {
    HELMETS (CraftingStation.ARMOURING),
    CHESTPLATES (CraftingStation.ARMOURING),
    LEGGINGS (CraftingStation.TAILORING),
    BOOTS (CraftingStation.TAILORING),
    SPEARS (CraftingStation.WEAPONSMITHING),
    DAGGERS (CraftingStation.WEAPONSMITHING),
    BOWS (CraftingStation.WOODWORKING),
    WANDS (CraftingStation.WOODWORKING),
    RELIKS (CraftingStation.WOODWORKING),
    RINGS (CraftingStation.JEWELING),
    BRACELETS (CraftingStation.JEWELING),
    NECKLACES (CraftingStation.JEWELING),
    POTIONS (CraftingStation.ALCHEMISM),
    SCROLLS (CraftingStation.SCRIBING),
    FOOD (CraftingStation.COOKING),
    UNKNOWN (CraftingStation.UNKNOWN);

    private final CraftingStation station;
    CraftableType(CraftingStation station) {
        this.station = station;
    }

    public CraftingStation getStation() {
        return this.station;
    }

}
