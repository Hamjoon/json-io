package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonSet#removeAll(java.util.Collection)}.
 *
 * <p>The {@code SingletonSet} is immutable – removal operations are not supported.
 * Therefore every call to {@code removeAll(...)} must throw an {@link UnsupportedOperationException},
 * regardless of the argument (including {@code null}).</p>
 */
public class SingletonSet_removeAll_12_STest {

    /** Removing a collection that contains the singleton element must throw {@code UnsupportedOperationException}. */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenCollectionContainsElement() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        List<String> contains = Collections.singletonList("alpha");
        set.removeAll(contains);
    }

    /** Removing a collection that does NOT contain the singleton element must also throw {@code UnsupportedOperationException}. */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenCollectionDoesNotContainElement() {
        SingletonSet<String> set = new SingletonSet<>("beta");
        List<String> doesNotContain = Collections.singletonList("gamma");
        set.removeAll(doesNotContain);
    }

    /** Passing {@code null} to {@code removeAll} must still result in {@code UnsupportedOperationException}
     *  (the operation is unsupported before any argument validation). */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWithNullCollection() {
        SingletonSet<String> set = new SingletonSet<>("delta");
        set.removeAll(null);
    }
}
