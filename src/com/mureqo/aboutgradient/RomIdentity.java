package com.mureqo.aboutgradient;
import java.util.function.Function;
import java.util.regex.*;
public final class RomIdentity {
 public static String clean(String s) {
  if(s==null)return ""; s=s.replaceAll("[\\p{Cntrl}]", " ").trim().replaceAll("\\s+"," ");
  if(s.equalsIgnoreCase("unknown")||s.equalsIgnoreCase("null")||s.equalsIgnoreCase("n/a")||s.startsWith("getprop:")||s.toLowerCase(java.util.Locale.ROOT).contains("permission denied"))return "";
  return s.length()>140?s.substring(0,140):s;
 }
 private static String version(String s){Matcher x=Pattern.compile("(?i)(?:^|[^0-9])v?(\\d{1,2}(?:\\.\\d{1,4}){0,3})(?:$|[^0-9])").matcher(clean(s));return x.find()?x.group(1):"";}
 private static String first(Function<String,String> p,String... keys){for(String k:keys){String v=clean(p.apply(k));if(!v.isEmpty())return v;}return "";}
 private static String named(String n,String v){if(v.isEmpty())return n;return n+" "+v;}
 public static String resolve(Function<String,String> p,String display,String android) {
  String v=first(p,"ro.infinity.version"); if(!v.isEmpty())return named("Infinity X",version(v));
  v=first(p,"ro.infinity.build.version"); if(!v.isEmpty()){Matcher m=Pattern.compile("(?i)infinity[-_ ]?x[-_ ](?:v)?(\\d+(?:\\.\\d+)+)").matcher(v);if(m.find())return named("Infinity X",m.group(1));return "Infinity X";}
  v=first(p,"ro.crdroid.version");if(!v.isEmpty())return named("crDroid",version(v));
  v=first(p,"ro.evolution.version","org.evolution.version","ro.evolution.build.version");if(!v.isEmpty())return named("Evolution X",version(v));
  v=first(p,"ro.axion.version","ro.axion.build.version");if(!v.isEmpty())return named("AxionOS",version(v));
  v=first(p,"ro.grapheneos.version");if(!v.isEmpty())return named("GrapheneOS",v);
  v=first(p,"ro.calyxos.version");if(!v.isEmpty())return named("CalyxOS",v);
  v=first(p,"ro.arrow.version");if(!v.isEmpty())return named("ArrowOS",v);
  v=first(p,"org.pixelexperience.version");if(!v.isEmpty())return named("Pixel Experience",v);
  v=first(p,"ro.rising.version");if(!v.isEmpty())return named("RisingOS",v);
  v=first(p,"ro.lineage.version","ro.lineage.display.version");if(!v.isEmpty())return named("LineageOS",version(v));
  v=first(p,"ro.mi.os.version.name");if(!v.isEmpty())return named("HyperOS",version(v).isEmpty()?v:version(v));
  v=first(p,"ro.mi.os.version.incremental");if(v.startsWith("OS"))return named("HyperOS",version(v));
  v=first(p,"ro.oxygen.version");if(!v.isEmpty())return named("OxygenOS",v);
  v=first(p,"ro.build.version.oplusrom","ro.build.version.opporom");if(!v.isEmpty())return named("ColorOS",version(v));
  v=first(p,"ro.nothing.version","ro.nothing.os.version");if(!v.isEmpty())return named("Nothing OS",version(v));
  v=first(p,"ro.miui.ui.version.name");if(!v.isEmpty())return named("MIUI",v);
  v=first(p,"ro.modversion","ro.rom.version");if(!v.isEmpty())return v;
  v=clean(display); if(!v.isEmpty() && v.matches("(?i).*(infinity|lineage|crdroid|evolution|axion|hyperos|coloros|nothing os).*"))return v;
  return "Android"; // unknown branded ROM: never invent a name from Android release
 }
}