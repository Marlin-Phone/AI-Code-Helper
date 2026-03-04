package com.marlin.aicodehelper.ai.rag;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmbeddingStoreConfig {

    // 使用 @Value 直接读取 YML 中的配置
    @Value("${langchain4j.pgvector.embedding-store.host}")
    private String host;

    @Value("${langchain4j.pgvector.embedding-store.port}")
    private Integer port;

    @Value("${langchain4j.pgvector.embedding-store.user}")
    private String user;

    @Value("${langchain4j.pgvector.embedding-store.password}")
    private String password;

    @Value("${langchain4j.pgvector.embedding-store.database}")
    private String database;

    @Value("${langchain4j.pgvector.embedding-store.table}")
    private String table;

    @Value("${langchain4j.pgvector.embedding-store.dimension}")
    private Integer dimension;

    @Bean
    public EmbeddingStore<TextSegment> pgVectorStore(EmbeddingModel embeddingModel) {
        return PgVectorEmbeddingStore.builder()
                .host(host)         // 直接使用被 @Value 注入的变量
                .port(port)
                .user(user)
                .password(password)
                .database(database)
                .table(table)
                // 同样建议：如果模型存在，优先用模型的维度
                .dimension(embeddingModel != null ? embeddingModel.dimension() : dimension)
                .build();
    }
}