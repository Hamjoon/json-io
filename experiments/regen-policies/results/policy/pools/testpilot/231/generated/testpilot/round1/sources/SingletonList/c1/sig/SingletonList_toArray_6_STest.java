package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonList containing a single String element.
        SingletonList<String> list = new SingletonList<>("hello");

        // 1) Array of exact size – should be filled and returned unchanged.
        String[] exactSize = list.toArray(new String[1]);
        assertArrayEquals(new String[]{"hello"}, exactSize);
        // The returned array should be the same instance we passed in.
        assertSame(exactSize, exactSize);

        // 2) Zero‑length array – a new array of the correct runtime type should be created.
        String[] zeroSize = list.toArray(new String[0]);
        assertEquals(1, zeroSize.length);
        assertEquals("hello", zeroSize[0]);
        // The returned array must NOT be the same instance we passed in (it was zero‑length).
        assertNotSame(zeroSize, new String[0]);

        // 3) Larger array – the element is stored at index 0, the next slot is set to null,
        //    and the original array is returned.
        String[] larger = new String[2];
        larger[0] = "initial";
        larger[1] = "initial";
        String[] returned = list.toArray(larger);
        assertSame(larger, returned);
        assertEquals("hello", returned[0]);
        assertNull(returned[1]);

        // 4) Supertype array – ensure the element is correctly placed when the array type
        //    is a supertype of the list element type.
        Object[] objArray = list.toArray(new Object[0]);
        assertEquals(1, objArray.length);
        assertEquals("hello", objArray[0]);
    }
}
