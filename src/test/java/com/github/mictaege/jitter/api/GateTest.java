package com.github.mictaege.jitter.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class GateTest {

    @Test
    void onlyIfRunsBlockOnceInThe150PercentModel() {
        var ran = new AtomicBoolean(false);

        Gate.onlyIf(List.of("ESA"), () -> ran.set(true));

        assertTrue(ran.get());
    }

    @Test
    void getOnlyIfReturnsBlockValueAndNeverInvokesOrElseInThe150PercentModel() {
        var orElseInvoked = new AtomicBoolean(false);

        var result = Gate.getOnlyIf(List.of("ESA"), () -> "EU", () -> {
            orElseInvoked.set(true);
            return "NONE-EU";
        });

        assertEquals("EU", result);
        assertFalse(orElseInvoked.get());
    }

    @Test
    void getOnlyIfInfersCommonSupertypeFromBothBranches() {
        var result = Gate.getOnlyIf(List.of("ESA"), () -> new Sub(), () -> new OtherSub());

        assertEquals("sub", result.kind());
    }

    interface Base {
        String kind();
    }

    static class Sub implements Base {
        public String kind() {
            return "sub";
        }
    }

    static class OtherSub implements Base {
        public String kind() {
            return "other";
        }
    }
}
