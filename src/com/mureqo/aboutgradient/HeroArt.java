package com.mureqo.aboutgradient;
import android.graphics.*;
import android.graphics.drawable.Drawable;
public final class HeroArt extends Drawable {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final float radius;private final RectF rect=new RectF();private final Path clip=new Path(),warm=new Path(),wave=new Path(),edge=new Path();private Shader base,heat,ocean,scrim;private int alpha=255;
 public HeroArt(float radius){this.radius=radius;}
 @Override protected void onBoundsChange(Rect b){super.onBoundsChange(b);if(b.width()<=0||b.height()<=0){base=null;return;}rect.set(b);float l=b.left,t=b.top,w=b.width(),h=b.height(),r=b.right,bot=b.bottom;
  clip.reset();clip.addRoundRect(rect,radius,radius,Path.Direction.CW);
  base=new LinearGradient(l,t,r,bot,new int[]{0xff11101a,0xff231525,0xff301e32},null,Shader.TileMode.CLAMP);
  warm.reset();warm.moveTo(l+w*.17f,t);warm.lineTo(r,t);warm.lineTo(r,bot);warm.lineTo(l+w*.04f,bot);warm.cubicTo(l+w*.18f,t+h*.70f,l+w*.79f,t+h*.49f,l+w*.81f,t);warm.close();
  heat=new LinearGradient(l+w*.20f,t+h*.67f,r,t+h*.03f,new int[]{0xff4b142c,0xffa24839,0xffe6a14e},new float[]{0f,.59f,1f},Shader.TileMode.CLAMP);
  wave.reset();wave.moveTo(l,bot);wave.lineTo(l,t+h*.95f);wave.cubicTo(l+w*.16f,t+h*.62f,l+w*.49f,t+h*.54f,l+w*.70f,t+h*.68f);wave.cubicTo(l+w*.88f,t+h*.74f,l+w*.99f,t+h*.88f,r,bot);wave.close();
  ocean=new LinearGradient(l,t+h*.65f,r,bot,new int[]{0xff9a3757,0xff633a8e,0xff315799},new float[]{0f,.50f,1f},Shader.TileMode.CLAMP);
  edge.reset();edge.moveTo(l,t+h*.95f);edge.cubicTo(l+w*.16f,t+h*.62f,l+w*.49f,t+h*.54f,l+w*.70f,t+h*.68f);edge.cubicTo(l+w*.88f,t+h*.74f,l+w*.99f,t+h*.88f,r,bot);
  scrim=new LinearGradient(l,t,l,bot,new int[]{0x08000000,0x77000000,0x77000000,0x12000000},new float[]{0f,.32f,.69f,1f},Shader.TileMode.CLAMP);
 }
 @Override public void draw(Canvas c){if(base==null)return;int n=c.save();c.clipPath(clip);p.setAlpha(alpha);p.setStyle(Paint.Style.FILL);p.setShader(base);c.drawRect(rect,p);p.setShader(heat);c.drawPath(warm,p);p.setShader(ocean);c.drawPath(wave,p);p.setStyle(Paint.Style.STROKE);p.setShader(null);p.setColor(0x55ffb9ae);p.setStrokeWidth(Math.max(1f,rect.width()*.003f));c.drawPath(edge,p);p.setStyle(Paint.Style.FILL);p.setAlpha(alpha);p.setShader(scrim);c.drawRect(rect,p);p.setShader(null);c.restoreToCount(n);}
 @Override public void setAlpha(int a){alpha=a;invalidateSelf();}
 @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}