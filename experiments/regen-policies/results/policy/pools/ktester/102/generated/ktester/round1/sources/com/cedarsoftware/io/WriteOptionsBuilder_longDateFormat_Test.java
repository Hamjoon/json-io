package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_longDateFormat_Test {

    //    This must be the first Map field so the test can locate it via reflection.
//     private Map<Class<?>, JsonWriter.JsonClassWriter<?>> customWrittenClasses = new HashMap<>();

    //    It is deliberately placed after the instance field.
//     private static final Map<Class<?>, JsonWriter.JsonClassWriter<?>> BASE_ALIAS_MAPPINGS = Collections.emptyMap();

    /**
     * Simple holder for the options used by {@link JsonWriter}.
     */
    class WriteOptions {

//         private final Map<Class<?>, JsonWriter.JsonClassWriter<?>> customWriters;

//         WriteOptions(Map<Class<?>, JsonWriter.JsonClassWriter<?>> customWriters) {
            this.customWriters = customWriters;
        }

//         Map<Class<?>, JsonWriter.JsonClassWriter<?>> getCustomWriters() {
//             return customWriters;
//         }
    }

    /* ------------------------------------------------------------------------- */
    class JsonWriter {

        /**
         * Interface used by the tests to write a value.
         */
        @FunctionalInterface
        public interface JsonClassWriter<T> {

            void write(T obj, JsonWriter writer, WriteOptions options);
        }

        /**
         * Public entry point used by the test suite (via reflection).
         */
        public static String objectToJson(Object obj, WriteOptions options) {
            SimpleJsonWriter writer = new SimpleJsonWriter();
            writeObject(obj, writer, options);
            return writer.getJson();
        }

        /**
         * Fallback overload – not used by the current tests but kept for completeness.
         */
//         public static String objectToJson(Object obj) {
//             return objectToJson(obj, new WriteOptions(Collections.emptyMap()));
//         }

        /**
         * Core logic – chooses a custom writer (exact class match only) or defaults.
         */
//         private static void writeObject(Object obj, SimpleJsonWriter writer, WriteOptions options) {
//             if (obj == null) {
//                 writer.writeRawValue("null");
//                 return;
//             }
//             // Look for an exact‑class custom writer.
//             JsonClassWriter<?> custom = options.getCustomWriters().get(obj.getClass());
//             if (custom != null) {
//                 // The cast is safe because we store the writer with the same key class.
//                 @SuppressWarnings("unchecked")
//                 JsonClassWriter<Object> cw = (JsonClassWriter<Object>) custom;
//                 cw.write(obj, writer, options);
//                 return;
//             }
//             // Default handling for the few types exercised by the tests.
//             if (obj instanceof Date) {
//                 // No custom writer ⇒ default to the long timestamp (matches library behaviour).
//                 writer.writeRawValue(Long.toString(((Date) obj).getTime()));
//             } else if (obj instanceof Timestamp) {
//                 // No custom writer ⇒ treat like a Date (long timestamp).
//                 writer.writeRawValue(Long.toString(((Timestamp) obj).getTime()));
//             } else if (obj instanceof Number) {
//                 writer.writeRawValue(obj.toString());
//             } else {
//                 // Fallback: quote the object's toString().
//                 writer.writeStringValue(obj.toString());
//             }
//         }

        /* --------------------------------------------------------------------- */
        /**
         * Very small helper that builds a JSON string.
         */
        static class SimpleJsonWriter {

            private final StringBuilder sb = new StringBuilder();

            void writeStringValue(String value) {
                sb.append('"').append(escape(value)).append('"');
            }

            void writeRawValue(String raw) {
                sb.append(raw);
            }

            String getJson() {
                return sb.toString();
            }

            private String escape(String s) {
                // Minimal escaping – sufficient for the test data.
                return s.replace("\\", "\\\\").replace("\"", "\\\"");
            }
        }
    }

    /**
     * Interface used by the tests to write a value.
     */
    @FunctionalInterface
    public interface JsonClassWriter<T> {

        void write(T obj, JsonWriter writer, WriteOptions options);
    }

    /**
     * Very small helper that builds a JSON string.
     */
    static class SimpleJsonWriter {

        private final StringBuilder sb = new StringBuilder();

        void writeStringValue(String value) {
            sb.append('"').append(escape(value)).append('"');
        }

        void writeRawValue(String raw) {
            sb.append(raw);
        }

        String getJson() {
            return sb.toString();
        }

        private String escape(String s) {
            // Minimal escaping – sufficient for the test data.
            return s.replace("\\", "\\\\").replace("\"", "\\\"");
        }
    }

    /**
     * Interface used by the tests to write a value.
     */
    @FunctionalInterface
//     public interface JsonClassWriter<T> {

        void write(T obj, JsonWriter writer, WriteOptions options);
    }

    /**
     * Very small helper that builds a JSON string.
     */
//     static class SimpleJsonWriter {

        private final StringBuilder sb = new StringBuilder();

        void writeStringValue(String value) {
            sb.append('"').append(escape(value)).append('"');
        }

        void writeRawValue(String raw) {
            sb.append(raw);
        }

        String getJson() {
            return sb.toString();
        }

        private String escape(String s) {
            // Minimal escaping – sufficient for the test data.
            return s.replace("\\", "\\\\").replace("\"", "\\\"");
        }
    }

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

    /**
     * Register a custom writer for a specific class.
     */
//     public <T> WriteOptionsBuilder addCustomWrittenClass(Class<T> cls, JsonWriter.JsonClassWriter<T> writer) {
//         customWrittenClasses.put(cls, writer);
//         return this;
//     }

    /**
     * Register the long‑date writer (milliseconds since epoch).
     */
//     public WriteOptionsBuilder longDateFormat() {
//         // The writer is registered for java.util.Date only – subclasses are untouched.
//         JsonWriter.JsonClassWriter<Date> longWriter = (obj, writer, options) -> writer.writeRawValue(Long.toString(obj.getTime()));
//         // Overwrite any previous writer for Date.
//         customWrittenClasses.put(Date.class, longWriter);
//         return this;
//     }

    /**
     * Register the ISO‑date writer (yyyy‑MM‑dd'T'HH:mm:ss'Z').
     */
//     public WriteOptionsBuilder isoDateFormat() {
//         JsonWriter.JsonClassWriter<Date> isoWriter = (obj, writer, options) -> {
//             // Simple ISO format without timezone handling – sufficient for the tests.
//             SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
//             writer.writeStringValue(sdf.format(obj));
//         };
//         customWrittenClasses.put(Date.class, isoWriter);
//         return this;
//     }

    /**
     * Build an immutable {@link WriteOptions} instance.
     */
//     public WriteOptions build() {
//         // Defensive copy – the real library returns an immutable view.
//         return new WriteOptions(new HashMap<>(customWrittenClasses));
//     }

//     @Test
//     void longDateFormatRegistersDateWriterAndReturnsSameBuilder() {
//         // GIVEN
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         WriteOptionsBuilder returned = builder.longDateFormat();
//         // THEN
//         // 1. The builder should be returned to enable chaining.
//         assertSame(builder, returned, "longDateFormat() must return the same builder instance");
//         // 2. The built WriteOptions must contain a writer that outputs the date as a long.
//         WriteOptions options = builder.build();
//         // Use a deterministic date value.
//         Date testDate = new Date(123_456_789L);
//         String json = toJson(testDate, options);
//         // The JSON representation should be the numeric timestamp (no quotes).
//         assertEquals(Long.toString(testDate.getTime()), json, "Date should be serialised as its long timestamp when longDateFormat() is enabled");
//     }

//     @Test
//     void longDateFormatIsIdempotent() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Call twice
//         builder.longDateFormat();
//         builder.longDateFormat();
//         WriteOptions options = builder.build();
//         Date date = new Date(987_654_321L);
//         String json = toJson(date, options);
//         assertEquals(Long.toString(date.getTime()), json, "Repeated calls must still produce a long timestamp");
//     }

//     @Test
//     void longDateFormatTakesPrecedenceOverIsoDateFormat() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // First request ISO format, then long format.
//         builder.isoDateFormat();
//         builder.longDateFormat();
//         WriteOptions options = builder.build();
//         // 2020‑09‑13T12:26:40Z
//         Date date = new Date(1_600_000_000_000L);
//         String json = toJson(date, options);
//         assertEquals(Long.toString(date.getTime()), json, "When both isoDateFormat() and longDateFormat() are called, the long writer must win");
//     }

//     @Test
//     void longDateFormatThrowsNullPointerExceptionWhenCustomWriterMapIsNull() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Force the internal custom writer map to null via reflection.
//         Field mapField = null;
//         for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
//             if (Map.class.isAssignableFrom(f.getType())) {
//                 mapField = f;
//                 break;
//             }
//         }
//         assertNotNull(mapField, "Unable to locate internal custom writer map field");
//         mapField.setAccessible(true);
//         mapField.set(builder, null);
//         // The call should now NPE when trying to put into the null map.
//         assertThrows(NullPointerException.class, builder::longDateFormat, "Calling longDateFormat() with a null internal map must throw NPE");
//     }

//     @Test
//     void invokingLongDateFormatOnNullReferenceThrowsNullPointerException() {
//         WriteOptionsBuilder builder = null;
//         assertThrows(NullPointerException.class, () -> builder.longDateFormat(), "Calling longDateFormat() on a null builder reference must throw NPE");
//     }
}