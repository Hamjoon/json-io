package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, Writer)}.
 */
public class JsonWriter_writeArrayElementIfMatching_8_SBTest {

    /**
     * Verifies the three logical branches of {@code writeArrayElementIfMatching}:
     * <ul>
     *   <li>returns {@code false} when the element type is not assignable to the declared component class</li>
     *   <li>returns {@code false} when the element type is assignable but {@code WriteOptions.isNotCustomWrittenClass}
     *       indicates the class should not be custom‑written</li>
     *   <li>delegates to {@code writeCustom} and returns its result when the element type is assignable and
     *       {@code WriteOptions} permits custom writing</li>
     * </ul>
     */
    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a JsonWriter spy that uses a controllable WriteOptions mock
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = Mockito.spy(new JsonWriter(baos));
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        // inject the mock into the private field 'writeOptions'
        Field optionsField = JsonWriter.class.getDeclaredField("writeOptions");
        optionsField.setAccessible(true);
        optionsField.set(writer, mockOptions);

        // -----------------------------------------------------------------
        // 1) Not assignable case – should return false and never call writeCustom
        // -----------------------------------------------------------------
        Class<?> componentClass1 = Number.class;          // Number is NOT assignable from String
        Object element1 = "not a number";
        Writer out1 = new StringWriter();

        // default stub for isNotCustomWrittenClass (won't be consulted because of type mismatch)
        Mockito.when(mockOptions.isNotCustomWrittenClass(Mockito.any())).thenReturn(false);

        boolean result1 = writer.writeArrayElementIfMatching(componentClass1, element1, false, out1);
        assertFalse("Expected false when element type is not assignable", result1);
        // verify writeCustom was never invoked
        Mockito.verify(writer, Mockito.never())
               .writeCustom(Mockito.any(), Mockito.any(), Mockito.anyBoolean(), Mockito.any());

        // -----------------------------------------------------------------
        // 2) Assignable but WriteOptions says not to custom‑write – should return false
        // -----------------------------------------------------------------
        Class<?> componentClass2 = Object.class;        // Object is assignable from any object
        Object element2 = new Object();
        Writer out2 = new StringWriter();

        Mockito.when(mockOptions.isNotCustomWrittenClass(Object.class)).thenReturn(true);

        boolean result2 = writer.writeArrayElementIfMatching(componentClass2, element2, false, out2);
        assertFalse("Expected false when WriteOptions blocks custom writing", result2);
        // still no call to writeCustom
        Mockito.verify(writer, Mockito.never())
               .writeCustom(Mockito.any(), Mockito.any(), Mockito.anyBoolean(), Mockito.any());

        // -----------------------------------------------------------------
        // 3) Assignable and WriteOptions allows custom writing – should delegate to writeCustom
        // -----------------------------------------------------------------
        Class<?> componentClass3 = Object.class;
        Object element3 = new Object();
        StringWriter out3 = new StringWriter();

        // allow custom writing
        Mockito.when(mockOptions.isNotCustomWrittenClass(Object.class)).thenReturn(false);
        // stub writeCustom to write a marker and return true
        Mockito.doAnswer(invocation -> {
            Writer w = invocation.getArgument(3);
            w.write("<<custom>>");
            return true;
        }).when(writer).writeCustom(Mockito.eq(Object.class), Mockito.eq(element3), Mockito.anyBoolean(), Mockito.any());

        boolean result3 = writer.writeArrayElementIfMatching(componentClass3, element3, true, out3);
        assertTrue("Expected true when element is written via writeCustom", result3);
        assertThat("Output should contain the custom marker written by stubbed writeCustom",
                out3.toString(), Matchers.containsString("<<custom>>"));
        // verify writeCustom was called exactly once with expected arguments
        Mockito.verify(writer, Mockito.times(1))
               .writeCustom(Mockito.eq(Object.class), Mockito.eq(element3), Mockito.eq(true), Mockito.any());
    }
}
