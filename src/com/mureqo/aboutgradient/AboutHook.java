package com.mureqo.aboutgradient;
import android.app.Activity;
import android.graphics.Rect;
import android.os.Build;
import android.view.*;
import android.widget.FrameLayout;
import java.lang.reflect.Method;
import java.util.*;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
public final class AboutHook implements IXposedHookLoadPackage {
 private final Map<Object,Entry> active=new WeakHashMap<>();
 private final Set<Object> dismissed=Collections.newSetFromMap(new WeakHashMap<Object,Boolean>());
 private static final String ABOUT="com.android.settings.deviceinfo.aboutphone.MyDeviceInfoFragment";
 static boolean target(String pkg,String proc,String cls){return "com.android.settings".equals(pkg)&&pkg.equals(proc)&&ABOUT.equals(cls);}
 private static final class Entry {
  final FrameLayout parent;final View base,overlay;final int previous,visibility;ViewTreeObserver.OnGlobalLayoutListener layout;
  Entry(FrameLayout p,View b,View o){parent=p;base=b;overlay=o;previous=b.getImportantForAccessibility();visibility=b.getVisibility();}
 }
 @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp)throws Throwable {
  if(!"com.android.settings".equals(lp.packageName)||!lp.packageName.equals(lp.processName))return;
  List<XC_MethodHook.Unhook> hooks=new ArrayList<>();
  try {
   Class<?> base=Class.forName("androidx.fragment.app.Fragment",false,lp.classLoader);
   Class.forName(ABOUT,false,lp.classLoader);
   Method resume=base.getDeclaredMethod("performResume"),pause=base.getDeclaredMethod("performPause"),destroy=base.getDeclaredMethod("performDestroyView");
   Method getView=base.getMethod("getView"),getActivity=base.getMethod("getActivity");
   hooks.add(XposedBridge.hookMethod(resume,new XC_MethodHook(){@Override protected void afterHookedMethod(MethodHookParam p){if(p.hasThrowable()||!target(lp.packageName,lp.processName,p.thisObject.getClass().getName()))return;try{install(p.thisObject,(View)getView.invoke(p.thisObject),(Activity)getActivity.invoke(p.thisObject));}catch(Throwable e){remove(p.thisObject);XposedBridge.log("AboutGradient: unsupported view");}}}));
   hooks.add(XposedBridge.hookMethod(pause,new XC_MethodHook(){@Override protected void beforeHookedMethod(MethodHookParam p){if(target(lp.packageName,lp.processName,p.thisObject.getClass().getName()))remove(p.thisObject);}}));
   hooks.add(XposedBridge.hookMethod(destroy,new XC_MethodHook(){@Override protected void beforeHookedMethod(MethodHookParam p){if(target(lp.packageName,lp.processName,p.thisObject.getClass().getName())){remove(p.thisObject);dismissed.remove(p.thisObject);}}}));
  }catch(Throwable e){for(XC_MethodHook.Unhook h:hooks)try{h.unhook();}catch(Throwable ignored){}XposedBridge.log("AboutGradient: unsupported Settings version; stock unchanged");}
 }
 private static void fit(Activity a,Entry e){
  if(e.overlay.getParent()!=e.parent||!e.parent.isAttachedToWindow())return;
  View decor=a.getWindow().getDecorView();Rect window=new Rect();decor.getWindowVisibleDisplayFrame(window);
  int[] decorPos=new int[2];decor.getLocationOnScreen(decorPos);WindowInsets in=decor.getRootWindowInsets();
  if(in!=null){int top,bottom;if(Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());top=bars.top;bottom=bars.bottom;}else{top=in.getSystemWindowInsetTop();bottom=in.getSystemWindowInsetBottom();}
   window.top=Math.max(window.top,decorPos[1]+top);window.bottom=Math.min(window.bottom,decorPos[1]+decor.getHeight()-bottom);}
  int[] pos=new int[2];e.parent.getLocationOnScreen(pos);int header=window.top;
  for(String name:new String[]{"app_bar","app_bar_layout","collapsing_toolbar","collapsing_toolbar_layout"}){
   int id=a.getResources().getIdentifier(name,"id","com.android.settings");if(id==0)continue;View v=a.findViewById(id);
   if(v==null||v==e.parent||v==e.base||!v.isShown()||v.getHeight()<=0||v.getHeight()>(window.bottom-window.top)/2)continue;
   int[] p=new int[2];v.getLocationOnScreen(p);if(p[1]<=pos[1]+16&&p[1]+v.getHeight()>pos[1])header=Math.max(header,p[1]+v.getHeight());
  }
  int min=Math.round(72*a.getResources().getDisplayMetrics().density);int[] box=ViewportBounds.fit(pos[1],e.parent.getHeight(),window.top,window.bottom,header,min);
  if(box==null)return;FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)e.overlay.getLayoutParams();
  if(lp.height!=box[1]||lp.topMargin!=box[0]){lp.height=box[1];lp.topMargin=box[0];lp.gravity=Gravity.TOP;e.overlay.setLayoutParams(lp);}
 }
 private void install(Object fragment,View base,Activity a){
  if(base==null||a==null||a.isFinishing()||dismissed.contains(fragment)||active.containsKey(fragment))return;
  if(!(base.getParent() instanceof FrameLayout))return;FrameLayout parent=(FrameLayout)base.getParent();
  if(parent.getChildCount()!=1||parent.getChildAt(0)!=base)return;
  View overlay=new AboutCard(a).build(()->{dismissed.add(fragment);remove(fragment);},false);overlay.setClickable(true);overlay.setElevation(Math.max(0,base.getZ())+1f);
  Entry e=new Entry(parent,base,overlay);active.put(fragment,e);
  try{parent.addView(overlay,new FrameLayout.LayoutParams(-1,-1,Gravity.TOP));base.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);base.setVisibility(View.INVISIBLE);
   e.layout=()->{try{fit(a,e);}catch(Throwable ignored){}};parent.getViewTreeObserver().addOnGlobalLayoutListener(e.layout);parent.post(()->{try{fit(a,e);}catch(Throwable ignored){}});
  }catch(Throwable x){remove(fragment);throw x;}
 }
 private void remove(Object f){Entry e=active.remove(f);if(e==null)return;try{if(e.layout!=null&&e.parent.getViewTreeObserver().isAlive())e.parent.getViewTreeObserver().removeOnGlobalLayoutListener(e.layout);}catch(Throwable ignored){}try{if(e.overlay.getParent()==e.parent)e.parent.removeView(e.overlay);}catch(Throwable ignored){}try{e.base.setImportantForAccessibility(e.previous);e.base.setVisibility(e.visibility);}catch(Throwable ignored){}}
}