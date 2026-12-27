package com.jeremykenedy.starfielddrift;

final class SpaceControls {
  static final String[][] VALUES = {
    {"camera", "Camera travel", "cruise", "cruise|orbit|warp"},
    {"lens", "Field of view", "wide", "cinema|wide|ultrawide"},
    {"nebula", "Nebula intensity", "soft", "off|soft|rich"},
    {"trails", "Star trails", "short", "off|short|long"},
    {"twinkle", "Scintillation", "subtle", "off|subtle|sparkle"},
    {"quality", "Frame rate", "balanced", "eco|balanced|smooth"},
    {"depth", "Field depth", "deep", "shallow|deep|vast"},
    {"bloom", "Star glow", "soft", "off|soft|radiant"}
  };

  private SpaceControls() {}

  static boolean supported(String key, String value) {
    for (String[] row : VALUES)
      if (row[0].equals(key)) {
        for (String candidate : row[3].split("\\|")) if (candidate.equals(value)) return true;
      }
    return false;
  }

  static int index(String key, String value) {
    for (String[] row : VALUES)
      if (row[0].equals(key)) {
        String[] choices = row[3].split("\\|");
        for (int i = 0; i < choices.length; i++) if (choices[i].equals(value)) return i;
        return java.util.Arrays.asList(choices).indexOf(row[2]);
      }
    return 0;
  }
}
