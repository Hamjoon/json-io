package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

import static org.junit.Assert.*;

public class JsonWriter_processFields_12_SBTest {

    // Simple POJO used only as a key for the mocked WriteOptions
    private static class Dummy { }

    @Test
    public void testProcessFields() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // 1. Create a dummy object whose class will be used to look up accessors.
        Dummy dummy = new Dummy();

        // 2. Mock two Accessor instances.
        //    - accessorNonNull returns a non‑null value ("value1").
        //    - accessorNull    returns null.
        Accessor accessorNonNull = Mockito.mock(Accessor.class);
        Accessor accessorNull    = Mockito.mock(Accessor.class);
        Mockito.when(accessorNonNull.retrieve(dummy)).thenReturn("value1");
        Mockito.when(accessorNull.retrieve(dummy)).thenReturn(null);

        // 3. Mock the WriteOptions (the field inside JsonWriter that supplies accessors).
        //    It must return a list containing both accessors for Dummy.class.
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        List<Accessor> accessorList = Arrays.asList(accessorNonNull, accessorNull);
        Mockito.when(mockOptions.getAccessorsForClass(Dummy.class)).thenReturn(accessorList);

        // 4. Create a JsonWriter instance using the constructor that accepts an OutputStream,
        //    then inject the mocked WriteOptions via reflection (the field is private in the real class).
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());
        java.lang.reflect.Field optionsField = JsonWriter.class.getDeclaredField("writeOptions");
        optionsField.setAccessible(true);
        optionsField.set(writer, mockOptions);

        // 5. Prepare the stack that will be populated by processFields.
        Deque<Object> stack = new ArrayDeque<>();

        // 6. Obtain a reference to the protected method processFields.
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);

        // ----- Act -----------------------------------------------------------
        // Invoke the method with the prepared stack and dummy object.
        processFields.invoke(writer, stack, dummy);

        // ----- Assert ---------------------------------------------------------
        // The stack should contain exactly one element – the non‑null value returned
        // by accessorNonNull – and it must be at the front of the deque.
        assertEquals("Stack should contain exactly one element", 1, stack.size());
        assertEquals("The element on the stack must be the value returned by the non‑null accessor",
                "value1", stack.peekFirst());

        // Verify that both accessors were asked to retrieve a value.
        Mockito.verify(accessorNonNull).retrieve(dummy);
        Mockito.verify(accessorNull).retrieve(dummy);
    }
}
