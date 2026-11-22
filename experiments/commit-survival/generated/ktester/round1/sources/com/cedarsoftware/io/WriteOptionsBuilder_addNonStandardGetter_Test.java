package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addNonStandardGetter_Test {

    private WriteOptionsBuilder builder;

    /* --------------------------------------------------------------------- */
    static class TestClass {

        private int age;

        private String name;
    }

    static class Foo {

        private String value;
    }

    static class Bar {

        private int count;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new WriteOptionsBuilder();
    }

    @Test
    void addNonStandardGetter_returnsSameBuilderInstance() {
        WriteOptionsBuilder returned = builder.addNonStandardGetter(String.class, "myField", "myGetter");
        assertSame(builder, returned, "addNonStandardGetter should return the same builder instance for fluent usage");
    }

    @Test
    void addNonStandardGetter_nullClass_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.addNonStandardGetter(null, "field", "method"));
        assertTrue(ex.getMessage().contains("class cannot be null"));
    }

    @Test
    void addNonStandardGetter_nullFieldName_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.addNonStandardGetter(String.class, null, "method"));
        assertTrue(ex.getMessage().contains("fieldName cannot be null"));
    }

    @Test
    void addNonStandardGetter_nullMethodName_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.addNonStandardGetter(String.class, "field", null));
        assertTrue(ex.getMessage().contains("methodName cannot be null"));
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, Map<String, String>> getNonStandardGettersMap() throws Exception {
        // Access the private 'options' field of WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // Access the private 'nonStandardGetters' field of DefaultWriteOptions
        Field gettersField = options.getClass().getDeclaredField("nonStandardGetters");
        gettersField.setAccessible(true);
        return (Map<Class<?>, Map<String, String>>) gettersField.get(options);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addNonStandardGetter_standardAddition_storesMapping() throws Exception {
        // Act
        builder.addNonStandardGetter(TestClass.class, "age", "getAge");
        // Assert
        Map<Class<?>, Map<String, String>> map = getNonStandardGettersMap();
        assertTrue(map.containsKey(TestClass.class), "Map should contain an entry for TestClass");
        assertEquals("getAge", map.get(TestClass.class).get("age"), "The field 'age' should be mapped to method 'getAge'");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addNonStandardGetter_overwriteExisting_updatesMapping() throws Exception {
        // First addition
        builder.addNonStandardGetter(TestClass.class, "name", "getName");
        Map<Class<?>, Map<String, String>> map = getNonStandardGettersMap();
        assertEquals("getName", map.get(TestClass.class).get("name"), "Initial mapping should be 'getName'");
        // Second addition with the same field but a different method name
        builder.addNonStandardGetter(TestClass.class, "name", "retrieveName");
        // Verify that the value was overwritten
        assertEquals("retrieveName", map.get(TestClass.class).get("name"), "Mapping should be overwritten to 'retrieveName'");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addNonStandardGetter_multipleClasses_coexistIndependently() throws Exception {
        // Add mapping for Foo
        builder.addNonStandardGetter(Foo.class, "value", "getFooValue");
        // Add mapping for Bar
        builder.addNonStandardGetter(Bar.class, "count", "retrieveCount");
        Map<Class<?>, Map<String, String>> map = getNonStandardGettersMap();
        // Verify both classes are present
        assertTrue(map.containsKey(Foo.class), "Map should contain entry for Foo");
        assertTrue(map.containsKey(Bar.class), "Map should contain entry for Bar");
        // Verify individual mappings
        assertEquals("getFooValue", map.get(Foo.class).get("value"), "Foo's 'value' field should map to 'getFooValue'");
        assertEquals("retrieveCount", map.get(Bar.class).get("count"), "Bar's 'count' field should map to 'retrieveCount'");
    }
}
