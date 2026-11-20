
package ca.umanitoba.comp3350.cashyy.business;

import android.content.Context;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory;

import ca.umanitoba.comp3350.cashyy.persistence.databases.ExpenseSQL;

public class ExpenseDatabaseHelper {

    private static final String DATABASE_NAME = "cashyy.db";
    private static final int DATABASE_VERSION = 1;

    private final SupportSQLiteOpenHelper helper;

    public ExpenseDatabaseHelper(Context context) {
        SupportSQLiteOpenHelper.Configuration configuration =
                SupportSQLiteOpenHelper.Configuration.builder(context)
                        .name(DATABASE_NAME)
                        .callback(new SupportSQLiteOpenHelper.Callback(DATABASE_VERSION) {
                            @Override
                            public void onCreate(SupportSQLiteDatabase db) {
                                db.execSQL(ExpenseSQL.CREATE_TABLE);
                            }

                            @Override
                            public void onUpgrade(
                                    SupportSQLiteDatabase db,
                                    int oldVersion,
                                    int newVersion
                            ) {
                                // Add database migrations here when needed.
                            }
                        })
                        .build();

        helper = new FrameworkSQLiteOpenHelperFactory()
                .create(configuration);
    }

    public SupportSQLiteDatabase getWritableDatabase() {
        return helper.getWritableDatabase();
    }

    public SupportSQLiteDatabase getReadableDatabase() {
        return helper.getReadableDatabase();
    }

    public void close() {
        helper.close();
    }
}
