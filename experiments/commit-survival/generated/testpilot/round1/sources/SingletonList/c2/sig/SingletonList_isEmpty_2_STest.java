// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // A SingletonList always contains exactly one element, even if that element is null.
        SingletonList<String> listWithValue = new SingletonList<>("value");
        assertFalse("SingletonList with a non‑null element should not be empty", listWithValue.isEmpty());

        SingletonList<Object> listWithNull = new SingletonList<>(null);
        assertFalse("SingletonList with a null element should not be empty", listWithNull.isEmpty());
    }
}
