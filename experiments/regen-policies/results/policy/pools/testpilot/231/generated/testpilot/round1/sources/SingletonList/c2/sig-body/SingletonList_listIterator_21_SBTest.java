package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class SingletonList_listIterator_21_SBTest {

    @Test
    public void testListIterator() {
        // Arrange: create a SingletonList with a known element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain the default list iterator (starts at index 0)
        ListIterator<String> iterator = list.listIterator();

        // Assert: iterator should report a next element
        assertTrue("Iterator should have a next element at start", iterator.hasNext());
        // The next element must be the stored singleton
        assertEquals("Iterator next() should return the singleton element", element, iterator.next());

        // After consuming the only element, there should be no further next element
        assertFalse("Iterator should have no next element after consuming the singleton", iterator.hasNext());

        // The iterator should now be able to move backwards
        assertTrue("Iterator should have a previous element after moving forward", iterator.hasPrevious());
        // previous() should return the same element
        assertEquals("Iterator previous() should return the singleton element", element, iterator.previous());

        // Verify cursor indices after moving back to the start
        assertEquals("nextIndex should be 0 at the start of the list", 0, iterator.nextIndex());
        assertEquals("previousIndex should be -1 at the start of the list", -1, iterator.previousIndex());
    }
}
