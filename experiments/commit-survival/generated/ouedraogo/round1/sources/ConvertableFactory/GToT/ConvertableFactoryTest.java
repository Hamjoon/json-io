package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConvertableFactoryTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations of library classes that are required for the
     *  tests but are not part of the public API supplied in the prompt.
     *  --------------------------------------------------------------------- */
    /** Simple ReadOptions stub – no behaviour needed for the tests. */
    public static class StubReadOptions extends ReadOptions {
        public StubReadOptions() { super(); }
    }

    /** Simple ReferenceTracker stub – only the get method used by the factory. */
    public static class StubReferenceTracker extends ReferenceTracker {
        public StubReferenceTracker() { super(); }
    }

    /** Very small Converter implementation that mimics the real library’s
     *  convert(Object source, Class<?> target) contract.  It simply returns
     *  the source (or its String representation) when the target type is
     *  assignable from the source’s class; otherwise it returns a new
     *  instance of the target type created via a String constructor if
     *  possible. */
    public static class StubConverter extends Converter {
        @Override
        public Object convert(Object source, Class<?> target) {
            if (source == null) {
                return null;
            }
            // direct assignable – just return the source
            if (target.isInstance(source)) {
                return source;
            }
            // simple String‑to‑target conversion (e.g., Integer(String))
            try {
                return target.getConstructor(String.class).newInstance(source.toString());
            } catch (Exception e) {
                // fallback – return the source unchanged
                return source;
            }
        }
    }

    /** Concrete Resolver needed to satisfy the abstract class.  All abstract
     *  methods are given no‑op implementations because the ConvertableFactory
     *  never calls them directly. */
    public static class StubResolver extends Resolver {
        private final StubConverter converter = new StubConverter();

        public StubResolver() {
            super(new StubReadOptions(), new StubReferenceTracker(), new StubConverter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }

        @Override
        protected void traverseMap(JsonObject jsonObj) { /* no‑op */ }
    }

    /** -----------------------------------------------------------------------
     *  1.  Test constructor and getType()
     *  --------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetType() {
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);
        assertEquals("The stored type should be the class passed to the constructor",
                String.class, factory.getType());
    }

    /** -----------------------------------------------------------------------
     *  2.  isObjectFinal() – always true according to the implementation.
     *  --------------------------------------------------------------------- */
    @Test
    public void testIsObjectFinal() {
        ConvertableFactory<Integer> factory = new ConvertableFactory<>(Integer.class);
        assertTrue("Factory should report objects are final", factory.isObjectFinal());
    }

    /** -----------------------------------------------------------------------
     *  3.  newInstance() when the JsonObject *has* a direct value.
     *      – The resolver’s converter must be invoked.
     *      – The returned object must be the value set as the “finished target”.
     *  --------------------------------------------------------------------- */
    @Test
    public void testNewInstance_WithValue() {
        // Arrange
        ConvertableFactory<Integer> factory = new ConvertableFactory<>(Integer.class);
        JsonObject json = new JsonObject();
        json.setValue("42");                 // a raw JSON value (String)
        StubResolver resolver = new StubResolver();

        // Act
        Integer result = factory.newInstance(Object.class, json, resolver);

        // Assert
        // The stub converter creates an Integer from the String "42"
        assertEquals("Converter should turn the string into an Integer",
                Integer.valueOf(42), result);
        // The JsonObject should now hold the finished target
        assertSame("JsonObject#setFinishedTarget should store the same instance",
                result, json.getValue());
    }

    /** -----------------------------------------------------------------------
     *  4.  newInstance() when the JsonObject does NOT have a direct value.
     *      – The method must resolve references (no‑op in this test) and then
     *        convert the whole JsonObject to the target type.
     *  --------------------------------------------------------------------- */
    @Test
    public void testNewInstance_WithoutValue() {
        // Arrange
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);
        JsonObject json = new JsonObject();          // empty JsonObject → hasValue() == false
        json.put("key", "value");                    // add a map entry so the object is not empty
        StubResolver resolver = new StubResolver();

        // Act
        String result = factory.newInstance(Object.class, json, resolver);

        // Assert
        // Our StubConverter will return the JsonObject itself because String
        // does not have a constructor that accepts a JsonObject.
        // The factory then stores that object as the finished target.
        assertSame("When conversion cannot produce a String, the original object should be returned",
                json, result);
        assertSame("The finished target stored inside JsonObject must be the same object",
                json, json.getValue());
    }

    /** -----------------------------------------------------------------------
     *  5.  Edge case – JsonObject with a null value (hasValue() == true but value null).
     *      – The converter receives a null source and should simply return null.
     *      – The factory must propagate the null result.
     *  --------------------------------------------------------------------- */
    @Test
    public void testNewInstance_WithNullValue() {
        // Arrange
        ConvertableFactory<Object> factory = new ConvertableFactory<>(Object.class);
        JsonObject json = new JsonObject();
        json.setValue(null);                         // explicit null value
        StubResolver resolver = new StubResolver();

        // Act
        Object result = factory.newInstance(Object.class, json, resolver);

        // Assert
        assertNull("Conversion of a null JSON value should result in null", result);
        assertNull("Finished target stored inside JsonObject should also be null",
                json.getValue());
    }

    /** -----------------------------------------------------------------------
     *  6.  Verify that resolveReferences() walks the entry set without throwing.
     *      – We place a child JsonObject that pretends to be a reference.
     *      – Because the real JsonObject implementation contains an
     *        isReference() method (not exposed in the public API here), we
     *        simulate the behaviour by subclassing JsonObject inside the test.
     *  --------------------------------------------------------------------- */
    @Test
    public void testResolveReferences_ReplacesReference() {
        // Arrange
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);

        // A JsonObject that pretends to be a reference – we override isReference()
        class RefJsonObject extends JsonObject {
            private final Object referenced;

            RefJsonObject(Object referenced) {
                this.referenced = referenced;
            }

            @Override
            public boolean isReference() {
                return true;
            }

            @Override
            public Object getReference() {
                return referenced;
            }
        }

        // The actual object that the reference should resolve to
        String realTarget = "realTarget";

        JsonObject root = new JsonObject();
        RefJsonObject childRef = new RefJsonObject(realTarget);
        root.put("child", childRef);

        StubResolver resolver = new StubResolver();

        // Act – invoke newInstance which internally calls resolveReferences
        String result = factory.newInstance(Object.class, root, resolver);

        // Assert – after resolution the map entry should contain the real target
        assertEquals("Conversion should ultimately return the resolved target",
                realTarget, result);
        assertEquals("Map entry should have been replaced by the resolved object",
                realTarget, root.get("child"));
    }
}
