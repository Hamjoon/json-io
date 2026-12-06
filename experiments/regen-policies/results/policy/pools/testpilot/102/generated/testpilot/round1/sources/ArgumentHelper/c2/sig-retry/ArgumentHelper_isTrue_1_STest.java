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

        // String values (case‑insensitive) – only the values that ArgumentHelper treats as true
        assertTrue("\"true\" should be true", ArgumentHelper.isTrue("true"));
        assertTrue("\"TRUE\" should be true", ArgumentHelper.isTrue("TRUE"));
        assertTrue("\"1\" should be true", ArgumentHelper.isTrue("1"));

        // Negative string values
        assertFalse("\"false\" should be false", ArgumentHelper.isTrue("false"));
        assertFalse("\"FALSE\" should be false", ArgumentHelper.isTrue("FALSE"));
        assertFalse("\"0\" should be false", ArgumentHelper.isTrue("0"));
        // The library does not treat "yes"/"no" as boolean literals
        assertFalse("\"yes\" should be false", ArgumentHelper.isTrue("yes"));
        assertFalse("\"YES\" should be false", ArgumentHelper.isTrue("YES"));
        assertFalse("\"no\" should be false", ArgumentHelper.isTrue("no"));
        assertFalse("\"NO\" should be false", ArgumentHelper.isTrue("NO"));

        // Null handling
        assertFalse("null should be false", ArgumentHelper.isTrue(null));

        // Non‑String, non‑Boolean objects that have a sensible toString()
        assertTrue("Integer 1 should be true", ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertFalse("Integer 0 should be false", ArgumentHelper.isTrue(Integer.valueOf(0)));
    }
}
