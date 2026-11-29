package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;

public class SingletonSet_addAll_10_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Create a SingletonSet with a single element
        SingletonSet<String> set = new SingletonSet<>("element");
        // Attempt to add a collection of elements – should throw UnsupportedOperationException
        set.addAll(Collections.singletonList("another"));
    }
}
