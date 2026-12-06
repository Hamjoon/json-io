package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_45_SBTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable ISO‑date formatting
        builder.isoDateFormat();

        // -----------------------------------------------------------------
        // The builder stores custom writers in a private map. The exact field
        // name is not part of the public API, so we obtain it via reflection.
        // In different versions of json‑io the field is called either
        // "customWriters" or "customWrittenClasses".  We try both and fail
        // with a clear message if neither exists.
        // -----------------------------------------------------------------
        Field mapField = null;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("customWriters");
        } catch (NoSuchFieldException ignored) {
            // try the alternative name
            try {
                mapField = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
            } catch (NoSuchFieldException ignored2) {
                fail("WriteOptionsBuilder does not contain a field named 'customWriters' or 'customWrittenClasses'");
            }
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> customMap = (Map<Class<?>, Object>) mapField.get(builder);

        // -----------------------------------------------------------------
        // Assert – the map must contain a writer for java.util.Date
        // -----------------------------------------------------------------
        assertNotNull("Custom writer map should not be null", customMap);
        assertTrue("Custom writer map should contain Date.class as a key",
                customMap.containsKey(Date.class));

        Object writer = customMap.get(Date.class);
        assertNotNull("Writer for Date.class should not be null", writer);

        // The writer should be an instance of Writers.DateWriter or Writers.IsoDateWriter
        // (different json‑io versions use different concrete classes)
        Class<?> writerClass = writer.getClass();
        boolean isExpected = writerClass == Writers.DateWriter.class ||
                             writerClass == Writers.IsoDateWriter.class;

        assertTrue("Writer for Date should be Writers.DateWriter or Writers.IsoDateWriter, but was: "
                + writerClass.getName(), isExpected);
    }
}
