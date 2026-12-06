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

        // String values (case‑insensitive) that are considered true by the current implementation
        assertTrue("\"true\" should be true", ArgumentHelper.isTrue("true"));
        assertTrue("\"TRUE\" should be true", ArgumentHelper.isTrue("TRUE"));
        assertTrue("\"1\" should be true", ArgumentHelper.isTrue("1"));

        // String values that are considered false by the current implementation
        assertFalse("\"false\" should be false", ArgumentHelper.isTrue("false"));
        assertFalse("\"FALSE\" should be false", ArgumentHelper.isTrue("FALSE"));
        assertFalse("\"no\" should be false", ArgumentHelper.isTrue("no"));
        assertFalse("\"NO\" should be false", ArgumentHelper.isTrue("NO"));
        assertFalse("\"0\" should be false", ArgumentHelper.isTrue("0"));
        assertFalse("\"yes\" should be false (not recognised as true)", ArgumentHelper.isTrue("yes"));
        assertFalse("\"YES\" should be false (not recognised as true)", ArgumentHelper.isTrue("YES"));

        // Null handling
        assertFalse("null should be false", ArgumentHelper.isTrue(null));

        // Non‑String, non‑Boolean objects – the current implementation treats them as false
        assertFalse("Integer 1 should be false (not a recognised true value)", ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertFalse("Integer 0 should be false", ArgumentHelper.isTrue(Integer.valueOf(0)));
    }
}
