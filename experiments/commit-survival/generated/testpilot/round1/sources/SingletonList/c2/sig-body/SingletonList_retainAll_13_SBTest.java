package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collection;
import java.util.Collections;

public class SingletonList_retainAll_13_SBTest {

    @Test
    public void testRetainAll() {
        // Arrange: a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("element");
        // Any collection can be supplied; the implementation should ignore it and throw
        Collection<String> dummy = Collections.singleton("element");

        // Act & Assert: retainAll must throw UnsupportedOperationException with the expected message
        try {
            list.retainAll(dummy);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(),
                       Matchers.containsString("Cannot remove items from SingletonList"));
        }
    }
}
