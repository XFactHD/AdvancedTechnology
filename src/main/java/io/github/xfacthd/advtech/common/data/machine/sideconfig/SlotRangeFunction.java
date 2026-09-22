package io.github.xfacthd.advtech.common.data.machine.sideconfig;

import io.github.xfacthd.advtech.common.data.machine.attribute.MachineAttributeMap;
import io.github.xfacthd.advtech.common.data.machine.enhancement.EnhancementStorage;

interface SlotRangeFunction {
    SlotRangeFunction NONE = (_, _, _) -> SlotRange.NONE;

    SlotRange get(SideAccess access, EnhancementStorage enhancements, MachineAttributeMap attributes);

    static SlotRangeFunction simple(int input, int output) {
        return simple(input, input + 1, output, output + 1);
    }

    static SlotRangeFunction simple(int inputStart, int inputEnd, int outputStart, int outputEnd) {
        SlotRange input = new SlotRange(inputStart, inputEnd);
        SlotRange output = new SlotRange(outputStart, outputEnd);
        return (access, _, _) -> {
            if (access.isInput()) {
                return input;
            }
            if (access.isOutput()) {
                return output;
            }
            return SlotRange.NONE;
        };
    }

    static SlotRangeFunction inputOnly(int input) {
        return inputOnly(input, input + 1);
    }

    static SlotRangeFunction inputOnly(int inputStart, int inputEnd) {
        SlotRange input = new SlotRange(inputStart, inputEnd);
        return (access, _, _) ->
                access.isInput() ? input : SlotRange.NONE;
    }

    static SlotRangeFunction outputOnly(int output) {
        return inputOnly(output, output + 1);
    }

    static SlotRangeFunction outputOnly(int outputStart, int outputEnd) {
        SlotRange output = new SlotRange(outputStart, outputEnd);
        return (access, _, _) ->
                access.isOutput() ? output : SlotRange.NONE;
    }
}
