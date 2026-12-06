package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

import static org.junit.Assert.*;

public class JsonWriter_traceFields_12_SBTest {

    @Test
    public void testTraceFields() throws Exception {
        // ----- Arrange -------------------------------------------------------
        Deque<Object> stack = new ArrayDeque<>();

        // object whose fields will be inspected
        Object target = new Object();

        // mock Accessor that returns a referenceable value ("hello")
        Accessor accessorString = Mockito.mock(Accessor.class);
        Mockito.when(accessorString.retrieve(target)).thenReturn("hello");

        // mock Accessor that returns null (should be ignored)
        Accessor accessorNull = Mockito.mock(Accessor.class);
        Mockito.when(accessorNull.retrieve(target)).thenReturn(null);

        // mock Accessor that returns a non‑referenceable value (Integer)
        Accessor accessorInt = Mockito.mock(Accessor.class);
        Mockito.when(accessorInt.retrieve(target)).thenReturn(Integer.valueOf(5));

        // mock WriteOptions to supply the above accessors and class‑filter logic
        WriteOptions writeOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(writeOptions.getAccessorsForClass(target.getClass()))
               .thenReturn(Arrays.asList(accessorString, accessorNull, accessorInt));

        // isNonReferenceableClass returns true only for Integer.class, false otherwise
        Mockito.when(writeOptions.isNonReferenceableClass(Mockito.any(Class.class)))
               .thenAnswer(invocation -> {
                   Class<?> cls = invocation.getArgument(0);
                   return cls == Integer.class;
               });

        // JsonWriter instance (uses the mocked WriteOptions)
        // JsonWriter expects an OutputStream, so we provide a ByteArrayOutputStream.
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream(), writeOptions);

        // ----- Act -----------------------------------------------------------
        Method traceFields = JsonWriter.class.getDeclaredMethod("traceFields", Deque.class, Object.class);
        traceFields.setAccessible(true);
        traceFields.invoke(writer, stack, target);

        // ----- Assert --------------------------------------------------------
        // Only the referenceable, non‑null value ("hello") should be on the stack
        assertEquals("Exactly one element should be added to the stack", 1, stack.size());
        assertSame("The element on the stack must be the String returned by the accessor",
                   "hello", stack.peekFirst());
    }
}
