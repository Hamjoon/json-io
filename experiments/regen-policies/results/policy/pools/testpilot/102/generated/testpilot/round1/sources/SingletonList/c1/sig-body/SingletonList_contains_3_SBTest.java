package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_contains_3_SBTest {

    @Test
    public void testContains() {
        // Test a list that holds a single, initialized element
        SingletonList<String> initialized = new SingletonList<>("alpha");
        assertTrue("contains should return true for the stored element", initialized.contains("alpha"));
        assertFalse("contains should return false for a different element", initialized.contains("beta"));
        assertFalse("contains should return false for null when element is non‑null", initialized.contains(null));

        // Test a list that has not been initialized (element == UNINITIALIZED)
        // The default constructor creates a list with the sentinel UNINITIALIZED element.
        SingletonList<Object> uninitialized = new SingletonList<>();
        assertFalse("contains should return false for any object when element is UNINITIALIZED", uninitialized.contains("anything"));
        assertFalse("contains should return false for null when element is UNINITIALIZED", uninitialized.contains(null));
    }
}
