package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_STest {

    @Test
    public void testIsTrue() {
        // Boolean values
        assertTrue("Boolean.TRUE should be true", ArgumentHelper.isTrue(Boolean.TRUE));
        assertFalse("Boolean.FALSE should be false", ArgumentHelper.isTrue(Boolean.FALSE));

        // String values (case‑insensitive) that are recognised as true
        assertTrue("\"true\" should be true", ArgumentHelper.isTrue("true"));
        assertTrue("\"TRUE\" should be true", ArgumentHelper.isTrue("TRUE"));
        assertTrue("\"1\" should be true", ArgumentHelper.isTrue("1"));

        // String values (case‑insensitive) that are recognised as false
        assertFalse("\"false\" should be false", ArgumentHelper.isTrue("false"));
        assertFalse("\"FALSE\" should be false", ArgumentHelper.isTrue("FALSE"));
        assertFalse("\"0\" should be false", ArgumentHelper.isTrue("0"));
        // The current implementation does NOT treat \"yes\"/\"YES\" as true
        assertFalse("\"yes\" should be false", ArgumentHelper.isTrue("yes"));
        assertFalse("\"YES\" should be false", ArgumentHelper.isTrue("YES"));

        // Null handling
        assertFalse("null should be false", ArgumentHelper.isTrue(null));
    }
}
