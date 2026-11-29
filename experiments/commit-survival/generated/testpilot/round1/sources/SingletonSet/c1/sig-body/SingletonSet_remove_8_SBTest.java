package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SingletonSet#remove(Object)}.
 */
public class SingletonSet_remove_8_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("element");
        // Attempt to remove the element – should throw UnsupportedOperationException.
        set.remove("element");
    }
}
