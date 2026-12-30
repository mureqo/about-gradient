package com.mureqo.aboutgradient;
import java.util.Locale;
public final class ChipIdentity {
 public static String resolve(String manufacturer,String chipset,String hardware,String device,String model,String productManufacturer){
  String raw=RomIdentity.clean(chipset),maker=RomIdentity.clean(manufacturer),hw=RomIdentity.clean(hardware);
  String id=raw.toUpperCase(Locale.ROOT).replaceFirst("^(QTI|QUALCOMM)\\s+","").trim();
  String dev=RomIdentity.clean(device).toLowerCase(Locale.ROOT),phone=RomIdentity.clean(model).toUpperCase(Locale.ROOT),brand=RomIdentity.clean(productManufacturer).toLowerCase(Locale.ROOT);
  if(id.equals("SM7635-AC"))return "Snapdragon 7s Gen 4";
  if(id.equals("SM7635")||id.equals("SM7635-AB")){
   if(brand.equals("nothing")&&(phone.equals("A059P")||phone.equals("A059")||phone.equals("NOTHING PHONE (3A)")||phone.equals("NOTHING PHONE (3A) PRO")))return "Snapdragon 7s Gen 3";
   if(id.equals("SM7635-AB"))return "Snapdragon 7s Gen 3";
   return "Snapdragon 7s (SM7635)";
  }
  if(id.matches("SM8650(?:-AA|-AB|-AC|Q-AB)?"))return "Snapdragon 8 Gen 3";
  if(id.matches("SM8750(?:-AB|-AC)?"))return "Snapdragon 8 Elite";
  if((dev.equals("nx")||hw.equalsIgnoreCase("nx"))&&(phone.startsWith("SWITCH")||brand.equals("nintendo")))return "NVIDIA Tegra X1";
  if(id.equals("T210")||id.equals("T210B01"))return "NVIDIA Tegra X1";
  if(raw.isEmpty())return "";
  if(raw.toLowerCase(Locale.ROOT).matches(".*(snapdragon|dimensity|exynos|tensor|tegra|kirin|helio).*"))return raw;
  if(maker.equalsIgnoreCase("QTI"))maker="Qualcomm";
  if(maker.isEmpty()||raw.toLowerCase(Locale.ROOT).startsWith(maker.toLowerCase(Locale.ROOT)))return raw;
  return maker+" "+raw;
 }
}