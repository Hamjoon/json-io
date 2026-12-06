package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_longDateFormat_Test {

    /* --------------------------------------------------------------------- */
    private static String toJson(Object obj, WriteOptions options) {
        try {
            // Preferred: two‑argument overload (Object, WriteOptions)
            java.lang.reflect.Method m = JsonWriter.class.getMethod("objectToJson", Object.class, WriteOptions.class);
            return (String) m.invoke(null, obj, options);
        } catch (NoSuchMethodException e) {
            // Fallback: single‑argument overload (Object)
            try {
                java.lang.reflect.Method m = JsonWriter.class.getMethod("objectToJson", Object.class);
                return (String) m.invoke(null, obj);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to invoke JsonWriter.objectToJson", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke JsonWriter.objectToJson", e);
        }
    }

    @Test
    void longDateFormatRegistersDateWriterAndReturnsSameBuilder() {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        WriteOptionsBuilder returned = builder.longDateFormat();
        // THEN
        // 1. The builder should be returned to enable chaining.
        assertSame(builder, returned, "longDateFormat() must return the same builder instance");
        // 2. The built WriteOptions must contain a writer that outputs the date as a long.
        WriteOptions options = builder.build();
        // Use a deterministic date value.
        Date testDate = new Date(123_456_789L);
        String json = toJson(testDate, options);
        // The JSON representation should be the numeric timestamp (no quotes).
        assertEquals(Long.toString(testDate.getTime()), json, "Date should be serialised as its long timestamp when longDateFormat() is enabled");
    }

    /**
     * Retrieves the (presumed) private field that stores the custom writer map.
     * The actual field name in the real implementation is {@code customWrittenClasses},
     * but we fall back to any {@code Map<Class<?>, JsonWriter.JsonClassWriter>}
     * field if the name differs.
     */
//     @SuppressWarnings("unchecked")
//     private Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWriterMap(WriteOptionsBuilder builder) throws Exception {
//         for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
//             if (Map.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 Object value = f.get(builder);
//                 if (value instanceof Map) {
//                     return (Map<Class<?>, JsonWriter.JsonClassWriter<?>>) value;
//                 }
//             }
//         }
//         fail("Unable to locate custom writer map via reflection");
//         // unreachable
//         return null;
//     }

    @Test
    void longDateFormatIsIdempotent() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Call twice
        builder.longDateFormat();
        builder.longDateFormat();
        WriteOptions options = builder.build();
        Date date = new Date(987_654_321L);
        String json = toJson(date, options);
        assertEquals(Long.toString(date.getTime()), json, "Repeated calls must still produce a long timestamp");
    }

//     @Test
//     void longDateFormatOverwritesPreviouslyRegisteredDateWriter() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Register a dummy writer for Date that outputs a constant string.
//         builder.addCustomWrittenClass(Date.class, new JsonWriter.JsonClassWriter<Date>() {
// 
//             @Override
//             public void write(Date obj, JsonWriter writer, WriteOptions options) {
//                 // JsonWriter does not expose a public writeString method; use the generic
//                 // writeStringValue which writes a quoted JSON string.
//                 writer.writeStringValue("dummy");
//             }
//         });
//         // Verify dummy writer works before longDateFormat()
//         WriteOptions before = builder.build();
//         Date date = new Date(1L);
//         assertEquals("\"dummy\"", toJson(date, before), "Custom dummy writer should be active before longDateFormat()");
//         // Now enable longDateFormat – it must replace the dummy writer.
//         builder.longDateFormat();
//         WriteOptions after = builder.build();
//         String json = toJson(date, after);
//         assertEquals(Long.toString(date.getTime()), json, "longDateFormat() must replace any existing Date writer with the long writer");
//     }

    @Test
    void longDateFormatTakesPrecedenceOverIsoDateFormat() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // First request ISO format, then long format.
        builder.isoDateFormat();
        builder.longDateFormat();
        WriteOptions options = builder.build();
        // 2020‑09‑13T12:26:40Z
        Date date = new Date(1_600_000_000_000L);
        String json = toJson(date, options);
        assertEquals(Long.toString(date.getTime()), json, "When both isoDateFormat() and longDateFormat() are called, the long writer must win");
    }

//     @Test
//     void otherCustomWritersRemainUnchanged() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Register a custom writer for BigDecimal that outputs a fixed string.
//         builder.addCustomWrittenClass(BigDecimal.class, new JsonWriter.JsonClassWriter<BigDecimal>() {
// 
//             @Override
//             public void write(BigDecimal obj, JsonWriter writer, WriteOptions options) {
//                 writer.writeStringValue("big-decimal");
//             }
//         });
//         // Enable long date format.
//         builder.longDateFormat();
//         WriteOptions options = builder.build();
//         // Verify Date is written as long.
//         Date date = new Date(42L);
//         String dateJson = toJson(date, options);
//         assertEquals("42", dateJson, "Date must be written as long");
//         // Verify BigDecimal writer is untouched.
//         BigDecimal bd = new BigDecimal("123.45");
//         String bdJson = toJson(bd, options);
//         assertEquals("\"big-decimal\"", bdJson, "Custom writer for other types must stay intact");
//     }

//     @Test
//     void longDateFormatDoesNotReplaceWriterForDateSubclass() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Custom writer for java.sql.Timestamp (subclass of java.util.Date)
//         builder.addCustomWrittenClass(Timestamp.class, new JsonWriter.JsonClassWriter<Timestamp>() {
// 
//             @Override
//             public void write(Timestamp obj, JsonWriter writer, WriteOptions options) {
//                 writer.writeStringValue("timestamp-writer");
//             }
//         });
//         // Enable long date format (targets java.util.Date only)
//         builder.longDateFormat();
//         WriteOptions options = builder.build();
//         // Date -> long
//         Date date = new Date(555L);
//         assertEquals("555", toJson(date, options), "java.util.Date must be written as long");
//         // Timestamp -> custom writer unchanged
//         Timestamp ts = new Timestamp(777L);
//         assertEquals("\"timestamp-writer\"", toJson(ts, options), "Writer for Timestamp subclass must remain unchanged");
//     }

    @Test
    void longDateFormatThrowsNullPointerExceptionWhenCustomWriterMapIsNull() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Force the internal custom writer map to null via reflection.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull(mapField, "Unable to locate internal custom writer map field");
        mapField.setAccessible(true);
        mapField.set(builder, null);
        // The call should now NPE when trying to put into the null map.
        assertThrows(NullPointerException.class, builder::longDateFormat, "Calling longDateFormat() with a null internal map must throw NPE");
    }

//     @Test
//     void longDateFormatThrowsUnsupportedOperationExceptionWhenMapIsUnmodifiable() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Replace the internal map with an unmodifiable one.
//         Map<Class<?>, JsonWriter.JsonClassWriter<?>> unmod = Collections.unmodifiableMap(new HashMap<>());
//         Field mapField = null;
//         for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
//             if (Map.class.isAssignableFrom(f.getType())) {
//                 mapField = f;
//                 break;
//             }
//         }
//         assertNotNull(mapField, "Unable to locate internal custom writer map field");
//         mapField.setAccessible(true);
//         mapField.set(builder, unmod);
//         // Adding a writer should trigger UnsupportedOperationException.
//         assertThrows(UnsupportedOperationException.class, builder::longDateFormat, "Calling longDateFormat() with an unmodifiable map must throw UOE");
//     }

    @Test
    void invokingLongDateFormatOnNullReferenceThrowsNullPointerException() {
        WriteOptionsBuilder builder = null;
        assertThrows(NullPointerException.class, () -> builder.longDateFormat(), "Calling longDateFormat() on a null builder reference must throw NPE");
    }
}