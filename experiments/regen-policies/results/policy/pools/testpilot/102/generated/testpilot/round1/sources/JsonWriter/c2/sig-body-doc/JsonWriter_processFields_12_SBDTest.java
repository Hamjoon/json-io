package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Arrays;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonWriter_processFields_12_SBDTest {

    /** Simple POJO used as the target of field processing. */
    private static class TestObj {
        // No fields needed – Accessor mocks will supply values.
    }

    /** Subclass that makes the protected processFields method publicly accessible
     *  and allows injection of a mocked WriteOptions instance. */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter(WriteOptions opts) {
            try {
                java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("writeOptions");
                f.setAccessible(true);
                f.set(this, opts);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Expose the protected method for the test. */
        void callProcessFields(Deque<Object> stack, Object obj) {
            super.processFields(stack, obj);
        }
    }

    @Test
    public void testProcessFields() {
        // Arrange ------------------------------------------------------------
        // Create a dummy object whose class will be used to look up accessors.
        TestObj obj = new TestObj();

        // Mock two Accessor instances.
        Accessor accessorNonNull = mock(Accessor.class);
        Accessor accessorNull = mock(Accessor.class);

        // Configure the first accessor to return a non‑null value, the second to return null.
        when(accessorNonNull.retrieve(obj)).thenReturn("nonNullValue");
        when(accessorNull.retrieve(obj)).thenReturn(null);

        // Mock WriteOptions to return the collection of the two accessors for TestObj.class.
        WriteOptions writeOptions = mock(WriteOptions.class);
        Collection<Accessor> accessors = Arrays.asList(accessorNonNull, accessorNull);
        when(writeOptions.getAccessorsForClass(TestObj.class)).thenReturn(accessors);

        // Create the writer under test, injecting the mocked WriteOptions.
        TestJsonWriter writer = new TestJsonWriter(writeOptions);

        // The stack that will be populated by processFields.
        Deque<Object> stack = new ArrayDeque<>();

        // Act ----------------------------------------------------------------
        writer.callProcessFields(stack, obj);

        // Assert -------------------------------------------------------------
        // Only the non‑null value should have been added to the stack.
        assertEquals("Stack should contain exactly one element", 1, stack.size());
        assertEquals("The element on the stack should be the value returned by the non‑null accessor",
                     "nonNullValue", stack.peekFirst());

        // Verify that retrieve was called on both accessors.
        verify(accessorNonNull).retrieve(obj);
        verify(accessorNull).retrieve(obj);
        // Verify that the writer asked the WriteOptions for the correct class.
        verify(writeOptions).getAccessorsForClass(TestObj.class);
    }
}
