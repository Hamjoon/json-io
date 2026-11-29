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

        // String values (case‑insensitive)
        assertTrue("\"true\" should be true", ArgumentHelper.isTrue("true"));
        assertTrue("\"TRUE\" should be true", ArgumentHelper.isTrue("TRUE"));
        assertTrue("\"yes\" should be true", ArgumentHelper.isTrue("yes"));
        assertTrue("\"YES\" should be true", ArgumentHelper.isTrue("YES"));
        assertTrue("\"1\" should be true", ArgumentHelper.isTrue("1"));

        // Negative string values
        assertFalse("\"false\" should be false", ArgumentHelper.isTrue("false"));
        assertFalse("\"FALSE\" should be false", ArgumentHelper.isTrue("FALSE"));
        assertFalse("\"no\" should be false", ArgumentHelper.isTrue("no"));
        assertFalse("\"NO\" should be false", ArgumentHelper.isTrue("NO"));
        assertFalse("\"0\" should be false", ArgumentHelper.isTrue("0"));

        // Null handling
        assertFalse("null should be false", ArgumentHelper.isTrue(null));

        // Non‑String, non‑Boolean objects that have a sensible toString()
        assertTrue("Integer 1 should be true", ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertFalse("Integer 0 should be false", ArgumentHelper.isTrue(Integer.valueOf(0)));
    }
}
