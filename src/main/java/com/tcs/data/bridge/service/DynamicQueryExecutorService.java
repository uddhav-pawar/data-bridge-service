package com.tcs.data.bridge.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tcs.data.bridge.entities.DbConnectionConfig;
import com.tcs.data.bridge.entities.EntityMaster;
import com.tcs.data.bridge.repo.DbConnectionConfigRepository;
import com.tcs.data.bridge.repo.EntityMasterRepository;

@Service
public class DynamicQueryExecutorService {

	@Autowired
	private EntityMasterRepository entityRepo;

	@Autowired
	private DbConnectionConfigRepository configRepository;

	public List<Map<String, Object>> executeQuery(String entityName, String sql) throws SQLException {
		
		EntityMaster entity = entityRepo.findByEntityName(entityName);
		Optional<DbConnectionConfig> config = configRepository.findById(Long.valueOf(entity.getDbConfigId()));
		if (config.isPresent()) {
			String url = config.get().getUrl();
			String username = config.get().getUsername();
			String password = config.get().getPassword();

			try (Connection connection = DriverManager.getConnection(url, username, password);
					PreparedStatement stmt = connection.prepareStatement(sql);
					ResultSet rs = stmt.executeQuery()) {

				List<Map<String, Object>> results = new ArrayList<>();
				ResultSetMetaData rsMeta = rs.getMetaData();
				int colCount = rsMeta.getColumnCount();

				while (rs.next()) {
					Map<String, Object> row = new HashMap<>();
					for (int i = 1; i <= colCount; i++) {
						row.put(rsMeta.getColumnName(i), rs.getObject(i));
					}
					results.add(row);
				}

				return results;
			}

		}
		return null;

	}
}
