package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testAdd() {
        // create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // first addition should succeed and return true
        assertTrue("First add should return true", set.add("first"));
        assertEquals("Size should be 1 after first add", 1, set.size());
        assertTrue("Set should contain the added element", set.contains("first"));

        // adding the same element again should return false and not change the set
        assertFalse("Adding the same element should return false", set.add("first"));
        assertEquals("Size should remain 1 after adding duplicate", 1, set.size());

        // adding a different element must fail – SingletonSet can hold only one distinct element
        try {
            set.add("second");
            fail("Adding a different element should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }
    }
}
