package com.ltdd.sqlitedemo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class MyDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "contact_db";
    private static final int DB_VERSION = 1;

    private static final String CONTACT_TBL = "Contact";
    private static final String ID_COL = "id";
    private static final String NAME_COL = "name";
    private static final String PHONE_COL = "phone_number";

    public MyDBHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + CONTACT_TBL + " ("
                + ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + NAME_COL + " TEXT, "
                + PHONE_COL + " TEXT)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + CONTACT_TBL);
        onCreate(db);
    }

    public void addContact(Contact contact) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(NAME_COL, contact.getName());
        values.put(PHONE_COL, contact.getPhoneNumber());

        db.insert(CONTACT_TBL, null, values);
        db.close();
    }

    public ArrayList<Contact> getAllContacts() {
        ArrayList<Contact> contactList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + CONTACT_TBL, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(ID_COL));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(NAME_COL));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(PHONE_COL));

                contactList.add(new Contact(id, name, phone));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return contactList;
    }



    public void deleteContact(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(CONTACT_TBL, ID_COL + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void updateContact(Contact contact) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(NAME_COL, contact.getName());
        values.put(PHONE_COL, contact.getPhoneNumber());

        db.update(CONTACT_TBL, values, ID_COL + "=?", new String[]{String.valueOf(contact.getId())});
        db.close();
    }
}
