package com.tcs.data.bridge.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.tcs.data.bridge.dto.BusinessAttributeDTO;
import com.tcs.data.bridge.dto.ColumnMetadata;

@Service
public class BusinessAttributeGenerator {

	public List<BusinessAttributeDTO> generateAttributes(List<ColumnMetadata> columns) {
		List<BusinessAttributeDTO> attributes = new ArrayList<>();

		for (ColumnMetadata col : columns) {
			BusinessAttributeDTO attr = new BusinessAttributeDTO();

			// Default display name: Convert column_name → Column Name
			String displayName = Arrays.stream(col.getColumnName().split("_"))
					.map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
					.collect(Collectors.joining(" "));

			attr.setDisplayName(displayName);
			attr.setColumnName(col.getColumnName());
			attr.setDataType(col.getDataType());
			attr.setPrimaryKey(col.isPrimaryKey());

			// Default rules
			attr.setFilterable(true);
			attr.setSelectable(true);

			attributes.add(attr);
		}

		return attributes;
	}
}
