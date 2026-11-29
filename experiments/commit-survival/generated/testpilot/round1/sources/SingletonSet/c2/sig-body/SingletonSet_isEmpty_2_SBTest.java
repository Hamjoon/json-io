package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // A newly created SingletonSet should be empty
        SingletonSet<String> emptySet = new SingletonSet<>();
        assertTrue("A newly constructed SingletonSet must be empty", emptySet.isEmpty());

        // After adding an element the set must no longer be empty
        SingletonSet<String> nonEmptySet = new SingletonSet<>();
        nonEmptySet.add("testElement");
        assertFalse("SingletonSet should report not empty after an element is added", nonEmptySet.isEmpty());
    }
}
