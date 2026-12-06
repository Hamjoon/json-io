package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.List;
import java.util.Arrays;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Test for {@link JsonWriter#processFields(java.util.Deque, Object)}.
 */
public class JsonWriter_processFields_12_SBDTest {

    /** Simple POJO used as the target of field processing. */
    private static class TestObj {
        // No fields needed – Accessors are mocked.
    }

    /** Subclass that makes the protected {@code processFields} method accessible for testing. */
    private static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter(WriteOptions opts) {
            // JsonWriter requires an OutputStream (and optionally WriteOptions) in its constructor.
            // Use a dummy ByteArrayOutputStream and pass null for the WriteOptions; we will inject the mock later.
            super(new ByteArrayOutputStream(), null);
            // Inject the mocked WriteOptions via reflection.
            try {
                java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("writeOptions");
                f.setAccessible(true);
                f.set(this, opts);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Expose the protected method. */
        void callProcessFields(Deque<Object> stack, Object obj) {
            super.processFields(stack, obj);
        }
    }

    @Test
    public void testProcessFields() {
        // Arrange ------------------------------------------------------------
        // Mock WriteOptions to return a controlled list of Accessors for TestObj.
        WriteOptions writeOptions = mock(WriteOptions.class);
        Accessor accessorNonNull = mock(Accessor.class);
        Accessor accessorNull = mock(Accessor.class);

        TestObj target = new TestObj();

        // accessorNonNull returns a non‑null value, accessorNull returns null.
        when(accessorNonNull.retrieve(target)).thenReturn("nonNullValue");
        when(accessorNull.retrieve(target)).thenReturn(null);

        List<Accessor> accessors = Arrays.asList(accessorNonNull, accessorNull);
        when(writeOptions.getAccessorsForClass(TestObj.class)).thenReturn(accessors);

        // Create the writer with the mocked options.
        TestableJsonWriter writer = new TestableJsonWriter(writeOptions);

        Deque<Object> stack = new ArrayDeque<>();

        // Act ----------------------------------------------------------------
        writer.callProcessFields(stack, target);

        // Assert -------------------------------------------------------------
        // Only the non‑null value should have been added to the stack.
        assertEquals("Stack should contain exactly one element", 1, stack.size());
        assertEquals("The element on the stack must be the value returned by the non‑null accessor",
                     "nonNullValue", stack.peekFirst());

        // Verify that retrieve was called exactly once on each accessor.
        verify(accessorNonNull, times(1)).retrieve(target);
        verify(accessorNull, times(1)).retrieve(target);
        // Verify that the WriteOptions was queried for the correct class.
        verify(writeOptions, times(1)).getAccessorsForClass(TestObj.class);
    }
}
