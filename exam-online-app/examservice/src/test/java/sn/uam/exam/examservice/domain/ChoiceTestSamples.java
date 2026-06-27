package sn.uam.exam.examservice.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ChoiceTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Choice getChoiceSample1() {
        return new Choice().id(1L).label("label1");
    }

    public static Choice getChoiceSample2() {
        return new Choice().id(2L).label("label2");
    }

    public static Choice getChoiceRandomSampleGenerator() {
        return new Choice().id(longCount.incrementAndGet()).label(UUID.randomUUID().toString());
    }
}
