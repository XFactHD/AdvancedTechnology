package io.github.xfacthd.advtech.common.data.machine.sideconfig;

public record SlotSpec(int total, int inputs, int outputs, SlotRangeFunction rangeFunction) {
    static final SlotSpec NONE = new SlotSpec(0, 0, 0, SlotRangeFunction.NONE);

    public boolean isPresent() {
        return total > 0;
    }
}
