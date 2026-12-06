package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // ---------- non‑empty SingletonSet ----------
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // a) array longer than needed (length > 0)
        String[] longer = new String[2];
        String[] resultLonger = set.toArray(longer);
        assertSame("When the supplied array has length > 0 the same array should be returned",
                longer, resultLonger);
        assertEquals("First element must be the set element", "alpha", resultLonger[0]);
        assertNull("Second element must be cleared to null", resultLonger[1]);

        // b) zero‑length array (length == 0)
        String[] zero = new String[0];
        String[] resultZero = set.toArray(zero);
        assertNotSame("When the supplied array has length 0 a new array must be created",
                zero, resultZero);
        assertEquals("New array must have length 1", 1, resultZero.length);
        assertEquals("New array must contain the set element", "alpha", resultZero[0]);

        // ---------- empty SingletonSet (element == UNINITIALIZED) ----------
        SingletonSet<Object> empty = new SingletonSet<>();

        Object[] prefilled = new Object[] { "x", "y", "z" };
        Object[] resultEmpty = empty.toArray(prefilled);
        assertSame("Empty set should return the supplied array unchanged", prefilled, resultEmpty);
        assertEquals("x", resultEmpty[0]);
        assertEquals("y", resultEmpty[1]);
        assertEquals("z", resultEmpty[2]);
    }
}
