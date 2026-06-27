package sn.uam.exam.examservice.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class QuizTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Quiz getQuizSample1() {
        return new Quiz().id(1L).title("title1").description("description1").durationMinutes(1).createdBy("createdBy1");
    }

    public static Quiz getQuizSample2() {
        return new Quiz().id(2L).title("title2").description("description2").durationMinutes(2).createdBy("createdBy2");
    }

    public static Quiz getQuizRandomSampleGenerator() {
        return new Quiz()
            .id(longCount.incrementAndGet())
            .title(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString())
            .durationMinutes(intCount.incrementAndGet())
            .createdBy(UUID.randomUUID().toString());
    }
}
