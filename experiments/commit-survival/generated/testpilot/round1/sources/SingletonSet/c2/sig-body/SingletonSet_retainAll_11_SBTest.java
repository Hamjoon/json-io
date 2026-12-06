package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Collection;

/**
 * Tests for {@link SingletonSet#retainAll(Collection)}.
 * The method is defined to always throw {@link UnsupportedOperationException}
 * because a singleton set is immutable.
 */
public class SingletonSet_retainAll_11_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAll() {
        // Arrange: create a singleton set containing a single element.
        SingletonSet<String> set = new SingletonSet<>("element");

        // Act: attempt to retain elements from another collection.
        // This should always throw UnsupportedOperationException.
        Collection<String> other = Collections.singleton("element");
        set.retainAll(other);

        // No need for assertions – the expected exception rule handles verification.
    }
}
