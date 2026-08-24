package com.senai.suporte.suporte.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.vendor.Database;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

/**
 * CONFIGURAÇÃO DO BANCO DE DADOS
 *
 * Esta classe substitui as propriedades de banco do application.properties.
 *
 * @Configuration → diz ao Spring que esta classe declara @Beans.
 *                  É equivalente a um arquivo XML de configuração,
 *                  mas escrito em Java puro.
 *
 * @Bean          → cada método anotado com @Bean registra um objeto
 *                  gerenciado pelo Spring (o "container IoC").
 *                  O Spring cria esses objetos uma vez e os injeta
 *                  onde forem necessários (@Autowired).
 */
@Configuration
public class DataConfiguration {

    /**
     * BEAN: DataSource
     *
     * Define COMO o Spring se conecta ao banco de dados.
     * O DataSource é o ponto de partida de toda comunicação com o MySQL.
     *
     * DriverManagerDataSource → implementação simples, sem pool de conexões.
     * Ideal para aprendizado pois o comportamento é transparente.
     *
     * Em produção substituiríamos por HikariDataSource (pool de conexões),
     * mas para fins didáticos esta versão é mais fácil de entender.
     */
    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();

        // Driver JDBC do MySQL 8 — classe que "sabe falar" com o MySQL
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");

        // URL de conexão: jdbc:mysql://host:porta/nome_do_banco
        // Troque "suporte" pelo nome do seu banco e a senha abaixo
        dataSource.setUrl("jdbc:mysql://localhost:3306/suporte?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Sao_Paulo");

        dataSource.setUsername("root");
        dataSource.setPassword("senai@126"); // troque pela sua senha

        return dataSource;
    }

    /**
     * BEAN: JpaVendorAdapter
     *
     * Define QUAL implementação JPA será usada.
     * JPA é uma especificação (interface); Hibernate é a implementação.
     *
     * Este bean configura o Hibernate como provedor JPA e informa:
     *   → qual banco de dados está sendo usado (para otimizar o SQL gerado)
     *   → se deve exibir o SQL no console (showSql = true — ótimo para aula!)
     *   → se deve criar/atualizar as tabelas automaticamente (generateDdl)
     *   → qual dialeto usar (MySQL8Dialect = SQL específico para MySQL 8)
     */
    @Bean
    public JpaVendorAdapter jpaVendorAdapter() {
        HibernateJpaVendorAdapter adapter = new HibernateJpaVendorAdapter();

        adapter.setDatabase(Database.MYSQL);

        // true → imprime cada SQL executado no console. Ótimo para depurar!
        adapter.setShowSql(true);

        // true → o Hibernate lê as @Entity e cria/altera as tabelas no banco.
        // Equivalente a spring.jpa.hibernate.ddl-auto=update
        adapter.setGenerateDdl(true);

        adapter.setPrepareConnection(true);

        return adapter;
    }
}
