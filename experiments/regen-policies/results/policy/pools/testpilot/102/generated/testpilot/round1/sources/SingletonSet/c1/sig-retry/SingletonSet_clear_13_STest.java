package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_clear_13_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrowsUnsupportedOperationException() {
        // Arrange: create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("element");

        // Pre‑condition checks to confirm the set is populated
        assertEquals("Set should contain exactly one element before clear()", 1, set.size());
        assertTrue("Set should report containing the element before clear()", set.contains("element"));
        assertFalse("Set should not be empty before clear()", set.isEmpty());

        // Act & Assert: clear() is not supported and must throw
        set.clear();
    }
}
