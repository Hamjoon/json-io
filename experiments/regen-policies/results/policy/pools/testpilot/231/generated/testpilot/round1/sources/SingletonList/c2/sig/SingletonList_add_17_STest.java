package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SingletonList#add(int, Object)}.
 */
public class SingletonList_add_17_STest {

    @Test
    public void testAdd() {
        // Arrange: create a SingletonList containing a single element.
        String original = "original";
        SingletonList<String> list = new SingletonList<>(original);

        // Act & Assert: adding any element should throw UnsupportedOperationException.
        try {
            list.add(0, "newElement");
            fail("Expected UnsupportedOperationException when calling add on SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Verify that the list remains unchanged after the failed add attempt.
        assertEquals("List size should remain 1", 1, list.size());
        assertEquals("The original element should still be present", original, list.get(0));

        // Also verify that an out‑of‑range index still results in the same exception,
        // because the operation is unsupported regardless of index validity.
        try {
            list.add(2, "another");
            fail("Expected UnsupportedOperationException for out‑of‑range index");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
