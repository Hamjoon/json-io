package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_contains_3_SBTest {

    @Test
    public void testContains() {
        // A SingletonSet that holds a concrete element
        SingletonSet<String> setWithElement = new SingletonSet<>("hello");
        assertTrue("Set should contain the element it was created with", setWithElement.contains("hello"));
        assertFalse("Set should not contain a different element", setWithElement.contains("world"));

        // A SingletonSet that is uninitialized (empty)
        SingletonSet<Object> emptySet = new SingletonSet<>();
        assertFalse("An uninitialized SingletonSet must not contain any object", emptySet.contains("anything"));
        assertFalse("An uninitialized SingletonSet must not contain null", emptySet.contains(null));
    }
}
