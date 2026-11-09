package com.ruoyi.workflow.config;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

/**
 * WfSchemaValidator 启动索引校验特征测试
 */
class WfSchemaValidatorTest {

    private DataSource dataSourceWith(boolean h2, boolean hasIndex) throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.next()).thenReturn(hasIndex);
        when(rs.getString("INDEX_NAME")).thenReturn("uk_business");

        DatabaseMetaData meta = mock(DatabaseMetaData.class);
        when(meta.getDatabaseProductName()).thenReturn(h2 ? "H2" : "MySQL");
        when(meta.getIndexInfo(anyString(), any(), anyString(), anyBoolean(), anyBoolean())).thenReturn(rs);

        Connection connection = mock(Connection.class);
        when(connection.getMetaData()).thenReturn(meta);
        when(connection.getCatalog()).thenReturn("ry-cloud");

        DataSource dataSource = mock(DataSource.class);
        when(dataSource.getConnection()).thenReturn(connection);
        return dataSource;
    }

    @Test
    void testMissingUniqueIndexFailsFast() throws Exception {
        WfSchemaValidator validator = new WfSchemaValidator(dataSourceWith(false, false));
        setEnabled(validator, true);

        assertThatThrownBy(() -> validator.run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("uk_business");
    }

    @Test
    void testH2SkipsValidation() throws Exception {
        WfSchemaValidator validator = new WfSchemaValidator(dataSourceWith(true, false));
        setEnabled(validator, true);

        assertThatCode(() -> validator.run(null)).doesNotThrowAnyException();
    }

    @Test
    void testDisabledSkipsValidation() throws Exception {
        WfSchemaValidator validator = new WfSchemaValidator(dataSourceWith(false, false));
        setEnabled(validator, false);

        assertThatCode(() -> validator.run(null)).doesNotThrowAnyException();
    }

    private void setEnabled(WfSchemaValidator validator, boolean enabled) throws Exception {
        java.lang.reflect.Field field = WfSchemaValidator.class.getDeclaredField("enabled");
        field.setAccessible(true);
        field.set(validator, enabled);
    }
}
