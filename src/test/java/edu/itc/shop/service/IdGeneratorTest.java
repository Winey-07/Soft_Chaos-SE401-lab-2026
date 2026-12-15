package edu.itc.shop.service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import static org.junit.jupiter.api.Assertions.assertTrue;

class IdGeneratorTest {

    private static final Set<String> SEEN = ConcurrentHashMap.newKeySet();
    private final IdGenerator generator = new IdGenerator();

    @RepeatedTest(value = 200, name = "id {currentRepetition}/{totalRepetitions}")
    void generatedIdsAreUniqueAndWellFormed(RepetitionInfo info) {
        String id = generator.nextOrderId();
        assertTrue(
            id.matches("ORD-[0-9A-Z]{8}"),
            () -> "Invalid id format '" + id + "' at repetition " + info.getCurrentRepetition()
        );
        assertTrue(
            SEEN.add(id),
            () -> "Duplicate id '" + id + "' at repetition " + info.getCurrentRepetition()
        );
    }
}