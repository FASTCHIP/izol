package io.github.fastchip.izol;

import org.junit.Test;
import static org.junit.Assert.*;
import io.github.fastchip.izol.support.ProfileRules;

public class ProfileRulesTest {
    @Test public void noUnnamedChannel() {
        for (String s : new String[]{null, "", "  ", "\t"}) assertEquals("izol", ProfileRules.channelName(s));
    }
    @Test public void preserveLocalizedName() {
        assertEquals("Важное", ProfileRules.channelName(" Важное "));
    }
    @Test public void allPreconditionsRequired() {
        for (int i = 0; i < 32; i++) {
            assertEquals(i == 31, ProfileRules.canOpen((i&1)!=0, (i&2)!=0, (i&4)!=0, (i&8)!=0, (i&16)!=0));
        }
    }
    @Test public void deadlineIsBounded() {
        assertEquals(300000L, ProfileRules.remaining(301000L,1000L));
        assertEquals(1L, ProfileRules.remaining(301000L,300999L));
        assertEquals(0L, ProfileRules.remaining(301000L,301000L));
        assertEquals(0L, ProfileRules.remaining(301000L,301001L));
        assertEquals(0L, ProfileRules.remaining(301000L,1L));
        assertEquals(0L, ProfileRules.remaining(0L,1L));
    }
}
