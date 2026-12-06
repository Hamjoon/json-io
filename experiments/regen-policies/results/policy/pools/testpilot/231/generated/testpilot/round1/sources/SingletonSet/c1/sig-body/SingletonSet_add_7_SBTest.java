package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonSet_add_7_SBTest {

    @Test
    public void testAdd() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // First addition should succeed and return true
        boolean firstAddResult = set.add("first");
        assertTrue("First add should return true", firstAddResult);
        // Verify that the element was indeed stored
        assertThat(set, Matchers.hasItem("first"));

        // Second addition should throw UnsupportedOperationException
        try {
            set.add("second");
            fail("Adding a second element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
            assertThat(expected.getMessage(), Matchers.containsString("Cannot add item to singleton set"));
        }
    }
}
