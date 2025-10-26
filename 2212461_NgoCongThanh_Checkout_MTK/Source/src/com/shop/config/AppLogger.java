package com.shop.config;
public final class AppLogger {
  private static volatile AppLogger inst;
  private AppLogger() {}
  public static AppLogger get(){
    if(inst==null){ synchronized(AppLogger.class){ if(inst==null) inst=new AppLogger(); } }
    return inst;
  }
  public void info(String m){ System.out.println("[INFO] " + m); }
}
