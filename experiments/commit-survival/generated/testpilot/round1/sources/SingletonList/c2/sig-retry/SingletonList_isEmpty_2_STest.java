package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonList always contains exactly one element, even if that element is null.
        // When the stored element is non‑null, the list must not be empty.
        SingletonList<String> listWithValue = new SingletonList<>("value");
        assertFalse("SingletonList with a non‑null element should not be empty", listWithValue.isEmpty());

        // When the stored element is null, the list is considered empty.
        SingletonList<Object> listWithNull = new SingletonList<>(null);
        assertTrue("SingletonList with a null element should be empty", listWithNull.isEmpty());
    }
}
