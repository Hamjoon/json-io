package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SingletonSet#clear()}.
 */
public class SingletonSet_clear_13_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Arrange: create a singleton set containing a dummy element.
        SingletonSet<String> set = new SingletonSet<>("dummy");

        // Act: invoke clear(), which should throw UnsupportedOperationException.
        set.clear();

        // No further assertions are needed because the expected exception is declared
        // in the @Test annotation.
    }
}
