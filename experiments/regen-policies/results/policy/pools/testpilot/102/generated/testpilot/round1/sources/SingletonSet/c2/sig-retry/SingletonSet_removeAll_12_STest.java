package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;
import java.util.Arrays;

public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAllThrowsExceptionWhenElementIsPresent() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> coll = Collections.singleton("alpha");
        try {
            set.removeAll(coll);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Expected exception
        }
    }

    @Test
    public void testRemoveAllThrowsExceptionWhenElementIsAbsent() {
        SingletonSet<String> set = new SingletonSet<>("beta");
        Collection<String> coll = Collections.singleton("gamma");
        try {
            set.removeAll(coll);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Expected exception
        }
    }

    @Test
    public void testRemoveAllThrowsExceptionWithLargerCollection() {
        SingletonSet<String> set = new SingletonSet<>("delta");
        Collection<String> coll = Arrays.asList("delta", "epsilon", "zeta");
        try {
            set.removeAll(coll);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Expected exception
        }
    }
}
