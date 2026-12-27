package com.jeremykenedy.starfielddrift;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.preference.PreferenceManager;

public final class SettingsProvider extends ContentProvider {
  public static final String AUTHORITY = "com.jeremykenedy.starfielddrift.settings";
  private static final int SCHEMA = 1;
  private static final int SETTINGS = 2;
  private static final UriMatcher URI_MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

  static {
    URI_MATCHER.addURI(AUTHORITY, "schema", SCHEMA);
    URI_MATCHER.addURI(AUTHORITY, "settings", SETTINGS);
  }

  @Override
  public boolean onCreate() {
    return true;
  }

  @Override
  public Cursor query(
      Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
    int match = URI_MATCHER.match(uri);
    if (match == SCHEMA) return schemaCursor();
    if (match == SETTINGS) return settingsCursor();
    throw new IllegalArgumentException("Unknown settings URI");
  }

  @Override
  public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
    if (URI_MATCHER.match(uri) != SETTINGS || values == null)
      throw new IllegalArgumentException("Unknown settings URI");
    String key = values.getAsString("key");
    String value = values.getAsString("value");
    if (!SettingsValues.isSupported(key, value))
      throw new IllegalArgumentException("Unsupported setting value");
    Context context = getContext();
    if (context == null) return 0;
    SharedPreferences.Editor editor = PreferenceManager.getDefaultSharedPreferences(context).edit();
    if ("show_clock".equals(key) || "randomize_all".equals(key))
      editor.putBoolean(key, Boolean.parseBoolean(value));
    else editor.putString(key, value);
    editor.apply();
    return 1;
  }

  private Cursor schemaCursor() {
    MatrixCursor cursor =
        new MatrixCursor(
            new String[] {"key", "title", "type", "default", "choices", "randomAllowed"});
    cursor.addRow(
        new Object[] {
          "density",
          "Star density",
          "choice",
          "balanced",
          "sparse|balanced|dense|packed|random",
          true
        });
    cursor.addRow(
        new Object[] {
          "motion", "Drift speed", "choice", "normal", "slow|normal|fast|random", true
        });
    cursor.addRow(
        new Object[] {
          "palette", "Star colors", "choice", "natural", "natural|blue|amber|random", true
        });
    cursor.addRow(
        new Object[] {
          "brightness", "Star brightness", "choice", "standard", "dim|standard|bright|random", true
        });
    cursor.addRow(
        new Object[] {
          "meteors", "Meteors", "choice", "occasional", "off|occasional|frequent|random", true
        });
    cursor.addRow(
        new Object[] {
          "randomize_all",
          "Randomize all settings each start",
          "boolean",
          "false",
          "true|false",
          false
        });
    cursor.addRow(
        new Object[] {"show_clock", "Show clock", "boolean", "false", "true|false", false});
    for (String[] row : SpaceControls.VALUES)
      cursor.addRow(new Object[] {row[0], row[1], "choice", row[2], row[3], false});
    return cursor;
  }

  private Cursor settingsCursor() {
    MatrixCursor cursor = new MatrixCursor(new String[] {"key", "value"});
    SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
    cursor.addRow(new Object[] {"density", preferences.getString("density", "balanced")});
    cursor.addRow(new Object[] {"motion", preferences.getString("motion", "normal")});
    cursor.addRow(new Object[] {"palette", preferences.getString("palette", "natural")});
    cursor.addRow(new Object[] {"brightness", preferences.getString("brightness", "standard")});
    cursor.addRow(new Object[] {"meteors", preferences.getString("meteors", "occasional")});
    cursor.addRow(
        new Object[] {
          "randomize_all", Boolean.toString(preferences.getBoolean("randomize_all", false))
        });
    cursor.addRow(
        new Object[] {"show_clock", Boolean.toString(preferences.getBoolean("show_clock", false))});
    for (String[] row : SpaceControls.VALUES)
      cursor.addRow(new Object[] {row[0], preferences.getString(row[0], row[2])});
    return cursor;
  }

  @Override
  public String getType(Uri uri) {
    int match = URI_MATCHER.match(uri);
    if (match == SCHEMA) return "vnd.android.cursor.dir/vnd.starfield.setting-schema.v1";
    if (match == SETTINGS) return "vnd.android.cursor.dir/vnd.starfield.setting.v1";
    return null;
  }

  @Override
  public Uri insert(Uri uri, ContentValues values) {
    throw new UnsupportedOperationException("Insert is not supported");
  }

  @Override
  public int delete(Uri uri, String selection, String[] selectionArgs) {
    throw new UnsupportedOperationException("Delete is not supported");
  }
}
