package com.domino.config;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * MyBatis配置类
 * 配置MyBatis的相关设置
 */
@Configuration
@MapperScan("com.domino.mapper") // 扫描Mapper接口所在的包
public class MyBatisConfig {
    
    /**
     * 配置SqlSessionFactory
     * @param dataSource 数据源
     * @return SqlSessionFactory实例
     * @throws Exception 配置异常
     */
    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        
        // 设置实体类别名包
        factoryBean.setTypeAliasesPackage("com.domino.entity");
        
        // 设置Mapper XML文件路径
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath:mapper/*.xml");
        factoryBean.setMapperLocations(resources);
        
        // 配置MyBatis属性
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        
        // 启用驼峰命名映射
        configuration.setMapUnderscoreToCamelCase(true);
        
        // 启用缓存
        configuration.setCacheEnabled(true);
        
        // 启用懒加载
        configuration.setLazyLoadingEnabled(true);
        
        // 积极懒加载
        configuration.setAggressiveLazyLoading(false);
        
        // 设置默认执行器类型
        configuration.setDefaultExecutorType(org.apache.ibatis.session.ExecutorType.REUSE);
        
        factoryBean.setConfiguration(configuration);
        
        return factoryBean.getObject();
    }
}