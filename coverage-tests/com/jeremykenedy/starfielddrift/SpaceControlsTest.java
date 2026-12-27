package com.jeremykenedy.starfielddrift;

import static org.junit.Assert.*;

import org.junit.Test;

public class SpaceControlsTest {
  @Test
  public void publishedControlsAcceptTheirChoicesAndRejectInvalidInput() {
    for (String[] row : SpaceControls.VALUES) {
      String[] choices = row[3].split("\\|");
      for (int i = 0; i < choices.length; i++) {
        assertTrue(SettingsValues.isSupported(row[0], choices[i]));
        assertEquals(i, SpaceControls.index(row[0], choices[i]));
      }
      assertFalse(SettingsValues.isSupported(row[0], "unsupported"));
      assertEquals(SpaceControls.index(row[0], row[2]), SpaceControls.index(row[0], "unsupported"));
    }
    assertFalse(SpaceControls.supported("other", "on"));
    assertEquals(0, SpaceControls.index("other", "on"));
  }
}
