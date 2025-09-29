package com.tcs.data.bridge.controller;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tcs.data.bridge.dto.QueryRequest;
import com.tcs.data.bridge.service.DynamicQueryExecutorService;
import com.tcs.data.bridge.service.DynamicQueryService;

@RestController
@RequestMapping("/query")
public class QueryController {

    private final DynamicQueryService dynamicQueryService;
    private final JdbcTemplate jdbcTemplate;
    private final DynamicQueryExecutorService queryExecutor;

    public QueryController(DynamicQueryService dynamicQueryService, JdbcTemplate jdbcTemplate,DynamicQueryExecutorService queryExecutor) {
        this.dynamicQueryService = dynamicQueryService;
        this.jdbcTemplate = jdbcTemplate;
        this.queryExecutor = queryExecutor;
    }

    /**
	 * Run a dynamic query based on QueryRequest configuration
	 * 
	 * @throws SQLException
	 */
    @PostMapping("/run")
    public ResponseEntity<List<Map<String, Object>>> runQuery(@RequestBody QueryRequest request) throws SQLException {
        // Build SQL dynamically
        String sql = dynamicQueryService.buildQuery(request);

        // Execute SQL and return results
//        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql);
        List<Map<String, Object>> result = queryExecutor.executeQuery(request.getEntity(), sql);

        return ResponseEntity.ok(result);
    }

    /**
     * Debug endpoint just to preview the generated SQL without executing
     */
    @PostMapping("/preview")
    public ResponseEntity<String> previewQuery(@RequestBody QueryRequest request) {
        String sql = dynamicQueryService.buildQuery(request);
        return ResponseEntity.ok(sql);
    }
}
