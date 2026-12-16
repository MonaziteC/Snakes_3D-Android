"""Host-check the real preference and actuator policy against simulated Android services."""
import pathlib
import subprocess
import tempfile

root = pathlib.Path(__file__).resolve().parents[2]
src = root / 'src/io/monazite/snakes'
stubs = {
    'android.content.Context': '''
        public class Context {
            public Object service;
            public <T> T getSystemService(Class<T> c){ return c.cast(service); }
            public Object getContentResolver(){ return this; }
        }''',
    'android.media.AudioAttributes': '''
        public class AudioAttributes {
            public static final int USAGE_ASSISTANCE_SONIFICATION=13, CONTENT_TYPE_SONIFICATION=4;
            public static class Builder {
                public Builder setUsage(int n){return this;}
                public Builder setContentType(int n){return this;}
                public AudioAttributes build(){return new AudioAttributes();}
            }
        }''',
    'android.os.Build': '''
        public final class Build {
            public static final class VERSION {public static int SDK_INT=33;}
        }''',
    'android.os.VibrationAttributes': '''
        public class VibrationAttributes {
            public static final int USAGE_TOUCH=1;
            public static VibrationAttributes createForUsage(int n){
                if(n!=USAGE_TOUCH) throw new AssertionError("usage");
                return new VibrationAttributes();
            }
        }''',
    'android.os.VibrationEffect': '''
        public class VibrationEffect {
            final long duration;
            final int amplitude;
            private VibrationEffect(long d,int a){duration=d;amplitude=a;}
            public static VibrationEffect createOneShot(long d,int a){return new VibrationEffect(d,a);}
        }''',
    'android.os.Vibrator': '''
        public class Vibrator {
            public boolean amplitude=true, present=true, deny;
            public int pulses, gain, api;
            public long duration;
            public boolean hasVibrator(){return present;}
            public boolean hasAmplitudeControl(){return amplitude;}
            public void vibrate(VibrationEffect e, VibrationAttributes a){ if(a==null) throw new AssertionError(); api=33; record(e); }
            public void vibrate(VibrationEffect e, android.media.AudioAttributes a){if(a==null) throw new AssertionError(); api=26; record(e);}
            private void record(VibrationEffect e) {
                if(deny) throw new SecurityException();
                pulses++; gain=e.amplitude; duration=e.duration;
            }
        }''',
    'android.os.VibratorManager': '''
        public class VibratorManager {
            public Vibrator vibrator;
            public Vibrator getDefaultVibrator(){return vibrator;}
        }''',
    'android.provider.Settings': '''
        public class Settings {
            public static class System {
                public static final String HAPTIC_FEEDBACK_ENABLED="haptic_feedback_enabled";
                public static int enabled=1;
                public static int getInt(Object r,String key,int d){
                    if(!key.equals(HAPTIC_FEEDBACK_ENABLED)) throw new AssertionError(key);
                    return enabled;
                }
            }
        }''',
    'android.view.HapticFeedbackConstants': '''
        public class HapticFeedbackConstants { public static final int CLOCK_TICK=4; }''',
    'android.view.View': '''
        public class View {
            public android.content.Context context;
            public boolean enabled=true;
            public int ticks;
            public android.content.Context getContext(){return context;}
            public boolean isHapticFeedbackEnabled(){return enabled;}
            public boolean performHapticFeedback(int n){
                if(n!=HapticFeedbackConstants.CLOCK_TICK) throw new AssertionError(n);
                if(android.provider.Settings.System.enabled==0) return false;
                ticks++;return true;
            }
        }''',
    'io.monazite.snakes.VibrationCheck': '''
        import android.content.Context;
        import android.os.*;
        import android.provider.Settings;
        import android.view.View;

        public class VibrationCheck {
            static void check(boolean good){if(!good) throw new AssertionError();}
            public static void main(String[] args){
                TouchVibration mode=TouchVibration.NORMAL;
                check(TouchVibration.fromStored(-1)==mode && TouchVibration.fromStored(99)==mode);
                for(TouchVibration t:new TouchVibration[]{TouchVibration.STRONG,TouchVibration.OFF,
                        TouchVibration.LIGHT,TouchVibration.NORMAL}) {
                    mode=mode.next(); check(mode==t && TouchVibration.fromStored(mode.stored)==t);
                }
                Context c=new Context();
                View v=new View(); v.context=c;
                Vibrator motor=new Vibrator(); VibratorManager manager=new VibratorManager();
                manager.vibrator=motor; c.service=manager;
                PlayHaptics h=new PlayHaptics(c);
                h.tick(v,TouchVibration.OFF); check(v.ticks==0 && motor.pulses==0);
                h.tick(v,TouchVibration.NORMAL); check(v.ticks==1 && motor.pulses==0);
                h.tick(v,TouchVibration.LIGHT); check(motor.pulses==1 && motor.gain==64 && motor.duration==12 && motor.api==33);
                h.tick(v,TouchVibration.STRONG); check(motor.pulses==2 && motor.gain==255 && motor.duration==12);
                v.enabled=false;
                h.tick(v,TouchVibration.STRONG); check(motor.pulses==2 && v.ticks==1);
                v.enabled=true;
                Settings.System.enabled=0;
                h.tick(v,TouchVibration.STRONG); h.tick(v,TouchVibration.NORMAL);
                check(motor.pulses==2 && v.ticks==1);
                Settings.System.enabled=1;
                motor.deny=true;
                h.tick(v,TouchVibration.STRONG); check(motor.pulses==2 && v.ticks==2);
                motor.amplitude=false;
                new PlayHaptics(c).tick(v,TouchVibration.LIGHT); check(motor.pulses==2 && v.ticks==3);
                c.service=null;
                new PlayHaptics(c).tick(v,TouchVibration.STRONG); check(motor.pulses==2 && v.ticks==4);
                Build.VERSION.SDK_INT=26; c.service=motor; motor.deny=false; motor.amplitude=true;
                new PlayHaptics(c).tick(v,TouchVibration.LIGHT);
                check(motor.pulses==3 && motor.api==26 && motor.gain==64);
                System.out.println("Touch vibration policy passed (simulated Android 26 and 33)");
            }
        }''',
}

with tempfile.TemporaryDirectory(prefix='snakes-vibration-') as dir:
    out = pathlib.Path(dir)
    for name, body in stubs.items():
        path = out / (name.replace('.', '/') + '.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(f'package {name.rsplit(".", 1)[0]};\n{body}')
    subprocess.run(['java', '-m', 'jdk.compiler/com.sun.tools.javac.Main', '-d', str(out),
                    *map(str, out.rglob('*.java')), str(src / 'TouchVibration.java'),
                    str(src / 'PlayHaptics.java')], check=True)
    subprocess.run(['java', '-cp', str(out), 'io.monazite.snakes.VibrationCheck'], check=True)
