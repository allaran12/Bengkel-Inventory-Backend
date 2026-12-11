package com.bengkel.inventory.module.report.repository;

import com.bengkel.inventory.common.response.PageResponse;
import java.util.List;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReportRepository {
    private final NamedParameterJdbcTemplate jdbc;
    public ReportRepository(NamedParameterJdbcTemplate jdbc) { this.jdbc=jdbc; }

    public <T> PageResponse<T> page(String select,String where,MapSqlParameterSource params,
            RowMapper<T> mapper,String order,String sort,int page,int size) {
        long total=jdbc.queryForObject("select count(*) from ("+select+where+") report_rows",params,Long.class);
        List<T> rows=jdbc.query(select+where+" order by "+order+" limit :limit offset :offset",
                params.addValue("limit",size).addValue("offset",(long)page*size),mapper);
        return new PageResponse<>(rows,page,size,total,(int)Math.ceil((double)total/size),sort);
    }

    public <T> List<T> all(String select,String where,MapSqlParameterSource params,RowMapper<T> mapper,String order) {
        return jdbc.query(select+where+" order by "+order+" desc",params,mapper);
    }
}
