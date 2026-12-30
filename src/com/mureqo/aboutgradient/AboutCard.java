package com.mureqo.aboutgradient;
import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.*;
import android.os.*;
import android.util.Size;
import android.view.*;
import android.widget.*;
import java.util.concurrent.TimeUnit;
import java.io.*;
public final class AboutCard {
 private final Context c; private final boolean dark,ru,stack; private final int bg,card,fg,sub,line,accent;
 public AboutCard(Context c){this.c=c;Configuration q=c.getResources().getConfiguration();dark=(q.uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;ru=q.getLocales().get(0).getLanguage().equals("ru");stack=q.screenWidthDp<350||q.fontScale>1.3f;bg=dark?0xff15161a:0xfff3f4f6;card=dark?0xff22242a:0xffffffff;fg=dark?0xfff1f0f3:0xff202129;sub=dark?0xffb5b6c0:0xff565963;line=dark?0xff34363e:0xffeaebef;accent=dark?0xff93adff:0xff4268ce;}
 String t(String a,String b){return ru?a:b;}
 int dp(float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 TextView text(String value,int sp,int col,boolean bold){TextView v=new TextView(c);v.setText(value);v.setTextSize(sp);v.setTextColor(col);v.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));v.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_BALANCED);return v;}
 GradientDrawable shape(int color,int r){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(r));return d;}
 void margin(LinearLayout l,View v,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);l.addView(v,p);}
 LinearLayout col(){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
 String present(String s){String v=RomIdentity.clean(s);return v.isEmpty()?t("Не указано","Not reported"):v;}
 static String readProp(String key){
  if(!key.matches("ro\\.[a-zA-Z0-9_.]+"))return "";
  java.lang.Process p=null;try{p=new ProcessBuilder("/system/bin/getprop",key).redirectErrorStream(true).start();
   if(!p.waitFor(600,TimeUnit.MILLISECONDS)){p.destroyForcibly();return "";}if(p.exitValue()!=0)return "";
   try(BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream()))){return RomIdentity.clean(r.readLine());}
  }catch(Exception e){return "";}finally{if(p!=null)p.destroy();}
 }
 String bytes(long n,boolean decimal){if(n<0)return t("Не указано","Not reported");return String.format(c.getResources().getConfiguration().getLocales().get(0),"%.1f %s",n/(decimal?1000000000.0:1073741824.0),decimal?"GB":"GiB");}
 String ram(){try{ActivityManager a=(ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE);ActivityManager.MemoryInfo m=new ActivityManager.MemoryInfo();a.getMemoryInfo(m);return m.totalMem>0?bytes(m.totalMem,false):present("");}catch(Exception x){return present("");}}
 long[] storage(){try{StatFs s=new StatFs(Environment.getDataDirectory().getPath());long total=s.getTotalBytes(),free=s.getAvailableBytes();if(total>0&&free>=0&&free<=total)return new long[]{total,total-free};}catch(Exception ignored){}return new long[]{-1,-1};}
 String battery(){try{BatteryManager b=(BatteryManager)c.getSystemService(Context.BATTERY_SERVICE);int p=b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);return p>=0&&p<=100?p+"%":"";}catch(Exception ignored){return "";}}
 String displayMode(){try{android.view.WindowManager wm=(android.view.WindowManager)c.getSystemService(Context.WINDOW_SERVICE);android.view.Display.Mode m=wm.getDefaultDisplay().getMode();return m.getPhysicalWidth()+" × "+m.getPhysicalHeight()+" · "+String.format(java.util.Locale.ROOT,"%.0f Hz",m.getRefreshRate());}catch(Exception ignored){return "";}}
 String camera(){try{CameraManager cm=(CameraManager)c.getSystemService(Context.CAMERA_SERVICE);long rear=0,front=0;for(String id:cm.getCameraIdList()){CameraCharacteristics q=cm.getCameraCharacteristics(id);Size s=q.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE);Integer face=q.get(CameraCharacteristics.LENS_FACING);if(s==null||face==null)continue;long n=(long)s.getWidth()*s.getHeight();if(face==CameraCharacteristics.LENS_FACING_BACK)rear=Math.max(rear,n);if(face==CameraCharacteristics.LENS_FACING_FRONT)front=Math.max(front,n);}String out="";if(rear>0)out=t("Задняя ","Rear ")+String.format(java.util.Locale.ROOT,"%.1f MP",rear/1000000.0);if(front>0)out+=(out.isEmpty()?"":"\n")+t("Передняя ","Front ")+String.format(java.util.Locale.ROOT,"%.1f MP",front/1000000.0);return out;}catch(Exception ignored){return "";}}
 void divide(LinearLayout l){View div=new View(c);div.setBackgroundColor(line);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(1));p.leftMargin=dp(16);p.rightMargin=dp(16);l.addView(div,p);}
 TextView row(LinearLayout l,String key,String value){if(l.getChildCount()>0)divide(l);LinearLayout item=new LinearLayout(c);item.setOrientation(stack?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);item.setGravity(Gravity.CENTER_VERTICAL);item.setPadding(dp(16),dp(15),dp(16),dp(15));TextView label=text(key,14,fg,false);TextView val=text(value,14,sub,false);if(stack){item.addView(label);margin(item,val,5);}else{label.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);val.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,0.42f);lp.rightMargin=dp(12);item.addView(label,lp);item.addView(val,new LinearLayout.LayoutParams(0,-2,0.58f));}l.addView(item,new LinearLayout.LayoutParams(-1,-2));return val;}
 LinearLayout tile(String label,String value){LinearLayout tile=col();tile.setPadding(dp(15),dp(17),dp(15),dp(17));tile.setMinimumHeight(dp(108));tile.setBackground(shape(card,16));TextView lab=text(label,13,sub,false);tile.addView(lab);margin(tile,text(value,16,fg,true),11);return tile;}
 android.graphics.drawable.Drawable glass(boolean hero,int radius){int[] colors=hero?new int[]{0xf52e2b46,0xf55b3d50,0xf57b5545}:(dark?new int[]{0x963c4659,0x60262c37,0x90404b60}:new int[]{0xbffeffff,0xa0eaf0f7,0xbff8fbff});return new GlassSurface(dp(radius),Math.max(0.7f,dp(1)*0.65f),colors,dark,hero);}
 void center(TextView v){v.setGravity(Gravity.CENTER);v.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);}
 public View build(Runnable original){return build(original,true);}
 public View build(Runnable original,boolean showHeading){
  ScrollView scroll=new ViewportScroll(c);scroll.setBackgroundColor(bg);scroll.setVerticalScrollBarEnabled(false);
  LinearLayout wrapper=col();wrapper.setGravity(Gravity.CENTER_HORIZONTAL);scroll.addView(wrapper,new ScrollView.LayoutParams(-1,-2));
  LinearLayout body=col();body.setPadding(dp(16),dp(12),dp(16),dp(26));int w=c.getResources().getConfiguration().screenWidthDp;LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(w>660?dp(620):-1,-2);wrapper.addView(body,bp);
  if(showHeading){body.addView(text(t("О телефоне","About device"),26,fg,true));}
  LinearLayout hero=col();hero.setGravity(Gravity.CENTER);hero.setMinimumHeight(dp(w>660?210:Math.min(252,Math.max(190,(w-32)*0.63f))));hero.setPadding(dp(20),dp(26),dp(20),dp(24));GradientDrawable grad=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff22223c,0xff603b48,0xff825d44});grad.setCornerRadius(dp(18));hero.setBackground(new HeroArt(dp(17)));
  TextView model=text(present(Build.MODEL),13,0xfff0e2e0,false);center(model);hero.addView(model,new LinearLayout.LayoutParams(-1,-2));
  TextView name=text(t("Определение прошивки…","Detecting ROM…"),32,Color.WHITE,true);center(name);margin(hero,name,19);
  TextView androidVersion=text("Android "+present(Build.VERSION.RELEASE),15,0xfffff0e6,false);center(androidVersion);margin(hero,androidVersion,11);margin(body,hero,showHeading?14:0);
  long[] space=storage();LinearLayout device=tile(t("Модель","Model"),present(Build.MODEL));String s=space[0]>0?bytes(space[1],true)+" / "+bytes(space[0],true):present("");LinearLayout disk=tile(t("Хранилище данных","Data storage"),s);
  if(space[0]>0){ProgressBar progress=new ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(100);progress.setProgress((int)Math.min(100,Math.round(space[1]*100.0/space[0])));progress.setProgressTintList(ColorStateList.valueOf(accent));progress.setProgressBackgroundTintList(ColorStateList.valueOf(line));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,dp(7));pp.topMargin=dp(10);disk.addView(progress,pp);}
  LinearLayout tiles=new LinearLayout(c);tiles.setOrientation(stack?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);if(stack){tiles.addView(device,new LinearLayout.LayoutParams(-1,-2));margin(tiles,disk,8);}else{LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.rightMargin=dp(8);tiles.addView(device,p);tiles.addView(disk,new LinearLayout.LayoutParams(0,-1,1));}margin(body,tiles,9);
  LinearLayout specs=col();specs.setBackground(shape(card,16));String soc=ChipIdentity.resolve(Build.VERSION.SDK_INT>=31?Build.SOC_MANUFACTURER:"",Build.VERSION.SDK_INT>=31?Build.SOC_MODEL:"",Build.HARDWARE,Build.DEVICE,Build.MODEL,Build.MANUFACTURER);
  row(specs,soc.isEmpty()?t("Аппаратная платформа","Hardware platform"):t("Процессор","Processor"),soc.isEmpty()?present(Build.HARDWARE):soc);
  String mode=displayMode();if(!mode.isEmpty())row(specs,t("Режим дисплея","Display mode"),mode);String battery=battery();if(!battery.isEmpty())row(specs,t("Заряд батареи","Battery charge"),battery);
  row(specs,t("Оперативная память","System RAM"),ram());
  row(specs,t("Производитель","Manufacturer"),present(Build.MANUFACTURER));TextView cam=c.getPackageManager().hasSystemFeature("android.hardware.camera.any")?row(specs,t("Разрешение камеры по API","Camera pixel array"),t("Определение…","Checking…")):null;
  margin(body,specs,9);
  LinearLayout versions=col();versions.setBackground(shape(card,16));row(versions,t("Номер сборки","Build number"),present(Build.DISPLAY));row(versions,t("Обновление безопасности","Security patch"),present(Build.VERSION.SECURITY_PATCH));margin(body,versions,9);
  Button open=new Button(c);open.setAllCaps(false);open.setText(t("Штатные сведения о телефоне","Original device information"));open.setTextColor(accent);open.setTextSize(15);open.setMinHeight(dp(52));open.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(dark?0x33ffffff:0x224268ce),shape(card,12),null));open.setOnClickListener(v->original.run());margin(body,open,12);
  Thread read=new Thread(()->{try{String n=RomIdentity.resolve(AboutCard::readProp,Build.DISPLAY,Build.VERSION.RELEASE);name.post(()->name.setText(n));if(cam!=null){String cams=camera();cam.post(()->cam.setText(cams.isEmpty()?t("Не сообщается системой","Not reported by system"):cams));}}catch(Exception e){name.post(()->name.setText("Android"));}},"about-rom-read");read.setDaemon(true);read.start();return scroll;
 }
}