package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SingletonSet#retainAll(Collection)}.
 */
public class SingletonSet_retainAll_11_SBTest {

    @Test
    public void testRetainAll() {
        // Arrange: a singleton set containing a single element
        SingletonSet<String> singletonSet = new SingletonSet<>("element");

        // Any collection can be passed – the implementation should always reject the operation
        Collection<String> anyCollection = Collections.singleton("element");

        // Act & Assert: retainAll must throw UnsupportedOperationException with the expected message
        try {
            singletonSet.retainAll(anyCollection);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot modify singleton set", e.getMessage());
        }
    }
}
