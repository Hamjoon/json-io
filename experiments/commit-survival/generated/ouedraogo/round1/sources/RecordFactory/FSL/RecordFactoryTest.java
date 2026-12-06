package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class RecordFactoryTest {

    /**
     * Simple Java record used for deserialization tests.
     */
    public record Person(String name, String nickname) {}

    /**
     * Minimal concrete Resolver implementation required for the RecordReader tests.
     * Only {@code valueToTarget} is used by RecordReader; all other abstract methods are
     * implemented as no‑ops or simple stubs because they are never invoked in the test
     * scenario.
     */
    private static class SimpleResolver extends Resolver {
        public SimpleResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            // Not needed for this test
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // No‑op for test
        }

        /**
         * This method is the only one exercised by {@link RecordFactory.RecordReader}.
         * It converts a JsonObject that contains the raw JSON value into a target
         * object when the raw value equals the special marker {@code "convertMe"}.
         *
         * @param jsonObject the JsonObject holding the value to be converted
         * @return {@code true} if a conversion was performed, {@code false} otherwise
         */
        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            Object raw = jsonObject.getValue();
            if ("convertMe".equals(raw)) {
                // Simulate a conversion by storing an upper‑cased version as the target.
                jsonObject.setFinishedTarget(((String) raw).toUpperCase(), true);
                return true;
            }
            // No conversion – caller should use the raw value.
            return false;
        }

        @Override
        public boolean isConvertable(Class<?> type) {
            return false;
        }
    }

    @Test
    public void testIsObjectFinal() {
        RecordFactory factory = new RecordFactory();
        assertTrue("RecordFactory should report objects as final", factory.isObjectFinal());
    }

    @Test
    public void testRecordReaderDeserialization_WithAndWithoutResolverConversion() {
        // -------------------------------------------------------
        // 1. Build the JSON representation of a Person record.
        // -------------------------------------------------------
        JsonObject json = new JsonObject();
        // The RecordReader expects the JsonObject to know the target Java type.
        json.setJavaType(Person.class);
        json.put("name", "Alice");        // will be taken as‑is (no conversion)
        json.put("nickname", "convertMe"); // will be converted by SimpleResolver

        // -------------------------------------------------------
        // 2. Create the RecordReader and a resolver that performs a
        //    conversion for the value "convertMe".
        // -------------------------------------------------------
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Resolver resolver = new SimpleResolver();

        // -------------------------------------------------------
        // 3. Invoke the reader.
        // -------------------------------------------------------
        Object result = reader.read(json, resolver);

        // -------------------------------------------------------
        // 4. Verify the result is a Person record with expected values.
        // -------------------------------------------------------
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        // The 'name' field should be the raw JSON value.
        assertEquals("Alice", person.name());
        // The 'nickname' field should have been converted to upper case by the resolver.
        assertEquals("CONVERTME", person.nickname());
    }

    @Test
    public void testRecordReaderDeserialization_AllRawValues() {
        // -------------------------------------------------------
        // 1. Build a JsonObject for a Person record where no conversion
        //    is required.
        // -------------------------------------------------------
        JsonObject json = new JsonObject();
        json.setJavaType(Person.class);
        json.put("name", "Bob");
        json.put("nickname", "Bobby");

        // -------------------------------------------------------
        // 2. Use a resolver that never performs a conversion.
        // -------------------------------------------------------
        Resolver resolver = new SimpleResolver() {
            @Override
            public boolean valueToTarget(JsonObject jsonObject) {
                // Force “no conversion” for all fields.
                return false;
            }
        };

        // -------------------------------------------------------
        // 3. Deserialize.
        // -------------------------------------------------------
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        Object result = reader.read(json, resolver);

        // -------------------------------------------------------
        // 4. Validate.
        // -------------------------------------------------------
        assertNotNull(result);
        assertTrue(result instanceof Person);
        Person person = (Person) result;
        assertEquals("Bob", person.name());
        assertEquals("Bobby", person.nickname());
    }
}
