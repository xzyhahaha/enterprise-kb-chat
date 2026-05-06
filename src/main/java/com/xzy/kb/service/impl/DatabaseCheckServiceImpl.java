package com.xzy.kb.service.impl;

import com.xzy.kb.service.DatabaseCheckService;
import com.xzy.kb.vo.DatabaseCheckVO;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Statement;
import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DatabaseCheckServiceImpl implements DatabaseCheckService {

    private final DataSource dataSource;
    private final DataSourceProperties dataSourceProperties;

    public DatabaseCheckServiceImpl(DataSource dataSource, DataSourceProperties dataSourceProperties) {
        this.dataSource = dataSource;
        this.dataSourceProperties = dataSourceProperties;
    }

    @Override
    public DatabaseCheckVO check() {
        long start = System.nanoTime();
        String url = dataSourceProperties.getUrl();
        String username = dataSourceProperties.getUsername();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("SELECT 1");
            DatabaseMetaData metadata = connection.getMetaData();
            return DatabaseCheckVO.available(
                    "数据库连接可用",
                    url,
                    username,
                    metadata.getDatabaseProductName() + " " + metadata.getDatabaseProductVersion(),
                    elapsedMs(start));
        } catch (Exception ex) {
            return DatabaseCheckVO.unavailable(
                    "数据库连接失败：" + conciseMessage(ex),
                    url,
                    username,
                    elapsedMs(start));
        }
    }

    private long elapsedMs(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    private String conciseMessage(Throwable throwable) {
        Throwable current = throwable;
        String message = null;
        while (current != null) {
            if (StringUtils.hasText(current.getMessage())) {
                message = current.getMessage();
            }
            current = current.getCause();
        }
        if (!StringUtils.hasText(message)) {
            message = throwable.getClass().getSimpleName();
        }
        return message.length() <= 300 ? message : message.substring(0, 300);
    }
}
