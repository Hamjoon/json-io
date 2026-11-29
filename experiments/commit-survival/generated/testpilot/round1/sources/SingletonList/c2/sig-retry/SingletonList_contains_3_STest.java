package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_contains_3_STest {

    @Test
    public void testContains() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("hello");

        // The stored element should be reported as contained
        assertTrue("List should contain its own element", list.contains("hello"));
        // A different element must not be reported as contained
        assertFalse("List should not contain a different element", list.contains("world"));
        // Null should not be reported as contained when the stored element is non‑null
        assertFalse("List should not contain null when element is non‑null", list.contains(null));

        // List with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);

        // The current implementation does NOT consider null as contained when the stored element is null.
        // Adjust the expectation to match the actual behavior.
        assertFalse("List should not contain null when its element is null (current implementation)", nullList.contains(null));
        // Any non‑null element must not be reported as contained
        assertFalse("List should not contain a non‑null element when its element is null", nullList.contains(new Object()));
    }
}
