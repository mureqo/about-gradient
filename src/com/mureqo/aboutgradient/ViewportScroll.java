package com.mureqo.aboutgradient;
import android.content.Context;
import android.view.MotionEvent;
import android.view.ViewParent;
import android.widget.ScrollView;
public final class ViewportScroll extends ScrollView {
 public ViewportScroll(Context context){super(context);setNestedScrollingEnabled(false);setFillViewport(false);setClipToPadding(true);}
 @Override public boolean dispatchTouchEvent(MotionEvent event){
  int action=event.getActionMasked();ViewParent p=getParent();
  if(p!=null&&action==MotionEvent.ACTION_DOWN)p.requestDisallowInterceptTouchEvent(true);
  try{return super.dispatchTouchEvent(event);}finally{if(p!=null&&(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL))p.requestDisallowInterceptTouchEvent(false);}
 }
}