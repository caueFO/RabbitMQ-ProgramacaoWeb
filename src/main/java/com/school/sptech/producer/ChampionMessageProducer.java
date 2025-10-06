package com.school.sptech.producer;

import com.school.sptech.config.RabbitMQConfig;
import com.school.sptech.entity.Champion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ChampionMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendChampionCreatedMessage(Champion champion) {
        try {
            String message = String.format("Champion criado: %s - Role: %s - Power Level: %d",
                    champion.getName(), champion.getRole(), champion.getPowerLevel());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.CHAMPION_EXCHANGE,
                    RabbitMQConfig.CHAMPION_CREATED_ROUTING_KEY,
                    message
            );

            log.info("Mensagem de criação enviada para RabbitMQ: {}", message);
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem de criação do champion: {}", e.getMessage());
        }
    }

    public void sendChampionUpdatedMessage(Champion champion) {
        try {
            String message = String.format("Champion atualizado: %s - Role: %s - Power Level: %d",
                    champion.getName(), champion.getRole(), champion.getPowerLevel());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.CHAMPION_EXCHANGE,
                    RabbitMQConfig.CHAMPION_UPDATED_ROUTING_KEY,
                    message
            );

            log.info("Mensagem de atualização enviada para RabbitMQ: {}", message);
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem de atualização do champion: {}", e.getMessage());
        }
    }

    public void sendChampionDeletedMessage(Long championId, String championName) {
        try {
            String message = String.format("Champion deletado: ID %d - Nome: %s", championId, championName);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.CHAMPION_EXCHANGE,
                    RabbitMQConfig.CHAMPION_DELETED_ROUTING_KEY,
                    message
            );

            log.info("Mensagem de exclusão enviada para RabbitMQ: {}", message);
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem de exclusão do champion: {}", e.getMessage());
        }
    }
}
