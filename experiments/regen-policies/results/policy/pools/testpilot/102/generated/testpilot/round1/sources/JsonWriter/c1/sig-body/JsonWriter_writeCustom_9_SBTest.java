package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;
import java.util.IdentityHashMap;

/**
 * Tests the protected {@code JsonWriter#writeCustom(Class<?>,Object,boolean,Writer)} method.
 */
public class JsonWriter_writeCustom_9_SBTest {

    @Test
    public void testWriteCustom() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a dummy object that will be written using a custom writer
        // -----------------------------------------------------------------
        Object dummy = new Object();

        // -----------------------------------------------------------------
        // Mock a JsonClassWriter that claims to have a primitive form and
        // writes a known string when that form is used.
        // -----------------------------------------------------------------
        JsonClassWriter mockCustomWriter = Mockito.mock(JsonClassWriter.class);
        Mockito.when(mockCustomWriter.hasPrimitiveForm(Mockito.any(JsonWriter.class)))
               .thenReturn(true);
        Mockito.doAnswer(invocation -> {
            Writer out = invocation.getArgument(1);
            out.write("\"primitive\"");
            return null;
        }).when(mockCustomWriter).writePrimitiveForm(Mockito.eq(dummy),
                                                    Mockito.any(Writer.class),
                                                    Mockito.any(JsonWriter.class));

        // -----------------------------------------------------------------
        // Mock the JsonWriterOptions used by JsonWriter.
        // -----------------------------------------------------------------
        JsonWriterOptions mockOptions = Mockito.mock(JsonWriterOptions.class);
        Mockito.when(mockOptions.isNeverShowingType()).thenReturn(false);
        Mockito.when(mockOptions.getCustomWriter(Mockito.any(Class.class)))
               .thenReturn(mockCustomWriter);

        // -----------------------------------------------------------------
        // Create a spy of JsonWriter so we can stub protected helper methods.
        // -----------------------------------------------------------------
        JsonWriter writer = Mockito.spy(new JsonWriter() {});

        // The object is considered a custom‑written class.
        Mockito.doReturn(true)
               .when(writer)
               .isCustomWrittenClass(Mockito.any(Class.class), Mockito.eq(dummy));

        // No optional reference handling is required for this test.
        Mockito.doReturn(false)
               .when(writer)
               .writeOptionalReference(Mockito.eq(dummy));

        // -----------------------------------------------------------------
        // Inject the mocked options and an empty reference map into the writer.
        // -----------------------------------------------------------------
        java.lang.reflect.Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(writer, mockOptions);

        java.lang.reflect.Field refsField = JsonWriter.class.getDeclaredField("objsReferenced");
        refsField.setAccessible(true);
        refsField.set(writer, new IdentityHashMap<>());

        // -----------------------------------------------------------------
        // Act – invoke the protected writeCustom method via reflection.
        // -----------------------------------------------------------------
        StringWriter out = new StringWriter();
        java.lang.reflect.Method writeCustom = JsonWriter.class
                .getDeclaredMethod("writeCustom", Class.class, Object.class, boolean.class, Writer.class);
        writeCustom.setAccessible(true);
        boolean result = (boolean) writeCustom.invoke(writer,
                dummy.getClass(),
                dummy,
                false,          // showType = false
                out);

        // -----------------------------------------------------------------
        // Assert – the method reports success and writes the primitive form.
        // -----------------------------------------------------------------
        assertTrue("writeCustom should return true when custom writer handles the object", result);
        assertEquals("The primitive form written by the custom writer should be output",
                "\"primitive\"", out.toString());
    }
}
