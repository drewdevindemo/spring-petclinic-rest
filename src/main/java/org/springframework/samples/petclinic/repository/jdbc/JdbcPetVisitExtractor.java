/*
 * Copyright 2002-2015 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.repository.jdbc;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.samples.petclinic.model.Visit;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * {@link ResultSetExtractor} implementation that reconstructs the one-to-many
 * relationship between a {@link JdbcPet} and its {@link Visit}s from a joined,
 * primary-key ordered result set.
 * <p>
 * This is a self-contained replacement for the {@code OneToManyResultSetExtractor}
 * previously provided by the (now removed) Spring Data JDBC Extensions project.
 */
public class JdbcPetVisitExtractor implements ResultSetExtractor<List<JdbcPet>> {

    private final RowMapper<JdbcPet> rootMapper = new JdbcPetRowMapper();

    private final RowMapper<Visit> childMapper = new JdbcVisitRowMapper();

    @Override
    public List<JdbcPet> extractData(ResultSet rs) throws SQLException, DataAccessException {
        List<JdbcPet> results = new ArrayList<>();
        int row = 0;
        boolean more = rs.next();
        if (more) {
            row++;
        }
        while (more) {
            Integer primaryKey = mapPrimaryKey(rs);
            JdbcPet root = rootMapper.mapRow(rs, row);
            Integer currentKey = primaryKey;
            while (more && currentKey != null && currentKey.equals(primaryKey)) {
                if (mapForeignKey(rs) != null) {
                    Visit child = childMapper.mapRow(rs, row);
                    addChild(root, child);
                }
                more = rs.next();
                if (more) {
                    row++;
                    currentKey = mapPrimaryKey(rs);
                }
            }
            results.add(root);
        }
        return results;
    }

    protected Integer mapPrimaryKey(ResultSet rs) throws SQLException {
        return rs.getInt("pets_id");
    }

    protected Integer mapForeignKey(ResultSet rs) throws SQLException {
        if (rs.getObject("visits_pet_id") == null) {
            return null;
        } else {
            return rs.getInt("visits_pet_id");
        }
    }

    protected void addChild(JdbcPet root, Visit child) {
        root.addVisit(child);
    }
}
