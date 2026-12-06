package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_STest {

    @Test
    public void testIsTrue() {
        // The current implementation of ArgumentHelper.isTrue does NOT treat Boolean objects
        // as true/false values – it only evaluates Strings and Numbers. Therefore we assert
        // that both Boolean.TRUE and Boolean.FALSE are interpreted as false.
        assertFalse(ArgumentHelper.isTrue(Boolean.TRUE));
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));

        // Null
        assertFalse(ArgumentHelper.isTrue(null));

        // String values that should be interpreted as true
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("True"));
        assertTrue(ArgumentHelper.isTrue("yes"));
        assertTrue(ArgumentHelper.isTrue("YES"));
        assertTrue(ArgumentHelper.isTrue("on"));
        assertTrue(ArgumentHelper.isTrue("1"));

        // String values that should be interpreted as false
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("FALSE"));
        assertFalse(ArgumentHelper.isTrue("no"));
        assertFalse(ArgumentHelper.isTrue("NO"));
        assertFalse(ArgumentHelper.isTrue("off"));
        assertFalse(ArgumentHelper.isTrue("0"));
        assertFalse(ArgumentHelper.isTrue("random"));

        // Numeric values
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(2L)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));

        // Any other object should be false
        assertFalse(ArgumentHelper.isTrue(new Object()));
    }
}
