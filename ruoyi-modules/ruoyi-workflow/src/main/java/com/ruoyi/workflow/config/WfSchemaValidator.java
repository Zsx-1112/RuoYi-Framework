package com.ruoyi.workflow.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时校验 workflow 关键唯一索引是否存在。
 * <p>
 * 防重（uk_business）与归档幂等（uk_instance_id / uk_task_id）依赖唯一索引，
 * 若线上库缺少索引，相关逻辑会静默失效，因此启动即失败并提示执行迁移 SQL。
 *
 * @author ruoyi
 */
@Component
public class WfSchemaValidator implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(WfSchemaValidator.class);

    /**
     * 必须存在的唯一索引：缺失则拒绝启动。
     */
    private static final Map<String, String> REQUIRED_UNIQUE_INDEXES = new LinkedHashMap<>();

    /**
     * 建议存在的普通索引（见 sql/ry_workflow_fix_20260930.sql）：缺失仅告警。
     */
    private static final String[][] RECOMMENDED_INDEXES = {
            {"wf_task", "idx_instance_node_status"},
            {"wf_task", "idx_assignee_status_finish"}
    };

    static {
        REQUIRED_UNIQUE_INDEXES.put("wf_instance", "uk_business");
        REQUIRED_UNIQUE_INDEXES.put("wf_historic_instance", "uk_instance_id");
        REQUIRED_UNIQUE_INDEXES.put("wf_historic_task", "uk_task_id");
        // 并发发布防重版本、BPMN 镜像任务防重均依赖以下唯一索引，缺失会导致静默失效
        REQUIRED_UNIQUE_INDEXES.put("wf_definition", "uk_def_key_version");
        REQUIRED_UNIQUE_INDEXES.put("wf_task", "uk_engine_task");
    }

    private final DataSource dataSource;

    @Value("${wf.schema-validator.enabled:true}")
    private boolean enabled;

    @Value("${security.inner.secret:}")
    private String innerSecret;

    public WfSchemaValidator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        warnIfInnerSecretMissing();
        if (!enabled) {
            return;
        }
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            String product = meta.getDatabaseProductName();
            if (product != null && product.contains("H2")) {
                log.info("Skip workflow schema validation on {}", product);
                return;
            }
            String catalog = connection.getCatalog();
            List<String> missing = new ArrayList<>();
            for (Map.Entry<String, String> entry : REQUIRED_UNIQUE_INDEXES.entrySet()) {
                if (!hasIndex(meta, catalog, entry.getKey(), entry.getValue(), true)) {
                    missing.add(entry.getKey() + "." + entry.getValue());
                }
            }
            if (!missing.isEmpty()) {
                throw new IllegalStateException("Workflow missing required unique indexes: " + missing
                        + ", please execute sql/ry_workflow_fix_20260930.sql before starting");
            }
            List<String> recommended = new ArrayList<>();
            for (String[] entry : RECOMMENDED_INDEXES) {
                if (!hasIndex(meta, catalog, entry[0], entry[1], false)) {
                    recommended.add(entry[0] + "." + entry[1]);
                }
            }
            if (!recommended.isEmpty()) {
                log.warn("Workflow recommended indexes are missing: {} "
                        + "(execute sql/ry_workflow_fix_20260930.sql to fix)", recommended);
            }
            log.info("Workflow schema validation passed");
        } catch (SQLException e) {
            throw new IllegalStateException("Workflow schema validation failed: " + e.getMessage(), e);
        }
    }

    /**
     * 内网共享密钥未配置时告警：@InnerAuth 仅校验网关剥离的 from-source 头，
     * 若服务端口被直连可被伪造，生产应配置 security.inner.secret。
     */
    private void warnIfInnerSecretMissing() {
        if (innerSecret == null || innerSecret.isEmpty()) {
            log.warn("security.inner.secret is empty; @InnerAuth endpoints rely only on the gateway-stripped "
                    + "from-source header. Configure security.inner.secret in production (nacos).");
        }
    }

    private boolean hasIndex(DatabaseMetaData meta, String catalog, String table, String indexName, boolean unique)
            throws SQLException {
        try (ResultSet rs = meta.getIndexInfo(catalog, null, table, unique, true)) {
            while (rs.next()) {
                String name = rs.getString("INDEX_NAME");
                if (indexName.equalsIgnoreCase(name)) {
                    return true;
                }
            }
        }
        return false;
    }
}
