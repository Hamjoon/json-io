package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SingletonSet#toArray()}.
 */
public class SingletonSet_toArray_5_STest {

    @Test
    public void testToArray() {
        // Arrange: create a SingletonSet containing a known element.
        String element = "singleton-element";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Act: obtain the array representation.
        Object[] array = set.toArray();

        // Assert: the array must contain exactly one element, which is the original element.
        assertNotNull("toArray() must not return null", array);
        assertEquals("Array length should be 1 for a singleton set", 1, array.length);
        assertSame("Array element should be the same instance stored in the set", element, array[0]);

        // Additionally verify that the returned array is a fresh copy each call.
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray() should return a new array instance", array, secondArray);
        assertArrayEquals("Both arrays should contain the same content", array, secondArray);

        // Use Hamcrest matcher for readability.
        assertThat("Array should contain the expected element", array,
                Matchers.arrayContaining(element));
    }
}
