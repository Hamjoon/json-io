package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAllThrowsUnsupportedOperationExceptionWhenCollectionContainsElement() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> collContaining = Arrays.asList("alpha", "beta");

        try {
            set.removeAll(collContaining);
            fail("removeAll should throw UnsupportedOperationException for a mutable operation on a singleton set");
        } catch (UnsupportedOperationException expected) {
            // expected – singleton sets are immutable
        }
    }

    @Test
    public void testRemoveAllThrowsUnsupportedOperationExceptionWhenCollectionDoesNotContainElement() {
        SingletonSet<String> set = new SingletonSet<>("gamma");
        Collection<String> collNotContaining = Collections.singleton("delta");

        try {
            set.removeAll(collNotContaining);
            fail("removeAll should throw UnsupportedOperationException for a mutable operation on a singleton set");
        } catch (UnsupportedOperationException expected) {
            // expected – singleton sets are immutable
        }
    }

    @Test
    public void testRemoveAllWithNullCollectionThrowsException() {
        SingletonSet<String> set = new SingletonSet<>("epsilon");

        try {
            set.removeAll(null);
            fail("removeAll(null) should throw an exception (UnsupportedOperationException or NullPointerException)");
        } catch (UnsupportedOperationException | NullPointerException expected) {
            // either exception is acceptable depending on the implementation
        }
    }
}
