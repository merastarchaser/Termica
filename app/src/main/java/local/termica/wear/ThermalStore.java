package local.termica.wear;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

final class ThermalStore extends SQLiteOpenHelper {
    record Reading(long id, double celsius, long epochMillis, int offsetSeconds) {
        OffsetDateTime time() {
            return Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.ofTotalSeconds(offsetSeconds));
        }
    }

    private static final String TABLE = "readings";
    private static final String[] COLUMNS = {"id", "celsius", "captured_at", "offset_seconds"};

    ThermalStore(Context context) {
        super(context, "termica.db", null, 1);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE readings (id INTEGER PRIMARY KEY, celsius REAL NOT NULL, "
                + "captured_at INTEGER NOT NULL, offset_seconds INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX by_capture_time ON readings (captured_at DESC, id DESC)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int from, int to) {
        throw new IllegalStateException("No existe una migración para esta versión");
    }

    Reading add(double celsius, Instant instant, ZoneOffset offset) {
        ContentValues values = new ContentValues();
        values.put("celsius", celsius);
        values.put("captured_at", instant.toEpochMilli());
        values.put("offset_seconds", offset.getTotalSeconds());
        long id = getWritableDatabase().insertOrThrow(TABLE, null, values);
        return new Reading(id, celsius, instant.toEpochMilli(), offset.getTotalSeconds());
    }

    Reading find(long id) {
        try (Cursor cursor = getReadableDatabase().query(TABLE, COLUMNS, "id = ?",
                new String[] {Long.toString(id)}, null, null, null)) {
            return cursor.moveToFirst() ? read(cursor) : null;
        }
    }

    List<Reading> page(Reading before, int limit) {
        String filter = before == null ? null : "captured_at < ? OR (captured_at = ? AND id < ?)";
        String[] args = before == null ? null : new String[] {
                Long.toString(before.epochMillis()), Long.toString(before.epochMillis()),
                Long.toString(before.id())
        };
        try (Cursor cursor = getReadableDatabase().query(TABLE, COLUMNS, filter, args, null,
                null, "captured_at DESC, id DESC", Integer.toString(limit))) {
            List<Reading> page = new ArrayList<>();
            while (cursor.moveToNext()) page.add(read(cursor));
            return page;
        }
    }

    private Reading read(Cursor cursor) {
        return new Reading(cursor.getLong(0), cursor.getDouble(1), cursor.getLong(2), cursor.getInt(3));
    }
}
