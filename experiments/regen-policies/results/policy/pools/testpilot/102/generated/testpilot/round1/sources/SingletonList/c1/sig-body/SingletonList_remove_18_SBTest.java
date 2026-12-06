package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonList_remove_18_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a SingletonList with a dummy element.
        SingletonList<String> list = new SingletonList<>("dummy");

        // Act & Assert: invoking remove should throw UnsupportedOperationException with the expected message.
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertThat(e.getMessage(), Matchers.is("Cannot remove items to SingletonList"));
        }
    }
}
