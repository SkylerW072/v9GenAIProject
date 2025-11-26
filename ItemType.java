package snailsoup;

public enum ItemType {
    CARROT, MUSHROOM, LEAF, GRASS, ACORN, ACORN_SHELL, STICK;

    public String displayName() {
        switch (this) {
            case CARROT: return "Carrot";
            case MUSHROOM: return "Mushroom";
            case LEAF: return "Leaf";
            case GRASS: return "Grass";
            case ACORN: return "Acorn";
            case ACORN_SHELL: return "AcornShell";
            case STICK: return "Stick";
            default: return name();
        }
    }
}
