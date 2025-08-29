package com.example.sqlchallenge;

import com.example.sqlchallenge.service.ChallengeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements CommandLineRunner {

    private final ChallengeService challengeService;

    public StartupRunner(ChallengeService challengeService) {
        this.challengeService = challengeService;
    }

    @Override
    public void run(String... args) {
        challengeService.startChallenge();
    }
}
