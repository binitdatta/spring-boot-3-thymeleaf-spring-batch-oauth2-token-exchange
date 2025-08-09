package com.rollingstone.reader;

import com.rollingstone.model.Customer;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.jdbc.core.BeanPropertyRowMapper;

import javax.sql.DataSource;

public class AdHocJdbcCursorItemReader extends JdbcCursorItemReader<Customer> {
    public AdHocJdbcCursorItemReader(DataSource dataSource, String sql) {
        setDataSource(dataSource);
        setSql(sql);
        setRowMapper(new BeanPropertyRowMapper<>(Customer.class));
    }
}

