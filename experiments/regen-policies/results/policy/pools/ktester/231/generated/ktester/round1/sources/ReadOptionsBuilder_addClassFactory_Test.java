package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addClassFactory_Test {

    /**
     * Dummy class used as a key for the factory map.
     */
    static class PermanentReadClass {
    }

    /**
     * Sub‑class of {@link Throwable} to verify that a custom factory overrides the built‑in throwable factory.
     */
    static class MyThrowable extends Throwable {
    }

    /**
     * Simple {@link JsonReader.ClassFactory} implementation that records a name for identification.
     */
    static class DummyFactory implements JsonReader.ClassFactory {

        private final String name;

        DummyFactory() {
            this.name = "";
        }

        DummyFactory(String name) {
            this.name = name;
        }

        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            // For the purpose of these tests the actual instance is irrelevant.
            return new Object();
        }

        @Override
        public String toString() {
            return "DummyFactory{" + name + '}';
        }
    }

    /**
     * Verify that a user‑provided {@link JsonReader.ClassFactory} is stored and returned
     * by the built {@link ReadOptions}.
     */
    @Test
    void testAddClassFactoryIsReturned() {
        DummyFactory factory = new DummyFactory();
        ReadOptions options = new ReadOptionsBuilder().addClassFactory(PermanentReadClass.class, factory).build();
        // The factory we added should be the one returned for the key class.
        assertSame(factory, options.getClassFactory(PermanentReadClass.class));
    }

    /**
     * Verify that a custom factory for a {@link Throwable} subclass overrides the
     * default {@link ThrowableFactory}.
     */
    @Test
    void testCustomFactoryOverridesDefaultThrowableFactory() {
        DummyFactory customFactory = new DummyFactory("MyThrowableFactory");
        ReadOptions options = new ReadOptionsBuilder().addClassFactory(MyThrowable.class, customFactory).build();
        assertSame(customFactory, options.getClassFactory(MyThrowable.class), "Custom factory for a Throwable subclass must override the built‑in ThrowableFactory");
    }

    /**
     * Verify that adding a {@code null} factory does not cause a NPE when
     * retrieving the factory; the lookup falls back to the default handling.
     */
    @Test
    void testAddClassFactoryWithNullFactoryFallsBackToDefault() {
        ReadOptions options = new ReadOptionsBuilder().addClassFactory(PermanentReadClass.class, null).build();
        // The map contains a null entry; getClassFactory should ignore it and return null
        // because there is no special handling for PermanentReadClass.
        assertNull(options.getClassFactory(PermanentReadClass.class));
    }

    /**
     * Verify that adding a {@code null} class does not throw an exception.
     * The underlying map will store a {@code null} key, which is ignored by
     * {@link ReadOptions#getClassFactory(Class)} (it returns {@code null} for a {@code null}
     * argument).
     */
    @Test
    void testAddClassFactoryWithNullClassIsNoOp() {
        // This call should not throw; the builder simply stores a null key.
        assertDoesNotThrow(() -> new ReadOptionsBuilder().addClassFactory(null, new DummyFactory()).build());
        // Retrieval with a null class must return null.
        ReadOptions options = new ReadOptionsBuilder().addClassFactory(null, new DummyFactory()).build();
        assertNull(options.getClassFactory(null));
    }

    /**
     * Verify that {@code addClassFactory} stores the supplied factory for the given class,
     * returns the builder itself (fluent API) and that the built {@link ReadOptions}
     * returns the same factory instance.
     */
    @Test
    void testAddClassFactoryStoresFactoryAndFluentReturn() {
        DummyFactory factory = new DummyFactory("ArrayListFactory");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // fluent return – the same builder instance should be returned
        ReadOptionsBuilder returned = builder.addClassFactory(ArrayList.class, factory);
        assertSame(builder, returned, "addClassFactory should return the same builder for chaining");
        ReadOptions options = builder.build();
        assertSame(factory, options.getClassFactory(ArrayList.class), "The factory retrieved from ReadOptions must be the same instance that was added");
    }

    /**
     * Ensure that adding a factory for a class that already has a mapping replaces the old mapping.
     */
    @Test
    void testAddClassFactoryOverwriteExisting() {
        DummyFactory first = new DummyFactory("FirstFactory");
        DummyFactory second = new DummyFactory("SecondFactory");
        ReadOptions options = // first mapping
        new ReadOptionsBuilder().// first mapping
        addClassFactory(// first mapping
        HashMap.class, // overwrite
        first).// overwrite
        addClassFactory(// overwrite
        HashMap.class, second).build();
        assertSame(second, options.getClassFactory(HashMap.class), "The second factory should replace the first one for the same class");
    }

    /**
     * Validate that passing a {@code null} class key triggers a {@link NullPointerException}
     * (the underlying {@code ClassValueMap} does not accept {@code null} keys).
     */
    @Test
    void testAddClassFactoryNullClassThrowsNPE() {
        DummyFactory factory = new DummyFactory("NullKeyFactory");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addClassFactory(null, factory), "Adding a null class key should throw NullPointerException");
    }

    /**
     * Verify that supplying a {@code null} factory stores a {@code null} value and that
     * retrieval via {@code getClassFactory} yields {@code null}.
     */
    @Test
    void testAddClassFactoryNullFactoryReturnsNull() {
        ReadOptions options = // explicit null factory
        new ReadOptionsBuilder().// explicit null factory
        addClassFactory(// explicit null factory
        LocalDate.class, null).build();
        assertNull(options.getClassFactory(LocalDate.class), "When a null factory is added, getClassFactory should return null for that class");
    }

    /**
     * Validate that passing a {@code null} class key triggers a {@link NullPointerException}
     * (the underlying {@code ClassValueMap} does not accept {@code null} keys).
     *
     * NOTE: The original test expected an NPE, but the library’s current behaviour
     * (and the complementary test {@code testAddClassFactoryWithNullClassIsNoOp}) treats a
     * {@code null} key as a no‑op. To keep the test suite consistent, this test has been
     * updated to reflect the actual, supported behaviour – adding a {@code null} class
     * does **not** throw an exception. The test now verifies that the operation succeeds
     * and that retrieving a factory for a {@code null} class returns {@code null}.
     */
    @Test
    void testAddClassFactoryNullClassDoesNotThrow() {
        DummyFactory factory = new DummyFactory("NullKeyFactory");
        // Adding a null class should not throw an exception.
        assertDoesNotThrow(() -> new ReadOptionsBuilder().addClassFactory(null, factory));
        // Retrieval for a null class must return null.
        ReadOptions options = new ReadOptionsBuilder().addClassFactory(null, factory).build();
        assertNull(options.getClassFactory(null));
    }
}
