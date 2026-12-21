package org.cyclops.cyclopscore.ingredient.collection;

import com.google.common.collect.Lists;
import org.cyclops.cyclopscore.ingredient.IngredientComponentStubs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Iterator;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

public class TestIngredientCollectionPrototypeMapOverflow {

    private static final long MAX = Long.MAX_VALUE;

    private IngredientCollectionPrototypeMap<Long, Boolean> collection;
    private IngredientCollectionPrototypeMap<Long, Boolean> collectionNegative;

    @BeforeEach
    public void beforeEach() {
        collection = new IngredientCollectionPrototypeMap<>(IngredientComponentStubs.LONG);
        collectionNegative = new IngredientCollectionPrototypeMap<>(IngredientComponentStubs.LONG, true);
    }

    @Test
    public void testAddPastMaxSaturates() {
        assertThat(collection.add(MAX), is(true));
        assertThat(collection.add(1000L), is(true));
        assertThat(collection.getQuantity(1L), is(MAX));
        assertThat(collection.size(), is(1));
        assertThat(Lists.newArrayList(collection.iterator()), is(Lists.newArrayList(MAX)));
    }

    @Test
    public void testRemoveAfterOverflow() {
        collection.add(MAX);
        collection.add(1000L);

        assertThat(collection.remove(1000L), is(true));
        assertThat(collection.getQuantity(1L), is(MAX));
        assertThat(collection.remove(MAX), is(true));
        assertThat(collection.getQuantity(1L), is(0L));
        assertThat(collection.isEmpty(), is(true));
    }

    @Test
    public void testRemoveAfterOverflowOtherOrder() {
        collection.add(MAX);
        collection.add(1000L);

        assertThat(collection.remove(MAX), is(true));
        assertThat(collection.getQuantity(1L), is(1000L));
        assertThat(collection.remove(1000L), is(true));
        assertThat(collection.isEmpty(), is(true));
    }

    @Test
    public void testMultipleMax() {
        collection.add(MAX);
        collection.add(MAX);
        collection.add(MAX);

        assertThat(collection.remove(MAX), is(true));
        assertThat(collection.remove(MAX), is(true));
        assertThat(collection.getQuantity(1L), is(MAX));
        assertThat(collection.remove(MAX), is(true));
        assertThat(collection.isEmpty(), is(true));
    }

    @Test
    public void testRemoveMoreThanPresent() {
        collection.add(MAX);
        collection.add(10L);
        collection.remove(MAX);

        assertThat(collection.remove(11L), is(false));
        assertThat(collection.getQuantity(1L), is(10L));
    }

    @Test
    public void testNegativeQuantities() {
        assertThat(collectionNegative.remove(MAX), is(true));
        assertThat(collectionNegative.remove(MAX), is(true));
        assertThat(collectionNegative.getQuantity(1L), is(Long.MIN_VALUE));

        collectionNegative.add(MAX);
        assertThat(collectionNegative.getQuantity(1L), is(-MAX));
        collectionNegative.add(MAX);
        assertThat(collectionNegative.isEmpty(), is(true));
    }

    @Test
    public void testSetQuantityResetsOverflow() {
        collection.add(MAX);
        collection.add(1000L);
        collection.setQuantity(1L, 5);
        assertThat(collection.getQuantity(1L), is(5L));

        collection.add(MAX);
        assertThat(collection.getQuantity(1L), is(MAX));
        collection.remove(MAX);
        assertThat(collection.getQuantity(1L), is(5L));
    }

    @Test
    public void testClearResetsOverflow() {
        collection.add(MAX);
        collection.add(1000L);
        collection.clear();
        assertThat(collection.isEmpty(), is(true));

        collection.add(7L);
        assertThat(collection.getQuantity(1L), is(7L));
    }

    @Test
    public void testIteratorRemoveResetsOverflow() {
        collection.add(MAX);
        collection.add(1000L);
        Iterator<Long> it = collection.iterator();
        it.next();
        it.remove();
        assertThat(collection.isEmpty(), is(true));

        collection.add(5L);
        assertThat(collection.getQuantity(1L), is(5L));
    }

}
