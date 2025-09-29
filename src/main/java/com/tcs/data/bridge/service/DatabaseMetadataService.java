package com.tcs.data.bridge.service;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.tcs.data.bridge.dto.BusinessAttributeDTO;
import com.tcs.data.bridge.dto.ColumnMetadata;
import com.tcs.data.bridge.entities.DbConnectionConfig;

@Service
public class DatabaseMetadataService {

	private final BusinessAttributeGenerator attributeGenerator;

	public DatabaseMetadataService(BusinessAttributeGenerator attributeGenerator) {
		this.attributeGenerator = attributeGenerator;
	}

	public Map<String, List<BusinessAttributeDTO>> getTablesWithAttributes(DbConnectionConfig config) {
		Map<String, List<BusinessAttributeDTO>> result = new HashMap<>();

		try (Connection connection = DriverManager.getConnection(config.getUrl(), config.getUsername(),
				config.getPassword())) {

			DatabaseMetaData metaData = connection.getMetaData();
			ResultSet tablesRs = metaData.getTables(config.getSchemaName(), null, "%", new String[]{"TABLE"});

			while (tablesRs.next()) {
				String tableName = tablesRs.getString("TABLE_NAME");
				List<ColumnMetadata> columns = new ArrayList<>();

				// Primary Keys
				Set<String> primaryKeys = new HashSet<>();
				ResultSet pkRs = metaData.getPrimaryKeys(null, config.getSchemaName(), tableName);
				while (pkRs.next()) {
					primaryKeys.add(pkRs.getString("COLUMN_NAME"));
				}

				// Columns
				ResultSet columnsRs = metaData.getColumns(null, config.getSchemaName(), tableName, "%");
				while (columnsRs.next()) {
					String columnName = columnsRs.getString("COLUMN_NAME");
					String dataType = columnsRs.getString("TYPE_NAME");
					boolean isNullable = "YES".equals(columnsRs.getString("IS_NULLABLE"));
					boolean isPrimaryKey = primaryKeys.contains(columnName);

					ColumnMetadata column = new ColumnMetadata();
					column.setColumnName(columnName);
					column.setDataType(dataType);
					column.setNullable(isNullable);
					column.setPrimaryKey(isPrimaryKey);

					columns.add(column);
				}

				// Generate default business attributes
				List<BusinessAttributeDTO> attrs = attributeGenerator.generateAttributes(columns);
				result.put(tableName, attrs);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}
}
