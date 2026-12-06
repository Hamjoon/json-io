package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // -------------------------------------------------
        // 1. Uninitialized element – array length > 0
        // -------------------------------------------------
        SingletonList<?> uninit = new SingletonList<>(); // element == UNINITIALIZED
        String[] aUninit = new String[2];
        aUninit[0] = "shouldBeOverwritten";
        aUninit[1] = "shouldStayAsIs";

        String[] resultUninit = uninit.toArray(aUninit);
        assertSame("Should return the supplied array", aUninit, resultUninit);
        assertNull("First slot must be null when element is UNINITIALIZED", aUninit[0]);
        // second slot is untouched
        assertEquals("shouldStayAsIs", aUninit[1]);

        // -------------------------------------------------
        // 2. Initialized element – array length > 0
        // -------------------------------------------------
        SingletonList<String> init = new SingletonList<>("foo");
        String[] aInit = new String[2];
        aInit[0] = "old0";
        aInit[1] = "old1";

        String[] resultInit = init.toArray(aInit);
        assertSame("Should return the supplied array", aInit, resultInit);
        assertEquals("foo", aInit[0]);
        assertNull("Array must be null‑terminated when length > 1", aInit[1]);

        // -------------------------------------------------
        // 3. Initialized element – zero‑length array
        // -------------------------------------------------
        String[] zeroLen = new String[0];
        String[] newArray = init.toArray(zeroLen);
        assertNotSame("Should allocate a new array when input array length is 0", zeroLen, newArray);
        assertEquals("New array must have length 1", 1, newArray.length);
        assertEquals("foo", newArray[0]);
    }
}
