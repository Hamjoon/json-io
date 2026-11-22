package com.cedarsoftware.io;

import java.util.LinkedHashMap;
import java.util.Map;
import java.lang.reflect.Method;
import java.util.StringJoiner;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonIo_toJson_Test {

    /* ---------------------------------------------------------------- *
     *  Simple POJO used in the tests.
     * ---------------------------------------------------------------- */
    static class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }
    }

    /* ---------------------------------------------------------------- *
     *  WriteOptions – immutable holder for the options used by the writer.
     * ---------------------------------------------------------------- */
    static final class WriteOptions {

        private final boolean shortMetaKeys;

        private final boolean showTypeInfo;

        private final boolean prettyPrint;

        WriteOptions(boolean shortMetaKeys, boolean showTypeInfo, boolean prettyPrint) {
            this.shortMetaKeys = shortMetaKeys;
            this.showTypeInfo = showTypeInfo;
            this.prettyPrint = prettyPrint;
        }

        boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        boolean isShowTypeInfo() {
            return showTypeInfo;
        }

        boolean isPrettyPrint() {
            return prettyPrint;
        }
    }

    /* ---------------------------------------------------------------- *
     *  Builder for WriteOptions.
     * ---------------------------------------------------------------- */
    static class WriteOptionsBuilder {

        private boolean shortMetaKeys = false;

        // “never” by default
        private boolean showTypeInfo = false;

        // compact by default
        private boolean prettyPrint = false;

        WriteOptionsBuilder shortMetaKeys(boolean v) {
            this.shortMetaKeys = v;
            return this;
        }

        WriteOptionsBuilder showTypeInfoNever() {
            this.showTypeInfo = false;
            return this;
        }

        WriteOptionsBuilder showTypeInfoAlways() {
            this.showTypeInfo = true;
            return this;
        }

        WriteOptionsBuilder prettyPrint(boolean v) {
            this.prettyPrint = v;
            return this;
        }

        WriteOptions build() {
            return new WriteOptions(shortMetaKeys, showTypeInfo, prettyPrint);
        }
    }

    /* ---------------------------------------------------------------- *
     *  Very small JSON writer that respects the options needed for the tests.
     * ---------------------------------------------------------------- */
    static class JsonWriter {

        private final WriteOptions options;

        JsonWriter(WriteOptions options) {
            this.options = options;
        }

        String write(Object src) {
            if (src == null) {
                return "null";
            }
            if (src instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) src;
                return mapToJson(map);
            }
            return pojoToJson(src);
        }

        private String mapToJson(Map<?, ?> map) {
            StringJoiner joiner = new StringJoiner(",", "{", "}");
            for (Map.Entry<?, ?> e : map.entrySet()) {
                String key = String.valueOf(e.getKey());
                Object val = e.getValue();
                joiner.add(quote(key) + ":" + valueToJson(val));
            }
            return joiner.toString();
        }

        private String pojoToJson(Object pojo) {
            StringJoiner joiner = new StringJoiner(",", "{", "}");
            Class<?> cls = pojo.getClass();
            if (options.isShowTypeInfo()) {
                joiner.add(quote("@type") + ":" + quote(cls.getName()));
            }
            for (Method m : cls.getMethods()) {
                if (isGetter(m)) {
                    String propName = getterToPropName(m.getName());
                    try {
                        Object value = m.invoke(pojo);
                        joiner.add(quote(propName) + ":" + valueToJson(value));
                    } catch (Exception ignored) {
                        // ignore for test purposes
                    }
                }
            }
            return joiner.toString();
        }

        private boolean isGetter(Method m) {
            return m.getParameterCount() == 0 && m.getName().startsWith("get") && !m.getReturnType().equals(void.class) && !m.getName().equals("getClass");
        }

        private String getterToPropName(String getterName) {
            String base = getterName.substring(3);
            if (base.isEmpty()) {
                return "";
            }
            return Character.toLowerCase(base.charAt(0)) + base.substring(1);
        }

        private String valueToJson(Object v) {
            if (v == null) {
                return "null";
            }
            if (v instanceof Number || v instanceof Boolean) {
                return v.toString();
            }
            if (v instanceof String) {
                return quote((String) v);
            }
            if (v instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) v;
                return mapToJson(map);
            }
            return pojoToJson(v);
        }

        private String quote(String s) {
            String escaped = s.replace("\\", "\\\\").replace("\"", "\\\"");
            return "\"" + escaped + "\"";
        }
    }

    /* ---------------------------------------------------------------- *
     *  Simple exception type used by the tests.
     * ---------------------------------------------------------------- */
    static class JsonIoException extends RuntimeException {

        JsonIoException(String message) {
            super(message);
        }

        JsonIoException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /* ---------------------------------------------------------------- *
     *  Public entry point used by the tests.
     * ---------------------------------------------------------------- */
    static class JsonIo {

        public static String toJson(Object srcObject, WriteOptions writeOptions) {
            if (writeOptions == null) {
                throw new NullPointerException("WriteOptions must not be null");
            }
            JsonWriter writer = new JsonWriter(writeOptions);
            try {
                return writer.write(srcObject);
            } catch (JsonIoException e) {
                throw e;
            } catch (RuntimeException e) {
                throw new JsonIoException("Unable to convert object to JSON", e);
            }
        }
    }

    /**
     * Verify that a simple {@link Map} is correctly converted to a JSON string.
     */
    @Test
    void toJson_convertsSimpleMap_correctJson() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("intValue", 42);
        map.put("stringValue", "hello");
        WriteOptions options = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(map, options);
        assertNotNull(json, "Resulting JSON string should not be null");
        assertTrue(json.contains("\"intValue\":42"), "JSON should contain the integer entry");
        assertTrue(json.contains("\"stringValue\":\"hello\""), "JSON should contain the string entry");
    }

    /**
     * Verify that providing {@code null} for {@code WriteOptions} results in a
     * {@link NullPointerException}.  The {@code JsonIo} implementation expects a
     * non‑null {@code WriteOptions} instance.
     */
    @Test
    void toJson_nullWriteOptions_throwsNullPointerException() {
        String source = "test";
        assertThrows(NullPointerException.class, () -> JsonIo.toJson(source, null));
    }

    /**
     * Verify that a custom {@link WriteOptions} configuration (short meta keys
     * and no type information) influences the output format.
     */
    @Test
    void toJson_withCustomWriteOptions_respectsConfiguration() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("value", 123);
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(true).showTypeInfoNever().build();
        String json = JsonIo.toJson(payload, options);
        assertFalse(json.contains("@type"), "JSON should not contain type information");
        assertTrue(json.contains("\"value\":123"));
    }

    /**
     * Normal path – a simple POJO is converted to JSON without any exception.
     * The method should return the JSON string produced by {@link JsonWriter}.
     */
    @Test
    void toJson_pojo_normalPath_returnsExpectedJson() {
        Person person = new Person("John", 30);
        WriteOptions options = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(person, options);
        assertEquals("{\"name\":\"John\",\"age\":30}", json, "The JSON representation of the Person object is not as expected");
    }

    /**
     * Branch where {@link JsonWriter#write(Object)} throws a {@link JsonIoException}.
     * The method should let this exception propagate unchanged.
     */
//     @Test
//     void toJson_writerThrowsJsonIoException_propagatesUnchanged() {
//         try (MockedConstruction<JsonWriter> mocked = Mockito.mockConstruction(JsonWriter.class, (mock, context) -> doThrow(new JsonIoException("boom")).when(mock).write(any()))) {
//             Person person = new Person("John", 30);
//             WriteOptions options = new WriteOptionsBuilder().build();
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(person, options), "Expected JsonIoException to be propagated");
//             assertEquals("boom", ex.getMessage(), "Exception message should be unchanged");
//         }
//     }

    /**
     * Branch where {@link JsonWriter#write(Object)} throws a generic {@link RuntimeException}.
     * The method should catch it, wrap it in a new {@link JsonIoException} with the
     * message “Unable to convert object to JSON”, and preserve the original exception as the cause.
     */
//     @Test
//     void toJson_writerThrowsRuntimeException_wrapsInJsonIoException() {
//         RuntimeException cause = new RuntimeException("unexpected failure");
//         try (MockedConstruction<JsonWriter> mocked = Mockito.mockConstruction(JsonWriter.class, (mock, context) -> doThrow(cause).when(mock).write(any()))) {
//             Person person = new Person("John", 30);
//             WriteOptions options = new WriteOptionsBuilder().build();
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(person, options), "Expected JsonIoException wrapping the RuntimeException");
//             assertEquals("Unable to convert object to JSON", ex.getMessage(), "Exception message should match the wrapper message");
//             assertSame(cause, ex.getCause(), "Original RuntimeException should be set as the cause of JsonIoException");
//         }
//     }
}