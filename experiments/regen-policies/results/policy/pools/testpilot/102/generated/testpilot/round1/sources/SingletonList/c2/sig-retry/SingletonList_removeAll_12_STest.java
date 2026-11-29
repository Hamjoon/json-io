package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#removeAll(java.util.Collection)}.
 *
 * The {@code SingletonList} implementation is immutable; any attempt to modify it
 * (including {@code removeAll}) should throw {@link UnsupportedOperationException}.
 * This test verifies that the expected exception is thrown for various inputs.
 */
public class SingletonList_removeAll_12_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenElementIsPresent() {
        // List with a single element "test"
        SingletonList<String> list = new SingletonList<>("test");

        // Collection that contains the element – removal should fail with exception
        List<String> containing = Collections.singletonList("test");
        list.removeAll(containing);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenElementIsAbsent() {
        // List with a single element "abc"
        SingletonList<String> anotherList = new SingletonList<>("abc");

        // Collection that does NOT contain the element – removal should still fail with exception
        List<String> notContaining = Collections.singletonList("def");
        anotherList.removeAll(notContaining);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWithEmptyCollection() {
        // List with a single element "xyz"
        SingletonList<String> list = new SingletonList<>("xyz");

        // Empty collection – removal attempt should still throw exception
        List<String> empty = Collections.emptyList();
        list.removeAll(empty);
    }
}
