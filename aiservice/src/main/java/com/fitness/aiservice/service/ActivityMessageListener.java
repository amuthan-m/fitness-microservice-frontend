package com.fitness.aiservice.service;

import com.fitness.aiservice.Model.Activity;
import com.fitness.aiservice.Model.Recommendations;
import com.fitness.aiservice.config.RabbitMqConfig;
import com.fitness.aiservice.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.core5.http.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {

    private final ActivityAiService activityAiService;
    private final RecommendationRepository recommendationRepository;
    @RabbitListener(queues = "activity.queue")
    public void processActivityMessage(Activity activity) {
        log.info("Received Activity for processing ActivityMessage: {}", activity.getId());
//        log.info("Generated Response By Gemini Api {}", activityAiService.generateRecommendations(activity));

        Recommendations recommendations = activityAiService.generateRecommendations(activity);

        recommendationRepository.save(recommendations);
    }
}
