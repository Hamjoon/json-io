package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import com.cedarsoftware.io.reflect.filters.FieldFilter;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_returnAsJavaObjects_Test {

    @Test
    void returnAsJavaObjects_setsReturnTypeToJavaObjects() {
        // given: a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // when: the method under test is invoked
        builder.returnAsJavaObjects();
        ReadOptions builtOptions = builder.build();
        // then: the built options report Java‑object return mode
        assertTrue(builtOptions.isReturningJavaObjects(), "ReadOptions should indicate it is returning Java objects");
        assertFalse(builtOptions.isReturningJsonObjects(), "ReadOptions should not indicate it is returning JSON objects");
    }

    /* --------------------------------------------------------------
     *  Group: returnAsJavaObjects_DefaultBehavior
     * -------------------------------------------------------------- */
    @Test
    void returnAsJavaObjects_DefaultBehavior() {
        // given: a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // when: the method is invoked
        ReadOptionsBuilder returned = builder.returnAsJavaObjects();
        ReadOptions builtOptions = builder.build();
        // then: the same builder instance is returned (fluent API)
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        // and: the return type is set to JAVA_OBJECTS
        assertTrue(builtOptions.isReturningJavaObjects(), "ReadOptions should indicate it is returning Java objects");
        assertFalse(builtOptions.isReturningJsonObjects(), "ReadOptions should not indicate it is returning JSON objects");
    }

    /* --------------------------------------------------------------
     *  Group: returnAsJavaObjects_AfterSwitchToJsonObjects
     * -------------------------------------------------------------- */
    @Test
    void returnAsJavaObjects_AfterSwitchToJsonObjects() {
        // given: a builder that was previously switched to JSON_OBJECTS mode
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// sets returnType = JSON_OBJECTS
        returnAsNativeJsonObjects();
        // sanity check that the switch worked
        assertTrue(builder.build().isReturningJsonObjects(), "Pre‑condition: builder should be in JSON_OBJECTS mode");
        // when: we call returnAsJavaObjects()
        ReadOptionsBuilder returned = builder.returnAsJavaObjects();
        ReadOptions builtOptions = builder.build();
        // then: fluent chaining is preserved
        assertSame(builder, returned, "Method should return the same builder instance");
        // and: the return type is restored to JAVA_OBJECTS
        assertTrue(builtOptions.isReturningJavaObjects(), "After calling returnAsJavaObjects, return type must be JAVA_OBJECTS");
        assertFalse(builtOptions.isReturningJsonObjects(), "After calling returnAsJavaObjects, JSON_OBJECTS flag must be false");
    }

    /* --------------------------------------------------------------
     *  Group: returnAsJavaObjects_IdempotentCall
     * -------------------------------------------------------------- */
    @Test
    void returnAsJavaObjects_IdempotentCall() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // first call
        ReadOptionsBuilder first = builder.returnAsJavaObjects();
        // second call (idempotent)
        ReadOptionsBuilder second = builder.returnAsJavaObjects();
        // both calls must return the same instance
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
        // internal state must remain JAVA_OBJECTS
        ReadOptions built = builder.build();
        assertTrue(built.isReturningJavaObjects(), "Return type should stay JAVA_OBJECTS after repeated calls");
        assertFalse(built.isReturningJsonObjects(), "JSON_OBJECTS flag must stay false");
    }

    /* --------------------------------------------------------------
     *  Group: returnAsJavaObjects_PreservesCustomOptions
     * -------------------------------------------------------------- */
    @Test
    void returnAsJavaObjects_PreservesCustomOptions() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("myKey", "myValue");
        // invoke the method under test
        builder.returnAsJavaObjects();
        // the custom option must still be present
        ReadOptions built = builder.build();
        assertEquals("myValue", built.getCustomOption("myKey"), "Custom option added before returnAsJavaObjects must be retained");
    }

    /* --------------------------------------------------------------
     *  Group: returnAsJavaObjects_PreservesFieldFilters
     * -------------------------------------------------------------- */
    @Test
    void returnAsJavaObjects_PreservesFieldFilters() throws Exception {
        // a simple dummy filter that never filters anything
        FieldFilter dummyFilter = field -> false;
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addFieldFilter(dummyFilter);
        // invoke the method under test
        builder.returnAsJavaObjects();
        // Use reflection to inspect the private fieldFilters list inside DefaultReadOptions
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field filtersField = defaultOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(defaultOptions);
        assertEquals(1, filters.size(), "Exactly one FieldFilter should be present after calling returnAsJavaObjects");
        assertSame(dummyFilter, filters.get(0), "The stored filter must be the one that was added");
    }

    /* --------------------------------------------------------------
     *  Group: returnAsJavaObjects_PreservesOtherSettings
     * -------------------------------------------------------------- */
    @Test
    void returnAsJavaObjects_PreservesOtherSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().maxDepth(42).allowNanAndInfinity(true);
        // invoke the method under test
        builder.returnAsJavaObjects();
        ReadOptions built = builder.build();
        assertEquals(42, built.getMaxDepth(), "maxDepth should remain unchanged after returnAsJavaObjects");
        assertTrue(built.isAllowNanAndInfinity(), "allowNanAndInfinity should remain true after returnAsJavaObjects");
    }

    /* --------------------------------------------------------------
     *  Group: returnAsJavaObjects_FluentChainingAfterMultipleCalls
     * -------------------------------------------------------------- */
    @Test
    void returnAsJavaObjects_FluentChainingAfterMultipleCalls() {
        // chain several configuration calls before the final returnAsJavaObjects()
        ReadOptionsBuilder builder = new ReadOptionsBuilder().maxDepth(10).integerTypeBigInteger().addNonReferenceableClass(// method exists in the builder API
        String.class);
        // capture the builder returned by the final call
        ReadOptionsBuilder returned = builder.returnAsJavaObjects();
        // fluent API: the same instance must be returned
        assertSame(builder, returned, "Fluent chaining must preserve the original builder instance");
        // verify that previously set options are still effective
        ReadOptions built = builder.build();
        assertEquals(10, built.getMaxDepth(), "maxDepth should be 10");
        assertTrue(built.isIntegerTypeBigInteger(), "Integer type should be BIG_INTEGER");
        assertTrue(built.isNonReferenceableClass(String.class), "String should be registered as a non‑referenceable class");
        assertTrue(built.isReturningJavaObjects(), "Return type must be JAVA_OBJECTS");
        assertFalse(built.isReturningJsonObjects(), "JSON_OBJECTS flag must be false");
    }
}