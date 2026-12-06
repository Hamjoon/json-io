package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import static org.junit.Assert.*;

public class JsonWriter_traceFields_12_SBDTest {

    /**
     * Simple POJO used as the object graph root for the test.
     */
    private static class TestObj {
        String refField = "hello";
        Integer nonRefField = 42;
    }

    /**
     * Subclass that simply exposes the protected {@code traceFields} method so it can be called from the test.
     */
    private static class TestJsonWriter extends JsonWriter {
        /**
         * JsonWriter does not have a no‑arg constructor; it requires an {@link java.io.OutputStream}.
         * We supply a dummy {@link ByteArrayOutputStream} and later replace the {@code writeOptions}
         * field with a mock via reflection.
         */
        public TestJsonWriter() {
            super(new ByteArrayOutputStream());
        }

        public void invokeTraceFields(Deque<Object> stack, Object obj) {
            super.traceFields(stack, obj);
        }
    }

    @Test
    public void testTraceFields() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the writer and inject a mocked WriteOptions
        // -----------------------------------------------------------------
        TestJsonWriter writer = new TestJsonWriter();

        // The concrete type of the options field in JsonWriter is WriteOptions.
        // We mock it so we can control its behaviour.
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        // Use reflection to set the private/protected field named "writeOptions"
        Field optionsField = JsonWriter.class.getDeclaredField("writeOptions");
        optionsField.setAccessible(true);
        optionsField.set(writer, mockOptions);

        // -----------------------------------------------------------------
        // Arrange – create Accessor mocks that return the fields of TestObj
        // -----------------------------------------------------------------
        Accessor refAccessor = Mockito.mock(Accessor.class);
        Accessor nonRefAccessor = Mockito.mock(Accessor.class);

        // When retrieve is called, return the appropriate field value.
        Mockito.when(refAccessor.retrieve(Mockito.any()))
               .thenAnswer(invocation -> ((TestObj) invocation.getArgument(0)).refField);
        Mockito.when(nonRefAccessor.retrieve(Mockito.any()))
               .thenAnswer(invocation -> ((TestObj) invocation.getArgument(0)).nonRefField);

        // The writer asks the options for the collection of accessors for the class.
        List<Accessor> accessorList = new ArrayList<>();
        accessorList.add(refAccessor);
        accessorList.add(nonRefAccessor);
        Mockito.when(mockOptions.getAccessorsForClass(TestObj.class))
               .thenReturn(accessorList);

        // -----------------------------------------------------------------
        // Arrange – define which classes are considered non‑referenceable.
        // -----------------------------------------------------------------
        // String is referenceable, Integer is not.
        Mockito.when(mockOptions.isNonReferenceableClass(String.class)).thenReturn(false);
        Mockito.when(mockOptions.isNonReferenceableClass(Integer.class)).thenReturn(true);

        // -----------------------------------------------------------------
        // Act – invoke the protected method via the public wrapper.
        // -----------------------------------------------------------------
        Deque<Object> stack = new ArrayDeque<>();
        TestObj root = new TestObj();
        writer.invokeTraceFields(stack, root);

        // -----------------------------------------------------------------
        // Assert – only the referenceable field value should have been added.
        // -----------------------------------------------------------------
        assertEquals("Only one object should be pushed onto the stack", 1, stack.size());
        // traceFields adds with addFirst, so the first element is the one we added.
        assertEquals("The referenceable field value should be on the stack", "hello", stack.peekFirst());

        // Verify that retrieve was called for both accessors.
        Mockito.verify(refAccessor).retrieve(root);
        Mockito.verify(nonRefAccessor).retrieve(root);
    }
}
