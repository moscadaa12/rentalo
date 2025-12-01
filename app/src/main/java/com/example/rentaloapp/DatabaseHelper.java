package com.example.rentaloapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;
import java.util.ArrayList;

// Clases Modelo (Asumimos que están en archivos separados en el mismo paquete)
import com.example.rentaloapp.Property;
import com.example.rentaloapp.Room;
import com.example.rentaloapp.TenantDetail;
import com.example.rentaloapp.Debtor;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "RentaloApp.db";
    public static final int DATABASE_VERSION = 6;

    // --- Tabla USERS ---
    public static final String TABLE_NAME = "users";
    public static final String COL_1 = "ID";
    public static final String COL_2 = "FULLNAME";
    public static final String COL_3 = "EMAIL";
    public static final String COL_4 = "PASSWORD";
    public static final String COL_5 = "PHONE";
    public static final String COL_6 = "USER_ROLE";

    // --- Tabla PROPERTIES ---
    public static final String PROPERTY_TABLE_NAME = "properties";
    public static final String PROP_COL_1 = "ID";
    public static final String PROP_COL_2 = "USER_ID";
    public static final String PROP_COL_3 = "NAME";
    public static final String PROP_COL_4 = "ADDRESS";
    public static final String PROP_COL_5 = "DESCRIPTION";
    public static final String PROP_COL_6 = "LATITUDE";
    public static final String PROP_COL_7 = "LONGITUDE";

    // --- Tabla ROOMS (Incluyendo STATUS, TENANT_ID, y PAYMENT_DAY) ---
    public static final String ROOM_TABLE_NAME = "rooms";
    public static final String ROOM_COL_1 = "ID";
    public static final String ROOM_COL_2 = "PROPERTY_ID";
    public static final String ROOM_COL_3 = "NAME_NUMBER";
    public static final String ROOM_COL_4 = "RENT_PRICE";
    public static final String ROOM_COL_5 = "STATUS";
    public static final String ROOM_COL_6 = "TENANT_ID";
    public static final String ROOM_COL_7 = "PAYMENT_DAY"; // DÍA DE PAGO

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_2 + " TEXT," +
                COL_3 + " TEXT UNIQUE," +
                COL_4 + " TEXT," +
                COL_5 + " TEXT," +
                COL_6 + " TEXT" +
                ")";
        db.execSQL(CREATE_USER_TABLE);

        String CREATE_PROPERTY_TABLE = "CREATE TABLE " + PROPERTY_TABLE_NAME + " (" +
                PROP_COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                PROP_COL_2 + " INTEGER," +
                PROP_COL_3 + " TEXT," +
                PROP_COL_4 + " TEXT," +
                PROP_COL_5 + " TEXT," +
                PROP_COL_6 + " REAL," +
                PROP_COL_7 + " REAL" +
                ")";
        db.execSQL(CREATE_PROPERTY_TABLE);

        String CREATE_ROOM_TABLE = "CREATE TABLE " + ROOM_TABLE_NAME + " (" +
                ROOM_COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                ROOM_COL_2 + " INTEGER," +
                ROOM_COL_3 + " TEXT," +
                ROOM_COL_4 + " REAL," +
                ROOM_COL_5 + " TEXT DEFAULT 'Disponible'," +
                ROOM_COL_6 + " INTEGER DEFAULT -1," +
                ROOM_COL_7 + " INTEGER DEFAULT 5" + // Día de Pago
                ")";
        db.execSQL(CREATE_ROOM_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + ROOM_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + PROPERTY_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ---------------------- MÉTODOS DE USUARIO (USERS) ------------------------------------

    public boolean insertUser(String fullname, String email, String password, String phone, String userRole) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, fullname);
        contentValues.put(COL_3, email);
        contentValues.put(COL_4, password);
        contentValues.put(COL_5, phone);
        contentValues.put(COL_6, userRole);
        long result = db.insert(TABLE_NAME, null, contentValues);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_1};
        String selection = COL_3 + " = ?" + " AND " + COL_4 + " = ?";
        String[] selectionArgs = {email, password};
        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
        int cursorCount = cursor.getCount();
        cursor.close();
        return cursorCount > 0;
    }

    public String getFullName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_2};
        String selection = COL_3 + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
        String name = null;
        if (cursor.moveToFirst()) {
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_2));
        }
        cursor.close();
        return name;
    }

    public String getRole(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_6};
        String selection = COL_3 + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
        String role = null;
        if (cursor.moveToFirst()) {
            role = cursor.getString(cursor.getColumnIndexOrThrow(COL_6));
        }
        cursor.close();
        return role;
    }

    public long getUserIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_1};
        String selection = COL_3 + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_1));
        }
        cursor.close();
        return userId;
    }

    /**
     * Obtiene una lista de nombres y emails de usuarios con el rol 'Inquilino' para el autocompletado.
     */
    public ArrayList<String> getTenantNamesForAutocomplete() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> tenantList = new ArrayList<>();

        String selectQuery = "SELECT " + COL_2 + ", " + COL_3 +
                " FROM " + TABLE_NAME +
                " WHERE " + COL_6 + " = ?";

        Cursor cursor = db.rawQuery(selectQuery, new String[]{"Inquilino"});

        if (cursor.moveToFirst()) {
            do {
                String fullName = cursor.getString(cursor.getColumnIndexOrThrow(COL_2));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COL_3));
                tenantList.add(fullName + " (" + email + ")");
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tenantList;
    }

    public String getTenantInfoById(long tenantId) {
        if (tenantId == -1) return null;

        SQLiteDatabase db = this.getReadableDatabase();
        String tenantInfo = null;
        String selectQuery = "SELECT " + COL_2 + ", " + COL_3 + " FROM " + TABLE_NAME + " WHERE " + COL_1 + " = " + tenantId;
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            String fullName = cursor.getString(cursor.getColumnIndexOrThrow(COL_2));
            String email = cursor.getString(cursor.getColumnIndexOrThrow(COL_3));
            tenantInfo = fullName + " (" + email + ")";
        }
        cursor.close();
        return tenantInfo;
    }

    /**
     * Obtiene todos los detalles de un usuario a partir de su ID.
     */
    public Cursor getUserDetailsById(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_2, COL_3, COL_5, COL_6};
        String selection = COL_1 + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        return db.query(TABLE_NAME, columns, selection, selectionArgs, null, null, null);
    }

    /**
     * Actualiza el nombre completo y el teléfono del usuario.
     */
    public boolean updateProfile(long userId, String fullName, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_2, fullName);
        contentValues.put(COL_5, phone);

        int result = db.update(TABLE_NAME,
                contentValues,
                COL_1 + " = ?",
                new String[]{String.valueOf(userId)});

        return result > 0;
    }

    /**
     * Verifica la contraseña actual y actualiza la contraseña del usuario con el nuevo valor.
     */
    public boolean updatePassword(long userId, String currentPassword, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();

        String selection = COL_1 + " = ? AND " + COL_4 + " = ?";
        String[] selectionArgs = {String.valueOf(userId), currentPassword};

        Cursor cursor = db.query(TABLE_NAME, null, selection, selectionArgs, null, null, null);

        boolean passwordMatches = cursor != null && cursor.getCount() > 0;

        if (cursor != null) {
            cursor.close();
        }

        if (passwordMatches) {
            ContentValues contentValues = new ContentValues();
            contentValues.put(COL_4, newPassword);

            int result = db.update(TABLE_NAME,
                    contentValues,
                    COL_1 + " = ?",
                    new String[]{String.valueOf(userId)});

            return result > 0;
        } else {
            return false;
        }
    }


    /**
     * Obtiene todos los inquilinos ocupados que pertenecen a propiedades de un dueño específico.
     */
    public ArrayList<TenantDetail> getOccupiedTenantsByOwner(long ownerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<TenantDetail> tenantList = new ArrayList<>();

        // Consulta que une las tres tablas y filtra por el ID del dueño.
        String selectQuery = "SELECT " +
                "T1." + ROOM_COL_3 + ", " +   // 0: Room Name/Number
                "T2." + COL_2 + ", " +        // 1: User Full Name
                "T2." + COL_3 + ", " +        // 2: User Email
                "T2." + COL_5 + ", " +        // 3: User Phone Number
                "T1." + ROOM_COL_7 +          // 4: PAYMENT_DAY
                " FROM " + ROOM_TABLE_NAME + " T1" +
                " INNER JOIN " + TABLE_NAME + " T2" + " ON T1." + ROOM_COL_6 + " = " + "T2." + COL_1 +
                " INNER JOIN " + PROPERTY_TABLE_NAME + " T3" + " ON T1." + ROOM_COL_2 + " = T3." + PROP_COL_1 +
                " WHERE T1." + ROOM_COL_6 + " != -1" +
                " AND T3." + PROP_COL_2 + " = ?";

        String[] selectionArgs = {String.valueOf(ownerId)};

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                try {
                    String roomNumber = cursor.getString(0);
                    String fullName = cursor.getString(1);
                    String email = cursor.getString(2);
                    String phoneNumber = cursor.getString(3);
                    int paymentDay = cursor.getInt(4);

                    TenantDetail tenant = new TenantDetail(
                            fullName,
                            email,
                            phoneNumber,
                            roomNumber,
                            paymentDay
                    );
                    tenantList.add(tenant);
                } catch (Exception e) {
                    // Ignora filas con errores de datos
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tenantList;
    }


    // ---------------------- MÉTODOS DE PROPIEDAD (PROPERTIES) ----------------------------

    public boolean insertProperty(long userId, String name, String address, String description, double latitude, double longitude) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(PROP_COL_2, userId);
        contentValues.put(PROP_COL_3, name);
        contentValues.put(PROP_COL_4, address);
        contentValues.put(PROP_COL_5, description);
        contentValues.put(PROP_COL_6, latitude);
        contentValues.put(PROP_COL_7, longitude);
        long result = db.insert(PROPERTY_TABLE_NAME, null, contentValues);
        return result != -1;
    }

    public ArrayList<Property> getPropertiesByUser(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Property> propertyList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + PROPERTY_TABLE_NAME + " WHERE " + PROP_COL_2 + " = " + userId;
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Property prop = new Property();
                prop.id = cursor.getLong(cursor.getColumnIndexOrThrow(PROP_COL_1));
                prop.name = cursor.getString(cursor.getColumnIndexOrThrow(PROP_COL_3));
                prop.address = cursor.getString(cursor.getColumnIndexOrThrow(PROP_COL_4));
                prop.description = cursor.getString(cursor.getColumnIndexOrThrow(PROP_COL_5));
                prop.latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(PROP_COL_6));
                prop.longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(PROP_COL_7));
                propertyList.add(prop);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return propertyList;
    }

    public int getPropertyCount(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String countQuery = "SELECT COUNT(*) FROM " + PROPERTY_TABLE_NAME + " WHERE " + PROP_COL_2 + " = " + userId;
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // ---------------------- MÉTODOS DE HABITACIÓN (ROOMS) -------------------------------

    public boolean insertRoom(long propertyId, String nameNumber, double rentPrice, int paymentDay) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(ROOM_COL_2, propertyId);
        contentValues.put(ROOM_COL_3, nameNumber);
        contentValues.put(ROOM_COL_4, rentPrice);
        contentValues.put(ROOM_COL_5, "Disponible");
        contentValues.put(ROOM_COL_6, -1);
        contentValues.put(ROOM_COL_7, paymentDay); // Usar el valor dinámico
        long result = db.insert(ROOM_TABLE_NAME, null, contentValues);
        return result != -1;
    }

    /**
     * Obtiene todos los datos de una habitación por su ID.
     */
    public Room getRoomById(long roomId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Room room = null;
        String selectQuery = "SELECT * FROM " + ROOM_TABLE_NAME + " WHERE " + ROOM_COL_1 + " = " + roomId;
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            room = new Room();
            room.id = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_1));
            room.propertyId = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_2));
            room.nameNumber = cursor.getString(cursor.getColumnIndexOrThrow(ROOM_COL_3));
            room.rentPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(ROOM_COL_4));
            room.status = cursor.getString(cursor.getColumnIndexOrThrow(ROOM_COL_5));
            room.tenantId = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_6));
            // Asegurando lectura del día de pago (ROOM_COL_7)
            // Esto requiere que el modelo Room.java tenga el campo public int paymentDay;
            // room.paymentDay = cursor.getInt(cursor.getColumnIndexOrThrow(ROOM_COL_7));
        }
        cursor.close();
        return room;
    }

    public ArrayList<Room> getRoomsByProperty(long propertyId) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Room> roomList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + ROOM_TABLE_NAME + " WHERE " + ROOM_COL_2 + " = " + propertyId;
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Room room = new Room();
                room.id = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_1));
                room.propertyId = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_2));
                room.nameNumber = cursor.getString(cursor.getColumnIndexOrThrow(ROOM_COL_3));
                room.rentPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(ROOM_COL_4));
                room.status = cursor.getString(cursor.getColumnIndexOrThrow(ROOM_COL_5));
                room.tenantId = cursor.getLong(cursor.getColumnIndexOrThrow(ROOM_COL_6));
                // Aquí también debería leerse ROOM_COL_7 si el modelo Room lo tiene
                roomList.add(room);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return roomList;
    }

    /**
     * Asigna un inquilino y cambia el estado de la habitación a 'Ocupado'.
     */
    public boolean assignTenantToRoom(long roomId, long tenantId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(ROOM_COL_6, tenantId);
        contentValues.put(ROOM_COL_5, status);

        long result = db.update(ROOM_TABLE_NAME, contentValues, ROOM_COL_1 + " = ?",
                new String[]{String.valueOf(roomId)});

        return result > 0;
    }

    /**
     * Actualiza el precio de alquiler para una habitación (usado en modo edición de contrato).
     */
    public boolean updateRoomContractDetails(long roomId, double rentPrice) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(ROOM_COL_4, rentPrice); // Actualiza solo el precio

        long result = db.update(ROOM_TABLE_NAME, contentValues, ROOM_COL_1 + " = ?",
                new String[]{String.valueOf(roomId)});

        return result > 0;
    }

    /**
     * Actualiza el día de pago para una habitación.
     */
    public boolean updateRoomPaymentDay(long roomId, int paymentDay) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(ROOM_COL_7, paymentDay); // Actualiza la nueva columna

        long result = db.update(ROOM_TABLE_NAME, contentValues, ROOM_COL_1 + " = ?",
                new String[]{String.valueOf(roomId)});

        return result > 0;
    }


    /**
     * Libera una habitación, restableciendo el estado a 'Disponible' y el TENANT_ID a -1.
     */
    public boolean freeRoom(long roomId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        // Restablecer los valores
        contentValues.put(ROOM_COL_6, -1); // TENANT_ID = -1 (Sin inquilino)
        contentValues.put(ROOM_COL_5, "Disponible"); // STATUS = Disponible

        long result = db.update(ROOM_TABLE_NAME, contentValues, ROOM_COL_1 + " = ?",
                new String[]{String.valueOf(roomId)});

        return result > 0;
    }
    public ArrayList<Debtor> getPaymentsForDay(int dayOfMonth, long ownerId) {
        ArrayList<Debtor> payments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Consulta CORREGIDA que une HABITACIONES (T1), USUARIOS (T2), y PROPIEDADES (T3)
        String selectQuery = "SELECT " +
                "T1." + ROOM_COL_3 + ", " + // 0: Room Name/Number
                "T1." + ROOM_COL_4 + ", " + // 1: Rent Price
                "T2." + COL_2 + ", " +           // 2: User Full Name
                "T2." + COL_5 + ", " +           // 3: User Phone Number
                "T4." + COL_2 +                  // 4: Owner Full Name (Para el Toast/Lista)
                " FROM " + ROOM_TABLE_NAME + " T1" +
                " INNER JOIN " + TABLE_NAME + " T2" + " ON T1." + ROOM_COL_6 + " = T2." + COL_1 +
                // AÑADIMOS EL JOIN A PROPERTIES Y AL OWNER (T4)
                " INNER JOIN " + PROPERTY_TABLE_NAME + " T3" + " ON T1." + ROOM_COL_2 + " = T3." + PROP_COL_1 +
                " INNER JOIN " + TABLE_NAME + " T4" + " ON T3." + PROP_COL_2 + " = T4." + COL_1 +
                " WHERE T1." + ROOM_COL_7 + " = ?" + // Filtro 1: Día de Pago
                " AND T3." + PROP_COL_2 + " = ?";     // Filtro 2: ID del DUEÑO (FILTRO CRÍTICO)

        String[] selectionArgs = {String.valueOf(dayOfMonth), String.valueOf(ownerId)}; // Ambos filtros
        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                String roomNumber = cursor.getString(0);
                double rentPrice = cursor.getDouble(1);
                String fullName = cursor.getString(2);
                String phoneNumber = cursor.getString(3);
                String ownerName = cursor.getString(4); // Nombre del propietario

                String debtorName = fullName + " (Habitación: " + roomNumber + ")";

                payments.add(new Debtor(
                        debtorName,
                        rentPrice,
                        phoneNumber,
                        ownerName // Pasamos el nombre del propietario
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        return payments;
    }
    public ArrayList<Integer> getActivePaymentDays(long ownerId) {
        ArrayList<Integer> paymentDays = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // CONSULTA DINÁMICA: Obtiene los DÍAS DE PAGO distintos (T1.ROOM_COL_7)
        // Uniendo Habitaciones (T1), Propiedades (T3) y filtrando por el dueño (T3.PROP_COL_2).
        String selectQuery = "SELECT DISTINCT T1." + ROOM_COL_7 +
                " FROM " + ROOM_TABLE_NAME + " T1" +
                " INNER JOIN " + PROPERTY_TABLE_NAME + " T3" + " ON T1." + ROOM_COL_2 + " = T3." + PROP_COL_1 +
                " WHERE T1." + ROOM_COL_6 + " != -1" +       // Debe estar ocupado
                " AND T3." + PROP_COL_2 + " = ?";            // <-- FILTRO CRÍTICO POR DUEÑO

        String[] selectionArgs = {String.valueOf(ownerId)}; // Usamos el ID del dueño como argumento

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                int day = cursor.getInt(0);
                if (day >= 1 && day <= 31) {
                    paymentDays.add(day);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        return paymentDays;
    }
    public int getPaymentDayByTenantId(long tenantId) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Consulta: Buscar en la tabla ROOMS dónde TENANT_ID coincide con el ID del usuario
        String selectQuery = "SELECT " + ROOM_COL_7 +
                " FROM " + ROOM_TABLE_NAME +
                " WHERE " + ROOM_COL_6 + " = ?"; // Filtro por TENANT_ID

        String[] selectionArgs = {String.valueOf(tenantId)};
        // Usamos rawQuery o la versión de query() con la columna específica
        Cursor cursor = db.query(ROOM_TABLE_NAME, new String[]{ROOM_COL_7},
                ROOM_COL_6 + " = ?", selectionArgs, null, null, null);

        int paymentDay = 5; // Valor por defecto si no encuentra un contrato

        if (cursor.moveToFirst()) {
            // Leemos la columna ROOM_COL_7 (Día de Pago)
            paymentDay = cursor.getInt(cursor.getColumnIndexOrThrow(ROOM_COL_7));
        }
        cursor.close();
        return paymentDay;
    }
}