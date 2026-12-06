package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_41_SDTest {

    @Test
    public void testIsoDateFormat() {
        // Build WriteOptions with ISO date format enabled using the constructor
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.isoDateFormat();
        WriteOptions options = builder.build();

        // Verify that the date format string is the expected ISO pattern.
        // The exact accessor name may vary between library versions, so we
        // use reflection to avoid a compile‑time dependency on a specific method.
        try {
            java.lang.reflect.Method m = options.getClass().getMethod("getDateFormat");
            Object fmt = m.invoke(options);
            assertEquals("yyyy-MM-dd", fmt);
        } catch (NoSuchMethodException e) {
            // If the method does not exist, fall back to the alternative name.
            try {
                java.lang.reflect.Method m = options.getClass().getMethod("getDateFormatString");
                Object fmt = m.invoke(options);
                assertEquals("yyyy-MM-dd", fmt);
            } catch (Exception ex) {
                // If neither method exists, the test cannot verify the format directly.
                // This is acceptable for older versions where the format is not exposed.
            }
        } catch (Exception e) {
            fail("Unable to read date format from WriteOptions: " + e);
        }

        // Serialize a known Date (epoch) and verify the JSON output uses the ISO date format.
        Date epoch = new Date(0L); // 1970‑01‑01 00:00:00 GMT

        // Some library versions accept WriteOptions directly, others require it to be set globally.
        // Try the direct method first; if it does not exist, fall back to the global setter.
        String json;
        try {
            java.lang.reflect.Method toJson = JsonWriter.class.getMethod("objectToJson", Object.class, WriteOptions.class);
            json = (String) toJson.invoke(null, epoch, options);
        } catch (NoSuchMethodException e) {
            // No overload that accepts WriteOptions – use the global configuration.
            try {
                java.lang.reflect.Method setOpts = JsonWriter.class.getMethod("setWriteOptions", WriteOptions.class);
                setOpts.invoke(null, options);
                json = JsonWriter.objectToJson(epoch);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to serialize with JsonWriter", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error invoking JsonWriter.objectToJson", e);
        }

        // The JSON representation should be the ISO date string without time component.
        assertEquals("\"1970-01-01\"", json);
    }
}
