package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SingletonSet#addAll(Collection)}.
 */
public class SingletonSet_addAll_10_SBTest {

    @Test
    public void testAddAll() {
        // Arrange: create a singleton set with a single element.
        SingletonSet<String> set = new SingletonSet<>("only");

        // Act & Assert: addAll must throw UnsupportedOperationException.
        Collection<String> toAdd = Arrays.asList("first", "second");
        try {
            set.addAll(toAdd);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }
    }
}
