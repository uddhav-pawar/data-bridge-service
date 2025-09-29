package com.tcs.data.bridge.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tcs.data.bridge.dto.QueryRequest;
import com.tcs.data.bridge.dto.QueryRequest.Filter;
import com.tcs.data.bridge.entities.BusinessAttribute;
import com.tcs.data.bridge.entities.DbConnectionConfig;
import com.tcs.data.bridge.entities.EntityMaster;
import com.tcs.data.bridge.entities.EntityRelationship;
import com.tcs.data.bridge.repo.BusinessAttributeRepository;
import com.tcs.data.bridge.repo.DbConnectionConfigRepository;
import com.tcs.data.bridge.repo.EntityMasterRepository;
import com.tcs.data.bridge.repo.EntityRelationshipRepository;

@Service
public class DynamicQueryService {

	@Autowired
	private EntityMasterRepository entityRepo;
	@Autowired
	private BusinessAttributeRepository attrRepo;
	@Autowired
	private EntityRelationshipRepository relRepo;
	@Autowired
	private DbConnectionConfigRepository configRepository;

	public String buildQuery(QueryRequest request) {
		EntityMaster entity = entityRepo.findByEntityName(request.getEntity());

		Optional<DbConnectionConfig> dbConfig = configRepository.findById(Long.valueOf(entity.getDbConfigId()));
		String schemaName = null;
		if(dbConfig.isPresent()) {
			schemaName= dbConfig.get().getSchemaName();
		}
		// SELECT
		List<String> selectCols = request.getSelect().stream()
				.map(attr -> attrRepo.findByDisplayNameAndEntityId(attr, entity.getId()).getColumnName()).toList();
		String selectClause = String.join(", ", selectCols);

		// FROM
		String fromClause = schemaName+"."+entity.getTableName() + " " + entity.getEntityName().toLowerCase().charAt(0);

		// JOINS
		StringBuilder joinClause = new StringBuilder();
		if (request.getJoinEntities() != null) {
			for (String joinEntityName : request.getJoinEntities()) {
				EntityMaster joinEntity = entityRepo.findByEntityName(joinEntityName);
				EntityRelationship rel = relRepo.findByFromEntityIdAndToEntityId(entity.getId(), joinEntity.getId());
				joinClause.append(" ").append(rel.getJoinType()).append(" JOIN ").append(joinEntity.getTableName())
						.append(" ON ").append(rel.getJoinCondition());
			}
		}

		// WHERE
		StringBuilder whereClause = new StringBuilder();
		if (request.getFilters() != null && !request.getFilters().isEmpty()) {
			whereClause.append(" WHERE ");
			List<String> conditions = new ArrayList<>();
			for (Filter f : request.getFilters()) {
				BusinessAttribute attr = attrRepo.findByDisplayNameAndEntityId(f.getAttribute(), entity.getId());
				conditions.add(attr.getColumnName() + " " + f.getOperator() + " '" + f.getValue() + "'");
			}
			whereClause.append(String.join(" AND ", conditions));
		}

		// ORDER BY
		String orderByClause = "";
		if (request.getOrderBy() != null && !request.getOrderBy().isEmpty()) {
			orderByClause = " ORDER BY " + String.join(", ", request.getOrderBy());
		}

		return "SELECT " + selectClause + " FROM " + fromClause + joinClause + whereClause + orderByClause;
	}
}
