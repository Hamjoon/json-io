package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.Collections;
import java.util.Collection;

/**
 * Tests for {@link SingletonList#removeAll(Collection)}.
 * <p>
 * {@code SingletonList} is immutable – any attempt to modify it (including {@code removeAll})
 * results in an {@link UnsupportedOperationException}. The original test expected the list to be
 * mutable, which caused the failure. The tests below verify that the correct exception is thrown
 * for the various input scenarios.
 * </p>
 */
public class SingletonList_removeAll_12_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenCollectionContainsElement() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> containsAlpha = Collections.singleton("alpha");
        // This call must throw UnsupportedOperationException
        list.removeAll(containsAlpha);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenCollectionDoesNotContainElement() {
        SingletonList<String> list = new SingletonList<>("beta");
        Collection<String> containsGamma = Collections.singleton("gamma");
        // This call must throw UnsupportedOperationException
        list.removeAll(containsGamma);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWithEmptyCollection() {
        SingletonList<String> list = new SingletonList<>("delta");
        Collection<String> empty = Collections.emptyList();
        // This call must throw UnsupportedOperationException
        list.removeAll(empty);
    }
}
