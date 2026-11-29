package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#removeAll(java.util.Collection)}.
 * <p>
 * {@code SingletonList} does not support removal operations and therefore
 * {@code removeAll} is expected to throw {@link UnsupportedOperationException}
 * for any argument (including {@code null}).
 */
public class SingletonList_removeAll_12_STest {

    @Test
    public void testRemoveAllThrowsUnsupportedOperationExceptionWhenElementIsPresent() {
        // Scenario 1 – the supplied collection contains the sole element.
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> containsAlpha = Collections.singleton("alpha");

        try {
            list.removeAll(containsAlpha);
            fail("Expected UnsupportedOperationException when removeAll is invoked");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // The list must remain unchanged.
        assertEquals("List should still contain the original element", 1, list.size());
        assertEquals("alpha", list.get(0));
    }

    @Test
    public void testRemoveAllThrowsUnsupportedOperationExceptionWhenElementIsAbsent() {
        // Scenario 2 – the supplied collection does NOT contain the element.
        SingletonList<String> list = new SingletonList<>("beta");
        Collection<String> doesNotContainBeta = Collections.singleton("gamma");

        try {
            list.removeAll(doesNotContainBeta);
            fail("Expected UnsupportedOperationException when removeAll is invoked");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // The list must remain unchanged.
        assertEquals("List should still contain the original element", 1, list.size());
        assertEquals("beta", list.get(0));
    }

    @Test
    public void testRemoveAllThrowsUnsupportedOperationExceptionWhenArgumentIsNull() {
        // Scenario 3 – null collection argument.
        SingletonList<String> list = new SingletonList<>("delta");

        try {
            list.removeAll(null);
            fail("Expected UnsupportedOperationException when removeAll is invoked with null");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // The list must remain unchanged.
        assertEquals("List should still contain the original element", 1, list.size());
        assertEquals("delta", list.get(0));
    }
}
