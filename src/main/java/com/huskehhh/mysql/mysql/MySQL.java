/*
 * Decompiled with CFR 0.152.
 */
package com.huskehhh.mysql.mysql;

import com.huskehhh.mysql.Database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQL
extends Database {
    private final String user;
    private final String database;
    private final String password;
    private final String port;
    private final String hostname;
    private final String suffix;

    public MySQL(String string, String string2, String string3, String string4, String string5) {
        this(string, string2, null, string3, string4, string5);
    }

    public MySQL(String string, String string2, String string3, String string4, String string5, String string6) {
        this.hostname = string;
        this.port = string2;
        this.database = string3;
        this.user = string4;
        this.password = string5;
        this.suffix = string6;
    }

    @Override
    public Connection openConnection() {
        try {
            if (this.checkConnection()) {
                return this.connection;
            }
            String string = "jdbc:mysql://" + this.hostname + ":" + this.port;
            if (this.database != null) {
                string = string + "/" + this.database + this.suffix;
            }
            Class.forName("com.mysql.jdbc.Driver");
            this.connection = DriverManager.getConnection(string, this.user, this.password);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return this.connection;
    }
}

