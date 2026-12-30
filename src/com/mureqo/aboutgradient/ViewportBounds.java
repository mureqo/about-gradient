package com.mureqo.aboutgradient;
public final class ViewportBounds {
 public static int[] fit(int parentTop,int parentHeight,int windowTop,int windowBottom,int headerBottom,int minHeight){
  if(parentHeight<=0||windowBottom<=windowTop||minHeight<=0)return null;
  long end=Math.min((long)parentTop+parentHeight,(long)windowBottom);
  long start=Math.max((long)parentTop,Math.max((long)windowTop,(long)headerBottom));
  long h=end-start,margin=start-parentTop;
  if(h<minHeight||margin<0||margin>Integer.MAX_VALUE||h>Integer.MAX_VALUE)return null;
  return new int[]{(int)margin,(int)h};
 }
}