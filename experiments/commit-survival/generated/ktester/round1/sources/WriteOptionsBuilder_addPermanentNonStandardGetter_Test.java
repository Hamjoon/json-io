package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNonStandardGetter_Test {

    /**
     * Holds a reference to the private static map inside {@link WriteOptionsBuilder}.
     */
    private static Map<Class<?>, Map<String, String>> baseMap;

    /**
     * Simple class used as a key in the map.
     */
    private static class SampleClass {
    }

    private static class SuperClass {
    }

    private static class SubClass extends SuperClass {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test suite.
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) f.get(null);
        baseMap = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseMap.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        baseMap.clear();
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> specialCasesProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(SampleClass.class, "", "emptyFieldMethod"), org.junit.jupiter.params.provider.Arguments.of(SampleClass.class, "emptyMethodName", ""), org.junit.jupiter.params.provider.Arguments.of(SampleClass.class, "$pec!al", "@meth*od"));
    }

    @Test
    void addPermanentNonStandardGetter_AddsMapping() {
        // given
        Class<?> clazz = SampleClass.class;
        String field = "myField";
        String method = "getMyField";
        // when
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, method);
        // then
        assertTrue(baseMap.containsKey(clazz), "Map should contain the target class");
        Map<String, String> inner = baseMap.get(clazz);
        assertNotNull(inner, "Inner map must not be null");
        assertEquals(method, inner.get(field), "Method name should be stored for the field");
    }

    @Test
    void addPermanentNonStandardGetter_OverridesExistingMapping() {
        // given
        Class<?> clazz = SampleClass.class;
        String field = "myField";
        String firstMethod = "getMyField";
        String secondMethod = "fetchMyField";
        // first insertion
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, firstMethod);
        // when – insert again with a different method name
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, secondMethod);
        // then
        Map<String, String> inner = baseMap.get(clazz);
        assertNotNull(inner, "Inner map must exist after second insertion");
        assertEquals(1, inner.size(), "Only one entry should exist for the field");
        assertEquals(secondMethod, inner.get(field), "The later method name should replace the earlier one");
    }

    @Test
    void addPermanentNonStandardGetter_NullClass_ThrowsNPE() {
        // given
        Class<?> clazz = null;
        String field = "anyField";
        String method = "anyMethod";
        // when / then
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, method), "Passing a null class should result in NPE");
    }

    @Test
    void addPermanentNonStandardGetter_NullField_ThrowsNPE() {
        // given
        Class<?> clazz = SampleClass.class;
        String field = null;
        String method = "anyMethod";
        // when / then
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, method), "Passing a null field name should result in NPE");
    }

    @Test
    void addPermanentNonStandardGetter_NullMethod_ThrowsNPE() {
        // given
        Class<?> clazz = SampleClass.class;
        String field = "anyField";
        String method = null;
        // when / then
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, method), "Passing a null method name should result in NPE");
    }

    @Test
    void addAdditionalGetterToExistingClassEntry() {
        // first entry
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClass.class, "myField", "getMyField");
        // second entry for the same class
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClass.class, "anotherField", "getAnotherField");
        Map<String, String> inner = baseMap.get(SampleClass.class);
        assertNotNull(inner, "Inner map must exist");
        assertEquals(2, inner.size(), "Both field‑method pairs should be present");
        assertEquals("getMyField", inner.get("myField"));
        assertEquals("getAnotherField", inner.get("anotherField"));
    }

    @Test
    void addGetterForArrayClass() {
        Class<?> clazz = String[].class;
        String field = "length";
        String method = "getLength";
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, method);
        assertTrue(baseMap.containsKey(clazz), "Map should contain the array class key");
        assertEquals(method, baseMap.get(clazz).get(field));
    }

    @Test
    void addGetterWithEmptyFieldName() {
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClass.class, "", "getEmptyField");
        Map<String, String> inner = baseMap.get(SampleClass.class);
        assertNotNull(inner);
        assertEquals("getEmptyField", inner.get(""));
    }

    @Test
    void addGetterWithEmptyMethodName() {
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClass.class, "emptyMethod", "");
        Map<String, String> inner = baseMap.get(SampleClass.class);
        assertNotNull(inner);
        assertEquals("", inner.get("emptyMethod"));
    }

    @Test
    void addGetterWithSpecialCharactersInFieldAndMethod() {
        String field = "$$field@@";
        String method = "m$ethod_1!";
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClass.class, field, method);
        Map<String, String> inner = baseMap.get(SampleClass.class);
        assertNotNull(inner);
        assertEquals(method, inner.get(field));
    }

    @Test
    void subclassIndependentEntry() {
        // Superclass entry
        WriteOptionsBuilder.addPermanentNonStandardGetter(SuperClass.class, "superField", "getSuperField");
        // Subclass entry
        WriteOptionsBuilder.addPermanentNonStandardGetter(SubClass.class, "subField", "getSubField");
        // Verify both exist independently
        Map<String, String> superMap = baseMap.get(SuperClass.class);
        Map<String, String> subMap = baseMap.get(SubClass.class);
        assertNotNull(superMap);
        assertNotNull(subMap);
        assertEquals("getSuperField", superMap.get("superField"));
        assertEquals("getSubField", subMap.get("subField"));
        assertTrue(superMap != subMap, "Maps for superclass and subclass must be distinct objects");
    }

    @Test
    void idempotentAdditionDoesNotChangeMapSize() {
        // first insertion
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClass.class, "dupField", "getDupField");
        Map<String, String> inner = baseMap.get(SampleClass.class);
        assertNotNull(inner);
        assertEquals(1, inner.size());
        // second insertion with identical key/value
        WriteOptionsBuilder.addPermanentNonStandardGetter(SampleClass.class, "dupField", "getDupField");
        assertEquals(1, inner.size(), "Size should remain 1 after idempotent addition");
        assertEquals("getDupField", inner.get("dupField"));
    }

    @Test
    void multipleClassesIndependentEntries() {
        // Integer entry
        WriteOptionsBuilder.addPermanentNonStandardGetter(Integer.class, "intVal", "getIntVal");
        // Boolean entry
        WriteOptionsBuilder.addPermanentNonStandardGetter(Boolean.class, "boolVal", "isBoolVal");
        Map<String, String> intMap = baseMap.get(Integer.class);
        Map<String, String> boolMap = baseMap.get(Boolean.class);
        assertNotNull(intMap);
        assertNotNull(boolMap);
        assertEquals("getIntVal", intMap.get("intVal"));
        assertEquals("isBoolVal", boolMap.get("boolVal"));
        assertTrue(intMap != boolMap, "Separate classes must have separate inner maps");
    }

    @ParameterizedTest(name = "addPermanentNonStandardGetter({0}, \"{1}\", \"{2}\") stores mapping")
    @MethodSource("specialCasesProvider")
    void addPermanentNonStandardGetter_VariousEdgeCases(Class<?> clazz, String field, String method) {
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, method);
        Map<String, String> inner = baseMap.get(clazz);
        assertNotNull(inner);
        assertEquals(method, inner.get(field), "Stored method should match the supplied value");
    }
}
