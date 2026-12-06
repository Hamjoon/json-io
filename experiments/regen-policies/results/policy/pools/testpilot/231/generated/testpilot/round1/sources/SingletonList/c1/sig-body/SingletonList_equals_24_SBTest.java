package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonList_equals_24_SBTest {

    @Test
    public void testEquals() {
        // a SingletonList containing a single element "a"
        SingletonList<String> singleton = new SingletonList<>("a");

        // 1. Same instance should be equal
        assertTrue("SingletonList should be equal to itself", singleton.equals(singleton));

        // 2. Equal to another List with the same single element (ArrayList)
        List<String> arrayListSame = new ArrayList<>();
        arrayListSame.add("a");
        assertTrue("SingletonList should be equal to another List with the same element", singleton.equals(arrayListSame));

        // 3. Equal to an immutable singleton list from Collections
        List<String> immutableSingleton = Collections.singletonList("a");
        assertTrue("SingletonList should be equal to Collections.singletonList with same element", singleton.equals(immutableSingleton));

        // 4. Not equal to a List with a different element
        List<String> arrayListDiff = new ArrayList<>();
        arrayListDiff.add("b");
        assertFalse("SingletonList should not be equal to a List with a different element", singleton.equals(arrayListDiff));

        // 5. Not equal to a List with a different size (empty list)
        List<String> emptyList = Collections.emptyList();
        assertFalse("SingletonList should not be equal to an empty List", singleton.equals(emptyList));

        // 6. Not equal to a non‑List object
        assertFalse("SingletonList should not be equal to a non‑List object", singleton.equals("not a list"));

        // 7. Not equal to null
        assertFalse("SingletonList should not be equal to null", singleton.equals(null));
    }
}
