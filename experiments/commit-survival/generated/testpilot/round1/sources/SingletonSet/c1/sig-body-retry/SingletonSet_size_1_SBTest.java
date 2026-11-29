package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_SBTest {

    @Test
    public void testEmptySetSize() {
        // An empty SingletonSet should report size 0
        SingletonSet<Object> emptySet = new SingletonSet<>();
        assertEquals("Empty SingletonSet should have size 0", 0, emptySet.size());
    }

    @Test
    public void testSingletonSetSize() {
        // A SingletonSet created with an element should report size 1
        SingletonSet<String> singleton = new SingletonSet<>("firstElement");
        assertEquals("SingletonSet with one element should have size 1", 1, singleton.size());
    }

    @Test
    public void testAddThrowsUnsupportedOperationException() {
        // Adding a second element to a SingletonSet must throw UnsupportedOperationException
        SingletonSet<String> singleton = new SingletonSet<>("firstElement");
        try {
            singleton.add("secondElement");
            fail("Adding a second element to a SingletonSet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path – nothing to do
        }

        // The size must remain 1 after the failed add attempt
        assertEquals("SingletonSet should still have size 1 after failed add", 1, singleton.size());
    }
}
