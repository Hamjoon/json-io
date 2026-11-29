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
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonWriter#writeArrayElementIfMatching(Class, Object, boolean, java.io.Writer)}.
 */
public class JsonWriter_writeArrayElementIfMatching_8_SBTest {

    @Test
    public void testWriteArrayElementIfMatching() throws Exception {
        // --------------------------------------------------------------
        // 1) arrayComponentClass NOT assignable from o.getClass()
        // --------------------------------------------------------------
        JsonWriter writer1 = Mockito.spy(new JsonWriter(new ByteArrayOutputStream()));
        WriteOptions opts1 = Mockito.mock(WriteOptions.class);
        setWriteOptions(writer1, opts1);                     // default: isNotCustomWrittenClass -> false
        boolean result1 = writer1.writeArrayElementIfMatching(
                String.class,               // component class
                Integer.valueOf(10),        // object to write
                false,
                new StringWriter());
        assertFalse("Expected false when component class is not assignable", result1);
        Mockito.verify(writer1, Mockito.never())
                .writeCustom(Mockito.any(), Mockito.any(), Mockito.anyBoolean(), Mockito.any());

        // --------------------------------------------------------------
        // 2) component class assignable but writeOptions excludes the class
        // --------------------------------------------------------------
        JsonWriter writer2 = Mockito.spy(new JsonWriter(new ByteArrayOutputStream()));
        WriteOptions opts2 = Mockito.mock(WriteOptions.class);
        setWriteOptions(writer2, opts2);
        Mockito.when(opts2.isNotCustomWrittenClass(Integer.class)).thenReturn(true);
        boolean result2 = writer2.writeArrayElementIfMatching(
                Number.class,               // Number is assignable from Integer
                Integer.valueOf(20),
                false,
                new StringWriter());
        assertFalse("Expected false when writeOptions marks class as not custom written", result2);
        Mockito.verify(writer2, Mockito.never())
                .writeCustom(Mockito.any(), Mockito.any(), Mockito.anyBoolean(), Mockito.any());

        // --------------------------------------------------------------
        // 3) component class assignable and writeOptions allows it → writeCustom invoked
        // --------------------------------------------------------------
        JsonWriter writer3 = Mockito.spy(new JsonWriter(new ByteArrayOutputStream()));
        WriteOptions opts3 = Mockito.mock(WriteOptions.class);
        setWriteOptions(writer3, opts3);
        Mockito.when(opts3.isNotCustomWrittenClass(Mockito.any())).thenReturn(false);
        Mockito.doReturn(true).when(writer3).writeCustom(
                Mockito.eq(Number.class),
                Mockito.eq(Integer.valueOf(30)),
                Mockito.eq(true),
                Mockito.any());

        boolean result3 = writer3.writeArrayElementIfMatching(
                Number.class,
                Integer.valueOf(30),
                true,
                new StringWriter());
        assertTrue("Expected true when class matches and writeCustom succeeds", result3);
        Mockito.verify(writer3, Mockito.times(1)).writeCustom(
                Mockito.eq(Number.class),
                Mockito.eq(Integer.valueOf(30)),
                Mockito.eq(true),
                Mockito.any());
    }

    /**
     * Helper that injects a mocked {@code WriteOptions} instance into a {@code JsonWriter}.
     */
    private static void setWriteOptions(JsonWriter writer, WriteOptions opts) throws Exception {
        Field f = JsonWriter.class.getDeclaredField("writeOptions");
        f.setAccessible(true);
        f.set(writer, opts);
    }
}
