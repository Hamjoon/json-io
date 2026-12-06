package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;

public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Case 1: collection contains the element – retainAll should NOT modify the list
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> containsAlpha = Collections.singleton("alpha");
        boolean changed = list.retainAll(containsAlpha);
        assertFalse("retainAll should return false when the element is retained", changed);
        assertEquals("List size should remain 1 when element is retained", 1, list.size());
        assertEquals("The retained element should still be 'alpha'", "alpha", list.get(0));

        // Case 2: collection does NOT contain the element – retainAll is not supported and should throw
        SingletonList<String> list2 = new SingletonList<>("alpha");
        Collection<String> doesNotContainAlpha = Collections.singleton("beta");
        try {
            list2.retainAll(doesNotContainAlpha);
            fail("Expected UnsupportedOperationException when retainAll attempts to remove the element");
        } catch (UnsupportedOperationException expected) {
            // expected exception – SingletonList does not allow removal
        }
    }
}
