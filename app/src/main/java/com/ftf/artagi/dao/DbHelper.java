package com.ftf.artagi.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ftf.artagi.model.User;
import com.ftf.artagi.util.SecurityUtil;

/**
 * Local SQLite database of 9ARTAGI (tables of the Entity-Association model).
 * DAO classes use this helper to read and write data.
 */
public class DbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "artagi.db";
    public static final int DB_VERSION = 2;

    public static final String ADMIN_EMAIL = "admin@9artagi.tn";
    public static final String ADMIN_PASSWORD = "admin123";

    private static final String[] TABLES = {
            "quotations", "purchase_requests", "notifications", "transactions", "contracts",
            "organizations", "payments", "tickets", "ticket_categories", "order_items", "orders",
            "product_variants", "products", "complaints", "news", "players", "matches",
            "competitions", "users"
    };
    private static DbHelper instance;

    public static synchronized DbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DbHelper(context.getApplicationContext());
        }
        return instance;
    }
    private static final String[] SCHEMA = {
            "CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, "
                    + "email TEXT NOT NULL UNIQUE, phone TEXT, password_hash TEXT NOT NULL, "
                    + "role TEXT NOT NULL, active INTEGER NOT NULL DEFAULT 1, "
                    + "created_at TEXT DEFAULT CURRENT_TIMESTAMP)",

            "CREATE TABLE competitions (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, "
                    + "season TEXT)",

            "CREATE TABLE matches (id INTEGER PRIMARY KEY AUTOINCREMENT, competition TEXT, "
                    + "home_team TEXT NOT NULL, away_team TEXT NOT NULL, match_date TEXT NOT NULL, "
                    + "venue TEXT, match_type TEXT DEFAULT 'OFFICIAL', home_score INTEGER, "
                    + "away_score INTEGER, status TEXT DEFAULT 'SCHEDULED', published INTEGER DEFAULT 0)",

            "CREATE TABLE players (id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, "
                    + "position TEXT, birth_date TEXT, club TEXT, shirt_number INTEGER, "
                    + "in_squad INTEGER DEFAULT 0, active INTEGER DEFAULT 1, caps INTEGER DEFAULT 0, goals INTEGER DEFAULT 0)",

            "CREATE TABLE news (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, "
                    + "content TEXT, category TEXT, author_id INTEGER, status TEXT DEFAULT 'DRAFT', "
                    + "published_at TEXT, FOREIGN KEY (author_id) REFERENCES users(id))",

            "CREATE TABLE complaints (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, "
                    + "subject TEXT NOT NULL, message TEXT, status TEXT DEFAULT 'OPEN', "
                    + "assigned_to INTEGER, created_at TEXT DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (user_id) REFERENCES users(id), "
                    + "FOREIGN KEY (assigned_to) REFERENCES users(id))",

            "CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, "
                    + "description TEXT, price REAL NOT NULL, category TEXT, active INTEGER DEFAULT 1)",

            "CREATE TABLE product_variants (id INTEGER PRIMARY KEY AUTOINCREMENT, product_id INTEGER NOT NULL, "
                    + "size TEXT, stock INTEGER NOT NULL DEFAULT 0, "
                    + "FOREIGN KEY (product_id) REFERENCES products(id))",

            "CREATE TABLE orders (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, "
                    + "order_type TEXT NOT NULL, total REAL NOT NULL, status TEXT DEFAULT 'PENDING', "
                    + "created_at TEXT DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (user_id) REFERENCES users(id))",

            "CREATE TABLE order_items (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, "
                    + "variant_id INTEGER NOT NULL, quantity INTEGER NOT NULL, unit_price REAL NOT NULL, "
                    + "FOREIGN KEY (order_id) REFERENCES orders(id), "
                    + "FOREIGN KEY (variant_id) REFERENCES product_variants(id))",

            "CREATE TABLE ticket_categories (id INTEGER PRIMARY KEY AUTOINCREMENT, match_id INTEGER NOT NULL, "
                    + "name TEXT NOT NULL, price REAL NOT NULL, total INTEGER NOT NULL, available INTEGER NOT NULL, "
                    + "FOREIGN KEY (match_id) REFERENCES matches(id))",

            "CREATE TABLE tickets (id INTEGER PRIMARY KEY AUTOINCREMENT, category_id INTEGER NOT NULL, "
                    + "order_id INTEGER, user_id INTEGER NOT NULL, qr_code TEXT UNIQUE, "
                    + "status TEXT DEFAULT 'HELD', held_until TEXT, "
                    + "FOREIGN KEY (category_id) REFERENCES ticket_categories(id), "
                    + "FOREIGN KEY (order_id) REFERENCES orders(id), "
                    + "FOREIGN KEY (user_id) REFERENCES users(id))",

            "CREATE TABLE payments (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, "
                    + "amount REAL NOT NULL, method TEXT, status TEXT DEFAULT 'PENDING', "
                    + "created_at TEXT DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (order_id) REFERENCES orders(id))",

            "CREATE TABLE organizations (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, "
                    + "name TEXT NOT NULL, org_type TEXT NOT NULL, email TEXT, phone TEXT, address TEXT, "
                    + "FOREIGN KEY (user_id) REFERENCES users(id))",

            "CREATE TABLE contracts (id INTEGER PRIMARY KEY AUTOINCREMENT, organization_id INTEGER NOT NULL, "
                    + "title TEXT NOT NULL, start_date TEXT NOT NULL, end_date TEXT NOT NULL, amount REAL, "
                    + "status TEXT DEFAULT 'PENDING', FOREIGN KEY (organization_id) REFERENCES organizations(id))",

            "CREATE TABLE transactions (id INTEGER PRIMARY KEY AUTOINCREMENT, tx_type TEXT NOT NULL, "
                    + "amount REAL NOT NULL, category TEXT, description TEXT, contract_id INTEGER, "
                    + "status TEXT DEFAULT 'PENDING', approved_by INTEGER, "
                    + "created_at TEXT DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (contract_id) REFERENCES contracts(id), "
                    + "FOREIGN KEY (approved_by) REFERENCES users(id))",

            "CREATE TABLE notifications (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, "
                    + "title TEXT NOT NULL, message TEXT, is_read INTEGER DEFAULT 0, "
                    + "created_at TEXT DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (user_id) REFERENCES users(id))",

            "CREATE TABLE purchase_requests (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, "
                    + "description TEXT, status TEXT DEFAULT 'OPEN', created_by INTEGER, "
                    + "created_at TEXT DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (created_by) REFERENCES users(id))",

            "CREATE TABLE quotations (id INTEGER PRIMARY KEY AUTOINCREMENT, request_id INTEGER NOT NULL, "
                    + "supplier_id INTEGER NOT NULL, price REAL NOT NULL, status TEXT DEFAULT 'SUBMITTED', "
                    + "FOREIGN KEY (request_id) REFERENCES purchase_requests(id), "
                    + "FOREIGN KEY (supplier_id) REFERENCES organizations(id))"
    };

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        for (String sql : SCHEMA) {
            db.execSQL(sql);
        }
        seedAdministrator(db);
        SeedData.insert(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        for (String table : TABLES) {
            db.execSQL("DROP TABLE IF EXISTS " + table);
        }
        onCreate(db);
    }

    /** Creates the default administrator account at the first launch. */
    private void seedAdministrator(SQLiteDatabase db) {
        ContentValues v = new ContentValues();
        v.put("full_name", "FTF Administrator");
        v.put("email", ADMIN_EMAIL);
        v.put("phone", "");
        v.put("password_hash", SecurityUtil.sha256(ADMIN_PASSWORD));
        v.put("role", User.ROLE_ADMIN);
        v.put("active", 1);
        db.insert("users", null, v);
    }
}
