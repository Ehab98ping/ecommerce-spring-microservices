package com.ecommerce_microservices.product_service.service;

import com.ecommerce_microservices.product_service.entity.Outbox;
import com.ecommerce_microservices.product_service.entity.OutboxTopic;
import com.ecommerce_microservices.product_service.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OutboxRepository outboxRepository;

    public void save(OutboxTopic topic, Object payload){
        ObjectMapper mapper = new ObjectMapper();
        String payloadStr = mapper.writeValueAsString(payload);
        Outbox outbox = Outbox.builder()
                .topic(topic)
                .payload(payloadStr)
                .build();
        outboxRepository.save(outbox);
        log.info("Saved outbox {} to database: {}",outbox.getTopic(), outbox);
    }

    // Todo add dead letter queue
    @Scheduled(fixedRateString = "${scheduler.job.pollOutbox-rate:5000}")
    @Transactional
    protected void pollOutbox(){
        List<Outbox> outboxList = outboxRepository.getFirst5(PageRequest.of(0, 5));

        outboxList.forEach(outbox -> {
            log.info("Sending outbox id: {}", outbox.getId());
            kafkaTemplate.send(String.valueOf(outbox.getTopic()), outbox.getPayload());
            outbox.setSent(true);
        });
        outboxRepository.saveAll(outboxList);
    }
}
