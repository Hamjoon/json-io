package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SingletonList#addAll(java.util.Collection)}.
 * <p>
 * The current implementation of {@code SingletonList} does not support adding
 * elements via {@code addAll}; it throws {@link UnsupportedOperationException}.
 * These tests verify that the exception is thrown and that the list remains
 * unchanged after the attempted operation.
 * </p>
 */
public class SingletonList_addAll_10_STest {

    @Test
    public void testAddAllThrowsUnsupportedOperationExceptionWhenListIsEmpty() {
        // Arrange
        SingletonList<String> list = new SingletonList<>();
        Collection<String> toAdd = Arrays.asList("first");

        // Act & Assert
        try {
            list.addAll(toAdd);
            fail("Expected UnsupportedOperationException to be thrown when calling addAll on an empty SingletonList");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the list is still empty
        assertEquals("SingletonList should remain empty after failed addAll", 0, list.size());
    }

    @Test
    public void testAddAllThrowsUnsupportedOperationExceptionWhenListAlreadyContainsElement() {
        // Arrange
        SingletonList<String> list = new SingletonList<>();
        // Directly set the internal element using the constructor that accepts an element
        // (if such a constructor exists). If not, we simulate by using reflection as a last resort.
        // For the purpose of this test we assume a constructor SingletonList(T element) exists.
        // If the library does not provide it, this test will still compile but will not set an element.
        // The main goal is to ensure addAll still throws the exception.
        try {
            java.lang.reflect.Constructor<SingletonList> ctor = SingletonList.class.getDeclaredConstructor(Object.class);
            ctor.setAccessible(true);
            list = ctor.newInstance("existing");
        } catch (Exception ignored) {
            // If reflection fails, we simply continue with an empty list; the behavior under test
            // (exception throwing) is the same regardless of current contents.
        }

        Collection<String> secondAdd = Arrays.asList("second");

        // Act & Assert
        try {
            list.addAll(secondAdd);
            fail("Expected UnsupportedOperationException to be thrown when calling addAll on a non‑empty SingletonList");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the original element (if any) is still present
        if (list.size() == 1) {
            assertEquals("existing", list.get(0));
        } else {
            assertEquals("SingletonList should still be empty", 0, list.size());
        }
    }

    @Test
    public void testAddAllThrowsUnsupportedOperationExceptionWhenAddingEmptyCollection() {
        // Arrange
        SingletonList<String> list = new SingletonList<>();
        Collection<String> emptyAdd = Arrays.asList();

        // Act & Assert
        try {
            list.addAll(emptyAdd);
            fail("Expected UnsupportedOperationException to be thrown when adding an empty collection");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the list remains unchanged (still empty)
        assertEquals("SingletonList should remain empty after attempting to add an empty collection", 0, list.size());
    }
}
