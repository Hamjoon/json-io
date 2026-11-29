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
        // Create a SingletonList with a dummy element.
        SingletonList<Object> list = new SingletonList<>(new Object());

        // The clear operation is unsupported and must throw an exception.
        list.clear();
    }
}
