package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.fail;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SingletonList#addAll(Collection)}.
 */
public class SingletonList_addAll_10_SBTest {

    @Test
    public void testAddAll() {
        // Arrange: create a SingletonList containing a single element.
        SingletonList<String> singleton = new SingletonList<>("only");

        // Act & Assert: addAll must throw UnsupportedOperationException.
        Collection<String> toAdd = Arrays.asList("first", "second");
        try {
            singleton.addAll(toAdd);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Expected path – test passes.
        }
    }
}
