package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;

import java.util.Collection;
import java.util.Collections;

import static org.junit.Assert.*;

public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Case 1: collection contains the sole element – retainAll should report no change
        SingletonList<String> list1 = new SingletonList<>("alpha");
        Collection<String> containsAlpha = Collections.singleton("alpha");
        boolean changed1 = list1.retainAll(containsAlpha);
        assertFalse("retainAll should return false when the element is retained", changed1);
        assertEquals("List size should remain 1 after retainAll with containing collection", 1, list1.size());
        assertEquals("The retained element should still be present", "alpha", list1.get(0));

        // Case 2: collection does NOT contain the sole element – retainAll is not supported and should throw
        SingletonList<String> list2 = new SingletonList<>("beta");
        Collection<String> empty = Collections.emptySet();

        UnsupportedOperationException thrown = assertThrows(
                UnsupportedOperationException.class,
                () -> list2.retainAll(empty)
        );
        assertEquals("Cannot remove items from SingletonList", thrown.getMessage());

        // The list should remain unchanged after the exception
        assertEquals("List size should still be 1 after failed retainAll", 1, list2.size());
        assertEquals("The original element should still be present", "beta", list2.get(0));
    }
}
