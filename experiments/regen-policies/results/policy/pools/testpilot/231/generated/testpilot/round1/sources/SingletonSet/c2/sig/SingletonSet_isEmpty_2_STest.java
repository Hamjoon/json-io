package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonSet_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("element");
        // The set should not be empty
        assertFalse("SingletonSet should not be empty when it contains an element", set.isEmpty());
        // Additional verification using Hamcrest matcher
        assertThat(set.isEmpty(), is(false));
    }
}
