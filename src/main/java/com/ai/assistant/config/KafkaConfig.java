package com.ai.assistant.config;

import com.ai.assistant.exception.InvalidTicketEventException;
import com.ai.assistant.messaging.event.InvestigationCompletedEvent;
import com.ai.assistant.messaging.event.TicketCreatedEvent;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {
    @Bean
    public ConsumerFactory<String,TicketCreatedEvent> consumerFactory(@Value("${spring.kafka.bootstrap-servers}") String servers){
        Map<String,Object> config=new HashMap<>();config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,servers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG,"opspilot-ai-investigator");config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,"earliest");
        JsonDeserializer<TicketCreatedEvent> deserializer=new JsonDeserializer<>(TicketCreatedEvent.class);
        deserializer.addTrustedPackages("com.ai.assistant.messaging.event","com.ai.ticket.messaging");
        deserializer.setUseTypeHeaders(false);
        return new DefaultKafkaConsumerFactory<>(config,new StringDeserializer(),deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String,TicketCreatedEvent> kafkaListenerContainerFactory(
            ConsumerFactory<String,TicketCreatedEvent> consumerFactory,KafkaTemplate<Object,Object> kafkaTemplate){
        var factory=new ConcurrentKafkaListenerContainerFactory<String,TicketCreatedEvent>();factory.setConsumerFactory(consumerFactory);
        DefaultErrorHandler errorHandler=new DefaultErrorHandler(new DeadLetterPublishingRecoverer(kafkaTemplate),new FixedBackOff(1000L,3));
        errorHandler.addNotRetryableExceptions(InvalidTicketEventException.class);
        factory.setCommonErrorHandler(errorHandler);return factory;
    }

    @Bean
    public ProducerFactory<String,InvestigationCompletedEvent> producerFactory(@Value("${spring.kafka.bootstrap-servers}") String servers){
        Map<String,Object> config=new HashMap<>();config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,servers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,StringSerializer.class);config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,JsonSerializer.class);
        config.put(ProducerConfig.ACKS_CONFIG,"all");config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG,true);return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String,InvestigationCompletedEvent> kafkaTemplate(ProducerFactory<String,InvestigationCompletedEvent> factory){return new KafkaTemplate<>(factory);}
}
