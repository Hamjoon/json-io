package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link SingletonList#size()}.
 */
public class SingletonList_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("single-element");

        // Act: retrieve the size.
        int size = list.size();

        // Assert: size should be exactly 1.
        assertEquals("SingletonList should report size of 1", 1, size);
        // Additionally verify using Hamcrest matcher for demonstration.
        assertThat("Size via Hamcrest matcher", size, Matchers.is(1));
    }
}
