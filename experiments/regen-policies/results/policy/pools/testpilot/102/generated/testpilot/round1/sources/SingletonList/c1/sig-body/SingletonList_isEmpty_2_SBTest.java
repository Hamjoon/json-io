package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // A newly created SingletonList should be empty
        SingletonList<String> emptyList = new SingletonList<>();
        assertTrue("A new SingletonList must be empty", emptyList.isEmpty());

        // After adding a single element, the list must no longer be empty
        SingletonList<String> list = new SingletonList<>();
        list.add("element");
        assertFalse("SingletonList should not be empty after adding an element", list.isEmpty());
    }
}
