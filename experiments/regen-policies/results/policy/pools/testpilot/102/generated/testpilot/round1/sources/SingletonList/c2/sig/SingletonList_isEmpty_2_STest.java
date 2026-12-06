// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.util;

// com.cedarsoftware.io.util.SingletonList
// public boolean isEmpty()
import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonList with a non‑null element should never be empty.
        SingletonList<String> nonNullList = new SingletonList<>("test");
        assertFalse("SingletonList with a non‑null element should not be empty", nonNullList.isEmpty());

        // Even when the stored element is null, the list still contains one element,
        // therefore isEmpty() must return false.
        SingletonList<Object> nullElementList = new SingletonList<>(null);
        assertFalse("SingletonList with a null element should not be empty", nullElementList.isEmpty());
    }
}
