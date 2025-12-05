package com.example.spliteasy.util;

public class Format {
    public static String centsToText(long cents, String currency){
        long abs = Math.abs(cents);
        String sign = cents<0? "-" : "";
        return sign + currency + " " + (abs/100) + "." + String.format("%02d", abs%100);
    }
    public static long parseAmountToCents(String text){
        String t = text.trim().replace(",","");
        if(!t.contains(".")) return Long.parseLong(t)*100;
        String[] p = t.split("\\.");
        String frac = (p.length>1? p[1] : "0");
        if(frac.length()<2) frac = frac + "0";
        return Long.parseLong(p[0])*100 + Long.parseLong(frac.substring(0,2));
    }
}
