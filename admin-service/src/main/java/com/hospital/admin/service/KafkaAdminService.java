package com.hospital.admin.service;

import com.hospital.admin.dto.TopicRequestDTO;
import com.hospital.admin.dto.TopicResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class KafkaAdminService {
    private final AdminClient adminClient;
    public KafkaAdminService(AdminClient adminClient) { this.adminClient = adminClient; }

    public boolean createTopic(TopicRequestDTO req) throws Exception {
        NewTopic t = new NewTopic(req.getTopicName(), req.getPartitions(), req.getReplicationFactor());
        Map<String, String> configs = new HashMap<>();
        if (req.getRetentionMs() != null) configs.put(TopicConfig.RETENTION_MS_CONFIG, String.valueOf(req.getRetentionMs()));
        if (req.getCleanupPolicy() != null) configs.put(TopicConfig.CLEANUP_POLICY_CONFIG, req.getCleanupPolicy());
        if (req.getAdditionalConfigs() != null) configs.putAll(req.getAdditionalConfigs());
        if (!configs.isEmpty()) t.configs(configs);
        adminClient.createTopics(Collections.singleton(t)).all().get(10, TimeUnit.SECONDS);
        return true;
    }

    public List<TopicResponseDTO> listTopics() throws Exception {
        Set<String> names = adminClient.listTopics(new ListTopicsOptions().listInternal(false)).names().get(10, TimeUnit.SECONDS);
        Map<String, TopicDescription> descs = adminClient.describeTopics(names).allTopicNames().get(10, TimeUnit.SECONDS);
        List<TopicResponseDTO> list = new ArrayList<>();
        descs.forEach((n, d) -> list.add(TopicResponseDTO.builder().topicName(n)
                .partitions(d.partitions().size())
                .replicationFactor(d.partitions().isEmpty() ? 0 : d.partitions().get(0).replicas().size())
                .isInternal(d.isInternal()).build()));
        return list;
    }

    public TopicResponseDTO describeTopic(String name) throws Exception {
        TopicDescription d = adminClient.describeTopics(Collections.singleton(name)).allTopicNames().get(10, TimeUnit.SECONDS).get(name);
        ConfigResource r = new ConfigResource(ConfigResource.Type.TOPIC, name);
        Config cfg = adminClient.describeConfigs(Collections.singleton(r)).all().get(10, TimeUnit.SECONDS).get(r);
        Map<String, String> m = new HashMap<>();
        cfg.entries().forEach(e -> m.put(e.name(), e.value()));
        return TopicResponseDTO.builder().topicName(name).partitions(d.partitions().size())
                .replicationFactor(d.partitions().isEmpty() ? 0 : d.partitions().get(0).replicas().size())
                .isInternal(d.isInternal()).configs(m).build();
    }

    public boolean modifyPartitions(String name, int total) throws Exception {
        adminClient.createPartitions(Map.of(name, NewPartitions.increaseTo(total))).all().get(10, TimeUnit.SECONDS);
        return true;
    }

    public boolean alterTopicConfig(String name, Map<String, String> configs) throws Exception {
        ConfigResource r = new ConfigResource(ConfigResource.Type.TOPIC, name);
        Collection<AlterConfigOp> ops = configs.entrySet().stream()
                .map(e -> new AlterConfigOp(new ConfigEntry(e.getKey(), e.getValue()), AlterConfigOp.OpType.SET)).collect(Collectors.toList());
        adminClient.incrementalAlterConfigs(Map.of(r, ops)).all().get(10, TimeUnit.SECONDS);
        return true;
    }

    public boolean deleteTopic(String name) throws Exception {
        adminClient.deleteTopics(Collections.singleton(name)).all().get(10, TimeUnit.SECONDS);
        return true;
    }

    public List<Map<String, Object>> listConsumerGroups() throws Exception {
        Collection<ConsumerGroupListing> listings = adminClient.listConsumerGroups().all().get(10, TimeUnit.SECONDS);
        List<String> ids = listings.stream().map(ConsumerGroupListing::groupId).collect(Collectors.toList());
        Map<String, ConsumerGroupDescription> descs = adminClient.describeConsumerGroups(ids).all().get(10, TimeUnit.SECONDS);
        List<Map<String, Object>> result = new ArrayList<>();
        listings.forEach(l -> {
            Map<String, Object> info = new HashMap<>();
            info.put("groupId", l.groupId());
            ConsumerGroupDescription d = descs.get(l.groupId());
            if (d != null) { info.put("state", d.state().toString()); info.put("members", d.members().size()); }
            result.add(info);
        });
        return result;
    }
}
