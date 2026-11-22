package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;

/**
 * Unit tests for {@link RecordFactory} and its nested {@link RecordFactory.RecordReader}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods and constructors.</li>
 *   <li>Normal behaviour – successful record instantiation.</li>
 *   <li>Edge‑cases such as missing JSON fields and illegal constructor arguments.</li>
 *   <li>Verification that {@code isObjectFinal()} always returns {@code true}.</li>
 * </ul>
 *
 * The tests use a simple Java record {@code Person(String name, int age)} that is
 * available at runtime (Java 16+).  A minimal concrete {@link Resolver}
 * implementation – {@code DummyResolver} – is provided so that the library code can
 * be exercised without needing the full Cedar‑Software plumbing.
 */
public class RecordFactoryTest {

    /* --------------------------------------------------------------
     *  Helper types
     * -------------------------------------------------------------- */

    /** Simple record used for all tests – requires Java 16+. */
    public record Person(String name, int age) {}

    /**
     * Minimal concrete Resolver.  All abstract methods are given no‑op
     * implementations because the RecordFactory logic only calls
     * {@link Resolver#valueToTarget(JsonObject)}.
     */
    private static class DummyResolver extends Resolver {
        public DummyResolver() {
            super(null, null, null);   // the super‑constructor accepts nulls
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return null; }

        /**
         * For the purposes of these tests we never want the resolver to
         * replace the JSON value with a pre‑resolved target, therefore we
         * always return {@code false}.
         */
        @Override public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    /* --------------------------------------------------------------
     *  1.  Public API extraction (for documentation only)
     * -------------------------------------------------------------- */

    // RecordFactory
    //   public RecordFactory()
    //   public Object newInstance(Class<?> c, JsonObject jsonObj, Resolver resolver)
    //   public boolean isObjectFinal()
    //   public static class RecordReader implements JsonReader.JsonClassReader
    //       public Object read(Object o, Resolver resolver)

    /* --------------------------------------------------------------
     *  2.  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testNewInstanceCreatesRecord() throws Exception {
        // Arrange
        RecordFactory factory = new RecordFactory();
        JsonObject json = new JsonObject();
        json.put("name", "John Doe");
        json.put("age", 42);
        Resolver resolver = new DummyResolver();

        // Act
        Object result = factory.newInstance(Person.class, json, resolver);

        // Assert
        assertTrue(result instanceof Person);
        Person p = (Person) result;
        assertEquals("John Doe", p.name());
        assertEquals(42, p.age());
    }

    @Test
    public void testRecordReaderCreatesRecord() throws Exception {
        // Arrange
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);
        // The RecordReader expects the raw type to be set – the library provides a
        // setter; if it does not exist we fall back to reflection.
        try {
            json.getClass().getMethod("setRawType", Class.class).invoke(json, Person.class);
        } catch (NoSuchMethodException ignored) {
            // Fallback: try to set a private field named "rawType"
            Field f = json.getClass().getDeclaredField("rawType");
            f.setAccessible(true);
            f.set(json, Person.class);
        }

        Resolver resolver = new DummyResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        // Act
        Object result = reader.read(json, resolver);

        // Assert
        assertTrue(result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name());
        assertEquals(30, p.age());
    }

    @Test
    public void testIsObjectFinal() {
        RecordFactory factory = new RecordFactory();
        assertTrue(factory.isObjectFinal());
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testNewInstanceMissingFieldThrows() {
        // Arrange – JSON is missing the required "age" field
        RecordFactory factory = new RecordFactory();
        JsonObject json = new JsonObject();
        json.put("name", "Bob");          // age is omitted
        Resolver resolver = new DummyResolver();

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> factory.newInstance(Person.class, json, resolver));
        // The underlying cause should be an IllegalArgumentException caused by
        // trying to pass a null for the primitive int parameter.
        assertThat(ex.getCause(), instanceOf(IllegalArgumentException.class));
    }

    @Test
    public void testRecordReaderMissingFieldThrows() throws Exception {
        // Arrange – JSON lacks the "name" field
        JsonObject json = new JsonObject();
        json.put("age", 55);
        // set raw type as in the successful test
        try {
            json.getClass().getMethod("setRawType", Class.class).invoke(json, Person.class);
        } catch (NoSuchMethodException ignored) {
            Field f = json.getClass().getDeclaredField("rawType");
            f.setAccessible(true);
            f.set(json, Person.class);
        }

        Resolver resolver = new DummyResolver();
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> reader.read(json, resolver));
        assertThat(ex.getCause(), instanceOf(IllegalArgumentException.class));
    }

    /**
     * This test forces the {@code JAVA_16_OR_ABOVE} flag to {@code false}
     * via reflection and verifies that both {@code newInstance} and
     * {@code RecordReader.read} throw the expected {@link RuntimeException}
     * with the documented message.
     *
     * NOTE: Changing a {@code private static final} field is normally
     * discouraged, but it is safe in a test environment because the field
     * is only read after the reflective modification.
     */
    @Test
    public void testJavaVersionGuardThrowsWhenBelow16() throws Exception {
        // Arrange – force the flag to false
        Field flag = RecordFactory.class.getDeclaredField("JAVA_16_OR_ABOVE");
        flag.setAccessible(true);
        // remove final modifier
        java.lang.reflect.Field modifiers = java.lang.reflect.Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(flag, flag.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        flag.set(null, false);

        RecordFactory factory = new RecordFactory();
        JsonObject json = new JsonObject();
        json.put("name", "Test");
        json.put("age", 1);
        Resolver resolver = new DummyResolver();

        // newInstance must throw
        RuntimeException ex1 = assertThrows(RuntimeException.class,
                () -> factory.newInstance(Person.class, json, resolver));
        assertEquals("Record de-serialization only works with java>=16.", ex1.getMessage());

        // RecordReader must also throw
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        RuntimeException ex2 = assertThrows(RuntimeException.class,
                () -> reader.read(json, resolver));
        assertEquals("Record de-serialization only works with java>=16.", ex2.getMessage());

        // Restore the flag for any subsequent tests (good practice)
        flag.set(null, true);
    }
}
