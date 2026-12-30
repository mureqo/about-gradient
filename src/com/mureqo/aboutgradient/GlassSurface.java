package com.mureqo.aboutgradient;
import android.graphics.*;
import android.graphics.drawable.Drawable;
public final class GlassSurface extends Drawable {
 private final float radius,stroke;private final int[] colors;private final boolean dark,hero;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private final RectF rect=new RectF();private Shader material,edge;private int opacity=255;
 public GlassSurface(float radius,float stroke,int[] colors,boolean dark,boolean hero){this.radius=radius;this.stroke=stroke;this.colors=colors;this.dark=dark;this.hero=hero;}
 @Override protected void onBoundsChange(Rect b){super.onBoundsChange(b);if(b.width()<=0||b.height()<=0){material=null;return;}rect.set(b);float l=b.left,t=b.top,r=b.right,bot=b.bottom;
  material=new LinearGradient(l,t,r,bot,colors,null,Shader.TileMode.CLAMP);
  int[] edgeTint=hero?new int[]{0x28ffffff,0x0affffff,0x1bffffff}:dark?new int[]{0x26d7e2fb,0x09d7e2fb,0x1a8da4cb}:new int[]{0x8cffffff,0x20ffffff,0x285b748e};
  edge=new LinearGradient(l,t,r,bot,edgeTint,new float[]{0f,.49f,1f},Shader.TileMode.CLAMP);
 }
 @Override public void draw(Canvas c){if(material==null)return;paint.setAlpha(opacity);paint.setStyle(Paint.Style.FILL);paint.setShader(material);c.drawRoundRect(rect,radius,radius,paint);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(stroke);paint.setShader(edge);RectF b=new RectF(rect);b.inset(stroke/2f,stroke/2f);c.drawRoundRect(b,Math.max(0,radius-stroke/2f),Math.max(0,radius-stroke/2f),paint);paint.setShader(null);}
 @Override public void setAlpha(int alpha){opacity=alpha;invalidateSelf();}
 @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}