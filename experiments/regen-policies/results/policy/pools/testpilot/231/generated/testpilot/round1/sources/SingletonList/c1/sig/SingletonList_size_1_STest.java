// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.util;

// com.cedarsoftware.io.util.SingletonList
// public int size()
import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonList with a single element
        String element = "singleton element";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: retrieve the size
        int size = list.size();

        // Assert: size should be exactly 1
        assertEquals("SingletonList should report size 1", 1, size);
        // Also verify using Hamcrest matcher for completeness
        assertThat("SingletonList size via matcher", size, Matchers.is(1));
    }
}
