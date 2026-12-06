package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Collections;

public class SingletonSet_retainAll_11_SBTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a singleton set containing a single element
        SingletonSet<String> set = new SingletonSet<>("value");

        // Act & Assert: retainAll must throw UnsupportedOperationException with the expected message
        try {
            Collection<String> other = Collections.singleton("value");
            set.retainAll(other);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot modify singleton set", e.getMessage());
        }
    }
}
