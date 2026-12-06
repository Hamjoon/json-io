package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class SingletonList_hashCode_25_SBTest {

    @Test
    public void testHashCode() {
        // Create an empty SingletonList – its internal element should be UNINITIALIZED.
        SingletonList<Object> emptyList = new SingletonList<>();
        // According to the implementation, hashCode should be 1 when the element is UNINITIALIZED.
        assertEquals("Hash code of an empty SingletonList should be 1", 1, emptyList.hashCode());

        // Add a single element to the list.
        String element = "test-element";
        emptyList.add(element);

        // The hash code should now be the hash of a single‑element array containing that element.
        int expectedHash = Arrays.hashCode(new Object[]{element});
        assertEquals("Hash code after adding an element should match Arrays.hashCode of a single‑element array",
                     expectedHash, emptyList.hashCode());
    }
}
