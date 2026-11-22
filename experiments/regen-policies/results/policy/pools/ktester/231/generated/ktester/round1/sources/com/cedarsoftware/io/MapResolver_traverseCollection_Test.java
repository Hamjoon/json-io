import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.ReadOptions;
// import com.cedarsoftware.io.Converter;
// import com.cedarsoftware.io.Color;
// import com.cedarsoftware.io.Day;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapResolver_traverseCollection_Test {

    @Mock
    private ReadOptions readOptions;

    @Mock
    private ReferenceTracker references;

    @Mock
//     private Converter converter;

    private MapResolver resolver;

    /**
     * a dummy class used in a few tests
     */
    class NonRefClass {
    }

    /**
     * a simple bean used in a few tests
     */
    class SimpleBean {

        public String value;
    }

    /* -----------------------------------------------------------
    Helper classes used in the tests
    -----------------------------------------------------------
     */
    @BeforeEach
    void setupBeforeEach() {
        resolver = spy(new MapResolver(readOptions, references, converter) {

            @Override
            protected void traverseSpecificType(JsonObject jsonObj) {
                // overridden in tests where needed
            }
        });
        // createInstance must return the appropriate target for the test data
        doAnswer(invocation -> {
            JsonObject jo = invocation.getArgument(0);
            if (Object[].class.equals(jo.getType())) {
                jo.setTarget(jo.getItems());
            } else {
                jo.setTarget(new Object());
            }
            return jo.getTarget();
//         }).when(resolver).createInstance(any(JsonObject.class));
        doNothing().when(resolver).push(any(JsonObject.class));
        doReturn(references).when(resolver).getReferences();
        doReturn(readOptions).when(resolver).getReadOptions();
        when(readOptions.isNonReferenceableClass(any())).thenReturn(false);
        when(references.getOrThrow(anyLong())).thenReturn(new JsonObject());
    }

//     @Test
//     void traverseCollection_earlyReturnWhenFinished() {
//         JsonObject finishedObj = new JsonObject();
//         finishedObj.setFinished();
//         resolver.traverseCollection(finishedObj);
//         Assertions.assertTrue(finishedObj.isFinished(), "JsonObject should remain finished and method must return early");
//     }

//     @Test
//     void traverseCollection_populatesCollectionWithMixedElements() {
//         List<Object> targetList = new ArrayList<>();
//         String plainString = "hello";
//         Object nullElement = null;
//         Object[] innerArray = new Object[] { 1, 2 };
//         JsonObject nestedObj = new JsonObject();
//         nestedObj.setTarget("nestedValue");
//         Object[] items = new Object[] { plainString, nullElement, innerArray, nestedObj };
//         JsonObject collectionObj = new JsonObject();
//         collectionObj.setItems(items);
//         collectionObj.setTarget(targetList);
//         resolver.traverseCollection(collectionObj);
//         Assertions.assertEquals(4, targetList.size(), "All four items should be added");
//         Assertions.assertEquals("hello", targetList.get(0));
//         Assertions.assertNull(targetList.get(1));
//         Assertions.assertTrue(targetList.get(2) instanceof Object[], "Third element should be an Object[]");
//         Assertions.assertArrayEquals(new Object[] { 1, 2 }, (Object[]) targetList.get(2));
//         Assertions.assertEquals("nestedValue", targetList.get(3));
//     }

//     @Test
//     void traverseCollection_handlesEnumSetSpecialCase() {
//         EnumSet<Color> enumSet = EnumSet.noneOf(Color.class);
//         enumSet.add(Color.RED);
//         JsonObject enumElement = new JsonObject();
//         enumElement.put("class", Color.class.getName());
//         JsonObject collectionObj = new JsonObject();
//         collectionObj.setItems(new Object[] { enumElement });
//         collectionObj.setTarget(enumSet);
//         resolver.traverseCollection(collectionObj);
//         Assertions.assertEquals(1, enumSet.size(), "EnumSet should not gain a duplicate entry");
//         Assertions.assertTrue(enumSet.contains(Color.RED));
//     }

//     @Test
//     void traverseCollection_createsCollectionWhenTargetIsNull() {
//         JsonObject jsonObj = new JsonObject();
//         jsonObj.setItems(new Object[] { "a", "b" });
//         jsonObj.setType(ArrayList.class);
//         // make createInstance actually create a List for ArrayList.class
//         doAnswer(invocation -> {
//             JsonObject jo = invocation.getArgument(0);
//             if (ArrayList.class.equals(jo.getType())) {
//                 List<Object> list = new ArrayList<>();
//                 jo.setTarget(list);
//                 return list;
//             }
//             return invocation.callRealMethod();
//         }).when(resolver).createInstance(any(JsonObject.class));
//         resolver.traverseCollection(jsonObj);
//         assertTrue(jsonObj.getTarget() instanceof List, "Target should be a List");
//         List<?> result = (List<?>) jsonObj.getTarget();
//         assertEquals(2, result.size());
//         assertEquals("a", result.get(0));
//         assertEquals("b", result.get(1));
//         assertTrue(jsonObj.isFinished(), "JsonObject must be marked finished");
//     }

//     @Test
//     void traverseCollection_addsNullElementToCollection() {
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = new JsonObject();
//         jsonObj.setTarget(target);
//         jsonObj.setItems(new Object[] { null, "x" });
//         resolver.traverseCollection(jsonObj);
//         assertEquals(2, target.size());
//         assertNull(target.get(0));
//         assertEquals("x", target.get(1));
//         assertTrue(jsonObj.isFinished());
//     }

//     @Test
//     void traverseCollection_addsPrimitiveWrapperTypesDirectly() {
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = new JsonObject();
//         jsonObj.setTarget(target);
//         jsonObj.setItems(new Object[] { "str", true, 3.14, 42L });
//         resolver.traverseCollection(jsonObj);
//         assertEquals(Arrays.asList("str", true, 3.14, 42L), target);
//         assertTrue(jsonObj.isFinished());
//     }

//     @Test
//     void traverseCollection_handlesArrayElementInsideCollection() {
//         List<Object> target = new ArrayList<>();
//         int[] intArray = new int[] { 1, 2, 3 };
//         JsonObject jsonObj = new JsonObject();
//         jsonObj.setTarget(target);
//         jsonObj.setItems(new Object[] { intArray });
//         resolver.traverseCollection(jsonObj);
//         verify(resolver, times(1)).push(any(JsonObject.class));
//         assertEquals(1, target.size());
//         assertTrue(target.get(0) instanceof Object[]);
//         assertArrayEquals(new Object[] { 1, 2, 3 }, (Object[]) target.get(0));
//         assertTrue(jsonObj.isFinished());
//     }

//     @Test
//     void traverseCollection_resolvesReferenceElementWhenTargetAvailable() {
//         List<Object> target = new ArrayList<>();
//         JsonObject refObj = new JsonObject();
//         refObj.put("@ref", 5L);
//         JsonObject jsonObj = new JsonObject();
//         jsonObj.setTarget(target);
//         jsonObj.setItems(new Object[] { refObj });
//         JsonObject resolved = new JsonObject();
//         resolved.setTarget("resolved");
//         when(references.getOrThrow(eq(5L))).thenReturn(resolved);
//         resolver.traverseCollection(jsonObj);
//         assertEquals(1, target.size());
//         assertEquals("resolved", target.get(0));
//         assertTrue(jsonObj.isFinished());
//     }

//     @Test
//     void traverseCollection_unresolvedReferenceAddsPlaceholderAndRecordsUnresolvedReference() throws Exception {
//         List<Object> target = new ArrayList<>();
//         JsonObject refObj = new JsonObject();
//         refObj.put("@ref", 7L);
//         JsonObject jsonObj = new JsonObject();
//         jsonObj.setTarget(target);
//         jsonObj.setItems(new Object[] { refObj });
//         JsonObject unresolved = new JsonObject();
//         unresolved.setTarget(null);
//         when(references.getOrThrow(eq(7L))).thenReturn(unresolved);
//         resolver.traverseCollection(jsonObj);
//         assertEquals(1, target.size());
//         assertNull(target.get(0));
//         // Access the private list of unresolved references via reflection
//         Field f = Resolver.class.getDeclaredField("unresolvedRefs");
//         f.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Collection<Resolver.UnresolvedReference> coll = (Collection<Resolver.UnresolvedReference>) f.get(resolver);
//         assertEquals(1, coll.size());
//         Resolver.UnresolvedReference ur = coll.iterator().next();
//         Field jsonObjField = Resolver.UnresolvedReference.class.getDeclaredField("jsonObj");
//         jsonObjField.setAccessible(true);
//         assertSame(jsonObj, jsonObjField.get(ur));
//         Field idxField = Resolver.UnresolvedReference.class.getDeclaredField("idx");
//         idxField.setAccessible(true);
//         assertEquals(0, idxField.getInt(ur));
//         Field refField = Resolver.UnresolvedReference.class.getDeclaredField("ref");
//         refField.setAccessible(true);
//         assertEquals(7L, refField.getLong(ur));
//         assertTrue(jsonObj.isFinished());
//     }

//     @Test
//     void traverseCollection_enumSetElementWithNameIsAdded() {
//         EnumSet<Day> enumSet = EnumSet.noneOf(Day.class);
//         JsonObject enumElement = new JsonObject();
//         enumElement.put("rawType", Day.class.getName());
//         enumElement.put("name", "MONDAY");
//         JsonObject collectionObj = new JsonObject();
//         collectionObj.setTarget(enumSet);
//         collectionObj.setItems(new Object[] { enumElement });
//         doAnswer(invocation -> {
//             JsonObject jo = invocation.getArgument(0);
//             String raw = (String) jo.get("rawType");
//             String name = (String) jo.get("name");
//             if (raw != null && name != null) {
//                 Day constant = Day.valueOf(name);
//                 enumSet.add(constant);
//                 jo.setTarget(constant);
//                 return constant;
//             }
//             return invocation.callRealMethod();
//         }).when(resolver).createInstance(any(JsonObject.class));
//         resolver.traverseCollection(collectionObj);
//         assertEquals(1, enumSet.size());
//         assertTrue(enumSet.contains(Day.MONDAY));
//         assertTrue(collectionObj.isFinished());
//     }

//     @Test
//     void traverseCollection_nonReferenceableClassSkipsTraverseSpecificType() {
//         List<Object> target = new ArrayList<>();
//         JsonObject element = new JsonObject();
//         element.put("rawType", NonRefClass.class.getName());
//         JsonObject jsonObj = new JsonObject();
//         jsonObj.setTarget(target);
//         jsonObj.setItems(new Object[] { element });
//         when(readOptions.isNonReferenceableClass(eq(NonRefClass.class))).thenReturn(true);
//         resolver.traverseCollection(jsonObj);
//         verify(resolver, never()).traverseSpecificType(any(JsonObject.class));
//         assertEquals(1, target.size());
//         assertNotNull(target.get(0));
//         assertTrue(jsonObj.isFinished());
//     }

//     @Test
//     void traverseCollection_standardJsonObjectElementInvokesTraverseSpecificType() {
//         List<Object> target = new LinkedList<>();
//         JsonObject element = new JsonObject();
//         element.put("rawType", SimpleBean.class.getName());
//         element.put("fields", Collections.singletonMap("value", "test"));
//         JsonObject jsonObj = new JsonObject();
//         jsonObj.setTarget(target);
//         jsonObj.setItems(new Object[] { element });
//         resolver.traverseCollection(jsonObj);
//         verify(resolver, times(1)).traverseSpecificType(eq(element));
//         assertEquals(1, target.size());
//         assertNotNull(target.get(0));
//         assertTrue(jsonObj.isFinished());
//     }

//     @Test
//     void traverseCollection_targetNotACollectionThrowsClassCastException() {
//         JsonObject jsonObj = new JsonObject();
//         jsonObj.setTarget("I am not a collection");
//         jsonObj.setItems(new Object[] { "a" });
//         assertThrows(ClassCastException.class, () -> resolver.traverseCollection(jsonObj), "When the target is not a Collection a ClassCastException must be thrown");
//     }
}