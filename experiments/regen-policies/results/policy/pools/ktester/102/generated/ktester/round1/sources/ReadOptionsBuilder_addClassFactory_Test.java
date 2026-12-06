package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.EnumSet;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addClassFactory_Test {

    private ReadOptionsBuilder builder;

    @Mock
    private JsonReader.ClassFactory customFactory;

    @Mock
    private JsonReader.ClassFactory // mock for int.class
    primitiveFactory;

    @Mock
    private JsonReader.ClassFactory // mock for RuntimeException
    customThrowableFactory;

    @Mock
    private JsonReader.ClassFactory // first factory for overwrite test
    factory1;

    @Mock
    private JsonReader.ClassFactory // second factory for overwrite test
    factory2;

    /**
     * Simple class used as a map key in several tests.
     */
    private static final class Dummy {
    }

    /**
     * Another simple class for chaining tests.
     */
    private static final class ClassA {
    }

    /**
     * Yet another simple class for chaining tests.
     */
    private static final class ClassB {
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for every test
        builder = new ReadOptionsBuilder();
    }

    @Test
    void addClassFactory_returnsSameBuilder_andStoresMapping() {
        ReadOptionsBuilder returned = builder.addClassFactory(Dummy.class, customFactory);
        assertSame(builder, returned, "addClassFactory should return the same builder (fluent API)");
        ReadOptions readOptions = builder.build();
        JsonReader.ClassFactory retrieved = readOptions.getClassFactory(Dummy.class);
        assertSame(customFactory, retrieved, "The factory registered for Dummy.class must be returned by getClassFactory");
    }

    @Test
    void getClassFactory_returnsDefaultForUnregisteredClasses() {
        ReadOptions readOptions = builder.build();
        JsonReader.ClassFactory factory = readOptions.getClassFactory(String.class);
        assertNull(factory, "Unregistered non‑exception / non‑enum classes should return null from getClassFactory");
    }

//     @Test
//     void getClassFactory_returnsBuiltInForThrowableAndEnumWhenNotOverridden() {
//         ReadOptions readOptions = builder.build();
//         JsonReader.ClassFactory throwableFactory = readOptions.getClassFactory(Throwable.class);
//         assertNotNull(throwableFactory, "Throwable.class should resolve to the internal ThrowableFactory when not overridden");
//         JsonReader.ClassFactory enumFactory = readOptions.getClassFactory(SampleEnum.class);
//         assertNotNull(enumFactory, "Enum classes should resolve to the internal EnumFactory when not overridden");
//     }

    /* --------------------------------------------------------------
     *  2. Null class key – underlying ClassValueMap throws NPE
     * -------------------------------------------------------------- */
    @Test
    void addClassFactory_nullClass_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.addClassFactory(null, customFactory), "Putting a null key into the ClassValueMap should result in NPE");
    }

    /* --------------------------------------------------------------
     *  3. Null factory – map accepts null, fallback logic applies
     * -------------------------------------------------------------- */
    @Test
    void addClassFactory_nullFactory_storedAndFallbackWorksForThrowable() {
        // Register a null factory for a Throwable subclass
        builder.addClassFactory(Exception.class, null);
        ReadOptions readOptions = builder.build();
        // Direct lookup returns null because the map entry is null
        assertNull(readOptions.getClassFactory(Exception.class), "Explicit null entry should be returned as null");
        // Fallback: because Exception is assignable to Throwable, the built‑in
        // ThrowableFactory must be used when the map entry is null.
        JsonReader.ClassFactory fallback = readOptions.getClassFactory(Throwable.class);
        assertNotNull(fallback, "Throwable.class must resolve to the built‑in ThrowableFactory when no custom factory is set");
    }

//     @Test
//     void addClassFactory_nullFactory_storedAndFallbackWorksForEnum() {
//         // Register a null factory for an enum type
//         builder.addClassFactory(SampleEnum.class, null);
//         ReadOptions readOptions = builder.build();
//         // Direct lookup yields null
//         assertNull(readOptions.getClassFactory(SampleEnum.class), "Explicit null entry for enum should be returned as null");
//         // Fallback to built‑in EnumClassFactory
//         JsonReader.ClassFactory fallback = readOptions.getClassFactory(SampleEnum.class);
//         assertNotNull(fallback, "Enum type should fall back to the built‑in EnumClassFactory when map entry is null");
//     }

    /* --------------------------------------------------------------
     *  4. Over‑write existing mapping
     * -------------------------------------------------------------- */
    @Test
    void addClassFactory_overwritesExistingMapping() {
        // first registration
        builder.addClassFactory(java.util.ArrayList.class, factory1);
        // second registration – should replace the first
        builder.addClassFactory(java.util.ArrayList.class, factory2);
        ReadOptions readOptions = builder.build();
        JsonReader.ClassFactory retrieved = readOptions.getClassFactory(java.util.ArrayList.class);
        assertSame(factory2, retrieved, "The second factory must overwrite the first one for the same class key");
    }

    /* --------------------------------------------------------------
     *  5. Multiple fluent chaining on the same builder
     * -------------------------------------------------------------- */
    @Test
    void addClassFactory_multipleChaining_returnsSameBuilderAndStoresBoth() {
        // chain two calls
        ReadOptionsBuilder afterFirst = builder.addClassFactory(ClassA.class, factory1);
        ReadOptionsBuilder afterSecond = afterFirst.addClassFactory(ClassB.class, factory2);
        assertSame(builder, afterFirst, "First call must return the original builder");
        assertSame(builder, afterSecond, "Second call must also return the original builder");
        ReadOptions readOptions = builder.build();
        assertSame(factory1, readOptions.getClassFactory(ClassA.class), "Factory for ClassA must be stored correctly");
        assertSame(factory2, readOptions.getClassFactory(ClassB.class), "Factory for ClassB must be stored correctly");
    }

    /* --------------------------------------------------------------
     *  6. Primitive class key handling
     * -------------------------------------------------------------- */
    @Test
    void addClassFactory_primitiveKey_isStoredAndRetrieved() {
        builder.addClassFactory(int.class, primitiveFactory);
        ReadOptions readOptions = builder.build();
        JsonReader.ClassFactory retrieved = readOptions.getClassFactory(int.class);
        assertSame(primitiveFactory, retrieved, "Factory registered for primitive int.class must be retrievable");
    }

    /* --------------------------------------------------------------
     *  7. Custom factory for a Throwable subclass suppresses fallback
     * -------------------------------------------------------------- */
    @Test
    void addClassFactory_nonNullThrowableFactory_overridesBuiltInFallback() {
        builder.addClassFactory(RuntimeException.class, customThrowableFactory);
        ReadOptions readOptions = builder.build();
        JsonReader.ClassFactory retrieved = readOptions.getClassFactory(RuntimeException.class);
        assertSame(customThrowableFactory, retrieved, "Explicit non‑null factory for RuntimeException must override the built‑in ThrowableFactory");
    }

    /* --------------------------------------------------------------
     *  8. getClassFactory returns null for unregistered non‑exception/enum classes
     * -------------------------------------------------------------- */
    @Test
    void getClassFactory_unregisteredClass_returnsNull() {
        ReadOptions readOptions = builder.build();
        assertNull(readOptions.getClassFactory(String.class), "Unregistered class (that is neither Throwable nor Enum) should return null");
    }
}