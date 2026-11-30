package org.jedi_bachelor.ioboxstarter.db.entity.cassandra;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.jedi_bachelor.ioboxstarter.db.status.InboxMessageStatus;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

@Table("inbox_messages")
@Getter
@Setter
public class CassandraInboxMessageEntity {

    @Column("id")
    private String id = UUID.randomUUID().toString();

    private String payload;

    private LocalDateTime createdAt = LocalDateTime.now();

    @PrimaryKeyColumn(name = "message_id", type = PrimaryKeyType.PARTITIONED)
    private String messageId = UUID.randomUUID().toString();

    private String queueName;

    private String groupId = "default";

    private InboxMessageStatus status = InboxMessageStatus.NEW;

    private LocalDateTime processedAt;

    private String errorMessage;

    private int retryCount = 0;

    private Long version;
}
