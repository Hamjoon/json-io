package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SingletonSet#retainAll(Collection)}.
 */
public class SingletonSet_retainAll_11_SBTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a SingletonSet containing a single element.
        SingletonSet<String> singleton = new SingletonSet<>("element");

        // Act & Assert: retainAll must throw UnsupportedOperationException.
        Collection<String> other = Arrays.asList("element", "another");
        try {
            singleton.retainAll(other);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ex) {
            // Verify the exception message matches the implementation detail.
            assertEquals("Cannot modify singleton set", ex.getMessage());
        }
    }
}
