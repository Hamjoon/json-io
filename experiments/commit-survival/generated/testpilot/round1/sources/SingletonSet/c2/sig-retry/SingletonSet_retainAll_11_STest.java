package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link SingletonSet#retainAll(Collection)}.
 * The {@code SingletonSet} implementation is immutable, so any attempt to modify it
 * (including {@code retainAll}) throws {@link UnsupportedOperationException}.
 */
public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAllThrowsUnsupportedOperationExceptionWhenCollectionContainsElement() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> containsAlpha = Arrays.asList("alpha", "beta", "gamma");

        try {
            set.retainAll(containsAlpha);
            fail("Expected UnsupportedOperationException when calling retainAll on an immutable SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }

    @Test
    public void testRetainAllThrowsUnsupportedOperationExceptionWhenCollectionDoesNotContainElement() {
        SingletonSet<Integer> intSet = new SingletonSet<>(42);
        Collection<Integer> doesNotContain = Collections.singletonList(99);

        try {
            intSet.retainAll(doesNotContain);
            fail("Expected UnsupportedOperationException when calling retainAll on an immutable SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }

    @Test(expected = NullPointerException.class)
    public void testRetainAllThrowsNullPointerExceptionWhenCollectionIsNull() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        // This should throw NullPointerException before any UnsupportedOperationException
        set.retainAll(null);
    }
}
