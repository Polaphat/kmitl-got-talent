package model;

public class Director {

    private final String directorId;
    private final String name;

    private boolean goldenBuzzerUsed = false;
    private Contestant goldenBuzzerTarget = null;

    public Director(String directorId, String name) {
        this.directorId = directorId;
        this.name = name;
    }

    public String getDirectorId() {
        return directorId;
    }

    public String getName() {
        return name;
    }

    public Contestant getGoldenBuzzerTarget() {
        return goldenBuzzerTarget;
    }

    public boolean hasGoldenBuzzer() {
        return !goldenBuzzerUsed;
    }

    public void useGoldenBuzzer(Contestant contestant) {
        this.goldenBuzzerUsed = true;
        this.goldenBuzzerTarget = contestant;
    }
}
