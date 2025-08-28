package com.yupi.zoj.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus 配置
 *
 * @author https://github.com/liyupi
 */
@Configuration
@MapperScan("com.yupi.zoj.mapper")
public class MyBatisPlusConfig {

    /**
     * 拦截器配置
     *
     * @return
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件
        /*
        MyBatis-Plus 分页插件主要提供以下功能：
        自动分页处理：
            将 Page 对象作为查询参数传入时，自动进行分页处理
            自动生成 LIMIT 语句，无需手动编写
        分页信息统计：
            自动执行 COUNT 查询统计总记录数
            提供总页数、当前页、每页记录数等分页信息
        多数据库支持：
            支持多种数据库的分页语法
            通过 DbType 指定具体数据库类型
        * */
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}