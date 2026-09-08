package io.github.xfacthd.advtech.common.data.machine.sideconfig;

public record SlotRange(int startInclusive, int endExclusive) {
    public static final SlotRange NONE = new SlotRange(0, 0);

    public boolean isValid() {
        return startInclusive < endExclusive;
    }
}
