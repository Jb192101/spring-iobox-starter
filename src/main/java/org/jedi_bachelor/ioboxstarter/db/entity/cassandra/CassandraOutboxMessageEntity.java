package org.jedi_bachelor.ioboxstarter.db.entity.cassandra;

import lombok.Getter;
import lombok.Setter;
import org.jedi_bachelor.ioboxstarter.db.status.OutboxMessageStatus;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Table("outbox_messages")
@Getter
@Setter
public class CassandraOutboxMessageEntity {

  @Column("id")
  private String id = UUID.randomUUID().toString();

  @PrimaryKeyColumn(name = "message_id", type = PrimaryKeyType.PARTITIONED)
  private String messageId = UUID.randomUUID().toString();

  private String queueName;

  private String payload;

  private OutboxMessageStatus status = OutboxMessageStatus.NEW;

  private LocalDateTime createdAt = LocalDateTime.now();

  private LocalDateTime publishedAt;

  private String topic;

  private int retryCount = 0;

  private String errorMessage;

  private Long version;
}
