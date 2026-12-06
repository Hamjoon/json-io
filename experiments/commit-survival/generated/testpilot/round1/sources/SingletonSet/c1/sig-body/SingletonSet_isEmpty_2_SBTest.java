package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Empty SingletonSet should report true
        SingletonSet<String> emptySet = new SingletonSet<>();
        assertTrue("A newly created SingletonSet must be empty", emptySet.isEmpty());

        // After adding an element it should report false
        SingletonSet<String> set = new SingletonSet<>();
        set.add("test-element");
        assertFalse("SingletonSet with an element must not be empty", set.isEmpty());
    }
}
