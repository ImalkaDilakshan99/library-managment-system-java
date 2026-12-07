package com.library.repository.mysql;

import com.library.model.Member;
import com.library.repository.MemberRepository;
import java.sql.*;
import java.util.*;

public class MemberRepositoryImpl extends JdbcRepositorySupport implements MemberRepository {
    @Override
    public boolean addMember(Member m) {
        return execute("INSERT INTO members(member_id,name,email,phone,address,registered_date) VALUES(?,?,?,?,?,?)",
                m);
    }

    @Override
    public boolean updateMember(Member m) {
        return execute("UPDATE members SET name=?,email=?,phone=?,address=? WHERE member_id=?", m);
    }

    private boolean execute(String sql, Member m) {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (sql.startsWith("INSERT")) {
                p.setString(1, m.getMemberId());
                p.setString(2, m.getName());
                p.setString(3, m.getEmail());
                p.setString(4, m.getPhone());
                p.setString(5, m.getAddress());
                p.setDate(6, java.sql.Date.valueOf(m.getRegisteredDate()));
            } else {
                p.setString(1, m.getName());
                p.setString(2, m.getEmail());
                p.setString(3, m.getPhone());
                p.setString(4, m.getAddress());
                p.setString(5, m.getMemberId());
            }
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            throw databaseError("saving member", e);
        }
    }

    @Override
    public boolean deleteMember(String id) {
        try (Connection c = getConnection();
                PreparedStatement p = c.prepareStatement("DELETE FROM members WHERE member_id=?")) {
            p.setString(1, id);
            return p.executeUpdate() > 0;
        } catch (SQLException e) {
            throw databaseError("deleting member", e);
        }
    }

    @Override
    public Optional<Member> findMemberById(String id) {
        try (Connection c = getConnection();
                PreparedStatement p = c.prepareStatement("SELECT * FROM members WHERE member_id=?")) {
            p.setString(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return Optional.of(new Member(
                            r.getString("member_id"),
                            r.getString("name"),
                            r.getString("email"),
                            r.getString("phone"),
                            r.getString("address"),
                            r.getDate("registered_date").toLocalDate()));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw databaseError("finding member by ID", e);
        }
    }

    @Override
    public List<Member> findAllMembers() {
        return query("SELECT * FROM members ORDER BY name", null);
    }

    @Override
    public List<Member> searchMembers(String k) {
        return query("SELECT * FROM members WHERE name LIKE ? OR email LIKE ? OR phone LIKE ? ORDER BY name", k);
    }

    private List<Member> query(String sql, String key) {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            if (key != null) {
                String v = "%" + key + "%";
                p.setString(1, v);
                if (sql.indexOf('?') > 0 && sql.indexOf('?') != sql.lastIndexOf('?')) {
                    p.setString(2, v);
                    p.setString(3, v);
                }
            }
            try (ResultSet r = p.executeQuery()) {
                List<Member> out = new ArrayList<>();
                while (r.next())
                    out.add(new Member(r.getString("member_id"), r.getString("name"), r.getString("email"),
                            r.getString("phone"), r.getString("address"), r.getDate("registered_date").toLocalDate()));
                return out;
            }
        } catch (SQLException e) {
            throw databaseError("reading members", e);
        }
    }
}
