package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonSet_add_7_SBTest {

    @Test
    public void testAdd() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // First addition should succeed and return true
        boolean firstResult = set.add("first");
        assertTrue("First add should return true", firstResult);
        assertThat(set, Matchers.hasItem("first"));

        // Second addition must fail with UnsupportedOperationException
        try {
            set.add("second");
            fail("Adding a second element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected exception – verify the message is as defined in the source
            assertEquals("Cannot add item to singleton set", e.getMessage());
        }
    }
}
