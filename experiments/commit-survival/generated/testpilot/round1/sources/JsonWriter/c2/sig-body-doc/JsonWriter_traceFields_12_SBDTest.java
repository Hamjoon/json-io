package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

import static org.junit.Assert.*;

public class JsonWriter_traceFields_12_SBDTest {

    @Test
    public void testTraceFields() throws Exception {
        // ------------------------------------------------------------
        // Arrange – a simple POJO with two fields (one non‑null, one null)
        // ------------------------------------------------------------
        class Dummy {
            Object a;
            Object b;
        }
        Dummy dummy = new Dummy();
        dummy.a = "non‑null-value";
        dummy.b = null;                     // should be ignored by traceFields

        // ------------------------------------------------------------
        // Mock Accessor objects that return the field values for the dummy
        // ------------------------------------------------------------
        Accessor accessorA = Mockito.mock(Accessor.class);
        Accessor accessorB = Mockito.mock(Accessor.class);
        Mockito.when(accessorA.retrieve(dummy)).thenReturn(dummy.a);
        Mockito.when(accessorB.retrieve(dummy)).thenReturn(dummy.b);

        // ------------------------------------------------------------
        // Mock WriteOptions – the component JsonWriter uses internally
        // ------------------------------------------------------------
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.getAccessorsForClass(Dummy.class))
               .thenReturn(Arrays.asList(accessorA, accessorB));
        // String is referenceable, so it must be added to the stack
        Mockito.when(mockOptions.isNonReferenceableClass(String.class)).thenReturn(false);
        // For any other class, default to false (referenceable)
        Mockito.when(mockOptions.isNonReferenceableClass(Mockito.any(Class.class))).thenReturn(false);

        // ------------------------------------------------------------
        // Create a JsonWriter instance and inject the mocked WriteOptions
        // ------------------------------------------------------------
        JsonWriter writer = new JsonWriter();                     // default ctor
        Field optionsField = JsonWriter.class.getDeclaredField("writeOptions");
        optionsField.setAccessible(true);
        optionsField.set(writer, mockOptions);

        // ------------------------------------------------------------
        // Prepare the stack that will receive traced objects
        // ------------------------------------------------------------
        Deque<Object> stack = new ArrayDeque<>();

        // ------------------------------------------------------------
        // Invoke the protected traceFields method via reflection
        // ------------------------------------------------------------
        Method traceMethod = JsonWriter.class.getDeclaredMethod("traceFields", Deque.class, Object.class);
        traceMethod.setAccessible(true);
        traceMethod.invoke(writer, stack, dummy);

        // ------------------------------------------------------------
        // Assert – only the non‑null, referenceable field should be on the stack
        // ------------------------------------------------------------
        assertEquals("Exactly one object should have been pushed onto the stack", 1, stack.size());
        assertSame("The object on the stack must be the value of field 'a'", dummy.a, stack.peekFirst());
    }
}
