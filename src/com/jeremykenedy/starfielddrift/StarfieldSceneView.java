package com.jeremykenedy.starfielddrift;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class StarfieldSceneView extends GLSurfaceView implements GLSurfaceView.Renderer {
  private final SharedPreferences prefs;
  private final StarfieldOptions options;
  private final Handler frames = new Handler(Looper.getMainLooper());
  private final FloatBuffer stars, quad = SpaceGpu.floats(SpaceGpu.QUAD);
  private final SpaceGpu gpu;
  private final int camera, lens, nebula, trails, twinkle, depth, bloom, interval;
  private final boolean clock;
  private final int starCount;
  private int width, height, sky, points;
  private long start;
  private boolean running;
  private final Runnable next =
      new Runnable() {
        @Override
        public void run() {
          if (running) {
            requestRender();
            frames.postDelayed(this, interval);
          }
        }
      };

  StarfieldSceneView(Context context) {
    super(context);
    gpu = new SpaceGpu(context);
    prefs = PreferenceManager.getDefaultSharedPreferences(context);
    options =
        StarfieldOptions.resolve(
            prefs.getString("density", "balanced"),
            prefs.getString("motion", "normal"),
            prefs.getString("palette", "natural"),
            prefs.getString("brightness", "standard"),
            prefs.getString("meteors", "occasional"),
            prefs.getBoolean("randomize_all", false),
            new Random());
    camera = setting("camera");
    lens = setting("lens");
    nebula = setting("nebula");
    trails = setting("trails");
    twinkle = setting("twinkle");
    depth = setting("depth");
    bloom = setting("bloom");
    interval = new int[] {50, 33, 16}[setting("quality")];
    clock = prefs.getBoolean("show_clock", false);
    starCount = options.count * 3;
    float[] data = new float[(starCount + options.meteors) * 4];
    Random random = new Random(76091);
    for (int i = 0; i < data.length; i += 4) {
      data[i] = (random.nextFloat() - .5f) * 44;
      data[i + 1] = (random.nextFloat() - .5f) * 28;
      data[i + 2] = random.nextFloat() * 40;
      data[i + 3] = random.nextFloat();
    }
    for (int i = starCount * 4; i < data.length; i += 4) {
      data[i] = (random.nextFloat() - .5f) * 2;
      data[i + 1] = random.nextFloat() * .8f;
      data[i + 2] = random.nextFloat() * 58;
      data[i + 3] = 2 + random.nextFloat();
    }
    stars = SpaceGpu.floats(data);
    setEGLContextClientVersion(2);
    setRenderer(this);
    setRenderMode(RENDERMODE_WHEN_DIRTY);
    setPreserveEGLContextOnPause(true);
  }

  private int setting(String key) {
    return SpaceControls.index(key, prefs.getString(key, ""));
  }

  void start() {
    if (running) return;
    start = SystemClock.uptimeMillis();
    onResume();
    running = true;
    frames.post(next);
  }

  void stop() {
    running = false;
    frames.removeCallbacks(next);
    onPause();
  }

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig config) {
    sky = SpaceGpu.program(SpaceGpu.QUAD_VERTEX, SKY);
    points = SpaceGpu.program(STARS, SPRITE);
    gpu.createClock();
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int w, int h) {
    width = w;
    height = h;
    GLES20.glViewport(0, 0, w, h);
  }

  @Override
  public void onDrawFrame(GL10 gl) {
    if (height == 0) return;
    float time = (SystemClock.uptimeMillis() - start) / 1000f;
    GLES20.glDisable(GLES20.GL_DEPTH_TEST);
    GLES20.glDisable(GLES20.GL_BLEND);
    GLES20.glUseProgram(sky);
    SpaceGpu.value(sky, "uTime", time);
    SpaceGpu.value(sky, "uAspect", width / (float) height);
    SpaceGpu.value(sky, "uNebula", nebula * .6f);
    SpaceGpu.value(sky, "uPalette", options.palette);
    SpaceGpu.attribute(sky, "aPosition", quad, 2);
    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    GLES20.glUseProgram(points);
    GLES20.glEnable(GLES20.GL_BLEND);
    GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE);
    SpaceGpu.value(points, "uTime", time);
    SpaceGpu.value(points, "uAspect", width / (float) height);
    SpaceGpu.value(points, "uScale", height / 1080f);
    SpaceGpu.value(points, "uSpeed", options.speed * (camera == 2 ? 4f : .65f));
    SpaceGpu.value(points, "uCamera", camera);
    SpaceGpu.value(points, "uLens", new float[] {1.7f, 1.25f, .9f}[lens]);
    SpaceGpu.value(points, "uDepth", new float[] {26, 40, 58}[depth]);
    SpaceGpu.value(points, "uTwinkle", twinkle * .15f);
    SpaceGpu.value(points, "uTrail", trails);
    SpaceGpu.value(points, "uBloom", bloom);
    SpaceGpu.value(points, "uBrightness", options.brightness);
    SpaceGpu.value(points, "uPalette", options.palette);
    SpaceGpu.attribute(points, "aStar", stars, 4);
    GLES20.glDrawArrays(GLES20.GL_POINTS, 0, starCount + options.meteors);
    GLES20.glDisable(GLES20.GL_BLEND);
    if (clock) gpu.clock(width, height, time);
  }

  private static final String STARS =
      "attribute vec4 aStar;uniform float"
          + " uTime,uAspect,uScale,uSpeed,uCamera,uLens,uDepth,uTwinkle,uTrail,uBloom,uBrightness,uPalette;varying"
          + " vec3 vColor;varying float vTrail,vBloom;varying vec2 vDirection;void"
          + " main(){if(aStar.w>1.){float cycle=mod(uTime+aStar.z,58.);float"
          + " progress=cycle/2.5;vec2"
          + " p=vec2(aStar.x+progress*1.1,aStar.y-progress*.9);gl_Position=vec4(p,0.,1.);gl_PointSize=100.*uScale;vTrail=5.;vBloom=1.;vDirection=normalize(vec2(1.,1.));vColor=vec3(.65,.84,1.)*uBrightness*sin(clamp(progress,0.,1.)*3.14159)*step(progress,1.);return;}float"
          + " z=1.5+mod(aStar.z-uTime*uSpeed,uDepth);vec2 p=aStar.xy;float"
          + " orbit=uCamera==1.?uTime*.025:0.;p=mat2(cos(orbit),-sin(orbit),sin(orbit),cos(orbit))*p;p-=vec2(sin(uTime*.04),cos(uTime*.035))*.45;vec2"
          + " screen=p*uLens/z;screen.x/=uAspect;gl_Position=vec4(screen,0.,1.);float"
          + " mag=.7+pow(aStar.w,4.)*3.;float near=1.-smoothstep(1.,uDepth,z);float"
          + " size=(1.1+mag*near*3.)*uScale;vTrail=uTrail;vBloom=uBloom;gl_PointSize=max(5.,size*(uTrail>0.?2.2:1.4));vDirection=normalize(screen+vec2(.0001));vec3"
          + " cold=vec3(.48,.71,1.),warm=vec3(1.,.69,.40);vColor=mix(cold,warm,aStar.w);if(uPalette==1.)vColor=mix(cold,vec3(.85,.93,1.),aStar.w);if(uPalette==2.)vColor=mix(warm,vec3(1.,.92,.73),aStar.w);float"
          + " pulse=1.-uTwinkle*.5+uTwinkle*.5*sin(uTime*(1.+aStar.w*3.)+aStar.z);vColor*=1.45*uBrightness*pulse*(.35+.65*near)*smoothstep(0.,1.,z-1.5)*(1.-smoothstep(uDepth-6.,uDepth,z));}";
  private static final String SPRITE =
      "precision highp float;varying vec3 vColor;varying float vTrail,vBloom;varying vec2"
          + " vDirection;void main(){vec2 p=gl_PointCoord*2.-1.;float along=dot(p,vDirection);float"
          + " across=dot(p,vec2(-vDirection.y,vDirection.x));float"
          + " r=length(vec2(across*(1.+vTrail*1.6),along));float core=exp(-r*r*9.);float"
          + " glow=exp(-r*r*4.)*.20*vBloom;float"
          + " sparkle=exp(-abs(p.x*p.y)*130.)*exp(-dot(p,p)*5.)*.13;gl_FragColor=vec4(vColor*(core+glow+sparkle),1.);}";
  private static final String SKY =
      "precision highp float;varying vec2 vUv;uniform float uTime,uAspect,uNebula,uPalette;float"
          + " hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}float noise(vec2"
          + " p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return"
          + " mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+1.),f.x),f.y);}float"
          + " cloud(vec2 p){float n=0.,a=.55;for(int"
          + " i=0;i<4;i++){n+=noise(p)*a;p=mat2(.8,.6,-.6,.8)*p*2.1;a*=.47;}return n;}void"
          + " main(){vec2"
          + " p=(vUv-.5)*vec2(uAspect,1.);p+=vec2(uTime*.0015,sin(uTime*.011)*.025);float"
          + " dust=cloud(p*3.+cloud(p*2.));float veil=smoothstep(.22,.76,dust);vec3"
          + " a=vec3(.03,.075,.15),b=vec3(.19,.045,.15);if(uPalette==2.){a=vec3(.14,.06,.012);b=vec3(.18,.025,.05);}vec3"
          + " col=mix(a,b,cloud(p*2.+4.))*pow(veil,2.)*uNebula;float"
          + " lane=cloud(p*5.+vec2(1.,3.));col*=.3+.7*smoothstep(.20,.65,lane);col+=vec3(.0006,.001,.003);float"
          + " vignette=1.-.3*dot(p*.45,p*.45);gl_FragColor=vec4(pow(col*vignette,vec3(.78))*1.4,1.);}";
}
