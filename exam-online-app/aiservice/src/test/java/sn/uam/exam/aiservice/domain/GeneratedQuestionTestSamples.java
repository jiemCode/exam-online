package sn.uam.exam.aiservice.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class GeneratedQuestionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static GeneratedQuestion getGeneratedQuestionSample1() {
        return new GeneratedQuestion().id(1L).statement("statement1").proposedChoices("proposedChoices1").correctAnswer("correctAnswer1");
    }

    public static GeneratedQuestion getGeneratedQuestionSample2() {
        return new GeneratedQuestion().id(2L).statement("statement2").proposedChoices("proposedChoices2").correctAnswer("correctAnswer2");
    }

    public static GeneratedQuestion getGeneratedQuestionRandomSampleGenerator() {
        return new GeneratedQuestion()
            .id(longCount.incrementAndGet())
            .statement(UUID.randomUUID().toString())
            .proposedChoices(UUID.randomUUID().toString())
            .correctAnswer(UUID.randomUUID().toString());
    }
}
