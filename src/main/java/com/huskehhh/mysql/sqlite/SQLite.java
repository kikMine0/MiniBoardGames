/*
 * Decompiled with CFR 0.152.
 */
package com.huskehhh.mysql.sqlite;

import com.huskehhh.mysql.Database;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import xyz.rodeldev.miniboardgames.MBG;

public class SQLite
extends Database {
    private final String dbLocation;

    public SQLite(String string) {
        this.dbLocation = string;
    }

    @Override
    public Connection openConnection() {
        try {
            if (this.checkConnection()) {
                return this.connection;
            }
            File file = new File(this.dbLocation);
            if (!file.exists()) {
                try {
                    file.createNewFile();
                }
                catch (IOException iOException) {
                    MBG.getInstance().getLogger().warning("Unable to create database!");
                }
            }
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection("jdbc:sqlite:" + this.dbLocation);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return this.connection;
    }
}

