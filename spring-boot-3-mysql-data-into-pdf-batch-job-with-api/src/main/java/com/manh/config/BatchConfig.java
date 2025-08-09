//package com.manh.config;
//
//import com.manh.model.Customer;
//import com.manh.reader.AdHocJdbcCursorItemReader;
//import com.manh.writer.PdfCustomerWriter;
//import org.springframework.batch.core.Job;
//import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
//import org.springframework.batch.core.configuration.annotation.StepScope;
//import org.springframework.batch.item.ItemReader;
//import org.springframework.batch.item.ItemWriter;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import javax.sql.DataSource;
//
//@Configuration
//@EnableBatchProcessing
//public class BatchConfig {
//
//    @Autowired
//    private JobBuilderFactory jobBuilderFactory;
//    @Autowired private StepBuilderFactory stepBuilderFactory;
//
//    @Bean
//    public Job customerReportJob(Step generatePdfStep) {
//        return jobBuilderFactory.get("customerReportJob")
//                .start(generatePdfStep)
//                .build();
//    }
//
//    @Bean
//    public Step generatePdfStep(
//            ItemReader<Customer> reader,
//            ItemWriter<Customer> writer
//    ) {
//        return stepBuilderFactory.get("generatePdfStep")
//                .<Customer, Customer>chunk(100)
//                .reader(reader)
//                .writer(writer)
//                .build();
//    }
//
//    @Bean
//    @StepScope
//    public ItemReader<Customer> customerReader(
//            @Value("#{jobParameters['query']}") String query,
//            DataSource dataSource) {
//        return new AdHocJdbcCursorItemReader(dataSource, query);
//    }
//
//    @Bean
//    @StepScope
//    public ItemWriter<Customer> customerWriter(
//            @Value("#{jobParameters['outputPath']}") String outputPath) {
//        return new PdfCustomerWriter(outputPath);
//    }
//
//}
//

package com.manh.config;

import com.manh.model.Customer;
import com.manh.reader.AdHocJdbcCursorItemReader;
import com.manh.writer.PdfCustomerWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.builder.JobBuilderHelper;
//import org.springframework.batch.core.job.builder.JobBuilderSupport;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.builder.StepBuilderHelper;
//import org.springframework.batch.core.step.builder.StepBuilderSupport;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.transaction.PlatformTransactionManager;

import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.transaction.PlatformTransactionManager;


import javax.sql.DataSource;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

    @Bean
    public Job customerReportJob(JobRepository jobRepository, Step generatePdfStep) {
        return new JobBuilder("customerReportJob", jobRepository)
                .start(generatePdfStep)
                .build();
    }

    @Bean
    public Step generatePdfStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ItemReader<Customer> reader,
            ItemWriter<Customer> writer
    ) {
        return new StepBuilder("generatePdfStep", jobRepository)
                .<Customer, Customer>chunk(100, transactionManager)
                .reader(reader)
                .writer(writer)
                .build();
    }

//    @Bean
//    @StepScope
//    public ItemReader<Customer> customerReader(
//            @Value("#{jobParameters['query']}") String query,
//            DataSource dataSource) {
//        return new AdHocJdbcCursorItemReader(dataSource, query);
//    }



    @Bean
    @StepScope
    public JdbcCursorItemReader<Customer> customerReader(
            @Value("#{jobParameters['query']}") String query,
            DataSource dataSource) {

        return new JdbcCursorItemReaderBuilder<Customer>()
                .name("customerReader")
                .dataSource(dataSource)
                .sql(query)
                .rowMapper(new BeanPropertyRowMapper<>(Customer.class))
                .build();
    }


    @Bean
    @StepScope
    public ItemWriter<Customer> customerWriter(
            @Value("#{jobParameters['outputPath']}") String outputPath) {
        return new PdfCustomerWriter(outputPath);
    }

}

