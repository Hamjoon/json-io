package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#removeAll(java.util.Collection)}.
 * The {@code SingletonList} is immutable, so {@code removeAll} is expected
 * to throw {@link UnsupportedOperationException}.
 */
public class SingletonList_removeAll_12_STest {

    @Test
    public void testRemoveAllThrowsUnsupportedOperationExceptionWhenElementPresent() {
        SingletonList<String> list = new SingletonList<>("alpha");
        assertThrows(
                UnsupportedOperationException.class,
                () -> list.removeAll(Collections.singleton("alpha"))
        );
        // verify the list is unchanged
        assertEquals("List size must remain 1 after exception", 1, list.size());
        assertEquals("alpha", list.get(0));
    }

    @Test
    public void testRemoveAllThrowsUnsupportedOperationExceptionWhenElementAbsent() {
        SingletonList<String> list = new SingletonList<>("beta");
        assertThrows(
                UnsupportedOperationException.class,
                () -> list.removeAll(Collections.singleton("gamma"))
        );
        // verify the list is unchanged
        assertEquals("List size must remain 1 after exception", 1, list.size());
        assertEquals("beta", list.get(0));
    }
}
