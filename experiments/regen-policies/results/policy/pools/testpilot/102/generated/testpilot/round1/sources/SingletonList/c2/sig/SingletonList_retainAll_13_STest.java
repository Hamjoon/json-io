package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;

public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // ---- retainAll where the element is present in the collection (no change) ----
        SingletonList<String> list = new SingletonList<>("foo");
        Collection<String> keep = Arrays.asList("foo", "bar", "baz");
        boolean changed = list.retainAll(keep);
        assertFalse("retainAll should return false when the element is retained", changed);
        assertEquals("List size should remain 1 after retainAll with matching element", 1, list.size());
        assertEquals("The retained element should still be 'foo'", "foo", list.get(0));

        // ---- retainAll where the element is NOT present in the collection (list becomes empty) ----
        SingletonList<String> list2 = new SingletonList<>("foo");
        Collection<String> discard = Collections.singleton("baz");
        boolean changed2 = list2.retainAll(discard);
        assertTrue("retainAll should return true when the element is removed", changed2);
        assertEquals("List should be empty after retainAll with non‑matching element", 0, list2.size());
        assertTrue("isEmpty() should report true after element removal", list2.isEmpty());
    }
}
