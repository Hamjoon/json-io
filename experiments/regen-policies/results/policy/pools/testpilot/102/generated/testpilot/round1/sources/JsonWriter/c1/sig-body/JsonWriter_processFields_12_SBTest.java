package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Arrays;
import static org.junit.Assert.*;

public class JsonWriter_processFields_12_SBTest {

    // Simple POJO used as the target object for field extraction
    private static class Dummy {
        // fields are not accessed directly; Accessor mocks will provide values
    }

    @Test
    public void testProcessFields() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a dummy instance
        Dummy dummy = new Dummy();

        // Mock two Accessor objects
        Accessor accessorFirst = org.mockito.Mockito.mock(Accessor.class);
        Accessor accessorSecond = org.mockito.Mockito.mock(Accessor.class);

        // Configure the mock Accessors:
        //  - first accessor returns a non‑null value "firstValue"
        //  - second accessor returns a non‑null value "secondValue"
        org.mockito.Mockito.when(accessorFirst.retrieve(dummy)).thenReturn("firstValue");
        org.mockito.Mockito.when(accessorSecond.retrieve(dummy)).thenReturn("secondValue");

        // Mock the WriteOptions that JsonWriter uses internally.
        // WriteOptions is a package‑private class inside JsonWriter; we only need the
        // getAccessorsForClass method, so we mock it via a generic Object and set it
        // reflectively.
        Object writeOptionsMock = org.mockito.Mockito.mock(Class.forName("com.cedarsoftware.io.WriteOptions"));
        Method getAccessorsMethod = writeOptionsMock.getClass()
                .getMethod("getAccessorsForClass", Class.class);
        org.mockito.Mockito.when(getAccessorsMethod.invoke(writeOptionsMock, Dummy.class))
                .thenReturn(Arrays.asList(accessorFirst, accessorSecond));

        // Instantiate a concrete JsonWriter (the class is not abstract in the library)
        JsonWriter writer = new JsonWriter() {};

        // Inject the mocked WriteOptions into the writer via reflection
        Field writeOptionsField = JsonWriter.class.getDeclaredField("writeOptions");
        writeOptionsField.setAccessible(true);
        writeOptionsField.set(writer, writeOptionsMock);

        // Prepare the stack that will be populated by processFields
        Deque<Object> stack = new ArrayDeque<>();

        // Act ----------------------------------------------------------------
        // Invoke the protected method processFields using reflection
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);
        processFields.invoke(writer, stack, dummy);

        // Assert ---------------------------------------------------------------
        // The stack should contain the two non‑null values, added to the front
        // in the order they were retrieved (last retrieved ends up at the head).
        assertEquals(2, stack.size());

        // Because each value is added with addFirst, the second accessor's value
        // should be at the head of the deque.
        Object firstPushed = stack.removeFirst();
        Object secondPushed = stack.removeFirst();

        assertEquals("secondValue", firstPushed);
        assertEquals("firstValue", secondPushed);
    }
}
