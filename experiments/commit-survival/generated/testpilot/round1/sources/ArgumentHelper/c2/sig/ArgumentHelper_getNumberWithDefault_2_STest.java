package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_STest {

    @Test
    public void testGetNumberWithDefault() {
        // 1. o is a Number (Integer) – should return the original value, not the default
        Number result1 = ArgumentHelper.getNumberWithDefault(5, 10L);
        assertEquals("Integer input should be returned unchanged", Integer.valueOf(5), result1);
        assertTrue("Returned type should be Integer", result1 instanceof Integer);

        // 2. o is a Number (Double) – should return the original Double value
        Number result2 = ArgumentHelper.getNumberWithDefault(3.14, 2);
        assertEquals("Double input should be returned unchanged", Double.valueOf(3.14), result2);
        assertTrue("Returned type should be Double", result2 instanceof Double);

        // 3. o is null – should fall back to the default Number
        Number result3 = ArgumentHelper.getNumberWithDefault(null, 42);
        assertEquals("Null input should return the default", Integer.valueOf(42), result3);
        assertTrue("Returned type should be Integer (default)", result3 instanceof Integer);

        // 4. o is not a Number (String) – should return the default Number
        Number result4 = ArgumentHelper.getNumberWithDefault("not a number", 7L);
        assertEquals("Non‑Number input should return the default", Long.valueOf(7L), result4);
        assertTrue("Returned type should be Long (default)", result4 instanceof Long);

        // 5. Both o and def are null – should return null
        Number result5 = ArgumentHelper.getNumberWithDefault(null, null);
        assertNull("Both arguments null should result in null", result5);
    }
}
