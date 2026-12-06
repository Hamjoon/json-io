package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_clear_13_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Create a SingletonSet with a sample element.
        SingletonSet<String> set = new SingletonSet<>("sample");

        // The clear method is expected to throw UnsupportedOperationException.
        set.clear();

        // If the exception is not thrown, the test will fail automatically
        // because of the @Test(expected=...) annotation.
        fail("Expected UnsupportedOperationException was not thrown.");
    }
}
