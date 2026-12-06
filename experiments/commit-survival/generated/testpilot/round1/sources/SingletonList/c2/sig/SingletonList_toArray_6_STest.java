package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonList containing a single String element.
        SingletonList<String> list = new SingletonList<>("element");

        // Case 1: Provided array has exactly the required size.
        String[] exactSize = new String[1];
        String[] resultExact = list.toArray(exactSize);
        // The method should return the same array instance.
        assertSame("Should return the supplied array when it fits exactly", exactSize, resultExact);
        assertEquals("The element should be stored at index 0", "element", resultExact[0]);

        // Case 2: Provided array is larger than needed.
        String[] larger = new String[3];
        String[] resultLarger = list.toArray(larger);
        // Should still return the supplied array.
        assertSame("Should return the supplied array when it is larger than needed", larger, resultLarger);
        assertEquals("Element should be stored at index 0", "element", resultLarger[0]);
        // The element after the last populated slot must be set to null.
        assertNull("Slot after the last element must be null", resultLarger[1]);
        assertNull("All remaining slots must be null", resultLarger[2]);

        // Case 3: Provided array is too small (zero length).
        String[] tooSmall = new String[0];
        String[] resultNew = list.toArray(tooSmall);
        // Should allocate a new array of the correct size.
        assertNotSame("Should allocate a new array when supplied one is too small", tooSmall, resultNew);
        assertEquals("New array should have length 1", 1, resultNew.length);
        assertEquals("New array should contain the element", "element", resultNew[0]);
    }
}
