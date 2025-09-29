package com.tcs.data.bridge.controller;

import java.util.Optional;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tcs.data.bridge.dto.QueryRequest;
import com.tcs.data.bridge.entities.DbConnectionConfig;
import com.tcs.data.bridge.entities.EntityMaster;
import com.tcs.data.bridge.repo.DbConnectionConfigRepository;
import com.tcs.data.bridge.repo.EntityMasterRepository;
import com.tcs.data.bridge.service.DynamicQueryService;

@RestController
@RequestMapping("/extract")
public class ExtractController {

	private final JobLauncher jobLauncher;
	private final Job job;
	private final DynamicQueryService dynamicQueryService;

	@Autowired
	private EntityMasterRepository entityRepo;

	@Autowired
	private DbConnectionConfigRepository configRepository;

	public ExtractController(JobLauncher jobLauncher, Job job, DynamicQueryService dynamicQueryService) {
		this.jobLauncher = jobLauncher;
		this.job = job;
		this.dynamicQueryService = dynamicQueryService;
	}

	@PostMapping
	public ResponseEntity<String> extract(@RequestBody QueryRequest request) throws Exception {

		String sql = dynamicQueryService.buildQuery(request);

		EntityMaster entity = entityRepo.findByEntityName(request.getEntity());
		Optional<DbConnectionConfig> config = configRepository.findById(Long.valueOf(entity.getDbConfigId()));
		if (config.isPresent()) {
			DbConnectionConfig dbConfig = config.get();
			String outputFile = "output_" + System.currentTimeMillis() + ".csv";

			JobParameters params = new JobParametersBuilder().addString("url", dbConfig.getUrl())
					.addString("username", dbConfig.getUsername()).addString("password", dbConfig.getPassword())
					.addString("driver", getDriverFromUrl(dbConfig.getUrl())).addString("query", sql)
					.addString("outputFile", outputFile).addLong("time", System.currentTimeMillis()).toJobParameters();

			jobLauncher.run(job, params);
			return ResponseEntity.ok("Extraction started. Output -> " + outputFile);
		}else {
			throw new IllegalArgumentException("Db configuration is not present for request.");
		}
	}

	public static String getDriverFromUrl(String url) {
		if (url.startsWith("jdbc:mysql:"))
			return "com.mysql.cj.jdbc.Driver";
		if (url.startsWith("jdbc:postgresql:"))
			return "org.postgresql.Driver";
		if (url.startsWith("jdbc:oracle:"))
			return "oracle.jdbc.OracleDriver";
		if (url.startsWith("jdbc:sqlserver:"))
			return "com.microsoft.sqlserver.jdbc.SQLServerDriver";
		throw new IllegalArgumentException("Unsupported DB URL: " + url);
	}

}
