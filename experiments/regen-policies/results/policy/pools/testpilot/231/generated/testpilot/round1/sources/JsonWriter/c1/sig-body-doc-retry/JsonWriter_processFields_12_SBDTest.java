package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class JsonWriter_processFields_12_SBDTest {

    /** Simple POJO used as the target of field processing. */
    private static class TestObj {
        // No fields needed – Accessor mocks will supply values.
    }

    /** Subclass that makes the protected processFields method public for testing
     *  and injects a mocked WriteOptions instance. */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter(WriteOptions opts) {
            // JsonWriter does not have a no‑arg constructor; use a dummy OutputStream.
            super(new ByteArrayOutputStream());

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
        public void callProcessFields(Deque<Object> stack, Object obj) {
            super.processFields(stack, obj);
        }
    }

    @Test
    public void testProcessFields() {
        // Arrange ------------------------------------------------------------
        // Mock WriteOptions to return a controlled list of Accessors.
        WriteOptions writeOptions = mock(WriteOptions.class);

        // Create two Accessor mocks – one returns a non‑null value, the other null.
        Accessor accessorNonNull = mock(Accessor.class);
        Accessor accessorNull    = mock(Accessor.class);

        TestObj target = new TestObj();

        when(accessorNonNull.retrieve(target)).thenReturn("nonNullValue");
        when(accessorNull.retrieve(target)).thenReturn(null);

        // The JsonWriter implementation expects a List<Accessor>.
        List<Accessor> accessors = Arrays.asList(accessorNonNull, accessorNull);
        when(writeOptions.getAccessorsForClass(TestObj.class)).thenReturn(accessors);

        // Create the writer that uses the mocked WriteOptions.
        TestJsonWriter writer = new TestJsonWriter(writeOptions);

        // The stack that will be populated by processFields.
        Deque<Object> stack = new ArrayDeque<>();

        // Act ----------------------------------------------------------------
        writer.callProcessFields(stack, target);

        // Assert -------------------------------------------------------------
        // Only the non‑null value should have been added, and it should be at the front.
        assertThat("Stack should contain exactly one element", stack, hasSize(1));
        assertThat("The element on the stack must be the non‑null value",
                stack.peekFirst(), is((Object) "nonNullValue"));

        // Verify that retrieve was called on both accessors.
        verify(accessorNonNull, times(1)).retrieve(target);
        verify(accessorNull, times(1)).retrieve(target);
        // Verify that the WriteOptions was queried for the correct class.
        verify(writeOptions, times(1)).getAccessorsForClass(TestObj.class);
    }
}
