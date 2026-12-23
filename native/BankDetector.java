package com.example.sochitieu;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Nhận diện ứng dụng ngân hàng / ví điện tử theo tên gói và tên hiển thị. */
public class BankDetector {
    private static final Set<String> PKG = new HashSet<>(Arrays.asList(
            "com.vcb", "com.vnpay.bidv", "com.vietinbank.ipay", "vn.com.techcombank.bb.app",
            "com.mbmobile", "com.vnpay.agribank3g", "com.tpb.mb.gprsandroid",
            "com.vnpay.vpbankonline", "com.mservice.momotransfer", "vn.com.vng.zalopay"));
    private static final String[] LONG = {
            "bank", "ngan hang", "digibank", "vietin", "techcom", "sacom", "vietcom",
            "lienviet", "pvcom", "momo", "zalopay", "viettel money", "smartbanking", "ipay", "timo"};
    private static final Set<String> SHORT = new HashSet<>(Arrays.asList(
            "acb", "vib", "msb", "ocb", "scb", "shb", "ncb", "mb", "vcb", "bidv", "tpb",
            "hdb", "abb", "lpb", "cake", "ubank", "vpb", "seab"));

    private static String norm(String s) {
        s = s.toLowerCase().replace('đ', 'd');
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }

    public static boolean isBank(String pkg, String label) {
        String p = pkg == null ? "" : pkg.toLowerCase();
        if (PKG.contains(p) || p.contains("bank")) return true;
        String n = norm(label == null ? "" : label);
        for (String k : LONG) if (n.contains(k)) return true;
        for (String t : n.split("[^a-z0-9]+")) if (SHORT.contains(t)) return true;
        return false;
    }
}
