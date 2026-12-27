package com.jeremykenedy.starfielddrift;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

public final class SettingsActivity extends Activity {
  private SharedPreferences preferences;

  @Override
  public void onCreate(Bundle state) {
    super.onCreate(state);
    preferences = PreferenceManager.getDefaultSharedPreferences(this);
    ScrollView scroll = new ScrollView(this);
    LinearLayout content = new LinearLayout(this);
    content.setOrientation(LinearLayout.VERTICAL);
    content.setPadding(56, 32, 56, 32);
    scroll.addView(content);
    TextView title = new TextView(this);
    title.setText("Starfield Drift settings");
    title.setTextSize(28);
    title.setPadding(0, 0, 0, 20);
    content.addView(title);
    Button preview = new Button(this);
    preview.setText("Preview animation");
    preview.setOnClickListener(
        new View.OnClickListener() {
          @Override
          public void onClick(View view) {
            startActivity(new Intent(SettingsActivity.this, PreviewActivity.class));
          }
        });
    content.addView(preview);
    addChoice(
        content,
        "Star density",
        "density",
        new String[] {"sparse", "balanced", "dense", "packed", "random"},
        new String[] {"Sparse", "Balanced", "Dense", "Packed", "Random"},
        "balanced");
    addChoice(
        content,
        "Drift speed",
        "motion",
        new String[] {"slow", "normal", "fast", "random"},
        new String[] {"Slow", "Natural", "Fast", "Random"},
        "normal");
    addChoice(
        content,
        "Star colors",
        "palette",
        new String[] {"natural", "blue", "amber", "random"},
        new String[] {"Natural", "Cool blue", "Warm amber", "Random"},
        "natural");
    addChoice(
        content,
        "Star brightness",
        "brightness",
        new String[] {"dim", "standard", "bright", "random"},
        new String[] {"Dim", "Standard", "Bright", "Random"},
        "standard");
    addChoice(
        content,
        "Meteors",
        "meteors",
        new String[] {"off", "occasional", "frequent", "random"},
        new String[] {"Off", "Occasional", "Frequent", "Random"},
        "occasional");
    for (String[] row : SpaceControls.VALUES) {
      String[] values = row[3].split("\\|");
      String[] labels = values.clone();
      for (int i = 0; i < labels.length; i++)
        labels[i] =
            labels[i].substring(0, 1).toUpperCase(java.util.Locale.ROOT) + labels[i].substring(1);
      addChoice(content, row[1], row[0], values, labels, row[2]);
    }
    CheckBox showClock = new CheckBox(this);
    showClock.setText("Show clock");
    showClock.setTextSize(18);
    showClock.setChecked(preferences.getBoolean("show_clock", false));
    showClock.setOnCheckedChangeListener(
        new android.widget.CompoundButton.OnCheckedChangeListener() {
          @Override
          public void onCheckedChanged(android.widget.CompoundButton button, boolean checked) {
            preferences.edit().putBoolean("show_clock", checked).apply();
          }
        });
    content.addView(showClock);
    CheckBox randomize = new CheckBox(this);
    randomize.setText("Randomize scene settings each time the screensaver starts");
    randomize.setTextSize(18);
    randomize.setChecked(preferences.getBoolean("randomize_all", false));
    randomize.setOnCheckedChangeListener(
        new android.widget.CompoundButton.OnCheckedChangeListener() {
          @Override
          public void onCheckedChanged(android.widget.CompoundButton button, boolean checked) {
            preferences.edit().putBoolean("randomize_all", checked).apply();
          }
        });
    content.addView(randomize);
    setContentView(scroll);
  }

  private void addChoice(
      LinearLayout content,
      String title,
      String key,
      String[] values,
      String[] labels,
      String fallback) {
    TextView label = new TextView(this);
    label.setText(title);
    label.setTextSize(18);
    label.setPadding(0, 16, 0, 4);
    content.addView(label);
    Spinner spinner = new Spinner(this);
    spinner.setFocusable(true);
    spinner.setFocusableInTouchMode(true);
    spinner.setGravity(Gravity.CENTER_VERTICAL);
    ArrayAdapter<String> adapter =
        new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    spinner.setAdapter(adapter);
    String selected = preferences.getString(key, fallback);
    int selection = 0;
    for (int i = 0; i < values.length; i++) if (values[i].equals(selected)) selection = i;
    spinner.setSelection(selection);
    spinner.setOnItemSelectedListener(
        new android.widget.AdapterView.OnItemSelectedListener() {
          @Override
          public void onItemSelected(
              android.widget.AdapterView<?> parent, View view, int position, long id) {
            preferences.edit().putString(key, values[position]).apply();
          }

          @Override
          public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    content.addView(spinner);
  }
}
