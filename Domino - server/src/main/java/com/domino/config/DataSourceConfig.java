package com.domino.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 * 数据源配置类
 * 配置Druid连接池
 */
@Configuration
public class DataSourceConfig {
    
    /**
     * 配置Druid数据源
     * @return DruidDataSource实例
     */
    @Bean
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource dataSource() throws SQLException {
        DruidDataSource dataSource = new DruidDataSource();
        
        // 配置连接池参数
        dataSource.setInitialSize(5);                   // 初始化连接数
        dataSource.setMinIdle(5);                       // 最小空闲连接数
        dataSource.setMaxActive(20);                    // 最大活跃连接数
        dataSource.setMaxWait(60000);                   // 获取连接时的最大等待时间（毫秒）
        dataSource.setTimeBetweenEvictionRunsMillis(60000); // 配置间隔多久才进行一次检测，检测需要关闭的空闲连接（毫秒）
        dataSource.setMinEvictableIdleTimeMillis(300000);   // 配置一个连接在池中最小生存的时间（毫秒）
        dataSource.setValidationQuery("SELECT 1 FROM DUAL"); // 用来检测连接是否有效的SQL
        dataSource.setTestWhileIdle(true);              // 申请连接的时候检测
        dataSource.setTestOnBorrow(false);              // 申请连接时执行validationQuery检测连接是否有效，建议设置为false
        dataSource.setTestOnReturn(false);              // 归还连接时执行validationQuery检测连接是否有效，建议设置为false
        dataSource.setPoolPreparedStatements(true);     // 打开PSCache
        dataSource.setMaxPoolPreparedStatementPerConnectionSize(20); // 配置PSCache大小
        
        // wall 会拦截 H2 的部分 DDL（如 CREATE INDEX IF NOT EXISTS），导致初始化失败
        dataSource.setFilters("stat,log4j2");
        
        return dataSource;
    }
}