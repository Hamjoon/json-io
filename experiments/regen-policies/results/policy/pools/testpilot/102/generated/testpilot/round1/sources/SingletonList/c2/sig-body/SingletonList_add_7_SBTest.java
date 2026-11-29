package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonList_add_7_SBTest {

    @Test
    public void testAdd() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // First add should succeed and return true
        boolean firstResult = list.add("first");
        assertTrue("Adding the first element should return true", firstResult);

        // Second add should fail with UnsupportedOperationException
        try {
            list.add("second");
            fail("Adding a second element should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Verify the exception message contains the expected text
            assertThat(e.getMessage(),
                    Matchers.containsString("Cannot add item to singleton list"));
        }
    }
}
