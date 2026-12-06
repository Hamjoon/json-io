package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addClassFactory_Test {

    /**
     * Sample class used as a key for the factory map.
     */
    private static final class SampleClass {
    }

    /**
     * Simple {@link ClassFactory} implementation used in the tests.
     */
    private static class TestFactory implements ClassFactory {

        private final String name;

        TestFactory(String name) {
            this.name = name;
        }

        /**
         * Returns the name – useful for debugging.
         */
        String getName() {
            return name;
        }

        /**
         * The real {@code JsonReader.ClassFactory} contract is not needed for these tests,
         * so we provide a no‑op implementation.
         */
        public Object create(JsonReader reader, Class<?> clazz) {
            return null;
        }
    }

    @Test
    void addClassFactory_ShouldStoreFactoryAndReturnBuilder() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassFactory mockFactory = mock(ClassFactory.class);
        // Act
        ReadOptionsBuilder returned = builder.addClassFactory(SampleClass.class, mockFactory);
        // Assert – fluent API returns the same builder instance
        assertSame(builder, returned, "addClassFactory should return the same builder for chaining");
        // Build the ReadOptions and verify that the factory is retrievable
        ReadOptions readOptions = builder.build();
        ClassFactory retrievedFactory = readOptions.getClassFactory(SampleClass.class);
        assertSame(mockFactory, retrievedFactory, "The factory stored via addClassFactory must be returned by getClassFactory");
    }

    @Test
    void addClassFactory_WithNullFactory_ShouldStoreNullAndReturnBuilder() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act
        ReadOptionsBuilder returned = builder.addClassFactory(SampleClass.class, null);
        // Assert – fluent API still returns the same builder
        assertSame(builder, returned, "addClassFactory should return the same builder even when factory is null");
        // Build the ReadOptions and verify that a null factory is returned
        ReadOptions readOptions = builder.build();
        ClassFactory retrievedFactory = readOptions.getClassFactory(SampleClass.class);
        assertNull(retrievedFactory, "When a null factory is added, getClassFactory should return null for that class");
    }

    @Test
    void addClassFactory_OverwriteExistingEntry() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        TestFactory first = new TestFactory("first");
        TestFactory second = new TestFactory("second");
        builder.addClassFactory(java.util.HashMap.class, first);
        // overwrite
        builder.addClassFactory(java.util.HashMap.class, second);
        ReadOptions ro = builder.build();
        ClassFactory result = ro.getClassFactory(java.util.HashMap.class);
        assertSame(second, result, "Later call should replace the previous factory");
    }

    @Test
    void addClassFactory_NullFactoryReturnsNull() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addClassFactory(java.time.LocalDate.class, null);
        ReadOptions ro = builder.build();
        ClassFactory result = ro.getClassFactory(java.time.LocalDate.class);
        assertNull(result, "Null factory must be returned for the class");
    }

    @Test
    void addClassFactory_NullClassKeyReturnsNullOnLookup() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        TestFactory factory = new TestFactory("nullKey");
        // The map accepts a null key, but getClassFactory explicitly returns null for a null argument.
        builder.addClassFactory(null, factory);
        ReadOptions ro = builder.build();
        ClassFactory result = ro.getClassFactory(null);
        assertNull(result, "Lookup with null class should return null");
    }

    @Test
    void addClassFactory_CustomFactoryForThrowableSubclassOverridesDefault() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        TestFactory custom = new TestFactory("illegalArgFactory");
        builder.addClassFactory(IllegalArgumentException.class, custom);
        ReadOptions ro = builder.build();
        ClassFactory result = ro.getClassFactory(IllegalArgumentException.class);
        assertSame(custom, result, "Custom factory for a Throwable subclass must override the built‑in ThrowableFactory");
    }

    @Test
    void addClassFactory_NullFactoryForThrowableFallsBackToDefaultThrowableFactory() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addClassFactory(RuntimeException.class, null);
        ReadOptions ro = builder.build();
        ClassFactory result = ro.getClassFactory(RuntimeException.class);
        assertNotNull(result, "When a null factory is stored for a Throwable subclass, getClassFactory should fall back to the default ThrowableFactory");
    }

    @Test
    void addClassFactory_CustomFactoryForEnumOverridesDefaultEnumFactory() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        TestFactory custom = new TestFactory("enumFactory");
        builder.addClassFactory(Thread.State.class, custom);
        ReadOptions ro = builder.build();
        ClassFactory result = ro.getClassFactory(Thread.State.class);
        assertSame(custom, result, "Custom factory for an enum must be returned, not the default EnumClassFactory");
    }

    @Test
    void addClassFactory_NullFactoryForEnumFallsBackToDefaultEnumFactory() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addClassFactory(Thread.State.class, null);
        ReadOptions ro = builder.build();
        ClassFactory result = ro.getClassFactory(Thread.State.class);
        assertNotNull(result, "When a null factory is stored for an enum, getClassFactory should fall back to the default EnumClassFactory");
    }

    @Test
    void addClassFactory_InterfaceTypeIsAccepted() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        TestFactory listFactory = new TestFactory("listFactory");
        builder.addClassFactory(java.util.List.class, listFactory);
        ReadOptions ro = builder.build();
        ClassFactory result = ro.getClassFactory(java.util.List.class);
        assertSame(listFactory, result, "Factory for an interface type must be stored and returned correctly");
    }

    @Test
    void addClassFactory_ChainedCallsStoreMultipleFactories() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        TestFactory setFactory = new TestFactory("setFactory");
        TestFactory queueFactory = new TestFactory("queueFactory");
        // chaining
        builder.addClassFactory(java.util.Set.class, setFactory).addClassFactory(java.util.Queue.class, queueFactory);
        ReadOptions ro = builder.build();
        assertSame(setFactory, ro.getClassFactory(java.util.Set.class), "Set factory must be stored");
        assertSame(queueFactory, ro.getClassFactory(java.util.Queue.class), "Queue factory must be stored");
    }

    @Test
    void addClassFactory_ReplaceNullWithNonNullFactory() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        TestFactory dequeFactory = new TestFactory("dequeFactory");
        // first null entry, then overwrite with a real factory
        builder.addClassFactory(java.util.Deque.class, null).addClassFactory(java.util.Deque.class, dequeFactory);
        ReadOptions ro = builder.build();
        ClassFactory result = ro.getClassFactory(java.util.Deque.class);
        assertSame(dequeFactory, result, "Later non‑null factory must overwrite the earlier null entry");
    }
}
