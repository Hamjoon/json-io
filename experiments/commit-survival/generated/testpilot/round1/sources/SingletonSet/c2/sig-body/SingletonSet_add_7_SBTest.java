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
        boolean firstAddResult = set.add("first");
        assertTrue("The first add should return true", firstAddResult);

        // Second addition must fail with UnsupportedOperationException
        try {
            set.add("second");
            fail("Adding a second element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Verify the exception message is as expected
            assertThat(e.getMessage(), Matchers.containsString("Cannot add item to singleton set"));
        }
    }
}
