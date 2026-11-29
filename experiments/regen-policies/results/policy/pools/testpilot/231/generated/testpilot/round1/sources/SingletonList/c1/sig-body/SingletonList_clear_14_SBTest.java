package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link SingletonList#clear()}.
 */
public class SingletonList_clear_14_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testClear() {
        // Arrange: create a SingletonList with a sample element
        SingletonList<String> list = new SingletonList<>("sample");

        // Act: invoke clear, which should throw UnsupportedOperationException
        list.clear();

        // No need for assertions because the expected exception is declared in the @Test annotation
    }
}
