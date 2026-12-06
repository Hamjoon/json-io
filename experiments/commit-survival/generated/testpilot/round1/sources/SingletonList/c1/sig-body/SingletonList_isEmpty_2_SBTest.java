package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // A freshly created SingletonList should report as empty.
        SingletonList<Object> list = new SingletonList<>();
        assertTrue("New list should be empty", list.isEmpty());

        // After adding a single element, it should no longer be empty.
        list.add("test element");
        assertFalse("List after adding an element should not be empty", list.isEmpty());
    }
}
