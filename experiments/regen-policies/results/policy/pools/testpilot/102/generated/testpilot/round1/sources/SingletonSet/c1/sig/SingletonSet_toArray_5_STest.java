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
        // Arrange: create a SingletonSet containing a known element
        String expectedElement = "singleton-element";
        SingletonSet<String> set = new SingletonSet<>(expectedElement);

        // Act: retrieve the array representation
        Object[] array = set.toArray();

        // Assert: the array should contain exactly one element, equal to the original element
        assertNotNull("toArray() must not return null", array);
        assertThat("Array length should be 1", array.length, Matchers.is(1));
        assertThat("Array content should match the singleton element", array[0], Matchers.is((Object) expectedElement));

        // Additional sanity check: modifying the returned array must not affect the set
        array[0] = "different";
        Object[] secondCall = set.toArray();
        assertThat("Set should still contain the original element after external array mutation",
                secondCall[0], Matchers.is((Object) expectedElement));
    }
}
