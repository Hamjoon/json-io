package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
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
        // ------------------------------------------------------------ Arrange
        Dummy dummy = new Dummy();

        // Mock two Accessor objects
        Accessor accessorFirst = Mockito.mock(Accessor.class);
        Accessor accessorSecond = Mockito.mock(Accessor.class);

        // Configure the mock Accessors:
        //  - first accessor returns a non‑null value "firstValue"
        //  - second accessor returns a non‑null value "secondValue"
        Mockito.when(accessorFirst.retrieve(dummy)).thenReturn("firstValue");
        Mockito.when(accessorSecond.retrieve(dummy)).thenReturn("secondValue");

        // Mock the package‑private WriteOptions class.
        // We obtain the class via reflection, create a mock, and stub the
        // getAccessorsForClass method to return our two Accessors.
        Class<?> writeOptionsClass = Class.forName("com.cedarsoftware.io.WriteOptions");
        Object writeOptionsMock = Mockito.mock(writeOptionsClass);
        Method getAccessorsMethod = writeOptionsClass.getMethod("getAccessorsForClass", Class.class);
        Mockito.when(getAccessorsMethod.invoke(writeOptionsMock, Dummy.class))
               .thenReturn(Arrays.asList(accessorFirst, accessorSecond));

        // ------------------------------------------------------------ Act
        // JsonWriter does not have a no‑arg constructor. Use the constructor that
        // accepts an OutputStream (the simplest public constructor) and then inject
        // the mocked WriteOptions via reflection.
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream()) {};

        // Inject the mocked WriteOptions into the writer
        Field writeOptionsField = JsonWriter.class.getDeclaredField("writeOptions");
        writeOptionsField.setAccessible(true);
        writeOptionsField.set(writer, writeOptionsMock);

        // Prepare the stack that will be populated by processFields
        Deque<Object> stack = new ArrayDeque<>();

        // Invoke the protected method processFields using reflection
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);
        processFields.invoke(writer, stack, dummy);

        // ----------------------------------------------------------- Assert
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
