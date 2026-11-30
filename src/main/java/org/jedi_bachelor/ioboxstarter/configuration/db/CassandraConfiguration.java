package org.jedi_bachelor.ioboxstarter.configuration.db;

import org.jedi_bachelor.ioboxstarter.db.adapter.cassandra.*;
import org.jedi_bachelor.ioboxstarter.db.port.PortDlqRepository;
import org.jedi_bachelor.ioboxstarter.db.port.PortInboxRepository;
import org.jedi_bachelor.ioboxstarter.db.port.PortOutboxRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraDlqIndexRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraDlqRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraInboxIndexRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraInboxRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraOutboxIndexRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraOutboxRepository;
import org.jedi_bachelor.ioboxstarter.db.transaction.CassandraIoboxTransactionManager;
import org.jedi_bachelor.ioboxstarter.db.transaction.IoboxTransactionManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.config.EnableCassandraRepositories;

@Configuration
@ConditionalOnProperty(name = "iobox.storage", havingValue = "cassandra")
@EnableCassandraRepositories(
    basePackages = "org.jedi_bachelor.ioboxstarter.db.repository.cassandra")
@EntityScan(basePackages = "org.jedi_bachelor.ioboxstarter.db.entity.cassandra")
@ConditionalOnClass(CassandraRepository.class)
public class CassandraConfiguration {

  @Bean
  public PortOutboxRepository portCassandraOutboxRepository(CassandraOutboxRepository repository, CassandraOutboxIndexRepository indexRepository) {
    return new CassandraOutboxAdapter(repository, indexRepository);
  }

  @Bean
  public IoboxTransactionManager cassandraIoboxTransactionManager() {
    return new CassandraIoboxTransactionManager();
  }

  @Bean
  public PortInboxRepository portCassandraInboxRepository(CassandraInboxRepository repository, CassandraInboxIndexRepository indexRepository) {
    return new CassandraInboxAdapter(repository, indexRepository);
  }

  @Bean
  @ConditionalOnProperty(name = "iobox.dlq.enabled", havingValue = "true")
  public PortDlqRepository portCassandraDlqRepository(CassandraDlqRepository repository, CassandraDlqIndexRepository indexRepository) {
    return new CassandraDlqAdapter(repository, indexRepository);
  }

  @Bean
  @ConditionalOnProperty(name = "iobox.dlq.enabled", havingValue = "false", matchIfMissing = true)
  public PortDlqRepository portCassandraUnenabledDlqRepository() {
    return new CassandraDlqUnenabledAdapter();
  }
}
