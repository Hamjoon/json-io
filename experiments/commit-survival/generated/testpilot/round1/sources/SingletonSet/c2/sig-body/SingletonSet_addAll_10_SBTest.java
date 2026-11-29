package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.util.Collections;

public class SingletonSet_addAll_10_SBTest {

    @Test
    public void testAddAll() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("one");

        // Attempt to add a collection of elements and verify that the operation
        // is not supported and throws the expected exception.
        try {
            set.addAll(Collections.singletonList("two"));
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException expected) {
            // The exception is expected; test passes.
        }
    }
}
