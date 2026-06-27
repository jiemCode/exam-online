package sn.uam.exam.aiservice.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class GenerationRequestTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static GenerationRequest getGenerationRequestSample1() {
        return new GenerationRequest().id(1L).topic("topic1").numberOfQuestions(1).requestedBy("requestedBy1");
    }

    public static GenerationRequest getGenerationRequestSample2() {
        return new GenerationRequest().id(2L).topic("topic2").numberOfQuestions(2).requestedBy("requestedBy2");
    }

    public static GenerationRequest getGenerationRequestRandomSampleGenerator() {
        return new GenerationRequest()
            .id(longCount.incrementAndGet())
            .topic(UUID.randomUUID().toString())
            .numberOfQuestions(intCount.incrementAndGet())
            .requestedBy(UUID.randomUUID().toString());
    }
}
