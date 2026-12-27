package com.jeremykenedy.starfielddrift;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Date;

final class SpaceGpu {
  private final java.text.DateFormat clockFormat;

  SpaceGpu(android.content.Context context) {
    clockFormat = android.text.format.DateFormat.getTimeFormat(context);
  }

  static FloatBuffer floats(float[] values) {
    FloatBuffer result =
        ByteBuffer.allocateDirect(values.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    result.put(values).position(0);
    return result;
  }

  static int program(String vertex, String fragment) {
    int v = shader(GLES20.GL_VERTEX_SHADER, vertex),
        f = shader(GLES20.GL_FRAGMENT_SHADER, fragment);
    int program = GLES20.glCreateProgram();
    GLES20.glAttachShader(program, v);
    GLES20.glAttachShader(program, f);
    GLES20.glLinkProgram(program);
    int[] status = new int[1];
    GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0);
    GLES20.glDeleteShader(v);
    GLES20.glDeleteShader(f);
    if (status[0] == 0) throw new IllegalStateException(GLES20.glGetProgramInfoLog(program));
    return program;
  }

  private static int shader(int type, String source) {
    int shader = GLES20.glCreateShader(type);
    GLES20.glShaderSource(shader, source);
    GLES20.glCompileShader(shader);
    int[] status = new int[1];
    GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(GLES20.glGetShaderInfoLog(shader));
    return shader;
  }

  static void value(int program, String name, float value) {
    GLES20.glUniform1f(GLES20.glGetUniformLocation(program, name), value);
  }

  static void attribute(int program, String name, FloatBuffer buffer, int count) {
    int location = GLES20.glGetAttribLocation(program, name);
    if (location < 0) return;
    GLES20.glEnableVertexAttribArray(location);
    GLES20.glVertexAttribPointer(location, count, GLES20.GL_FLOAT, false, 0, buffer);
  }

  static final String QUAD_VERTEX =
      "attribute vec2 aPosition; varying vec2 vUv; void"
          + " main(){vUv=aPosition*.5+.5;gl_Position=vec4(aPosition,0.,1.);}";
  static final float[] QUAD = {-1, -1, 1, -1, -1, 1, 1, 1};

  private int clockProgram, clockTexture;
  private long clockMinute = -1;
  private final FloatBuffer quad = floats(QUAD);

  void createClock() {
    clockProgram =
        program(
            "attribute vec2 aPosition;uniform vec2 uCenter;uniform vec2 uSize;varying vec2 vUv;void"
                + " main(){vUv=vec2(aPosition.x*.5+.5,.5-aPosition.y*.5);gl_Position=vec4(uCenter+aPosition*uSize,0.,1.);}",
            "precision highp float;uniform sampler2D uClock;varying vec2 vUv;void"
                + " main(){gl_FragColor=texture2D(uClock,vUv)*.65;}");
    int[] texture = new int[1];
    GLES20.glGenTextures(1, texture, 0);
    clockTexture = texture[0];
    clockMinute = -1;
  }

  void clock(int width, int height, float seconds) {
    GLES20.glUseProgram(clockProgram);
    GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, clockTexture);
    long minute = System.currentTimeMillis() / 60000;
    if (clockMinute != minute) {
      clockMinute = minute;
      Bitmap image = Bitmap.createBitmap(512, 128, Bitmap.Config.ARGB_8888);
      Canvas canvas = new Canvas(image);
      Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
      text.setColor(0xffcfe4ff);
      text.setTextSize(75);
      text.setTypeface(android.graphics.Typeface.create("sans-serif-light", 0));
      text.setTextAlign(Paint.Align.CENTER);
      canvas.drawText(clockFormat.format(new Date()), 256, 94, text);
      GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
      GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
      GLES20.glTexParameteri(
          GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
      GLES20.glTexParameteri(
          GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
      GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, image, 0);
      image.recycle();
    }
    GLES20.glDisable(GLES20.GL_DEPTH_TEST);
    GLES20.glEnable(GLES20.GL_BLEND);
    GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA);
    GLES20.glUniform2f(
        GLES20.glGetUniformLocation(clockProgram, "uCenter"),
        .52f * (float) Math.sin(seconds * .012),
        .68f * (float) Math.cos(seconds * .009));
    GLES20.glUniform2f(
        GLES20.glGetUniformLocation(clockProgram, "uSize"), 160f / width, 40f / height);
    attribute(clockProgram, "aPosition", quad, 2);
    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    GLES20.glDisable(GLES20.GL_BLEND);
  }
}
