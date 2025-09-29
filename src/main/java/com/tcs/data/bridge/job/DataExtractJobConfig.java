package com.tcs.data.bridge.job;

import java.util.Map;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.ColumnMapRowMapper;
import org.springframework.transaction.PlatformTransactionManager;

import com.tcs.data.bridge.config.DataSourceUtil;

@Configuration
public class DataExtractJobConfig {

	@Bean
	public Job dataExtractJob(JobRepository jobRepository, Step step1) {
		return new JobBuilder("dataExtractJob", jobRepository)
				.start(step1)
				.build();
	}

	@Bean
	public Step step1(JobRepository jobRepository, PlatformTransactionManager transactionManager,
			JdbcCursorItemReader<Map<String, Object>> reader, FlatFileItemWriter<Map<String, Object>> writer) {
		return new StepBuilder("step1", jobRepository)
				.<Map<String, Object>, Map<String, Object>>chunk(1000, transactionManager)
				.reader(reader)
				.writer(writer)
				.build();
	}

	/**
	 * Dynamic Reader (uses job params)
	 */
	@Bean
	@StepScope
	public JdbcCursorItemReader<Map<String, Object>> reader(@Value("#{jobParameters['query']}") String query,
			@Value("#{jobParameters['url']}") String url, 
			@Value("#{jobParameters['username']}") String username,
			@Value("#{jobParameters['password']}") String password,
			@Value("#{jobParameters['driver']}") String driver) {

		JdbcCursorItemReader<Map<String, Object>> reader = new JdbcCursorItemReader<>();
		DataSource ds = DataSourceUtil.createDataSource(url, username, password, driver);

		reader.setDataSource(ds);
		reader.setSql(query);
		reader.setRowMapper(new ColumnMapRowMapper()); // returns Map<String,Object>
		return reader;
	}

	/**
	 * Dynamic Writer (writes all columns by extracting keys dynamically)
	 */
	@Bean
	@StepScope
	public FlatFileItemWriter<Map<String, Object>> writer(@Value("#{jobParameters['outputFile']}") String outputFile) {

		return new FlatFileItemWriterBuilder<Map<String, Object>>().name("csvWriter")
				.resource(new FileSystemResource(outputFile)).lineAggregator(item -> {
					// Join values in same order as keys
					return item.values().stream().map(val -> val != null ? val.toString() : "")
							.collect(Collectors.joining(","));
				}).build();
	}
}
