package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonSet_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("single-element");

        // The set should not be empty.
        assertFalse("SingletonSet should report not empty when it contains an element", set.isEmpty());

        // Additionally, verify using Hamcrest for completeness.
        assertThat("Hamcrest check: isEmpty should be false", set.isEmpty(), Matchers.is(false));
    }
}
