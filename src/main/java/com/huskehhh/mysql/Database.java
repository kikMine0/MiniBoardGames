/*
 * Decompiled with CFR 0.152.
 */
package com.huskehhh.mysql;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class Database {
    protected Connection connection = null;

    protected Database() {
    }

    public abstract Connection openConnection();

    public boolean checkConnection() throws SQLException {
        return this.connection != null && !this.connection.isClosed();
    }

    public Connection getConnection() {
        return this.connection;
    }

    public boolean closeConnection() throws SQLException {
        if (this.connection == null) {
            return false;
        }
        this.connection.close();
        return true;
    }

    public ResultSet querySQL(String string) throws SQLException {
        this.openConnection();
        Statement statement = this.connection.createStatement();
        ResultSet resultSet = statement.executeQuery(string);
        return resultSet;
    }

    public int updateSQL(String string) throws SQLException {
        if (!this.checkConnection()) {
            this.openConnection();
        }
        Statement statement = this.connection.createStatement();
        int n = statement.executeUpdate(string);
        return n;
    }
}

