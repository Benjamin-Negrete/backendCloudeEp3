package com.hospital.admin.service;

import com.hospital.admin.dto.BindingRequestDTO;
import com.hospital.admin.dto.ExchangeRequestDTO;
import com.hospital.admin.dto.QueueRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class RabbitMQAdminService {
    private final RabbitAdmin rabbitAdmin;
    public RabbitMQAdminService(RabbitAdmin rabbitAdmin) { this.rabbitAdmin = rabbitAdmin; }

    public boolean createQueue(QueueRequestDTO req) {
        Map<String, Object> args = new HashMap<>();
        if (req.getDeadLetterExchange() != null) args.put("x-dead-letter-exchange", req.getDeadLetterExchange());
        if (req.getDeadLetterRoutingKey() != null) args.put("x-dead-letter-routing-key", req.getDeadLetterRoutingKey());
        if (req.getArguments() != null) args.putAll(req.getArguments());
        rabbitAdmin.declareQueue(new Queue(req.getName(), req.isDurable(), req.isExclusive(), req.isAutoDelete(), args));
        return true;
    }

    public boolean deleteQueue(String name) { return rabbitAdmin.deleteQueue(name); }

    public boolean createExchange(ExchangeRequestDTO req) {
        Exchange ex;
        switch (req.getType() != null ? req.getType().toLowerCase() : "direct") {
            case "topic": ex = new TopicExchange(req.getName(), req.isDurable(), req.isAutoDelete()); break;
            case "fanout": ex = new FanoutExchange(req.getName(), req.isDurable(), req.isAutoDelete()); break;
            default: ex = new DirectExchange(req.getName(), req.isDurable(), req.isAutoDelete()); break;
        }
        rabbitAdmin.declareExchange(ex);
        return true;
    }

    public boolean deleteExchange(String name) { return rabbitAdmin.deleteExchange(name); }

    public boolean createBinding(BindingRequestDTO req) {
        rabbitAdmin.declareBinding(new Binding(req.getQueueName(), Binding.DestinationType.QUEUE, req.getExchangeName(), req.getRoutingKey() != null ? req.getRoutingKey() : "", null));
        return true;
    }

    public boolean removeBinding(BindingRequestDTO req) {
        rabbitAdmin.removeBinding(new Binding(req.getQueueName(), Binding.DestinationType.QUEUE, req.getExchangeName(), req.getRoutingKey() != null ? req.getRoutingKey() : "", null));
        return true;
    }
}
