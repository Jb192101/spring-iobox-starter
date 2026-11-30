package org.jedi_bachelor.ioboxstarter.db.entity.cassandra;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.jedi_bachelor.ioboxstarter.db.status.DeadLetterStatus;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

@Table("dlq_messages")
@Getter
@Setter
public class CassandraDlqMessageEntity {

    @Column("id")
    private String id = UUID.randomUUID().toString();

    @PrimaryKeyColumn(name = "message_id", type = PrimaryKeyType.PARTITIONED)
    private String messageId = UUID.randomUUID().toString();

    private String payload;

    private String errorMessage;

    private String queueName;

    private String consumerGroup;

    private DeadLetterStatus status = DeadLetterStatus.NEW;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime publishedAt;
}
